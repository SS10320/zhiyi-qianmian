// 基础类型与枚举定义，用于整个转译引擎

export type TargetMarketCode = 'US' | 'EU' | 'UK' | 'JP' | 'DEFAULT';

export type PlatformCode =
  | 'amazon'
  | 'tiktok'
  | 'shopify'
  | 'independent_site';

// 四大战场编码，对齐架构文档：
// identity_expressive / lifestyle_scene / functional_value / professional_trust
export type BattlefieldCode =
  | 'identity_expressive'
  | 'lifestyle_scene'
  | 'functional_value'
  | 'professional_trust';

export interface ProductInfo {
  product_name_cn: string;
  materials?: string;
  design?: string[];
  scenes?: string[];
  colors?: string[];
  selling_points_cn?: string[];
  care?: string;
  sizes?: string[];
}

export interface TranscreationInputPayload {
  target_market: TargetMarketCode | string;
  target_platforms: PlatformCode[];
  product_info: ProductInfo;
  brand_tone_input?: string[];

  // 预留元数据（可选）
  user_id?: string | number;
  brand_id?: string | number;
  request_id?: string;
}

export interface BattlefieldInference {
  inferred_category: string;
  matched_battlefield: BattlefieldCode;
  confidence: number;
  secondary_tags?: string[];
}

export interface AmazonListing {
  title: string;
  bullet_points: string[];
  description: string;
}

export interface TikTokVariant {
  best_for: string[];
  hook: string;
  script_steps: string[];
  call_to_action: string;
}

export interface LandingPageVariant {
  best_for: string[];
  hero_title: string;
  hero_subtitle: string;
  body: string;
}

export interface ComplianceAdjustment {
  original_cn: string;
  action: 'rewritten' | 'removed' | 'flagged';
  final_expression: string;
}

export interface ComplianceCheck {
  risk_level: 'low' | 'medium' | 'high';
  adjustments_made?: ComplianceAdjustment[];
  notes?: string[];
}

export interface ProgressMessage {
  type: 'preview' | 'insight' | 'score';
  step?: string;
  content: string;
}
