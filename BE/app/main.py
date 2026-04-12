"""
Plant Doctor API - FastAPI Application
Backend cho hệ thống chẩn đoán bệnh cây trồng
"""

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware
from fastapi.staticfiles import StaticFiles
from contextlib import asynccontextmanager

from app.config import settings
from app.database import connect_db, close_db
from app.routers import auth, plants, diseases, pests, predict, history, feedback


@asynccontextmanager
async def lifespan(app: FastAPI):
    """Quản lý vòng đời ứng dụng"""
    # Startup
    await connect_db()
    yield
    # Shutdown
    await close_db()


# Khởi tạo FastAPI app
app = FastAPI(
    title=settings.PROJECT_NAME,
    description=settings.DESCRIPTION,
    version=settings.VERSION,
    lifespan=lifespan
)

# CORS middleware
app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.CORS_ORIGINS_LIST,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

# Static files cho uploads
app.mount("/uploads", StaticFiles(directory=settings.UPLOAD_DIR_ABS), name="uploads")


# Health check endpoint
@app.get("/")
async def root():
    return {
        "message": "Plant Doctor API",
        "version": settings.VERSION,
        "docs": "/docs"
    }


@app.get("/health")
async def health_check():
    return {"status": "healthy"}


# Register routers
app.include_router(auth.router, prefix="/api/auth", tags=["Authentication"])
app.include_router(plants.router, prefix="/api/plants", tags=["Plants"])
app.include_router(diseases.router, prefix="/api/diseases", tags=["Diseases"])
app.include_router(pests.router, prefix="/api/pests", tags=["Pests"])
app.include_router(predict.router, prefix="/api", tags=["Prediction"])
app.include_router(history.router, prefix="/api/history", tags=["History"])
app.include_router(feedback.router, prefix="/api/feedback", tags=["Feedback"])
