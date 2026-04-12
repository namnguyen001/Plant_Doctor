"""
Predict Router (Chẩn đoán AI)
Xử lý upload ảnh và gọi model AI dự đoán bệnh
"""

import shutil
import uuid
import logging
import re
from datetime import datetime
from pathlib import Path
from typing import Optional

from fastapi import APIRouter, UploadFile, File, Form, HTTPException, Depends, status
from bson import ObjectId

from app.database import get_database
from app.config import settings
from app.models.diagnosis import PredictionResult, DiagnosisResponse
from app.services.ai_model_service import ai_model_service
from app.utils.security import get_current_user_optional

# Setup logging
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

router = APIRouter()


def clean_disease_name(disease_name: str) -> str:
    """Xóa số thứ tự ở đầu tên bệnh (e.g., '4 Bệnh khô vằn' -> 'Bệnh khô vằn')"""
    if not disease_name:
        return disease_name
    import re
    # Pattern mạnh: số ở đầu, sau đó là bất kỳ ký tự không phải chữ nào (space, dấu chấm, gạch ngang, tab...)
    # Sử dụng \D (non-digit) để match mọi ký tự không phải số
    cleaned = re.sub(r'^\d+\W*', '', disease_name).strip()
    # Nếu vẫn còn số ở đầu (trường hợp đặc biệt), thử lại với pattern khác
    if cleaned and cleaned[0].isdigit():
        cleaned = re.sub(r'^\d+\s*', '', cleaned).strip()
    logger.info(f"Cleaned disease name: '{disease_name}' -> '{cleaned}'")
    return cleaned


def validate_image_file(file: UploadFile) -> bool:
    """Kiểm tra file ảnh hợp lệ"""
    # Kiểm tra extension
    allowed_extensions = settings.ALLOWED_EXTENSIONS_LIST
    filename = file.filename.lower()
    
    if not any(filename.endswith(ext) for ext in allowed_extensions):
        return False
    
    return True


async def save_upload_file(upload_file: UploadFile, destination: Path) -> str:
    """Lưu file upload"""
    try:
        with destination.open("wb") as buffer:
            shutil.copyfileobj(upload_file.file, buffer)
        return str(destination)
    except Exception as e:
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Lỗi lưu file: {str(e)}"
        )


# Xóa các mock functions không cần thiết nữa
# def mock_predict_disease(...) - Đã xóa
# def mock_check_is_leaf(...) - Đã xóa


@router.post("/predict", response_model=PredictionResult)
async def predict_disease(
    image: UploadFile = File(..., description="Ảnh lá cây cần chẩn đoán (JPG/PNG, max 5MB)"),
    plant_name: Optional[str] = Form(None, description="Tên cây trồng (tùy chọn)"),
    plant_id: Optional[str] = Form(None, description="ID cây trong database (tùy chọn)"),
    plant_type: Optional[str] = Form(None, description="Loại cây: corn (ngô), rice (lúa), tomato (cà chua)"),
    user_id: Optional[str] = Form(None, description="ID người dùng (tùy chọn)"),
    current_user: Optional[dict] = Depends(get_current_user_optional)
):
    """
    Upload ảnh và nhận kết quả chẩn đoán bệnh từ AI
    
    Quy trình 2 giai đoạn:
    1. Kiểm tra ảnh có phải lá cây không
    2. Nếu đúng, phân loại bệnh
    """
    logger.info(f"=== PREDICT REQUEST ===")
    logger.info(f"File: {image.filename}, plant_type: {plant_type}, plant_name: {plant_name}, user_id: {user_id}")
    
    db = get_database()
    
    # Validate file
    if not validate_image_file(image):
        logger.warning(f"Invalid file type: {image.filename}")
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"File không hợp lệ. Chỉ chấp nhận: {', '.join(settings.ALLOWED_EXTENSIONS_LIST)}"
        )
    
    # Kiểm tra kích thước file (đọc tối đa 5MB)
    contents = await image.read()
    logger.info(f"File size: {len(contents)} bytes")
    if len(contents) > settings.MAX_FILE_SIZE:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail=f"File quá lớn. Tối đa {settings.MAX_FILE_SIZE / 1024 / 1024:.1f}MB"
        )
    image.file.seek(0)  # Reset file pointer
    
    # Tạo thư mục uploads nếu chưa có
    upload_dir = Path(settings.UPLOAD_DIR_ABS)
    upload_dir.mkdir(parents=True, exist_ok=True)
    
    # Tạo tên file unique
    file_extension = Path(image.filename).suffix
    unique_filename = f"{uuid.uuid4().hex}{file_extension}"
    file_path = upload_dir / unique_filename
    
    # Lưu file
    saved_path = await save_upload_file(image, file_path)
    logger.info(f"File saved to: {saved_path}")
    image_public_path = f"/uploads/{unique_filename}"

    # Xác định userId càng sớm càng tốt để có thể lưu history cả khi fail
    actual_user_id = None
    if current_user:
        actual_user_id = str(current_user["_id"])
    elif user_id and ObjectId.is_valid(user_id):
        actual_user_id = user_id

    async def save_history_if_possible(
        *,
        plant_value: str,
        disease_name_value: str,
        confidence_value: float,
        symptoms_value: str = "",
        solution_value: str = ""
    ):
        if not actual_user_id:
            return
        try:
            scan_record = {
                "userId": actual_user_id,
                "image": image_public_path,
                "saved_path": str(file_path),
                "plant": plant_value,
                "result": {
                    "diseaseCode": 0,
                    "diseaseName": disease_name_value,
                    "rawDiseaseName": disease_name_value,
                    "confidence": confidence_value
                },
                "symptoms": symptoms_value,
                "solution": solution_value,
                "createdAt": datetime.utcnow().isoformat()
            }
            await db.scan_history.insert_one(scan_record)
        except Exception as e:
            logger.warning(f"Failed to save scan history: {e}")
    
    # Kiểm tra model đã load chưa
    logger.info(f"Models loaded - Leaf detector: {ai_model_service.leaf_detector is not None}, Disease classifiers: {list(ai_model_service.disease_classifiers.keys())}")
    
    # Bước 1: Kiểm tra có phải lá cây không (sử dụng AI model)
    logger.info("Step 1: Checking if image is a leaf...")
    is_leaf, leaf_confidence = ai_model_service.check_is_leaf(saved_path)
    logger.info(f"Leaf check result: is_leaf={is_leaf}, confidence={leaf_confidence}")
    
    if not is_leaf or leaf_confidence < settings.CONFIDENCE_THRESHOLD:
        # Không xoá ảnh: giữ lại để user xem lại và để history có thể hiển thị.
        # (Trước đây xoá khiến user thấy 'không lưu được ảnh'.)
        logger.warning(f"Not a leaf image. leaf_confidence={leaf_confidence}")
        await save_history_if_possible(
            plant_value=plant_name or "Unknown",
            disease_name_value="Ảnh không phải là lá cây",
            confidence_value=0.0
        )
        return PredictionResult(
            disease=None,
            confidence=0.0,
            success=False,
            message="Ảnh không phải là lá cây",
            detail="Vui lòng chụp lại ảnh rõ nét về lá cây. Đảm bảo lá nằm ở trung tâm ảnh, không bị che khuất và đủ ánh sáng.",
            leaf_confidence=leaf_confidence,
            stage="leaf_detection",
            image=image_public_path
        )
    
    # Bước 2: Nhận diện loại cây từ ảnh lá
    logger.info("Step 2: Identifying plant type...")
    detected_plant_type = None
    plant_identification_confidence = 0.0
    auto_detected_plant = None  # Lưu kết quả auto detect để so sánh
    auto_detected_confidence = 0.0
    
    # Luôn chạy auto-identification để kiểm tra mismatch
    auto_detected_plant, auto_detected_confidence = ai_model_service.identify_plant_type(saved_path)
    logger.info(f"Auto-detected plant: {auto_detected_plant}, confidence: {auto_detected_confidence}")
    
    if plant_type and plant_type.strip():
        # User đã chọn loại cây - sử dụng ngay
        user_selected_type = plant_type.lower()
        detected_plant_type = user_selected_type
        plant_identification_confidence = 1.0
        logger.info(f"User selected plant_type: {detected_plant_type}")
        
        # [TẠM GỠ] Kiểm tra mismatch - tính năng này chưa hoạt động chính xác
        # if auto_detected_plant and auto_detected_confidence > 0.6:
        #     if auto_detected_plant != user_selected_type:
        #         logger.warning(f"PLANT MISMATCH: {user_selected_type} vs {auto_detected_plant}")
    elif plant_name:
        # Tự động nhận diện từ tên cây
        name_lower = plant_name.lower()
        if any(kw in name_lower for kw in ["ngô", "corn", "bắp"]):
            detected_plant_type = "corn"
        elif any(kw in name_lower for kw in ["lúa", "rice", "gạo"]):
            detected_plant_type = "rice"
        elif any(kw in name_lower for kw in ["cà chua", "tomato", "tomat"]):
            detected_plant_type = "tomato"
        logger.info(f"Detected plant from name: {detected_plant_type}")
    
    # Nếu không có plant_type/plant_name -> cho phép "Tự động" bằng cách thử tất cả disease models
    # (ai_model_service.predict_disease sẽ chọn model có confidence cao nhất và trả về plant_type_used)
    
    # Bước 3: Kiểm tra có hỗ trợ loại cây này không
    supported_plants = list(ai_model_service.disease_classifiers.keys())
    logger.info(f"Supported plants: {supported_plants}")
    
    if detected_plant_type is not None and detected_plant_type not in supported_plants:
        # Không xoá ảnh (để user vẫn xem lại/đối chiếu)
        supported_list = ai_model_service.get_supported_plants_display()
        logger.warning(f"Unsupported plant type: {detected_plant_type}")
        await save_history_if_possible(
            plant_value=plant_name or (detected_plant_type or "Unknown"),
            disease_name_value="Loại cây chưa được hỗ trợ",
            confidence_value=0.0
        )
        
        return PredictionResult(
            disease=None,
            confidence=0.0,
            success=False,
            message="Loại cây chưa được hỗ trợ",
            detail=f"Hệ thống hiện chỉ hỗ trợ chẩn đoán cho: {supported_list}. "
                   f"Loại cây trong ảnh có thể không thuộc danh sách này. "
                   f"Vui lòng chụp lá của một trong các loại cây được hỗ trợ.",
            leaf_confidence=leaf_confidence,
            stage="plant_identification",
            image=image_public_path
        )
    
    # Bước 3.5: [TẠM GỠ] Kiểm tra plant mismatch - nếu user chọn sai loại cây
    # Tính năng này tạm thời bị vô hiệu hóa vì chưa hoạt động chính xác
    # TODO: Cải thiện model để phát hiện mismatch chính xác hơn
    plant_override = False
    original_plant_type = detected_plant_type
    
    # DISABLED: Auto-override plant type vì chưa đáng tin cậy
    # if detected_plant_type and auto_detected_plant and auto_detected_confidence > 0.6:
    #     if detected_plant_type != auto_detected_plant:
    #         logger.warning(f"PLANT MISMATCH: {detected_plant_type} vs {auto_detected_plant}")
    #         detected_plant_type = auto_detected_plant
    #         plant_override = True
    
    # Bước 4: Dự đoán bệnh cho loại cây đã xác định (có thể đã bị override)
    logger.info(f"Step 4: Predicting disease for {detected_plant_type or 'auto'}...")
    disease_name, confidence, used_plant_type = ai_model_service.predict_disease(
        saved_path, 
        plant_type=detected_plant_type
    )
    logger.info(f"Disease prediction result: {disease_name}, confidence={confidence}, plant={used_plant_type}")
    
    # Check confidence threshold - nếu < 0.5 thì uncertain
    CONFIDENCE_THRESHOLD = 0.5
    if confidence < CONFIDENCE_THRESHOLD:
        logger.warning(f"Low confidence ({confidence}) - possible plant type mismatch or unclear image")
        
        # Cảnh báo ảnh không rõ hoặc không khớp với loại cây
        mismatch_warning = ""
        if detected_plant_type:
            mismatch_warning = f" Có thể ảnh không phải là {detected_plant_type} hoặc ảnh không rõ nét."
        
        await save_history_if_possible(
            plant_value=used_plant_type or plant_name or "Unknown",
            disease_name_value=f"Không chắc chắn ({disease_name or 'Unknown'})",
            confidence_value=confidence
        )
        
        # Lấy suggested diseases cho low confidence case
        suggested_diseases_low_conf = None
        if used_plant_type:
            try:
                cursor = db.diseases.find({
                    "plant": used_plant_type
                }).limit(3)
                
                similar_diseases = []
                async for doc in cursor:
                    similar_diseases.append({
                        "name": doc.get("name"),
                        "symptom": doc.get("symptom", "")[:100] + "..." if doc.get("symptom") else "Chưa có thông tin"
                    })
                
                if similar_diseases:
                    suggested_diseases_low_conf = similar_diseases
            except Exception as e:
                logger.warning(f"Error fetching suggested diseases for low confidence: {e}")
        
        return PredictionResult(
            disease=disease_name,
            confidence=confidence,
            success=True,  # Vẫn trả kết quả nhưng với cảnh báo
            message="Độ tin cậy thấp - Kết quả có thể không chính xác",
            detail=f"Độ tin cậy chỉ đạt {confidence:.1%}.{mismatch_warning} Vui lòng thử lại với ảnh rõ nét hơn hoặc chọn đúng loại cây.",
            leaf_confidence=leaf_confidence,
            stage="classification_low_confidence",
            plant=used_plant_type or plant_name or "Unknown",
            image=image_public_path,
            disease_info=None,  # Không trả disease_info khi confidence thấp
            suggested_diseases=suggested_diseases_low_conf  # Gợi ý các bệnh khác
        )
    
    if disease_name is None:
        logger.error("Disease prediction returned None")
        await save_history_if_possible(
            plant_value=used_plant_type or plant_name or "Unknown",
            disease_name_value="Không thể nhận diện bệnh",
            confidence_value=0.0
        )
        return PredictionResult(
            disease=None,
            confidence=0.0,
            success=False,
            message="Không thể nhận diện bệnh",
            detail="Không thể nhận diện bệnh từ ảnh này. Vui lòng thử lại với ảnh rõ nét hơn.",
            leaf_confidence=leaf_confidence,
            stage="classification",
            image=image_public_path
        )
    
    # Làm sạch tên bệnh (xóa số thứ tự nếu có)
    disease_name = clean_disease_name(disease_name)
    
    # Truy vấn thông tin bệnh từ database
    disease_info_db = await db.diseases.find_one({
        "name": {"$regex": f"^{re.escape(disease_name)}$", "$options": "i"}
    })
    
    # Nếu không tìm thấy, thử tìm theo tên gốc từ model
    if not disease_info_db:
        disease_info_db = await db.diseases.find_one({
            "name": {"$regex": f"{re.escape(disease_name)}", "$options": "i"}
        })
    
    # Fuzzy matching: thử tìm theo từ khóa trong tên (chỉ lấy 10 ký tự đầu để tránh quá rộng)
    if not disease_info_db and len(disease_name) >= 3:
        search_keyword = disease_name[:15]  # Lấy 15 ký tự đầu để tìm
        disease_info_db = await db.diseases.find_one({
            "name": {"$regex": re.escape(search_keyword), "$options": "i"}
        })
    
    # Thử tìm theo aliases nếu có
    if not disease_info_db:
        disease_info_db = await db.diseases.find_one({
            "aliases": {"$regex": f"^{re.escape(disease_name)}$", "$options": "i"}
        })
    
    # Xây dựng disease_info cho response
    disease_info_response = None
    if disease_info_db:
        disease_info_response = {
            "id": str(disease_info_db["_id"]),
            "name": disease_info_db["name"],
            "plant": disease_info_db.get("plant"),
            "code": disease_info_db.get("code"),
            "symptom": disease_info_db.get("symptom", ""),
            "solution": disease_info_db.get("solution", ""),
            "isHealthy": disease_info_db.get("isHealthy", False)
        }
    
    # [TẠM GỠ] Xây dựng plant_override_warning nếu có mismatch
    # Tính năng mismatch detection đã bị vô hiệu hóa
    plant_override_warning = None
    # if plant_override and original_plant_type:
    #     plant_names_vi = {"corn": "ngô", "rice": "lúa", "tomato": "cà chua"}
    #     original_name = plant_names_vi.get(original_plant_type, original_plant_type)
    #     detected_name = plant_names_vi.get(used_plant_type, used_plant_type)
    #     plant_override_warning = f"⚠️ Đã đổi từ '{original_name}' sang '{detected_name}'"
    
    # Lấy suggested diseases (các bệnh khác cùng loại cây) khi confidence thấp
    suggested_diseases = None
    if confidence < 0.7 and used_plant_type:  # Lấy gợi ý khi confidence < 70%
        try:
            # Tìm các bệnh khác cùng loại cây, loại trừ bệnh hiện tại
            cursor = db.diseases.find({
                "plant": used_plant_type,
                "name": {"$ne": disease_name}
            }).limit(3)
            
            similar_diseases = []
            async for doc in cursor:
                similar_diseases.append({
                    "name": doc.get("name"),
                    "symptom": doc.get("symptom", "")[:100] + "..." if doc.get("symptom") else "Chưa có thông tin"
                })
            
            if similar_diseases:
                suggested_diseases = similar_diseases
                logger.info(f"Found {len(suggested_diseases)} similar diseases for {used_plant_type}")
        except Exception as e:
            logger.warning(f"Error fetching suggested diseases: {e}")
    
    prediction = PredictionResult(
        disease=disease_name,
        confidence=confidence,
        success=True,
        message=f"Dự đoán thành công ({used_plant_type or 'auto'})",
        leaf_confidence=leaf_confidence,
        stage="classification",
        plant=used_plant_type or plant_name or "Unknown",
        image=image_public_path,
        disease_info=disease_info_response,
        plant_override_warning=plant_override_warning,
        suggested_diseases=suggested_diseases
    )
    logger.info(f"=== PREDICT SUCCESS === disease={disease_name}, confidence={confidence}, plant={used_plant_type}, found_in_db={disease_info_db is not None}")
    
    # Lưu vào lịch sử chẩn đoán nếu có user.
    if actual_user_id:
        # Làm sạch tên bệnh để tìm kiếm trong DB
        clean_name = clean_disease_name(disease_name)
        
        
        # Lấy solution từ DB - thử cả solution và treatment
        solution_value = ""
        symptom_value = ""
        if disease_info_db:
            solution_value = disease_info_db.get("solution", "") or disease_info_db.get("treatment", "")
            symptom_value = disease_info_db.get("symptom", "") or disease_info_db.get("symptoms", "")
        
        scan_record = {
            "userId": actual_user_id,
            "image": image_public_path,
            "saved_path": str(file_path),
            "plant": used_plant_type or plant_name or "Unknown",
            "result": {
                "diseaseCode": 0,
                "diseaseName": prediction.disease,
                "rawDiseaseName": disease_name,
                "confidence": prediction.confidence
            },
            "symptoms": symptom_value,
            "solution": solution_value,
            "createdAt": datetime.utcnow().isoformat()
        }
        
        # Lấy disease code nếu có
        if disease_info_db and "code" in disease_info_db:
            scan_record["result"]["diseaseCode"] = disease_info_db["code"]
        
        await db.scan_history.insert_one(scan_record)
        logger.info(f"Scan history saved for user {actual_user_id}")
    
    # Trả về kết quả
    return prediction


@router.get("/model-info")
async def get_model_info():
    """
    Lấy thông tin về các model AI đang sử dụng
    """
    return ai_model_service.get_model_info()


@router.get("/predict/diseases/{disease_name}")
async def get_disease_info_by_name(disease_name: str):
    """
    Lấy thông tin chi tiết về bệnh theo tên
    """
    db = get_database()
    
    # Làm sạch tên bệnh (xóa số thứ tự nếu có)
    clean_name = clean_disease_name(disease_name)
    
    # Tìm bệnh theo tên đã làm sạch (case insensitive)
    disease = await db.diseases.find_one({
        "name": {"$regex": f"^{re.escape(clean_name)}$", "$options": "i"}
    })
    
    # Nếu không tìm thấy, thử tìm theo tên gốc
    if not disease:
        disease = await db.diseases.find_one({
            "name": {"$regex": f"{re.escape(clean_name)}", "$options": "i"}
        })
    
    if not disease:
        raise HTTPException(status_code=404, detail="Không tìm thấy thông tin bệnh")
    
    # Lấy thông tin plant
    plant_info = None
    # DB có field 'plant' là string (corn/rice/tomato), không phải plant_id
    plant_type_from_db = disease.get("plant")
    if plant_type_from_db:
        plant_info = await db.plants.find_one({"name": plant_type_from_db})
    
    return {
        "disease": {
            "_id": str(disease["_id"]),
            "name": disease["name"],
            "symptom": disease.get("symptom"),
            "causes": disease.get("causes"),
            "prevention": disease.get("prevention"),
            "treatment": disease.get("treatment"),
            "severity": disease.get("severity"),
            "image_url": disease.get("image_url"),
        },
        "plant": {
            "_id": str(plant_info["_id"]) if plant_info else None,
            "name": plant_info["name"] if plant_info else plant_type_from_db,
            "scientific_name": plant_info.get("scientific_name") if plant_info else None
        } if plant_info or plant_type_from_db else None
    }
