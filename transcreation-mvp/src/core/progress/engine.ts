import {
  AmazonListing,
  BattlefieldInference,
  ComplianceCheck,
  ProgressMessage,
  TranscreationInputPayload,
} from '../../types';

/**
 * 进度激励 & 预览引擎（MVP）
 *
 * 为用户提供：
 * - 进度感（当前已经完成了哪些步骤）
 * - 知识性 insight（例如用 qipao-inspired 更好）
 * - 简单的完整度评分
 */
export function buildProgressMessages(options: {
  input: TranscreationInputPayload;
  battlefield: BattlefieldInference;
  listing: AmazonListing;
  compliance?: ComplianceCheck;
}): ProgressMessage[] {
  const { input, battlefield, listing, compliance } = options;

  const messages: ProgressMessage[] = [];

  // 1. 预览提示
  messages.push({
    type: 'preview',
    step: 'identity_expressive_generation',
    content:
      '已生成符合目标市场审美的电商文案预览（包含标题、要点与描述）。',
  });

  // 2. insight：针对旗袍等 identity_expressive 场景
  const titleLower = listing.title.toLowerCase();
  if (
    battlefield.matched_battlefield === 'identity_expressive' &&
    titleLower.includes('qipao')
  ) {
    messages.push({
      type: 'insight',
      content:
        "For US shoppers, phrasing like 'qipao-inspired dress' usually feels more wearable and trustworthy than calling it a 'traditional costume'.",
    });
  }

  // 3. 简易完整度打分：根据是否有合规建议和变体情况估算
  let score = 80;
  if (compliance && compliance.risk_level === 'low') {
    score += 10;
  }
  if (compliance && compliance.adjustments_made?.length) {
    score -= 5;
  }
  if (score > 100) score = 100;
  if (score < 0) score = 0;

  messages.push({
    type: 'score',
    content: `当前内容完整度：${score} / 100（可根据需要微调后直接上架）。`,
  });

  return messages;
}
