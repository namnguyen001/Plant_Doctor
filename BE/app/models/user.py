"""
User Models - Match CSDL mới plant_doctor_db
CSDL: users collection có name, email, password, createdAt
"""

from pydantic import BaseModel, EmailStr, Field
from typing import Optional
from datetime import datetime
from bson import ObjectId


class PyObjectId(ObjectId):
    """Custom ObjectId type cho Pydantic"""
    
    @classmethod
    def __get_validators__(cls):
        yield cls.validate
    
    @classmethod
    def validate(cls, v):
        if not ObjectId.is_valid(v):
            raise ValueError("Invalid ObjectId")
        return ObjectId(v)


class UserBase(BaseModel):
    """Base model cho User - match CSDL"""
    name: str = Field(..., min_length=1, max_length=100, description="Tên người dùng")
    email: EmailStr


class UserCreate(UserBase):
    """Model tạo user mới"""
    password: str = Field(..., min_length=6, max_length=100)


class UserUpdate(BaseModel):
    """Model cập nhật user"""
    name: Optional[str] = Field(None, max_length=100)
    email: Optional[EmailStr] = None


class UserInDB(UserBase):
    """Model user trong database - match CSDL"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    password: str  # hashed password
    createdAt: datetime = Field(default_factory=datetime.utcnow)
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class UserResponse(BaseModel):
    """Model trả về thông tin user (không có password)"""
    id: str = Field(..., alias="_id")
    name: str
    email: EmailStr
    createdAt: datetime
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class UserLogin(BaseModel):
    """Model đăng nhập"""
    email: EmailStr
    password: str


class Token(BaseModel):
    """Model token response"""
    access_token: str
    token_type: str = "bearer"
    user: UserResponse


class TokenData(BaseModel):
    """Model decoded token data"""
    user_id: Optional[str] = None
    email: Optional[str] = None
