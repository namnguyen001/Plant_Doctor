"""
AI Model Service - Tích hợp TFLite models cho nhiều loại cây

Hỗ trợ:
- Leaf Detector (phát hiện lá cây)
- Disease Classifiers cho từng loại cây: corn, rice, tomato
"""

import numpy as np
from PIL import Image
from typing import Optional, Tuple, List, Dict
import json
from pathlib import Path

TFLITE_AVAILABLE = False
Interpreter = None

# Prefer lightweight `tflite-runtime` if available; fallback to TensorFlow.
try:
    from tflite_runtime.interpreter import Interpreter as _TFLiteRuntimeInterpreter  # type: ignore
    Interpreter = _TFLiteRuntimeInterpreter
    TFLITE_AVAILABLE = True
except Exception:
    try:
        import tensorflow as tf  # type: ignore
        Interpreter = tf.lite.Interpreter
        TFLITE_AVAILABLE = True
    except Exception:
        # Tránh unicode/emoji gây lỗi encoding trên Windows console
        print("TFLite interpreter not available. Install `tflite-runtime` or a working `tensorflow`.")

from app.config import settings


class TFLiteModel:
    """Wrapper cho TFLite model"""
    
    def __init__(self, model_path: Path, labels_path: Path):
        self.model_path = model_path
        self.labels_path = labels_path
        self.interpreter = None
        self.input_details = None
        self.output_details = None
        self.labels = []
        self.loaded = False
        self.input_size = (224, 224)  # Default
        
        self.load()
    
    def load(self):
        """Load TFLite model và labels"""
        if not TFLITE_AVAILABLE:
            print(f"[ERROR] Cannot load {self.model_path}: TFLite interpreter not available")
            return
            
        try:
            # Load model
            self.interpreter = Interpreter(model_path=str(self.model_path))
            self.interpreter.allocate_tensors()
            
            # Get input/output details
            self.input_details = self.interpreter.get_input_details()
            self.output_details = self.interpreter.get_output_details()
            
            # Xác định input size từ model
            input_shape = self.input_details[0]['shape']
            self.input_size = (input_shape[1], input_shape[2])  # (height, width)
            
            # Load labels
            if self.labels_path.exists():
                with open(self.labels_path, 'r', encoding='utf-8') as f:
                    self.labels = [line.strip() for line in f if line.strip()]
            
            self.loaded = True
            print(f"[SUCCESS] Loaded TFLite model: {self.model_path.name} ({self.input_size[0]}x{self.input_size[1]})")
            print(f"   Classes: {len(self.labels)}")
            
        except Exception as e:
            print(f"[ERROR] Error loading model {self.model_path}: {e}")
            self.loaded = False
    
    def preprocess_image(self, image_path: str) -> np.ndarray:
        """Tiền xử lý ảnh cho TFLite với đúng input type"""
        img = Image.open(image_path).convert('RGB')
        img = img.resize((self.input_size[1], self.input_size[0]))  # (width, height)
        
        # Kiểm tra input dtype từ model
        input_dtype = self.input_details[0]['dtype']
        
        if input_dtype == np.float32:
            # Float model: normalize 0-1
            img_array = np.array(img, dtype=np.float32) / 255.0
        elif input_dtype == np.uint8:
            # Quantized model: giữ nguyên 0-255
            img_array = np.array(img, dtype=np.uint8)
        else:
            # Default: dùng dtype từ model
            img_array = np.array(img, dtype=input_dtype)
            # Nếu là float, normalize
            if np.issubdtype(input_dtype, np.floating):
                img_array = img_array / 255.0
        
        # Add batch dimension
        img_array = np.expand_dims(img_array, axis=0)
        
        return img_array
    
    def predict(self, image_path: str) -> Tuple[Optional[str], float]:
        """Dự đoán từ ảnh"""
        if not self.loaded or self.interpreter is None:
            return None, 0.0
        
        try:
            # Preprocess
            input_data = self.preprocess_image(image_path)
            
            # Set input tensor
            self.interpreter.set_tensor(self.input_details[0]['index'], input_data)
            
            # Run inference
            self.interpreter.invoke()
            
            # Get output
            output_data = self.interpreter.get_tensor(self.output_details[0]['index'])
            predictions = output_data[0]
            
            # Lấy class có confidence cao nhất
            predicted_class = np.argmax(predictions)
            confidence = float(predictions[predicted_class])
            
            # Lấy tên class
            if self.labels and predicted_class < len(self.labels):
                class_name = self.labels[predicted_class]
            else:
                class_name = f"Class_{predicted_class}"
            
            return class_name, confidence
            
        except Exception as e:
            print(f"[ERROR] Prediction error: {e}")
            return None, 0.0


class AIModelService:
    """Service quản lý tất cả AI models"""
    
    def __init__(self):
        self.leaf_detector: Optional[TFLiteModel] = None
        self.disease_classifiers: Dict[str, TFLiteModel] = {}  # corn, rice, tomato
        self.model_dir = Path(settings.MODEL_DIR)
        
        self.load_all_models()
    
    def load_all_models(self):
        """Load tất cả models từ thư mục"""
        self.model_dir.mkdir(parents=True, exist_ok=True)
        
        # 1. Load Leaf Detector
        leaf_dir = self.model_dir / "leaf_detector"
        leaf_model = leaf_dir / "model.tflite"
        leaf_labels = leaf_dir / "labels.txt"
        
        if leaf_model.exists():
            self.leaf_detector = TFLiteModel(leaf_model, leaf_labels)
        else:
            print(f"[WARN] Leaf detector not found: {leaf_model}")
        
        # 2. Load Disease Classifiers cho từng loại cây
        plant_types = ["corn", "rice", "tomato"]
        
        for plant in plant_types:
            plant_dir = self.model_dir / plant
            model_file = plant_dir / "model.tflite"
            labels_file = plant_dir / "labels.txt"
            
            if model_file.exists():
                self.disease_classifiers[plant] = TFLiteModel(model_file, labels_file)
            else:
                print(f"[WARN] Model for {plant} not found: {model_file}")
    
    def check_is_leaf(self, image_path: str) -> Tuple[bool, float]:
        """Kiểm tra có phải lá cây không"""
        if self.leaf_detector is None or not self.leaf_detector.loaded:
            return True, 1.0
        
        class_name, confidence = self.leaf_detector.predict(image_path)
        
        is_leaf = True
        if class_name:
            try:
                parts = class_name.strip().split()
                if parts:
                    try:
                        # Parse class index (works for any number: 0, 1, 10, 11, etc)
                        class_idx = int(parts[0])
                        is_leaf = (class_idx == 0)  # 0 = Leaf
                    except ValueError:
                        # First token not a number, check text
                        class_name_lower = class_name.lower()
                        is_leaf = not ("not" in class_name_lower or "negative" in class_name_lower)
            except Exception as e:
                print(f"[WARN] Error parsing label: {e}")
                is_leaf = confidence > 0.5
        
        return is_leaf, confidence
    
    def predict_disease(self, image_path: str, plant_type: Optional[str] = None) -> Tuple[Optional[str], float, Optional[str]]:
        """
        Dự đoán bệnh từ ảnh
        
        Args:
            image_path: Đường dẫn ảnh
            plant_type: Loại cây (corn, rice, tomato) - optional
            
        Returns:
            (disease_name, confidence, plant_type_used)
        """
        # Nếu chỉ có 1 model, dùng model đó
        if len(self.disease_classifiers) == 1:
            plant_type = list(self.disease_classifiers.keys())[0]
        
        # Nếu không chỉ định plant_type và có nhiều model
        if plant_type is None or plant_type.lower() not in self.disease_classifiers:
            # Thử predict với tất cả models và lấy kết quả confidence cao nhất
            best_result = None
            best_confidence = 0.0
            best_plant = None
            
            for ptype, model in self.disease_classifiers.items():
                disease, conf = model.predict(image_path)
                if conf > best_confidence:
                    best_confidence = conf
                    best_result = disease
                    best_plant = ptype
            
            return best_result, best_confidence, best_plant
        
        # Predict với model cụ thể
        model = self.disease_classifiers.get(plant_type.lower())
        if model:
            disease, conf = model.predict(image_path)
            return disease, conf, plant_type.lower()
        
        return None, 0.0, None
    
    def identify_plant_type(self, image_path: str) -> Tuple[Optional[str], float]:
        """
        Nhận diện loại cây từ ảnh lá
        Trả về loại cây và confidence
        
        Logic: Thử predict với tất cả disease classifiers,
        loại cây nào có confidence cao nhất -> đó là loại cây
        """
        if not self.disease_classifiers:
            return None, 0.0
        
        best_plant = None
        best_confidence = 0.0
        
        for plant_type, model in self.disease_classifiers.items():
            _, confidence = model.predict(image_path)
            if confidence > best_confidence:
                best_confidence = confidence
                best_plant = plant_type
        
        # Threshold để xác định có phải là loại cây được hỗ trợ
        # Nếu confidence < 0.5, có thể là loại cây khác không có trong models (tăng từ 0.3 lên 0.5)
        if best_confidence < 0.5:
            return None, best_confidence
            
        return best_plant, best_confidence
    
    def get_supported_plants_display(self) -> str:
        """Trả về danh sách cây được hỗ trợ dạng text"""
        plant_names = {
            "corn": "Ngô",
            "rice": "Lúa",
            "tomato": "Cà chua"
        }
        supported = [plant_names.get(p, p) for p in self.disease_classifiers.keys()]
        return ", ".join(supported)
    
    def get_model_info(self) -> dict:
        """Trả về thông tin về tất cả models"""
        leaf_info = {}
        if self.leaf_detector:
            leaf_info = {
                "loaded": self.leaf_detector.loaded,
                "input_size": self.leaf_detector.input_size,
                "num_classes": len(self.leaf_detector.labels)
            }
        
        disease_info = {}
        for plant, model in self.disease_classifiers.items():
            disease_info[plant] = {
                "loaded": model.loaded,
                "input_size": model.input_size,
                "num_classes": len(model.labels),
                "labels": model.labels
            }
        
        return {
            "leaf_detector": leaf_info,
            "disease_classifiers": disease_info,
            "available_plants": list(self.disease_classifiers.keys()),
            "supported_plants_display": self.get_supported_plants_display()
        }


# Global instance
ai_model_service = AIModelService()
