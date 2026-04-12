"""
Pests Router - Match CSDL mới plant_doctor_db
CSDL: pests collection có code, name, solution
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from typing import List, Optional
from bson import ObjectId

from app.database import get_database
from app.models.pest import PestCreate, PestUpdate, PestResponse
from app.utils.security import get_current_user

router = APIRouter()


@router.get("", response_model=List[PestResponse])
async def get_pests(
    search: Optional[str] = Query(None, description="Tìm kiếm theo tên"),
    skip: int = Query(0, ge=0),
    limit: int = Query(100, ge=1, le=1000)
):
    """
    Lấy danh sách sâu hại
    """
    db = get_database()
    
    # Xây dựng query
    query = {}
    
    if search:
        query["name"] = {"$regex": search, "$options": "i"}
    
    pests = await db.pests.find(query).skip(skip).limit(limit).to_list(length=limit)
    
    return [{
        "_id": str(pest["_id"]),
        "code": pest["code"],
        "name": pest["name"],
        "solution": pest.get("solution")
    } for pest in pests]


@router.get("/{pest_id}", response_model=PestResponse)
async def get_pest(pest_id: str):
    """
    Lấy chi tiết sâu hại theo ID
    """
    db = get_database()
    
    if not ObjectId.is_valid(pest_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    pest = await db.pests.find_one({"_id": ObjectId(pest_id)})
    
    if not pest:
        raise HTTPException(status_code=404, detail="Không tìm thấy sâu hại")
    
    return {
        "_id": str(pest["_id"]),
        "code": pest["code"],
        "name": pest["name"],
        "solution": pest.get("solution")
    }


@router.post("", response_model=PestResponse, status_code=status.HTTP_201_CREATED)
async def create_pest(
    pest_data: PestCreate,
    current_user: dict = Depends(get_current_user)
):
    """
    Thêm sâu hại mới
    """
    db = get_database()
    
    new_pest = {
        "code": pest_data.code,
        "name": pest_data.name,
        "solution": pest_data.solution
    }
    
    result = await db.pests.insert_one(new_pest)
    
    return {
        "_id": str(result.inserted_id),
        "code": new_pest["code"],
        "name": new_pest["name"],
        "solution": new_pest.get("solution")
    }


@router.put("/{pest_id}", response_model=PestResponse)
async def update_pest(
    pest_id: str,
    pest_data: PestUpdate,
    current_user: dict = Depends(get_current_user)
):
    """
    Cập nhật thông tin sâu hại
    """
    db = get_database()
    
    if not ObjectId.is_valid(pest_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    # Kiểm tra tồn tại
    existing = await db.pests.find_one({"_id": ObjectId(pest_id)})
    if not existing:
        raise HTTPException(status_code=404, detail="Không tìm thấy sâu hại")
    
    # Xây dựng dữ liệu cập nhật
    update_data = {}
    
    for field in ["code", "name", "solution"]:
        value = getattr(pest_data, field)
        if value is not None:
            update_data[field] = value
    
    if update_data:
        await db.pests.update_one(
            {"_id": ObjectId(pest_id)},
            {"$set": update_data}
        )
    
    # Lấy thông tin mới
    updated = await db.pests.find_one({"_id": ObjectId(pest_id)})
    
    return {
        "_id": str(updated["_id"]),
        "code": updated["code"],
        "name": updated["name"],
        "solution": updated.get("solution")
    }


@router.delete("/{pest_id}")
async def delete_pest(
    pest_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Xóa sâu hại
    """
    db = get_database()
    
    if not ObjectId.is_valid(pest_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    result = await db.pests.delete_one({"_id": ObjectId(pest_id)})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Không tìm thấy sâu hại")
    
    return {"message": "Xóa sâu hại thành công"}
