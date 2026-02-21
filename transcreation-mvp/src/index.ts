import { config } from 'dotenv';
import { createApp } from './api/index';

// 加载 .env 文件（如果存在），但不会覆盖已存在的系统环境变量
// dotenv 默认行为：已存在的环境变量不会被覆盖
config({ override: false });

// 验证关键环境变量是否已加载（仅用于调试）
// 注意：DEEPSEEK_API_KEY 是可选的，主要用于回退机制
// 系统优先使用 translation-service（Java 服务，已集成 DeepSeek API key）
// 只有当 translation-service 失败时，才会使用 DEEPSEEK_API_KEY 直接调用 DeepSeek API
if (process.env.DEEPSEEK_API_KEY) {
  console.log('[env] DEEPSEEK_API_KEY 已加载（长度:', process.env.DEEPSEEK_API_KEY.length, '）');
  console.log('[env] 回退机制已启用：如果 translation-service 失败，将直接调用 DeepSeek API');
} else {
  console.log('[env] DEEPSEEK_API_KEY 未设置（可选，不影响正常使用）');
  console.log('[env] 系统将优先使用 translation-service（已配置 DeepSeek API key）');
  console.log('[env] 如需启用回退机制，可设置 DEEPSEEK_API_KEY 环境变量（与 translation-service 共享同一个 key）');
}

const PORT = Number(process.env.PORT || 4000);

async function bootstrap() {
  const app = createApp();

  try {
    await app.listen({ port: PORT, host: '0.0.0.0' });
    app.log.info(`transcreation-mvp listening on http://localhost:${PORT}`);
  } catch (err) {
    app.log.error(err);
    process.exit(1);
  }
}

bootstrap();
