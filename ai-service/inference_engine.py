"""
推理引擎 - AI引擎层
负责文本转译的推理执行
"""
import logging
import torch
from typing import Dict, Optional
from model_manager import ModelManager

logger = logging.getLogger(__name__)


class InferenceEngine:
    """推理引擎"""

    def __init__(self, model_manager: ModelManager, max_tokens: int = 2048, temperature: float = 0.7):
        self.model_manager = model_manager
        self.max_tokens = max_tokens
        self.temperature = temperature

    def translate(
        self,
        source_text: str,
        source_lang: str,
        target_lang: str,
        brand_style: Optional[str] = None,
        context: Optional[str] = None,
    ) -> str:
        """执行转译推理"""
        # 确保模型已加载
        self.model_manager.ensure_loaded()

        if not self.model_manager.is_loaded:
            raise RuntimeError("模型未加载，无法执行推理")

        # 构建提示词
        prompt = self._build_prompt(source_text, source_lang, target_lang, brand_style, context)

        try:
            # 编码输入
            inputs = self.model_manager.tokenizer(
                prompt,
                return_tensors="pt",
                padding=True,
                truncation=True,
                max_length=2048,
            )
            inputs = {k: v.to(self.model_manager.device) for k, v in inputs.items()}

            # 生成转译
            with torch.no_grad():
                outputs = self.model_manager.model.generate(
                    **inputs,
                    max_new_tokens=self.max_tokens,
                    temperature=self.temperature,
                    do_sample=True,
                    top_p=0.9,
                    top_k=50,
                    pad_token_id=self.model_manager.tokenizer.pad_token_id,
                    eos_token_id=self.model_manager.tokenizer.eos_token_id,
                    repetition_penalty=1.1,
                )

            # 解码输出
            generated_text = self.model_manager.tokenizer.decode(
                outputs[0], skip_special_tokens=True
            )

            # 提取转译结果
            translated_text = self._extract_translation(generated_text, prompt)

            logger.info(f"转译完成: {source_lang} -> {target_lang}")
            return translated_text

        except Exception as e:
            logger.error(f"推理失败: {str(e)}")
            raise RuntimeError(f"推理失败: {str(e)}")

    def _build_prompt(
        self,
        source_text: str,
        source_lang: str,
        target_lang: str,
        brand_style: Optional[str],
        context: Optional[str],
    ) -> str:
        """构建转译提示词"""
        prompt = f"""你是一位专业的跨境电商本地化专家，擅长将商品内容进行深度文化转译。

原始文本（{source_lang}）：
{source_text}

目标语言：{target_lang}
"""

        if brand_style:
            prompt += f"品牌风格：{brand_style}\n"

        if context:
            prompt += f"上下文信息：{context}\n"

        prompt += """
请进行深度文化转译，要求：
1. 保持原意准确传达
2. 符合目标市场的文化习惯和语言表达
3. 体现品牌调性
4. 自然流畅，不生硬
5. 适合电商平台展示

转译结果："""

        return prompt

    def _extract_translation(self, generated_text: str, prompt: str) -> str:
        """从生成文本中提取转译结果"""
        if "转译结果：" in generated_text:
            translated = generated_text.split("转译结果：")[-1].strip()
        else:
            # 如果没有找到标记，尝试去除提示词部分
            if generated_text.startswith(prompt):
                translated = generated_text[len(prompt):].strip()
            else:
                translated = generated_text.strip()

        # 清理多余的空白和换行
        translated = " ".join(translated.split())
        return translated

    def batch_translate(self, requests: list) -> list:
        """批量转译"""
        results = []
        for req in requests:
            try:
                translated = self.translate(
                    req.get("text", ""),
                    req.get("source_lang", "zh"),
                    req.get("target_lang", "en"),
                    req.get("brand_style"),
                    req.get("context"),
                )
                results.append({
                    "original_text": req.get("text"),
                    "translated_text": translated,
                    "source_lang": req.get("source_lang"),
                    "target_lang": req.get("target_lang"),
                    "status": "success",
                })
            except Exception as e:
                logger.error(f"批量转译失败: {str(e)}")
                results.append({
                    "original_text": req.get("text"),
                    "translated_text": "",
                    "source_lang": req.get("source_lang"),
                    "target_lang": req.get("target_lang"),
                    "status": "failed",
                    "error": str(e),
                })
        return results
