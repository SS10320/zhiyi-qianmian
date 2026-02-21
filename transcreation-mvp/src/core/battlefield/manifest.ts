import { BattlefieldCode } from '../../types';

/**
 * 战场元数据清单（压缩版）
 * 用于快速映射内部编码到中文描述，后续可扩展为配置化
 */
export interface BattlefieldMeta {
  code: BattlefieldCode;
  name_zh: string;
  description_zh: string;
}

export const BATTLEFIELDS: BattlefieldMeta[] = [
  {
    code: 'identity_expressive',
    name_zh: '高感知身份型',
    description_zh: '卖审美 / 身份 / 圈层归属，适合服装、配饰、美妆等强调风格与态度的品类。',
  },
  {
    code: 'lifestyle_scene',
    name_zh: '生活方式场景型',
    description_zh: '卖生活方式与使用场景，适合家居、日用、母婴等强调场景体验的品类。',
  },
  {
    code: 'functional_value',
    name_zh: '功能增值体验型',
    description_zh: '卖参数带来的体验收益，适合3C、工具、小家电等功能导向品类。',
  },
  {
    code: 'professional_trust',
    name_zh: '专业功能信任型',
    description_zh: '卖认证与专业可靠性，适合医疗、安防、工业等高信任门槛品类。',
  },
];
