import { z } from 'zod';
import {
  BattlefieldCode,
  PlatformCode,
  TargetMarketCode,
} from '../types';

// 商品基础信息（用户表单直接填写）
export const productInfoSchema = z.object({
  product_name_cn: z.string().min(1, '商品名称必填'),
  materials: z.string().optional(),
  design: z.array(z.string()).optional(),
  scenes: z.array(z.string()).optional(),
  colors: z.array(z.string()).optional(),
  selling_points_cn: z.array(z.string()).optional(),
  care: z.string().optional(),
  sizes: z.array(z.string()).optional(),
});

// 目标市场 & 平台
export const targetMarketSchema = z
  .string()
  .min(1)
  .transform((v) => v as TargetMarketCode);

export const platformCodeSchema = z
  .string()
  .min(1)
  .transform((v) => v as PlatformCode);

// 顶层输入 schema：一次转译/生成请求
export const transcreationInputSchema = z.object({
  target_market: targetMarketSchema,
  target_platforms: z.array(platformCodeSchema).min(1),
  product_info: productInfoSchema,
  brand_tone_input: z.array(z.string()).optional(),

  // 预留的元数据字段（可选）
  user_id: z.union([z.string(), z.number()]).optional(),
  brand_id: z.union([z.string(), z.number()]).optional(),
  request_id: z.string().optional(),
});

export type TranscreationInput = z.infer<typeof transcreationInputSchema>;
export type ProductInfoInput = z.infer<typeof productInfoSchema>;
export type BattlefieldCodeType = BattlefieldCode;
