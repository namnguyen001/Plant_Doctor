"""
Plant Models (Cây trồng)
"""

from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime
from bson import ObjectId


class PlantBase(BaseModel):
    """Base model cho Plant"""
    name: str = Field(..., min_length=1, max_length=100, description="Tên cây trồng")
    scientific_name: Optional[str] = Field(None, max_length=100, description="Tên khoa học")
    description: Optional[str] = Field(None, description="Mô tả cây trồng")
    image_url: Optional[str] = Field(None, description="URL hình ảnh cây")


class PlantCreate(PlantBase):
    """Model tạo plant mới"""
    pass


class PlantUpdate(BaseModel):
    """Model cập nhật plant"""
    name: Optional[str] = Field(None, min_length=1, max_length=100)
    scientific_name: Optional[str] = None
    description: Optional[str] = None
    image_url: Optional[str] = None


class PlantInDB(PlantBase):
    """Model plant trong database"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    created_at: datetime = Field(default_factory=datetime.utcnow)
    updated_at: Optional[datetime] = None
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class PlantResponse(PlantBase):
    """Model trả về thông tin plant"""
    id: str = Field(..., alias="_id")
    created_at: datetime
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}
