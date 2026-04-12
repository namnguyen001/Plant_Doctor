"""
Pest Models - Match CSDL mới plant_doctor_db
CSDL: pests collection có code, name, solution
"""

from pydantic import BaseModel, Field
from typing import Optional
from bson import ObjectId


class PestBase(BaseModel):
    """Base model cho Pest - match CSDL"""
    code: int = Field(..., ge=0, description="Mã sâu hại")
    name: str = Field(..., min_length=1, max_length=200, description="Tên sâu hại")
    solution: Optional[str] = Field(None, description="Giải pháp xử lý")


class PestCreate(PestBase):
    """Model tạo pest mới"""
    pass


class PestUpdate(BaseModel):
    """Model cập nhật pest"""
    code: Optional[int] = None
    name: Optional[str] = Field(None, min_length=1, max_length=200)
    solution: Optional[str] = None


class PestInDB(PestBase):
    """Model pest trong database"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class PestResponse(PestBase):
    """Model trả về thông tin pest"""
    id: str = Field(..., alias="_id")
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}
