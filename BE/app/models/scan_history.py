"""
Scan History Models - Match CSDL mới plant_doctor_db
CSDL: scan_history collection có userId, image, plant, result, symptoms, solution, createdAt
"""

from pydantic import BaseModel, Field
from typing import Optional
from datetime import datetime
from bson import ObjectId


class ScanResult(BaseModel):
    """Kết quả chẩn đoán từ AI"""
    diseaseCode: int = Field(..., description="Mã bệnh")
    diseaseName: str = Field(..., description="Tên bệnh")
    confidence: float = Field(..., ge=0.0, le=1.0, description="Độ tin cậy")


class ScanHistoryBase(BaseModel):
    """Base model cho Scan History"""
    image: str = Field(..., description="Đường dẫn ảnh đã tải lên")
    plant: str = Field(..., description="Loại cây: tomato, corn, rice")
    result: ScanResult = Field(..., description="Kết quả chẩn đoán")
    symptoms: Optional[str] = Field(None, description="Triệu chứng quan sát")
    solution: Optional[str] = Field(None, description="Giải pháp điều trị")


class ScanHistoryCreate(ScanHistoryBase):
    """Model tạo scan history mới"""
    userId: Optional[str] = Field(None, description="ID người dùng")


class ScanHistoryUpdate(BaseModel):
    """Model cập nhật scan history"""
    symptoms: Optional[str] = None
    solution: Optional[str] = None


class ScanHistoryInDB(ScanHistoryBase):
    """Model scan history trong database"""
    id: str = Field(default_factory=lambda: str(ObjectId()), alias="_id")
    userId: Optional[str] = Field(None, description="ID người dùng")
    createdAt: datetime = Field(default_factory=datetime.utcnow)
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}


class ScanHistoryResponse(ScanHistoryBase):
    """Model trả về thông tin scan history"""
    id: str = Field(..., alias="_id")
    userId: Optional[str] = None
    createdAt: datetime
    
    class Config:
        populate_by_name = True
        json_encoders = {ObjectId: str}
