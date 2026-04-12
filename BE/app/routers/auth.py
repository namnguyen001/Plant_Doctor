"""
Authentication Router
Các endpoint xử lý đăng ký, đăng nhập, quản lý profile
"""

from fastapi import APIRouter, Depends, HTTPException, status, Form
from fastapi.security import OAuth2PasswordBearer, OAuth2PasswordRequestForm
from bson import ObjectId
from datetime import datetime
import re
import logging

from app.database import get_database
from app.models.user import UserCreate, UserLogin, UserResponse, UserUpdate, Token
from app.utils.security import (
    hash_password, verify_password, create_access_token,
    decode_access_token, get_current_user
)
from app.config import settings

router = APIRouter()
oauth2_scheme = OAuth2PasswordBearer(tokenUrl="api/auth/login")
logger = logging.getLogger("uvicorn.error")


@router.post("/register", response_model=Token, status_code=status.HTTP_201_CREATED)
async def register(
    name: str = Form(..., description="Họ và tên"),
    email: str = Form(..., description="Email"),
    password: str = Form(..., description="Mật khẩu")
):
    """
    Đăng ký tài khoản mới
    """
    db = get_database()
    email = (email or "").strip().lower()
    name = (name or "").strip()
    logger.info(f"[AUTH] Register attempt: email={email}")
    
    # Kiểm tra email đã tồn tại
    existing_email = await db.users.find_one({"email": email})
    if existing_email:
        logger.warning(f"[AUTH] Email already exists: {email}")
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Email đã được sử dụng"
        )
    
    # Hash password
    hashed_password = hash_password(password)
    logger.info("[AUTH] Password hashed")
    
    # Tạo user mới - match CSDL
    new_user = {
        "name": name,
        "email": email,
        "password": hashed_password,
        "createdAt": datetime.utcnow()
    }
    
    try:
        result = await db.users.insert_one(new_user)
        logger.info(f"[AUTH] User inserted: id={result.inserted_id}")
    except Exception as e:
        logger.exception(f"[AUTH] Failed to insert user: {e}")
        raise HTTPException(
            status_code=status.HTTP_500_INTERNAL_SERVER_ERROR,
            detail=f"Lỗi lưu user: {str(e)}"
        )
    
    # Tạo token
    access_token = create_access_token(
        data={"sub": str(result.inserted_id), "email": email}
    )
    
    # Trả về thông tin user và token - match CSDL
    user_response = {
        "id": str(result.inserted_id),
        "name": name,
        "email": email,
        "createdAt": new_user["createdAt"]
    }
    
    return {
        "access_token": access_token,
        "token_type": "bearer",
        "user": user_response
    }


@router.post("/login", response_model=Token)
async def login(form_data: OAuth2PasswordRequestForm = Depends()):
    """
    Đăng nhập bằng email và password
    """
    db = get_database()
    email = (form_data.username or "").strip().lower()
    password = (form_data.password or "")
    logger.info(f"[AUTH] Login attempt: email={email}")
    
    # Kiểm tra database connection
    try:
        users_count = await db.users.count_documents({})
        logger.info(f"[AUTH] Users in DB: {users_count}")
    except Exception as e:
        logger.exception(f"[AUTH] DB connection error: {e}")
    
    # Tìm user theo email (case-insensitive) để tránh lệch hoa/thường từ dữ liệu cũ
    user = await db.users.find_one({
        "email": {"$regex": f"^{re.escape(email)}$", "$options": "i"}
    })
    
    if not user:
        logger.warning(f"[AUTH] User not found: {email}")
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Email hoặc mật khẩu không đúng" + (f" (debug: user_not_found email={email})" if settings.DEBUG else ""),
            headers={"WWW-Authenticate": "Bearer"},
        )
    
    logger.info(f"[AUTH] User found: id={user.get('_id')}, email={user.get('email')}")
    stored_password = user.get("password") or user.get("hashed_password")
    
    # Thử verify password với logging
    try:
        is_valid = verify_password(password, stored_password)
        logger.info(f"[AUTH] Password verify result: {is_valid}")
    except Exception as e:
        logger.exception(f"[AUTH] Password verification error: {e}")
        is_valid = False

    # Legacy support: nếu DB đang lưu plain text (từ phiên bản cũ),
    # chấp nhận đúng mật khẩu và migrate sang bcrypt ngay lập tức.
    if not is_valid:
        stored = stored_password
        if isinstance(stored, str) and stored == password and password:
            try:
                new_hash = hash_password(password)
                await db.users.update_one({"_id": user["_id"]}, {"$set": {"password": new_hash}})
                logger.warning("[AUTH] Migrated legacy plain password to bcrypt")
                is_valid = True
            except Exception as e:
                logger.exception(f"[AUTH] Failed to migrate legacy password: {e}")
    
    if not is_valid:
        logger.warning(f"[AUTH] Password verification failed for: {email}")
        raise HTTPException(
            status_code=status.HTTP_401_UNAUTHORIZED,
            detail="Email hoặc mật khẩu không đúng" + (f" (debug: password_failed email={email})" if settings.DEBUG else ""),
            headers={"WWW-Authenticate": "Bearer"},
        )
    
    logger.info("[AUTH] Password verified successfully")
    
    # Tạo token
    access_token = create_access_token(
        data={"sub": str(user["_id"]), "email": user["email"]}
    )
    
    # Trả về thông tin - match CSDL
    user_response = {
        "id": str(user["_id"]),
        "name": user.get("name") or "",
        "email": user.get("email") or email,
        # support dữ liệu cũ: created_at / createdAt
        "createdAt": user.get("createdAt") or user.get("created_at") or datetime.utcnow()
    }
    
    return {
        "access_token": access_token,
        "token_type": "bearer",
        "user": user_response
    }


@router.get("/profile", response_model=UserResponse)
async def get_profile(current_user: dict = Depends(get_current_user)):
    """
    Lấy thông tin profile của user đang đăng nhập
    """
    return {
        "id": str(current_user["_id"]),
        "name": current_user["name"],
        "email": current_user["email"],
        "createdAt": current_user["createdAt"]
    }


@router.put("/profile", response_model=UserResponse)
async def update_profile(
    user_update: UserUpdate,
    current_user: dict = Depends(get_current_user)
):
    """
    Cập nhật thông tin profile
    """
    db = get_database()
    
    # Kiểm tra email mới có bị trùng không
    if user_update.email and user_update.email != current_user["email"]:
        existing = await db.users.find_one({"email": user_update.email})
        if existing:
            raise HTTPException(
                status_code=status.HTTP_400_BAD_REQUEST,
                detail="Email đã được sử dụng"
            )
    
    # Cập nhật
    update_data = {}
    
    if user_update.name is not None:
        update_data["name"] = user_update.name
    
    if user_update.email is not None:
        update_data["email"] = user_update.email
    
    if update_data:
        await db.users.update_one(
            {"_id": ObjectId(current_user["_id"])},
            {"$set": update_data}
        )
    
    # Lấy thông tin mới
    updated_user = await db.users.find_one({"_id": ObjectId(current_user["_id"])})
    
    return {
        "id": str(updated_user["_id"]),
        "name": updated_user["name"],
        "email": updated_user["email"],
        "createdAt": updated_user["createdAt"]
    }


@router.put("/change-password")
async def change_password(
    old_password: str,
    new_password: str,
    current_user: dict = Depends(get_current_user)
):
    """
    Đổi mật khẩu
    """
    db = get_database()
    
    # Kiểm tra mật khẩu cũ
    if not verify_password(old_password, current_user["password"]):
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Mật khẩu cũ không đúng"
        )
    
    # Kiểm tra mật khẩu mới
    if len(new_password) < 6:
        raise HTTPException(
            status_code=status.HTTP_400_BAD_REQUEST,
            detail="Mật khẩu mới phải có ít nhất 6 ký tự"
        )
    
    # Cập nhật mật khẩu
    hashed_password = hash_password(new_password)
    
    await db.users.update_one(
        {"_id": ObjectId(current_user["_id"])},
        {"$set": {"password": hashed_password}}
    )
    
    return {"message": "Đổi mật khẩu thành công"}
