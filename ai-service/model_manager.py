"""
模型管理器 - AI引擎层
负责LLaMA 3模型的加载、管理和卸载
"""
import os
import logging
import torch
from transformers import AutoModelForCausalLM, AutoTokenizer
from typing import Optional, Tuple

logger = logging.getLogger(__name__)


class ModelManager:
    """模型管理器"""

    def __init__(self, model_path: str, device: Optional[str] = None):
        self.model_path = model_path
        self.device = device or ("cuda" if torch.cuda.is_available() else "cpu")
        self.model: Optional[AutoModelForCausalLM] = None
        self.tokenizer: Optional[AutoTokenizer] = None
        self.is_loaded = False

    def load_model(self) -> bool:
        """加载模型"""
        if self.is_loaded:
            logger.info("模型已加载，跳过重复加载")
            return True

        try:
            logger.info(f"开始加载模型: {self.model_path}, 设备: {self.device}")

            # 加载tokenizer
            self.tokenizer = AutoTokenizer.from_pretrained(self.model_path)
            if self.tokenizer.pad_token is None:
                self.tokenizer.pad_token = self.tokenizer.eos_token

            # 加载模型
            if self.device == "cuda":
                self.model = AutoModelForCausalLM.from_pretrained(
                    self.model_path,
                    torch_dtype=torch.float16,
                    device_map="auto",
                    low_cpu_mem_usage=True,
                )
            else:
                self.model = AutoModelForCausalLM.from_pretrained(
                    self.model_path,
                    torch_dtype=torch.float32,
                    low_cpu_mem_usage=True,
                )
                self.model = self.model.to(self.device)

            self.model.eval()
            self.is_loaded = True
            logger.info("模型加载成功")
            return True

        except Exception as e:
            logger.error(f"模型加载失败: {str(e)}")
            self.is_loaded = False
            return False

    def unload_model(self):
        """卸载模型，释放内存"""
        if self.model is not None:
            del self.model
            self.model = None
        if self.tokenizer is not None:
            del self.tokenizer
            self.tokenizer = None
        self.is_loaded = False
        torch.cuda.empty_cache() if torch.cuda.is_available() else None
        logger.info("模型已卸载")

    def get_model_info(self) -> dict:
        """获取模型信息"""
        return {
            "model_path": self.model_path,
            "device": self.device,
            "is_loaded": self.is_loaded,
            "cuda_available": torch.cuda.is_available(),
            "model_type": type(self.model).__name__ if self.model else None,
        }

    def ensure_loaded(self):
        """确保模型已加载"""
        if not self.is_loaded:
            self.load_model()

