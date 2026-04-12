"""
Diagnosis Models (Chẩn đoán)
"""

from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime
from bson import ObjectId


class DiagnosisBase(BaseModel):
    """Base model cho Diagnosis"""
    image_url: str = Field(..., description="Đường dẫn ảnh đã tải lên")
    result: Optional[str] = Field(None, description="Kết quả từ Model AI (Tên bệnh)")
    confidence: Optional[float] = Field(None, ge=0.0, le=1.0, description="Độ tin cậy của AI")
    plant_name: Optional[str] = Field(None, description="Tên cây được chẩn đoán")


class DiagnosisCreate(DiagnosisBase):
    """Model tạo diagnosis mới"""
    user_id: Optional[str] = Field(None, description="ID người thực hiện chẩn đoán")
    plant_id: Optional[str] = Field(None, description="ID cây trong database (nếu có)")


class DiagnosisUpdate(BaseModel):
    """Model cập nhật diagnosis"""
    result: Optional[str] = None
    confidence: Optional[float] = Field(None, ge=0.0, le=1.0)
    is_correct: Optional[bool] = Field(None, description="Người dùng xác nhận đúng/sai")


class DiagnosisInDB(DiagnosisBase):
    """Model diagnosis trong database"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    user_id: Optional[str] = Field(None, description="ID người thực hiện chẩn đoán")
    plant_id: Optional[str] = Field(None, description="ID cây trong database")
    created_at: datetime = Field(default_factory=datetime.utcnow)
    updated_at: Optional[datetime] = None
    is_correct: Optional[bool] = Field(None, description="Người dùng xác nhận đúng/sai")
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class DiagnosisResponse(DiagnosisBase):
    """Model trả về thông tin diagnosis"""
    id: str = Field(..., alias="_id")
    user_id: Optional[str] = None
    plant_id: Optional[str] = None
    created_at: datetime
    is_correct: Optional[bool] = None
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class DiagnosisWithDetails(DiagnosisResponse):
    """Model diagnosis kèm thông tin chi tiết"""
    disease_info: Optional[dict] = None


class PredictionResult(BaseModel):
    """Model kết quả dự đoán từ AI"""
    disease: Optional[str] = Field(None, description="Tên bệnh dự đoán")
    confidence: float = Field(..., ge=0.0, le=1.0, description="Độ tin cậy")
    success: bool = Field(True, description="Thành công hay không")
    message: Optional[str] = Field(None, description="Thông báo")
    detail: Optional[str] = Field(None, description="Chi tiết lỗi (nếu có)")
    leaf_confidence: Optional[float] = Field(None, description="Độ tin cậy là lá cây")
    stage: Optional[str] = Field(None, description="Giai đoạn xử lý")
    plant: Optional[str] = Field(None, description="Loại cây được nhận diện (corn, rice, tomato)")
    image: Optional[str] = Field(None, description="Đường dẫn ảnh đã lưu (ví dụ: /uploads/xxx.jpg)")
    disease_info: Optional[dict] = Field(None, description="Thông tin chi tiết bệnh từ CSDL (nếu có)")
    plant_override_warning: Optional[str] = Field(None, description="Cảnh báo nếu đã tự động đổi loại cây do mismatch")
    suggested_diseases: Optional[list] = Field(None, description="Danh sách bệnh gợi ý khi confidence thấp")
    
    class Config:
        json_schema_extra = {
            "example": {
                "disease": "Brown Spot",
                "confidence": 0.95,
                "success": True,
                "disease_info": {
                    "name": "Brown Spot",
                    "symptom": "Triệu chứng...",
                    "solution": "Giải pháp..."
                }
            }
        }
