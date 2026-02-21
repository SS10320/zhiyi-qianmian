"""
智译千面 - AI服务
基于LLaMA 3的智能文化转译引擎
"""
from flask import Flask, request, jsonify
from flask_cors import CORS
import os
from dotenv import load_dotenv
import logging

# 导入AI引擎层组件
from model_manager import ModelManager
from inference_engine import InferenceEngine
from task_queue import TaskQueue

# 加载环境变量
load_dotenv()

app = Flask(__name__)
CORS(app)

# 配置日志
logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)

# 模型配置
MODEL_PATH = os.getenv('MODEL_PATH', '/models/llama3')
MAX_TOKENS = int(os.getenv('MAX_TOKENS', '2048'))
TEMPERATURE = float(os.getenv('TEMPERATURE', '0.7'))
MAX_WORKERS = int(os.getenv('MAX_WORKERS', '4'))

# 初始化AI引擎层组件
model_manager = ModelManager(MODEL_PATH)
inference_engine = InferenceEngine(model_manager, MAX_TOKENS, TEMPERATURE)
task_queue = TaskQueue(inference_engine, MAX_WORKERS)

# 启动任务队列
task_queue.start()


@app.route('/health', methods=['GET'])
def health_check():
    """健康检查"""
    model_info = model_manager.get_model_info()
    return jsonify({
        'status': 'healthy',
        'model_info': model_info,
        'queue_size': task_queue.task_queue.qsize(),
    })


@app.route('/api/translate', methods=['POST'])
def translate():
    """智能文化转译接口"""
    try:
        data = request.get_json()
        source_text = data.get('text', '')
        source_lang = data.get('source_lang', 'zh')
        target_lang = data.get('target_lang', 'en')
        brand_style = data.get('brand_style', '')
        context = data.get('context', '')

        if not source_text:
            return jsonify({'error': '文本内容不能为空'}), 400

        # 使用推理引擎进行转译
        translated_text = inference_engine.translate(
            source_text,
            source_lang,
            target_lang,
            brand_style,
            context
        )

        return jsonify({
            'code': 200,
            'message': '转译成功',
            'data': {
                'original_text': source_text,
                'translated_text': translated_text,
                'source_lang': source_lang,
                'target_lang': target_lang
            }
        })

    except Exception as e:
        logger.error(f"转译失败: {str(e)}")
        return jsonify({
            'code': 500,
            'message': f'转译失败: {str(e)}',
            'data': None
        }), 500


@app.route('/api/task/submit', methods=['POST'])
def submit_task():
    """提交异步转译任务"""
    try:
        data = request.get_json()
        task_id = data.get('task_id') or f"task_{os.urandom(8).hex()}"
        
        task_data = {
            'text': data.get('text', ''),
            'source_lang': data.get('source_lang', 'zh'),
            'target_lang': data.get('target_lang', 'en'),
            'brand_style': data.get('brand_style'),
            'context': data.get('context'),
        }
        
        if task_queue.submit_task(task_id, task_data):
            return jsonify({
                'code': 200,
                'message': '任务已提交',
                'data': {'task_id': task_id}
            })
        else:
            return jsonify({'code': 500, 'message': '任务提交失败'}), 500
            
    except Exception as e:
        logger.error(f"提交任务失败: {str(e)}")
        return jsonify({'code': 500, 'message': f'提交任务失败: {str(e)}'}), 500


@app.route('/api/task/<task_id>', methods=['GET'])
def get_task_result(task_id):
    """获取任务结果"""
    result = task_queue.get_result(task_id)
    if result:
        return jsonify({'code': 200, 'data': result})
    else:
        return jsonify({'code': 404, 'message': '任务不存在或未完成'}), 404


@app.route('/api/batch_translate', methods=['POST'])
def batch_translate():
    """批量转译接口"""
    try:
        data = request.get_json()
        texts = data.get('texts', [])
        
        if not texts or not isinstance(texts, list):
            return jsonify({'error': '文本列表不能为空'}), 400

        # 使用推理引擎批量转译
        results = inference_engine.batch_translate(texts)

        return jsonify({
            'code': 200,
            'message': '批量转译成功',
            'data': results
        })

    except Exception as e:
        logger.error(f"批量转译失败: {str(e)}")
        return jsonify({
            'code': 500,
            'message': f'批量转译失败: {str(e)}',
            'data': None
        }), 500


@app.route('/api/model/info', methods=['GET'])
def get_model_info():
    """获取模型信息"""
    return jsonify({
        'code': 200,
        'data': model_manager.get_model_info()
    })


@app.route('/api/model/reload', methods=['POST'])
def reload_model():
    """重新加载模型"""
    try:
        model_manager.unload_model()
        success = model_manager.load_model()
        if success:
            return jsonify({'code': 200, 'message': '模型重新加载成功'})
        else:
            return jsonify({'code': 500, 'message': '模型重新加载失败'}), 500
    except Exception as e:
        logger.error(f"重新加载模型失败: {str(e)}")
        return jsonify({'code': 500, 'message': f'重新加载模型失败: {str(e)}'}), 500


if __name__ == '__main__':
    port = int(os.getenv('PORT', '5000'))
    debug = os.getenv('DEBUG', 'False').lower() == 'true'
    
    logger.info(f"启动AI服务，端口: {port}")
    app.run(host='0.0.0.0', port=port, debug=debug)
