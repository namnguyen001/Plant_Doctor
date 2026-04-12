"""
Disease Models - Match CSDL mới plant_doctor_db
CSDL: diseases collection có plant, code, name, symptom, solution, isHealthy
"""

from pydantic import BaseModel, Field
from typing import Optional
from bson import ObjectId


class DiseaseBase(BaseModel):
    """Base model cho Disease - match CSDL"""
    plant: str = Field(..., description="Loại cây: tomato, corn, rice")
    code: int = Field(..., ge=0, description="Mã bệnh")
    name: str = Field(..., min_length=1, max_length=200, description="Tên bệnh")
    aliases: Optional[list] = Field(None, description="Các tên gọi khác của bệnh (cho fuzzy matching)")
    symptom: Optional[str] = Field(None, description="Triệu chứng")
    solution: Optional[str] = Field(None, description="Giải pháp điều trị")
    isHealthy: bool = Field(False, description="Có phải trạng thái khỏe mạnh không")


class DiseaseCreate(DiseaseBase):
    """Model tạo disease mới"""
    pass


class DiseaseUpdate(BaseModel):
    """Model cập nhật disease"""
    plant: Optional[str] = None
    code: Optional[int] = None
    name: Optional[str] = Field(None, min_length=1, max_length=200)
    symptom: Optional[str] = None
    solution: Optional[str] = None
    isHealthy: Optional[bool] = None


class DiseaseInDB(DiseaseBase):
    """Model disease trong database"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class DiseaseResponse(DiseaseBase):
    """Model trả về thông tin disease"""
    id: str = Field(..., alias="_id")
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}
