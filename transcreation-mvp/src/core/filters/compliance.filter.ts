import {
  AmazonListing,
  BattlefieldInference,
  ComplianceAdjustment,
  ComplianceCheck,
  TranscreationInputPayload,
} from '../../types';

/**
 * 简易合规过滤器（MVP）
 *
 * 目标：
 * - 根据中文卖点和战场类型，给出「提示级」合规建议
 * - 不强制修改文案，只在结果里记录调整建议和风险说明
 */
export function runComplianceCheck(
  input: TranscreationInputPayload,
  battlefield: BattlefieldInference,
  listing: AmazonListing,
): ComplianceCheck {
  const adjustments: ComplianceAdjustment[] = [];
  const notes: string[] = [];

  const sellingPoints = input.product_info.selling_points_cn || [];

  // 1. 身材类敏感表述：「显瘦」等
  if (sellingPoints.some((s) => s.includes('显瘦'))) {
    adjustments.push({
      original_cn: '显瘦',
      action: 'rewritten',
      final_expression: 'waist-defining silhouette',
    });
    notes.push(
      'Body-shape claims like “显瘦” are better framed as silhouette or cut (e.g. "waist-defining silhouette").',
    );
  }

  // 2. 文化类表述：「东方韵味」
  if (sellingPoints.some((s) => s.includes('东方韵味'))) {
    adjustments.push({
      original_cn: '东方韵味',
      action: 'rewritten',
      final_expression:
        'Chinese design heritage with a contemporary, wearable sensibility',
    });
    notes.push(
      'To avoid exoticizing language, describe design heritage in a modern, wearable way instead of clichés.',
    );
  }

  // 3. 市场/平台级通用提示（当前专注 US + Amazon）
  if (
    input.target_market === 'US' &&
    input.target_platforms.includes('amazon')
  ) {
    notes.push(
      'For Amazon US, avoid medical, cure, or guaranteed result claims unless properly substantiated.',
    );
  }

  let risk_level: ComplianceCheck['risk_level'] = 'low';
  if (adjustments.length >= 2) {
    risk_level = 'medium';
  }

  return {
    risk_level,
    adjustments_made: adjustments.length ? adjustments : undefined,
    notes: notes.length ? notes : undefined,
  };
}
