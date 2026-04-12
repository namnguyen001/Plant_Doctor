"""
Validation Utilities
Các hàm kiểm tra dữ liệu đầu vào
"""

import re
from typing import Optional


def is_valid_email(email: str) -> bool:
    """Kiểm tra email hợp lệ"""
    pattern = r'^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$'
    return bool(re.match(pattern, email))


def is_valid_object_id(oid: str) -> bool:
    """Kiểm tra ObjectId hợp lệ (MongoDB)"""
    if not oid:
        return False
    # ObjectId là chuỗi 24 ký tự hex
    pattern = r'^[0-9a-fA-F]{24}$'
    return bool(re.match(pattern, oid))


def validate_password(password: str) -> tuple[bool, Optional[str]]:
    """
    Kiểm tra mật khẩu mạnh
    Trả về (is_valid, error_message)
    """
    if len(password) < 6:
        return False, "Mật khẩu phải có ít nhất 6 ký tự"
    
    # Có thể thêm các yêu cầu khác như:
    # - Ít nhất 1 chữ hoa
    # - Ít nhất 1 chữ thường
    # - Ít nhất 1 số
    # - Ít nhất 1 ký tự đặc biệt
    
    return True, None


def sanitize_filename(filename: str) -> str:
    """Làm sạch tên file"""
    # Loại bỏ các ký tự nguy hiểm
    filename = re.sub(r'[<>:"/\\|?*]', '_', filename)
    # Giới hạn độ dài
    if len(filename) > 255:
        name, ext = filename.rsplit('.', 1) if '.' in filename else (filename, '')
        filename = name[:255 - len(ext) - 1] + '.' + ext
    return filename


def is_allowed_file_extension(filename: str, allowed_extensions: list) -> bool:
    """Kiểm tra extension file có được cho phép không"""
    filename_lower = filename.lower()
    return any(filename_lower.endswith(ext.lower()) for ext in allowed_extensions)
