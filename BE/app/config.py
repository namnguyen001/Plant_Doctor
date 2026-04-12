"""
Application Configuration
Đọc cấu hình từ environment variables
"""

from pydantic_settings import BaseSettings
from typing import List
from pathlib import Path


class Settings(BaseSettings):
    """Cấu hình ứng dụng"""
    
    # Server
    PORT: int = 8000
    HOST: str = "0.0.0.0"
    
    # MongoDB
    MONGODB_URL: str = "mongodb://localhost:27017"
    MONGODB_DB_NAME: str = "plant_doctor_db"
    
    # JWT
    SECRET_KEY: str = "your-secret-key-change-in-production"
    ALGORITHM: str = "HS256"
    ACCESS_TOKEN_EXPIRE_MINUTES: int = 10080  # 7 days
    
    # File Upload
    UPLOAD_DIR: str = "uploads"
    MAX_FILE_SIZE: int = 5242880  # 5MB
    ALLOWED_EXTENSIONS: str = ".jpg,.jpeg,.png,.webp"
    
    # AI Model
    MODEL_DIR: str = "models"
    LEAF_DETECTOR_MODEL: str = "leaf_detector.pkl"
    DISEASE_CLASSIFIER_MODEL: str = "disease_classifier.pkl"
    CONFIDENCE_THRESHOLD: float = 0.5
    
    # App Info
    PROJECT_NAME: str = "Plant Doctor API"
    VERSION: str = "1.0.0"
    DESCRIPTION: str = "Backend API for Plant Disease Detection System"
    DEBUG: bool = True
    
    # CORS
    CORS_ORIGINS: str = "http://localhost:3000,http://10.0.2.2:8000,http://localhost:8000,http://127.0.0.1:8000"
    
    @property
    def BASE_DIR(self) -> Path:
        """
        Thư mục gốc của backend (chứa `app/`, `models/`, ...).
        Resolve theo vị trí file `app/config.py` để tránh lệch cwd khi chạy uvicorn.
        """
        return Path(__file__).resolve().parent.parent

    @property
    def UPLOAD_DIR_ABS(self) -> str:
        """Đường dẫn uploads tuyệt đối (phục vụ lưu và static mount)."""
        p = Path(self.UPLOAD_DIR)
        if p.is_absolute():
            return str(p)
        return str((self.BASE_DIR / p).resolve())

    @property
    def MODEL_DIR_ABS(self) -> str:
        """Đường dẫn models tuyệt đối (phục vụ load model)."""
        p = Path(self.MODEL_DIR)
        if p.is_absolute():
            return str(p)
        return str((self.BASE_DIR / p).resolve())

    @property
    def CORS_ORIGINS_LIST(self) -> List[str]:
        """Chuyển chuỗi CORS thành list"""
        return [origin.strip() for origin in self.CORS_ORIGINS.split(",")]
    
    @property
    def ALLOWED_EXTENSIONS_LIST(self) -> List[str]:
        """Chuyển chuỗi extensions thành list"""
        return [ext.strip().lower() for ext in self.ALLOWED_EXTENSIONS.split(",")]
    
    class Config:
        env_file = ".env"
        case_sensitive = True


# Global settings instance
settings = Settings()
