"""
History Router - Match CSDL mới plant_doctor_db
CSDL: scan_history collection có userId, image, plant, result, symptoms, solution, createdAt
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from typing import List, Optional
from bson import ObjectId

from app.database import get_database
from app.models.scan_history import ScanHistoryResponse, ScanHistoryUpdate
from app.utils.security import get_current_user

router = APIRouter()


@router.get("", response_model=List[ScanHistoryResponse])
async def get_history(
    current_user: dict = Depends(get_current_user),
    skip: int = Query(0, ge=0),
    limit: int = Query(50, ge=1, le=200)
):
    """
    Lấy lịch sử chẩn đoán của user đang đăng nhập
    """
    db = get_database()
    
    # Lấy scan_history của user - match CSDL field name userId
    history = await db.scan_history.find(
        {"userId": str(current_user["_id"])}
    ).sort("createdAt", -1).skip(skip).limit(limit).to_list(length=limit)
    
    result = []
    for item in history:
        result.append({
            "_id": str(item["_id"]),
            "userId": item.get("userId"),
            "image": item["image"],
            "plant": item["plant"],
            "result": item.get("result"),
            "symptoms": item.get("symptoms"),
            "solution": item.get("solution"),
            "createdAt": item["createdAt"]
        })
    
    return result


@router.get("/{history_id}", response_model=ScanHistoryResponse)
async def get_history_detail(
    history_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Lấy chi tiết một lần chẩn đoán
    """
    db = get_database()
    
    if not ObjectId.is_valid(history_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    item = await db.scan_history.find_one({
        "_id": ObjectId(history_id),
        "userId": str(current_user["_id"])  # Chỉ lấy của chính user
    })
    
    if not item:
        raise HTTPException(status_code=404, detail="Không tìm thấy lịch sử chẩn đoán")
    
    return {
        "_id": str(item["_id"]),
        "userId": item.get("userId"),
        "image": item["image"],
        "plant": item["plant"],
        "result": item.get("result"),
        "symptoms": item.get("symptoms"),
        "solution": item.get("solution"),
        "createdAt": item["createdAt"]
    }


@router.put("/{history_id}", response_model=ScanHistoryResponse)
async def update_history(
    history_id: str,
    update_data: ScanHistoryUpdate,
    current_user: dict = Depends(get_current_user)
):
    """
    Cập nhật thông tin lịch sử chẩn đoán
    """
    db = get_database()
    
    if not ObjectId.is_valid(history_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    # Xây dựng dữ liệu cập nhật
    update_fields = {}
    if update_data.symptoms is not None:
        update_fields["symptoms"] = update_data.symptoms
    if update_data.solution is not None:
        update_fields["solution"] = update_data.solution
    
    if update_fields:
        result = await db.scan_history.update_one(
            {
                "_id": ObjectId(history_id),
                "userId": str(current_user["_id"])
            },
            {"$set": update_fields}
        )
        
        if result.matched_count == 0:
            raise HTTPException(status_code=404, detail="Không tìm thấy lịch sử chẩn đoán")
    
    # Lấy thông tin mới
    updated = await db.scan_history.find_one({
        "_id": ObjectId(history_id),
        "userId": str(current_user["_id"])
    })
    
    return {
        "_id": str(updated["_id"]),
        "userId": updated.get("userId"),
        "image": updated["image"],
        "plant": updated["plant"],
        "result": updated.get("result"),
        "symptoms": updated.get("symptoms"),
        "solution": updated.get("solution"),
        "createdAt": updated["createdAt"]
    }


@router.delete("/{history_id}")
async def delete_history(
    history_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Xóa một lần chẩn đoán khỏi lịch sử
    """
    db = get_database()
    
    if not ObjectId.is_valid(history_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    result = await db.scan_history.delete_one({
        "_id": ObjectId(history_id),
        "userId": str(current_user["_id"])
    })
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Không tìm thấy lịch sử chẩn đoán")
    
    return {"message": "Xóa lịch sử chẩn đoán thành công"}


@router.delete("")
async def clear_history(current_user: dict = Depends(get_current_user)):
    """
    Xóa toàn bộ lịch sử chẩn đoán của user
    """
    db = get_database()
    
    result = await db.scan_history.delete_many({"userId": str(current_user["_id"])})
    
    return {
        "message": "Xóa toàn bộ lịch sử thành công",
        "deleted_count": result.deleted_count
    }
