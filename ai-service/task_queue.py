"""
任务队列 - AI引擎层
管理转译任务的队列和调度
"""
import logging
import queue
import threading
from typing import Dict, Optional
from inference_engine import InferenceEngine

logger = logging.getLogger(__name__)


class TaskQueue:
    """任务队列管理器"""

    def __init__(self, inference_engine: InferenceEngine, max_workers: int = 4):
        self.inference_engine = inference_engine
        self.max_workers = max_workers
        self.task_queue = queue.Queue()
        self.results: Dict[str, dict] = {}
        self.workers = []
        self.running = False
        self.lock = threading.Lock()

    def start(self):
        """启动工作线程"""
        if self.running:
            return

        self.running = True
        for i in range(self.max_workers):
            worker = threading.Thread(target=self._worker, daemon=True, name=f"Worker-{i}")
            worker.start()
            self.workers.append(worker)
        logger.info(f"任务队列已启动，工作线程数: {self.max_workers}")

    def stop(self):
        """停止工作线程"""
        self.running = False
        # 等待所有任务完成
        self.task_queue.join()
        logger.info("任务队列已停止")

    def submit_task(self, task_id: str, task_data: dict) -> bool:
        """提交转译任务"""
        try:
            self.task_queue.put((task_id, task_data))
            logger.info(f"任务已提交: {task_id}")
            return True
        except Exception as e:
            logger.error(f"提交任务失败: {str(e)}")
            return False

    def get_result(self, task_id: str) -> Optional[dict]:
        """获取任务结果"""
        with self.lock:
            return self.results.get(task_id)

    def _worker(self):
        """工作线程"""
        while self.running:
            try:
                task_id, task_data = self.task_queue.get(timeout=1)
                logger.info(f"开始处理任务: {task_id}")

                # 执行转译
                translated_text = self.inference_engine.translate(
                    task_data.get("text", ""),
                    task_data.get("source_lang", "zh"),
                    task_data.get("target_lang", "en"),
                    task_data.get("brand_style"),
                    task_data.get("context"),
                )

                # 保存结果
                with self.lock:
                    self.results[task_id] = {
                        "task_id": task_id,
                        "original_text": task_data.get("text"),
                        "translated_text": translated_text,
                        "source_lang": task_data.get("source_lang"),
                        "target_lang": task_data.get("target_lang"),
                        "status": "success",
                    }

                logger.info(f"任务完成: {task_id}")
                self.task_queue.task_done()

            except queue.Empty:
                continue
            except Exception as e:
                logger.error(f"任务处理失败: {str(e)}")
                with self.lock:
                    self.results[task_id] = {
                        "task_id": task_id,
                        "status": "failed",
                        "error": str(e),
                    }
                self.task_queue.task_done()
