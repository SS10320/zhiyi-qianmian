import Fastify, { FastifyInstance } from 'fastify';
import cors from '@fastify/cors';
import { transcreationInputSchema } from '../schemas/input.schema';
import {
  transcreationOutputSchema,
  TranscreationOutput,
} from '../schemas/output.schema';
import { detectBattlefield } from '../core/battlefield/detector';
import { generateTranscreation } from '../core/llm/deepseek.adapter';

/**
 * 构建 Fastify 实例并注册基础路由
 * 这里只做 Orchestrator 的骨架：校验输入 → 返回模拟结果
 */
export function createApp(): FastifyInstance {
  const app = Fastify({
    logger: true,
  });

  // 允许本地前端（5173）跨域访问
  app.register(cors, {
    origin: ['http://localhost:5173'],
    methods: ['GET', 'POST', 'OPTIONS'],
  });

  // 健康检查
  app.get('/health', async () => {
    return {
      status: 'ok',
      service: 'transcreation-mvp',
      build: process.env.BUILD_ID || 'dev',
      llm_provider: 'translation-service',
      translation_service_url:
        process.env.TRANSLATION_SERVICE_URL || 'http://localhost:8082',
    };
  });

  // 同步转译入口（MVP）
  app.post('/v1/transcreate', async (request, reply) => {
    // 1. 输入校验
    const parseResult = transcreationInputSchema.safeParse(request.body);
    if (!parseResult.success) {
      reply.code(400);
      return {
        code: 400,
        message: 'Invalid input',
        issues: parseResult.error.issues,
      };
    }

    const input = parseResult.data;

    // 2. 战场识别（MVP 规则版）
    const battlefield = detectBattlefield({
      market: input.target_market,
      platforms: input.target_platforms,
      product: input.product_info,
    });

    // 3. 通过 LLM 适配层生成（优先调用 DeepSeek，失败时回退 mock）
    const result: TranscreationOutput = await generateTranscreation({
      input,
      battlefield,
    });

    // 4. 再走一遍输出 schema，保证结构稳定
    const safeOutput = transcreationOutputSchema.parse(result);

    return {
      code: 200,
      message: 'ok',
      data: safeOutput,
      debug: {
        target_market: input.target_market,
        target_platforms: input.target_platforms,
        build: process.env.BUILD_ID || 'dev',
        llm_provider: 'translation-service',
        translation_service_url:
          process.env.TRANSLATION_SERVICE_URL || 'http://localhost:8082',
      },
    };
  });

  return app;
}
