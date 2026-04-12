"""
Database Connection Module
Kết nối MongoDB sử dụng Motor (async MongoDB driver)
"""

from motor.motor_asyncio import AsyncIOMotorClient
from app.config import settings

# Database client
client: AsyncIOMotorClient = None
database = None


async def connect_db():
    """Kết nối đến MongoDB"""
    global client, database
    try:
        client = AsyncIOMotorClient(settings.MONGODB_URL)
        database = client[settings.MONGODB_DB_NAME]
        
        # Kiểm tra kết nối
        await client.admin.command('ping')
        print(f"[SUCCESS] Ket noi MongoDB thanh cong: {settings.MONGODB_DB_NAME}")
        
        # Tạo indexes
        await create_indexes()
        
    except Exception as e:
        print(f"[ERROR] Loi ket noi MongoDB: {e}")
        raise


async def close_db():
    """Đóng kết nối MongoDB"""
    global client
    if client:
        client.close()
        print("[INFO] Da dong ket noi MongoDB")


async def create_indexes():
    """Tạo indexes cho các collections"""
    # Users collection indexes
    await database.users.create_index("email", unique=True)
    # Note: name is not unique, so no index needed
    
    # Scan history collection indexes (new schema)
    await database.scan_history.create_index("userId")
    await database.scan_history.create_index("createdAt")
    
    # Diseases collection indexes
    await database.diseases.create_index("plant")
    await database.diseases.create_index("code")  # Removed unique=True
    
    # Pests collection indexes
    await database.pests.create_index("code", unique=True)
    
    # Feedback collection indexes
    await database.feedback.create_index("userId")
    await database.feedback.create_index("scanId")
    
    print("[SUCCESS] Da tao indexes")


def get_database():
    """Lấy database instance"""
    return database
