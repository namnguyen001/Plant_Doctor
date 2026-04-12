"""
Feedback Models (Phản hồi)
"""

from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime
from bson import ObjectId


class FeedbackBase(BaseModel):
    """Base model cho Feedback"""
    content: str = Field(..., min_length=1, description="Nội dung phản hồi")
    rating: Optional[int] = Field(None, ge=1, le=5, description="Đánh giá 1-5 sao")


class FeedbackCreate(FeedbackBase):
    """Model tạo feedback mới"""
    diagnosis_id: Optional[str] = Field(None, description="Liên kết với bản ghi chẩn đoán")


class FeedbackUpdate(BaseModel):
    """Model cập nhật feedback"""
    content: Optional[str] = Field(None, min_length=1)
    rating: Optional[int] = Field(None, ge=1, le=5)


class FeedbackInDB(FeedbackBase):
    """Model feedback trong database"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    user_id: str = Field(..., description="ID người gửi phản hồi")
    diagnosis_id: Optional[str] = Field(None, description="Liên kết với chẩn đoán")
    created_at: datetime = Field(default_factory=datetime.utcnow)
    updated_at: Optional[datetime] = None
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class FeedbackResponse(FeedbackBase):
    """Model trả về thông tin feedback"""
    id: str = Field(..., alias="_id")
    user_id: str
    diagnosis_id: Optional[str] = None
    created_at: datetime
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class FeedbackWithUser(FeedbackResponse):
    """Model feedback kèm thông tin user"""
    user_name: Optional[str] = None
    user_email: Optional[str] = None
