"""
Plants Router (Cây trồng)
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from typing import List, Optional
from bson import ObjectId
from datetime import datetime

from app.database import get_database
from app.models.plant import PlantCreate, PlantUpdate, PlantResponse
from app.utils.security import get_current_user

router = APIRouter()


@router.get("", response_model=List[PlantResponse])
async def get_plants(
    search: Optional[str] = Query(None, description="Tìm kiếm theo tên"),
    skip: int = Query(0, ge=0),
    limit: int = Query(100, ge=1, le=1000)
):
    """
    Lấy danh sách cây trồng
    """
    db = get_database()
    
    # Xây dựng query
    query = {}
    if search:
        query["$or"] = [
            {"name": {"$regex": search, "$options": "i"}},
            {"scientific_name": {"$regex": search, "$options": "i"}}
        ]
    
    plants = await db.plants.find(query).skip(skip).limit(limit).to_list(length=limit)
    
    return [{
        "_id": str(plant["_id"]),
        "name": plant["name"],
        "scientific_name": plant.get("scientific_name"),
        "description": plant.get("description"),
        "image_url": plant.get("image_url"),
        "created_at": plant["created_at"]
    } for plant in plants]


@router.get("/{plant_id}", response_model=PlantResponse)
async def get_plant(plant_id: str):
    """
    Lấy chi tiết cây trồng theo ID
    """
    db = get_database()
    
    if not ObjectId.is_valid(plant_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    plant = await db.plants.find_one({"_id": ObjectId(plant_id)})
    
    if not plant:
        raise HTTPException(status_code=404, detail="Không tìm thấy cây trồng")
    
    return {
        "_id": str(plant["_id"]),
        "name": plant["name"],
        "scientific_name": plant.get("scientific_name"),
        "description": plant.get("description"),
        "image_url": plant.get("image_url"),
        "created_at": plant["created_at"]
    }


@router.post("", response_model=PlantResponse, status_code=status.HTTP_201_CREATED)
async def create_plant(
    plant_data: PlantCreate,
    current_user: dict = Depends(get_current_user)
):
    """
    Thêm cây trồng mới (yêu cầu đăng nhập)
    """
    db = get_database()
    
    # Kiểm tra tên đã tồn tại
    existing = await db.plants.find_one({"name": plant_data.name})
    if existing:
        raise HTTPException(status_code=400, detail="Tên cây trồng đã tồn tại")
    
    new_plant = {
        "name": plant_data.name,
        "scientific_name": plant_data.scientific_name,
        "description": plant_data.description,
        "image_url": plant_data.image_url,
        "created_at": datetime.utcnow()
    }
    
    result = await db.plants.insert_one(new_plant)
    
    return {
        "_id": str(result.inserted_id),
        "name": new_plant["name"],
        "scientific_name": new_plant.get("scientific_name"),
        "description": new_plant.get("description"),
        "image_url": new_plant.get("image_url"),
        "created_at": new_plant["created_at"]
    }


@router.put("/{plant_id}", response_model=PlantResponse)
async def update_plant(
    plant_id: str,
    plant_data: PlantUpdate,
    current_user: dict = Depends(get_current_user)
):
    """
    Cập nhật thông tin cây trồng
    """
    db = get_database()
    
    if not ObjectId.is_valid(plant_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    # Kiểm tra tồn tại
    existing = await db.plants.find_one({"_id": ObjectId(plant_id)})
    if not existing:
        raise HTTPException(status_code=404, detail="Không tìm thấy cây trồng")
    
    # Xây dựng dữ liệu cập nhật
    update_data = {"updated_at": datetime.utcnow()}
    
    if plant_data.name is not None:
        # Kiểm tra tên mới có trùng không
        name_exists = await db.plants.find_one({
            "name": plant_data.name,
            "_id": {"$ne": ObjectId(plant_id)}
        })
        if name_exists:
            raise HTTPException(status_code=400, detail="Tên cây trồng đã tồn tại")
        update_data["name"] = plant_data.name
    
    if plant_data.scientific_name is not None:
        update_data["scientific_name"] = plant_data.scientific_name
    
    if plant_data.description is not None:
        update_data["description"] = plant_data.description
    
    if plant_data.image_url is not None:
        update_data["image_url"] = plant_data.image_url
    
    await db.plants.update_one(
        {"_id": ObjectId(plant_id)},
        {"$set": update_data}
    )
    
    # Lấy thông tin mới
    updated = await db.plants.find_one({"_id": ObjectId(plant_id)})
    
    return {
        "_id": str(updated["_id"]),
        "name": updated["name"],
        "scientific_name": updated.get("scientific_name"),
        "description": updated.get("description"),
        "image_url": updated.get("image_url"),
        "created_at": updated["created_at"]
    }


@router.delete("/{plant_id}")
async def delete_plant(
    plant_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Xóa cây trồng
    """
    db = get_database()
    
    if not ObjectId.is_valid(plant_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    result = await db.plants.delete_one({"_id": ObjectId(plant_id)})
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Không tìm thấy cây trồng")
    
    return {"message": "Xóa cây trồng thành công"}
