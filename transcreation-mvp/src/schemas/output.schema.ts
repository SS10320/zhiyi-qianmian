import { z } from 'zod';
import {
  BattlefieldCode,
  ComplianceCheck,
  ProgressMessage,
  TikTokVariant,
  LandingPageVariant,
} from '../types';

// 战场识别输出
export const battlefieldInferenceSchema = z.object({
  inferred_category: z.string(),
  matched_battlefield: z.custom<BattlefieldCode>(),
  confidence: z.number().min(0).max(1),
  secondary_tags: z.array(z.string()).optional(),
});

// 品牌风格档案（v1）
export const brandStyleProfileSchema = z.object({
  language_tone: z.object({
    primary: z.string(),
    secondary: z.string().optional(),
    avoid: z.array(z.string()).optional(),
  }),
  core_keywords: z.array(z.string()).optional(),
  banned_or_sensitive_terms: z
    .array(
      z.object({
        cn: z.string(),
        risk: z.string(),
        suggested: z.string(),
      }),
    )
    .optional(),
  visual_style_hint: z.array(z.string()).optional(),
});

// Amazon Listing 主体
export const amazonListingSchema = z.object({
  title: z.string(),
  bullet_points: z.array(z.string()),
  description: z.string(),
});

// 情感/脚本等变体（例如 TikTok 种草文案）
export const variantEmotionalSchema = z.object({
  best_for: z.array(z.string()),
  core_message: z.string(),
  script_outline: z.array(z.string()).optional(),
});

// TikTok 短视频脚本变体
export const tiktokVariantSchema = z.custom<TikTokVariant>().optional();

// 独立站 / Landing Page 变体
export const landingPageVariantSchema =
  z.custom<LandingPageVariant>().optional();

// 合规校验结果
export const complianceCheckSchema = z.custom<ComplianceCheck>().optional();

// 进度与激励提示
export const progressMessageSchema = z.custom<ProgressMessage>();

// 顶层输出：一次转译/生成请求的完整结果
export const transcreationOutputSchema = z.object({
  battlefield: battlefieldInferenceSchema,
  brand_style_profile: brandStyleProfileSchema,

  // 平台主输出（当前以 Amazon 为主，后续可扩展）
  amazon_listing: amazonListingSchema,
  variant_emotional: variantEmotionalSchema.optional(),
  tiktok_variant: tiktokVariantSchema,
  landing_page_variant: landingPageVariantSchema,

  compliance_check: complianceCheckSchema,
  progress_motivation: z.array(progressMessageSchema).optional(),
});

export type TranscreationOutput = z.infer<typeof transcreationOutputSchema>;
