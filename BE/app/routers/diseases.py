"""
Diseases Router - Match CSDL mới plant_doctor_db
CSDL: diseases collection có plant, code, name, symptom, solution, isHealthy
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from typing import List, Optional
from bson import ObjectId

from app.database import get_database
from app.models.disease import DiseaseCreate, DiseaseUpdate, DiseaseResponse
from app.utils.security import get_current_user

router = APIRouter()


@router.get("", response_model=List[DiseaseResponse])
async def get_diseases(
    plant: Optional[str] = Query(None, description="Lọc theo loại cây: tomato, corn, rice"),
    search: Optional[str] = Query(None, description="Tìm kiếm theo tên"),
    skip: int = Query(0, ge=0),
    limit: int = Query(100, ge=1, le=1000)
):
    """
    Lấy danh sách bệnh hại
    """
    db = get_database()
    
    # Xây dựng query
    query = {}
    
    if plant:
        query["plant"] = plant
    
    if search:
        query["name"] = {"$regex": search, "$options": "i"}
    
    diseases = await db.diseases.find(query).skip(skip).limit(limit).to_list(length=limit)
    
    return [{
        "_id": str(disease["_id"]),
        "plant": disease["plant"],
        "code": disease["code"],
        "name": disease["name"],
        "symptom": disease.get("symptom"),
        "solution": disease.get("solution"),
        "isHealthy": disease.get("isHealthy", False)
    } for disease in diseases]


@router.get("/{disease_id}", response_model=DiseaseResponse)
async def get_disease(disease_id: str):
    """
    Lấy chi tiết bệnh theo ID
    """
    db = get_database()
    
    if not ObjectId.is_valid(disease_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    disease = await db.diseases.find_one({"_id": ObjectId(disease_id)})
    
    if not disease:
        raise HTTPException(status_code=404, detail="Không tìm thấy bệnh")
    
    return {
        "_id": str(disease["_id"]),
        "plant": disease["plant"],
        "code": disease["code"],
        "name": disease["name"],
        "symptom": disease.get("symptom"),
        "solution": disease.get("solution"),
        "isHealthy": disease.get("isHealthy", False)
    }


@router.get("/plant/{plant_type}", response_model=List[DiseaseResponse])
async def get_diseases_by_plant(plant_type: str):
    """
    Lấy danh sách bệnh theo loại cây (tomato, corn, rice)
    """
    db = get_database()
    
    diseases = await db.diseases.find({"plant": plant_type}).to_list(length=100)
    
    return [{
        "_id": str(disease["_id"]),
        "plant": disease["plant"],
        "code": disease["code"],
        "name": disease["name"],
        "symptom": disease.get("symptom"),
        "solution": disease.get("solution"),
        "isHealthy": disease.get("isHealthy", False)
    } for disease in diseases]


@router.post("", response_model=DiseaseResponse, status_code=status.HTTP_201_CREATED)
async def create_disease(
    disease_data: DiseaseCreate,
    current_user: dict = Depends(get_current_user)
):
    """
    Thêm bệnh mới
    """
    db = get_database()
    
    new_disease = {
        "plant": disease_data.plant,
        "code": disease_data.code,
        "name": disease_data.name,
        "symptom": disease_data.symptom,
        "solution": disease_data.solution,
        "isHealthy": disease_data.isHealthy
    }
    
    result = await db.diseases.insert_one(new_disease)
    
    return {
        "_id": str(result.inserted_id),
        "plant": new_disease["plant"],
        "code": new_disease["code"],
        "name": new_disease["name"],
        "symptom": new_disease.get("symptom"),
        "solution": new_disease.get("solution"),
        "isHealthy": new_disease["isHealthy"]
    }


@router.put("/{disease_id}", response_model=DiseaseResponse)
async def update_disease(
    disease_id: str,
    disease_data: DiseaseUpdate,
    current_user: dict = Depends(get_current_user)
):
    """
    Cập nhật thông tin bệnh
    """
    db = get_database()
    
    if not ObjectId.is_valid(disease_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    # Kiểm tra tồn tại
    existing = await db.diseases.find_one({"_id": ObjectId(disease_id)})
    if not existing:
        raise HTTPException(status_code=404, detail="Không tìm thấy bệnh")
    
    # Xây dựng dữ liệu cập nhật
    update_data = {}
    
    for field in ["plant", "code", "name", "symptom", "solution", "isHealthy"]:
        value = getattr(disease_data, field)
        if value is not None:
            update_data[field] = value
    
    if update_data:
        await db.diseases.update_one(
            {"_id": ObjectId(disease_id)},
            {"$set": update_data}
        )
    
    # Lấy thông tin mới
    updated = await db.diseases.find_one({"_id": ObjectId(disease_id)})
    
    return {
        "_id": str(updated["_id"]),
        "plant": updated["plant"],
        "code": updated["code"],
        "name": updated["name"],
        "symptom": updated.get("symptom"),
        "solution": updated.get("solution"),
        "isHealthy": updated.get("isHealthy", False)
    }


@router.delete("/{disease_id}")
async def delete_disease(
    disease_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Xóa bệnh
    """
    db = get_database()
    
    if not ObjectId.is_valid(disease_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    result = await db.diseases.delete_one({"_id": ObjectId(disease_id)})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Không tìm thấy bệnh")
    
    return {"message": "Xóa bệnh thành công"}
