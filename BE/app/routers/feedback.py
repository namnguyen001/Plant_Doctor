"""
Feedback Router (Phản hồi từ người dùng)
"""

from fastapi import APIRouter, Depends, HTTPException, status, Query
from typing import List, Optional
from bson import ObjectId
from datetime import datetime

from app.database import get_database
from app.models.feedback import FeedbackCreate, FeedbackUpdate, FeedbackResponse, FeedbackWithUser
from app.utils.security import get_current_user

router = APIRouter()


@router.post("", response_model=FeedbackResponse, status_code=status.HTTP_201_CREATED)
async def create_feedback(
    feedback_data: FeedbackCreate,
    current_user: dict = Depends(get_current_user)
):
    """
    Gửi phản hồi mới
    """
    db = get_database()
    
    # Kiểm tra diagnosis_id nếu có
    if feedback_data.diagnosis_id:
        if not ObjectId.is_valid(feedback_data.diagnosis_id):
            raise HTTPException(status_code=400, detail="ID chẩn đoán không hợp lệ")
        
        scan_record = await db.scan_history.find_one({
            "_id": ObjectId(feedback_data.diagnosis_id),
            "userId": str(current_user["_id"])
        })
        if not scan_record:
            raise HTTPException(status_code=404, detail="Không tìm thấy chẩn đoán")
    
    new_feedback = {
        "user_id": str(current_user["_id"]),
        "diagnosis_id": feedback_data.diagnosis_id,
        "content": feedback_data.content,
        "rating": feedback_data.rating,
        "created_at": datetime.utcnow()
    }
    
    result = await db.feedback.insert_one(new_feedback)
    
    return {
        "_id": str(result.inserted_id),
        "user_id": new_feedback["user_id"],
        "diagnosis_id": new_feedback.get("diagnosis_id"),
        "content": new_feedback["content"],
        "rating": new_feedback.get("rating"),
        "created_at": new_feedback["created_at"]
    }


@router.get("/my", response_model=List[FeedbackResponse])
async def get_my_feedback(
    current_user: dict = Depends(get_current_user),
    skip: int = Query(0, ge=0),
    limit: int = Query(50, ge=1, le=200)
):
    """
    Lấy danh sách phản hồi của user đang đăng nhập
    """
    db = get_database()
    
    feedbacks = await db.feedback.find(
        {"user_id": str(current_user["_id"])}
    ).sort("created_at", -1).skip(skip).limit(limit).to_list(length=limit)
    
    return [{
        "_id": str(fb["_id"]),
        "user_id": fb["user_id"],
        "diagnosis_id": fb.get("diagnosis_id"),
        "content": fb["content"],
        "rating": fb.get("rating"),
        "created_at": fb["created_at"]
    } for fb in feedbacks]


@router.get("", response_model=List[FeedbackWithUser])
async def get_all_feedback(
    skip: int = Query(0, ge=0),
    limit: int = Query(50, ge=1, le=200)
):
    """
    Lấy tất cả phản hồi (public - có thể dùng cho admin)
    """
    db = get_database()
    
    feedbacks = await db.feedback.find().sort("created_at", -1).skip(skip).limit(limit).to_list(length=limit)
    
    result = []
    for fb in feedbacks:
        # Lấy thông tin user
        user = await db.users.find_one({"_id": ObjectId(fb["user_id"])})
        
        result.append({
            "_id": str(fb["_id"]),
            "user_id": fb["user_id"],
            "diagnosis_id": fb.get("diagnosis_id"),
            "content": fb["content"],
            "rating": fb.get("rating"),
            "created_at": fb["created_at"],
            "user_name": user.get("name") if user else None,
            "user_email": user["email"] if user else None
        })
    
    return result


@router.get("/{feedback_id}", response_model=FeedbackResponse)
async def get_feedback_detail(feedback_id: str):
    """
    Lấy chi tiết một phản hồi
    """
    db = get_database()
    
    if not ObjectId.is_valid(feedback_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    fb = await db.feedback.find_one({"_id": ObjectId(feedback_id)})
    
    if not fb:
        raise HTTPException(status_code=404, detail="Không tìm thấy phản hồi")
    
    return {
        "_id": str(fb["_id"]),
        "user_id": fb["user_id"],
        "diagnosis_id": fb.get("diagnosis_id"),
        "content": fb["content"],
        "rating": fb.get("rating"),
        "created_at": fb["created_at"]
    }


@router.put("/{feedback_id}", response_model=FeedbackResponse)
async def update_feedback(
    feedback_id: str,
    feedback_data: FeedbackUpdate,
    current_user: dict = Depends(get_current_user)
):
    """
    Cập nhật phản hồi (chỉ chủ sở hữu)
    """
    db = get_database()
    
    if not ObjectId.is_valid(feedback_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    # Kiểm tra quyền sở hữu
    existing = await db.feedback.find_one({
        "_id": ObjectId(feedback_id),
        "user_id": str(current_user["_id"])
    })
    
    if not existing:
        raise HTTPException(status_code=404, detail="Không tìm thấy phản hồi hoặc không có quyền")
    
    # Xây dựng dữ liệu cập nhật
    update_data = {"updated_at": datetime.utcnow()}
    
    if feedback_data.content is not None:
        update_data["content"] = feedback_data.content
    
    if feedback_data.rating is not None:
        update_data["rating"] = feedback_data.rating
    
    await db.feedback.update_one(
        {"_id": ObjectId(feedback_id)},
        {"$set": update_data}
    )
    
    # Lấy thông tin mới
    updated = await db.feedback.find_one({"_id": ObjectId(feedback_id)})
    
    return {
        "_id": str(updated["_id"]),
        "user_id": updated["user_id"],
        "diagnosis_id": updated.get("diagnosis_id"),
        "content": updated["content"],
        "rating": updated.get("rating"),
        "created_at": updated["created_at"]
    }


@router.delete("/{feedback_id}")
async def delete_feedback(
    feedback_id: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Xóa phản hồi (chỉ chủ sở hữu)
    """
    db = get_database()
    
    if not ObjectId.is_valid(feedback_id):
        raise HTTPException(status_code=400, detail="ID không hợp lệ")
    
    result = await db.feedback.delete_one({
        "_id": ObjectId(feedback_id),
        "user_id": str(current_user["_id"])
    })
    
    if result.deleted_count == 0:
        raise HTTPException(status_code=404, detail="Không tìm thấy phản hồi hoặc không có quyền")
    
    return {"message": "Xóa phản hồi thành công"}
