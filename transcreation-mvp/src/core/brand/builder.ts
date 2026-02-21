import { BattlefieldInference, TranscreationInputPayload } from '../../types';

export interface BrandStyleProfile {
  language_tone: {
    primary: string;
    secondary?: string;
    avoid?: string[];
  };
  core_keywords?: string[];
  banned_or_sensitive_terms?: {
    cn: string;
    risk: string;
    suggested: string;
  }[];
  visual_style_hint?: string[];
}

/**
 * 品牌风格档案 v1 构建器（规则版 MVP）
 *
 * - 输入：用户用「人话」描述的品牌调性 + 战场结果 + 商品信息
 * - 输出：可执行的语言规则与敏感词建议
 */
export function buildBrandStyleProfile(
  input: TranscreationInputPayload,
  battlefield: BattlefieldInference,
): BrandStyleProfile {
  const toneInput = (input.brand_tone_input || []).join('，');
  const lowerTone = toneInput.toLowerCase();

  // 1. 语言主色调推断
  let primary = 'clean and clear e-commerce copy';
  let secondary =
    'friendly, trustworthy, adapted for cross-border online shoppers';

  if (includesAny(lowerTone, ['优雅', 'elegant'])) {
    primary = 'elegant and refined';
    secondary = 'modern, confident, culturally aware';
  }

  if (includesAny(lowerTone, ['现代', 'modern'])) {
    secondary = secondary
      ? `${secondary}, modern`
      : 'modern and confident';
  }

  if (includesAny(lowerTone, ['轻奢', 'chic', 'premium'])) {
    secondary = secondary
      ? `${secondary}, subtly premium`
      : 'subtly premium and tasteful';
  }

  const language_tone: BrandStyleProfile['language_tone'] = {
    primary,
    secondary,
    avoid: [
      'overly sexy',
      'costume-like wording',
      'exoticizing Chinese culture',
    ],
  };

  // 2. 核心关键词：结合战场与示例旗袍场景的默认配置
  const core_keywords: string[] = [];

  if (battlefield.matched_battlefield === 'identity_expressive') {
    core_keywords.push(
      'modern qipao-inspired',
      'refined silhouette',
      'Chinese design heritage',
      'photo-ready elegance',
    );
  }

  // 3. 敏感/高风险中文卖点的替代表达
  const banned_or_sensitive_terms: BrandStyleProfile['banned_or_sensitive_terms'] =
    [];

  const sellingPoints = input.product_info.selling_points_cn || [];

  if (sellingPoints.some((s) => s.includes('显瘦'))) {
    banned_or_sensitive_terms.push({
      cn: '显瘦',
      risk: 'absolute body claim / body shaming risk',
      suggested: 'waist-defining silhouette',
    });
  }

  if (sellingPoints.some((s) => s.includes('东方韵味'))) {
    banned_or_sensitive_terms.push({
      cn: '东方韵味',
      risk: 'cultural exoticization if translated literally',
      suggested:
        'Chinese design heritage with a contemporary, wearable sensibility',
    });
  }

  // 4. 视觉风格提示：这里为示例旗袍给出一版默认建议
  const visual_style_hint: string[] = [];

  if (battlefield.matched_battlefield === 'identity_expressive') {
    visual_style_hint.push(
      'low-saturation colors',
      'movement-focused shots',
      'avoid heavy historical costume styling',
    );
  }

  return {
    language_tone,
    core_keywords: core_keywords.length ? core_keywords : undefined,
    banned_or_sensitive_terms:
      banned_or_sensitive_terms.length > 0
        ? banned_or_sensitive_terms
        : undefined,
    visual_style_hint: visual_style_hint.length ? visual_style_hint : undefined,
  };
}

function includesAny(text: string, keywords: string[]): boolean {
  return keywords.some((kw) => text.includes(kw.toLowerCase()));
}
