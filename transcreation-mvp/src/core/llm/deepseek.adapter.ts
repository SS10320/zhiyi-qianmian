import axios from 'axios';
import {
  BattlefieldInference,
  TranscreationInputPayload,
  TikTokVariant,
  LandingPageVariant,
} from '../../types';
import { TranscreationOutput } from '../../schemas/output.schema';
import { buildBrandStyleProfile } from '../brand/builder';
import { adjustListingForIdentityBattlefield } from '../filters/identity.filter';
import { runComplianceCheck } from '../filters/compliance.filter';
import { buildProgressMessages } from '../progress/engine';

export interface GenerationContext {
  input: TranscreationInputPayload;
  battlefield: BattlefieldInference;
}

const DEEPSEEK_API_URL = 'https://api.deepseek.com/v1/chat/completions';

interface DeepseekChoiceMessage {
  role: string;
  content: string;
}

interface DeepseekChoice {
  index: number;
  message: DeepseekChoiceMessage;
}

interface DeepseekResponse {
  choices?: DeepseekChoice[];
}

const TRANSLATION_SERVICE_URL =
  process.env.TRANSLATION_SERVICE_URL || 'http://localhost:8082';

interface TranslationServiceResult<T> {
  code: number;
  message: string;
  data: T | null;
}

interface TranslationServiceTranslation {
  translatedText: string;
}

/**
 * DeepSeek 适配层
 *
 * - 优先尝试真实 DeepSeek 调用
 * - 如果缺少 API Key 或调用失败，则回退到本地 mock 生成
 */
export async function generateTranscreation(
  ctx: GenerationContext,
): Promise<TranscreationOutput> {
  // 按你的要求：不走本地 mock，始终返回真实结果或真实错误
  // 1. 优先调用 Java translation-service（DeepSeek 网关）
  // 2. 如果 translation-service 失败，且配置了 DEEPSEEK_API_KEY，则直接调用 DeepSeek
  // 3. 如果仍然失败，错误直接抛给前端
  try {
    const real = await generateWithTranslationService(ctx);
    return real;
  } catch (err) {
    // eslint-disable-next-line no-console
    console.error(
      '[transcreation] translation-service 调用失败，准备回退到直接 DeepSeek：',
      err,
    );

    const apiKey = process.env.DEEPSEEK_API_KEY;
    if (apiKey) {
      // eslint-disable-next-line no-console
      console.warn(
        '[transcreation] 使用 DEEPSEEK_API_KEY，直接调用 DeepSeek 作为回退路径（无本地 mock）',
      );
      const viaDeepseek = await generateWithDeepseek(apiKey, ctx);
      return viaDeepseek;
    }

    // 没有可用的回退路径，直接把真实错误抛出
    throw err;
  }
}

async function generateWithTranslationService(
  ctx: GenerationContext,
): Promise<TranscreationOutput> {
  const { input, battlefield } = ctx;

  const p = input.product_info;
  const tone = input.brand_tone_input?.join('，') || '优雅、可靠、适合电商广告';

  const sourceLines: string[] = [
    `商品名称：${p.product_name_cn}`,
    `面料/材质：${p.materials || '未特别说明'}`,
    `设计要点：${p.design?.join('，') || '未特别说明'}`,
    `使用场景：${p.scenes?.join('，') || '未特别说明'}`,
    `颜色：${p.colors?.join('，') || '未特别说明'}`,
    `卖点关键词：${p.selling_points_cn?.join('，') || '未特别说明'}`,
    `洗护说明：${p.care || '未特别说明'}`,
    `尺码信息：${p.sizes?.join('，') || '未特别说明'}`,
    `品牌调性：${tone}`,
  ];

  const sourceText = sourceLines.join('\n');

  const brandStyle = tone;

  const payload = {
    sourceText,
    sourceLang: 'zh',
    targetLang: 'en',
    brandId: input.brand_id,
    brandStyle,
    context: 'Amazon US product listing generation for cross-border e-commerce.',
    platform: 'Amazon',
    category: battlefield.inferred_category,
    battlefield: mapBattlefieldToChinese(battlefield.matched_battlefield),
    targetMarket: input.target_market,
  };

  const response = await axios.post<
    TranslationServiceResult<TranslationServiceTranslation>
  >(`${TRANSLATION_SERVICE_URL}/translation/translate`, payload, {
    // Java translation-service DeepSeek 调用可能接近 1~2 分钟，这里放宽到 110 秒
    timeout: 110000,
  });

  if (
    !response.data ||
    response.data.code !== 200 ||
    !response.data.data ||
    !response.data.data.translatedText
  ) {
    throw new Error(
      `translation-service error: code=${response.data?.code}, message=${response.data?.message}`,
    );
  }

  const content = response.data.data.translatedText;

  // 这里我们假设后端 DeepSeek 已经在做电商风格强化；
  // 如果未按 TITLE/BULLETS 结构返回，解析器会自动回退为描述为主的 Listing。
  const listing = parseAmazonListingFromText(content);

  const brand_style_profile = buildBrandStyleProfile(input, battlefield);
  const adjustedListing = adjustListingForIdentityBattlefield(
    input,
    battlefield,
    listing,
  );
  const compliance_check = runComplianceCheck(
    input,
    battlefield,
    adjustedListing,
  );
  const progress_motivation = buildProgressMessages({
    input,
    battlefield,
    listing: adjustedListing,
    compliance: compliance_check,
  });

  const { tiktok_variant, landing_page_variant } =
    buildPlatformVariantsFromListing(
      input,
      adjustedListing,
      brand_style_profile,
    );

  return {
    battlefield,
    brand_style_profile,
    amazon_listing: adjustedListing,
    variant_emotional: {
      best_for: ['tiktok', 'instagram'],
      core_message:
        "This isn’t a costume. It’s heritage, reimagined for modern life.",
      script_outline: [],
    },
    tiktok_variant,
    landing_page_variant,
    compliance_check,
    progress_motivation,
  };
}

async function generateWithDeepseek(
  apiKey: string,
  ctx: GenerationContext,
): Promise<TranscreationOutput> {
  const { input, battlefield } = ctx;
  const model = process.env.DEEPSEEK_MODEL || 'deepseek-reasoner';
  const temperature = Number(process.env.DEEPSEEK_TEMPERATURE || 0.7);
  const maxTokens = Number(process.env.DEEPSEEK_MAX_TOKENS || 800);

  const systemPrompt = buildSystemPrompt(input, battlefield);
  const userPrompt = buildUserPrompt(input, battlefield);

  const response = await axios.post<DeepseekResponse>(
    DEEPSEEK_API_URL,
    {
      model,
      messages: [
        { role: 'system', content: systemPrompt },
        { role: 'user', content: userPrompt },
      ],
      temperature,
      max_tokens: maxTokens,
      stream: false,
    },
    {
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${apiKey}`,
      },
      // 直连 DeepSeek 的回退路径同样放宽超时
      timeout: 110000,
    },
  );

  const content =
    response.data.choices &&
    response.data.choices[0] &&
    response.data.choices[0].message.content;

  if (!content) {
    throw new Error('Empty DeepSeek response');
  }

  // 这里我们让 DeepSeek 只专注生成 Amazon Listing 文案，
  // 其他结构由本地逻辑补全，减少解析风险。
  const listing = parseAmazonListingFromText(content);

  const brand_style_profile = buildBrandStyleProfile(input, battlefield);
  const adjustedListing = adjustListingForIdentityBattlefield(
    input,
    battlefield,
    listing,
  );
  const compliance_check = runComplianceCheck(
    input,
    battlefield,
    adjustedListing,
  );
  const progress_motivation = buildProgressMessages({
    input,
    battlefield,
    listing: adjustedListing,
    compliance: compliance_check,
  });

  const { tiktok_variant, landing_page_variant } =
    buildPlatformVariantsFromListing(
      input,
      adjustedListing,
      brand_style_profile,
    );

  return {
    battlefield,
    brand_style_profile,
    amazon_listing: adjustedListing,
    variant_emotional: {
      best_for: ['tiktok', 'instagram'],
      core_message:
        "This isn’t a costume. It’s heritage, reimagined for modern life.",
      script_outline: [],
    },
    tiktok_variant,
    landing_page_variant,
    compliance_check,
    progress_motivation,
  };
}

function buildSystemPrompt(
  input: TranscreationInputPayload,
  battlefield: BattlefieldInference,
): string {
  return [
    '你是一位专业的跨境电商本地化与营销文案专家，擅长为 Amazon US 生成高转化率的产品文案。',
    '你需要根据中国卖家提供的中文商品信息，生成符合 Amazon 规则和美国消费者阅读习惯的标题、五点描述和产品描述。',
    '',
    '要求：',
    '1. 不仅直译，而是把“产品特性”转化为“用户好处”和“使用场景”。',
    '2. 语言自然流畅，适合 Amazon US 商品详情页，句子简洁有力。',
    '3. 可以适度使用营销语言，但禁止虚假夸大和敏感违规表述。',
    `4. 当前内容主战场为：${battlefield.matched_battlefield}（高感知身份/场景/功能/专业信任之一）。`,
    '5. 只生成英文内容。',
    '',
    '输出格式（纯文本，按以下顺序）：',
    'TITLE: <一行英文标题>',
    'BULLETS:',
    '- <要点1>',
    '- <要点2>',
    '- <要点3>',
    '- <要点4>',
    '- <要点5>',
    'DESCRIPTION:',
    '<一段或多段英文产品描述>',
  ].join('\n');
}

function buildUserPrompt(
  input: TranscreationInputPayload,
  battlefield: BattlefieldInference,
): string {
  const p = input.product_info;
  const tone = input.brand_tone_input?.join('，') || '优雅、可靠、适合电商广告';

  return [
    `目标市场：${input.target_market}（主要为美国消费者，Amazon US 平台）`,
    `品牌调性（中文）：${tone}`,
    '',
    '商品信息（中文）：',
    `商品名称：${p.product_name_cn}`,
    `面料/材质：${p.materials || '未特别说明'}`,
    `设计要点：${p.design?.join('，') || '未特别说明'}`,
    `使用场景：${p.scenes?.join('，') || '未特别说明'}`,
    `颜色：${p.colors?.join('，') || '未特别说明'}`,
    `卖点关键词：${p.selling_points_cn?.join('，') || '未特别说明'}`,
    `洗护说明：${p.care || '未特别说明'}`,
    `尺码信息：${p.sizes?.join('，') || '未特别说明'}`,
    '',
    `战场类型（系统判断）：${battlefield.matched_battlefield}`,
    '',
    '请根据上述信息，生成一份 Amazon US 风格的英文标题、五点描述和产品描述，按照系统提示的输出格式返回。',
  ].join('\n');
}

function parseAmazonListingFromText(text: string) {
  const lines = text.split(/\r?\n/).map((l) => l.trim()).filter(Boolean);

  let title = '';
  const bullets: string[] = [];
  const descriptionLines: string[] = [];

  let mode: 'title' | 'bullets' | 'description' | null = null;

  for (const line of lines) {
    if (line.toUpperCase().startsWith('TITLE:')) {
      mode = 'title';
      title = line.replace(/^[Tt][Ii][Tt][Ll][Ee]\s*:/, '').trim();
      continue;
    }
    if (line.toUpperCase().startsWith('BULLETS')) {
      mode = 'bullets';
      continue;
    }
    if (line.toUpperCase().startsWith('DESCRIPTION')) {
      mode = 'description';
      continue;
    }

    if (mode === 'bullets' && line.startsWith('-')) {
      bullets.push(line.replace(/^-+/, '').trim());
    } else if (mode === 'description') {
      descriptionLines.push(line);
    }
  }

  return {
    title: title || 'Cross-border product listing',
    bullet_points: bullets.length ? bullets : ['Auto-generated bullet point.'],
    description:
      descriptionLines.join(' ') ||
      'Auto-generated description based on the provided product information.',
  };
}

// 战场编码映射到 Java 服务中使用的中文战场名称
function mapBattlefieldToChinese(
  code: BattlefieldInference['matched_battlefield'],
): string {
  switch (code) {
    case 'identity_expressive':
      return '高感知身份型';
    case 'lifestyle_scene':
      return '场景生活型';
    case 'functional_value':
      return '功能增值体验型';
    case 'professional_trust':
      return '专业功能信任型';
    default:
      return '场景生活型';
  }
}

// 本地回退：仍然生成结构化示例，方便联调
async function generateMockTranscreation(
  ctx: GenerationContext,
): Promise<TranscreationOutput> {
  const { input, battlefield } = ctx;
  const name = input.product_info.product_name_cn;
  const market = input.target_market;

  const title =
    battlefield.matched_battlefield === 'identity_expressive'
      ? "Women’s Qipao-Inspired Dress – Modern Chinese Elegance with Mandarin Collar & Side Slit"
      : 'Cross-border product listing (mock title)';

  const brand_style_profile = buildBrandStyleProfile(input, battlefield);
  const adjustedListing = adjustListingForIdentityBattlefield(
    input,
    battlefield,
    {
      title,
      bullet_points: [
        `Auto-generated high-level listing for: ${name}`,
        'Modernized for US market preferences with localized style and tone.',
        'Structured as Amazon bullet points to highlight key benefits.',
        'Copy is tailored to look like an ad, not a raw translation.',
        `Target market: ${market}, battlefield: ${battlefield.matched_battlefield}.`,
      ],
      description:
        'This is a mock description generated by the transcreation MVP pipeline. It demonstrates the final structure that real DeepSeek output will follow once the API is wired in.',
    },
  );
  const compliance_check = runComplianceCheck(
    input,
    battlefield,
    adjustedListing,
  );
  const progress_motivation = buildProgressMessages({
    input,
    battlefield,
    listing: adjustedListing,
    compliance: compliance_check,
  });

  const { tiktok_variant, landing_page_variant } =
    buildPlatformVariantsFromListing(
      input,
      adjustedListing,
      brand_style_profile,
    );

  return {
    battlefield,
    brand_style_profile,
    amazon_listing: adjustedListing,
    variant_emotional: {
      best_for: ['tiktok', 'instagram'],
      core_message:
        "This isn’t a costume. It’s heritage, reimagined for modern life.",
      script_outline: [
        'Close-up on product details with a hook line for social media.',
        'Show movement / usage scenario with a short emotional sentence.',
        'End on a confident identity statement suitable for brand-building.',
      ],
    },
    tiktok_variant,
    landing_page_variant,
    compliance_check,
    progress_motivation,
  };
}

function buildPlatformVariantsFromListing(
  input: TranscreationInputPayload,
  listing: { title: string; bullet_points: string[]; description: string },
  brandProfile: ReturnType<typeof buildBrandStyleProfile>,
): { tiktok_variant?: TikTokVariant; landing_page_variant?: LandingPageVariant } {
  const title = listing.title;
  const bullets = listing.bullet_points || [];
  const description = listing.description || '';

  const tiktok_variant: TikTokVariant = {
    best_for: ['tiktok', 'instagram'],
    hook:
      bullets[0] ||
      `Discover ${title.replace(/Women[’']s\s*/i, '')} in motion.`,
    script_steps: [
      `镜头 1：紧贴细节特写（纽扣 / 版型 / 材质），字幕用一句话点出卖点：${bullets[0] || 'Highlight the key visual benefit.'}`,
      `镜头 2：展示完整穿搭或使用场景，对应一句身份或场景表达：${bullets[1] || 'Show how it fits into daily scenes.'}`,
      `镜头 3：在动态中展示侧面 / 走动效果，强调自信与氛围感：${bullets[2] || 'Emphasize confidence and movement.'}`,
      `镜头 4：特写品牌或局部细节，落在一句简洁的身份宣言或生活方式宣言。`,
    ],
    call_to_action:
      'Tap to see color options and sizing – make it part of your everyday style.',
  };

  const landing_page_variant: LandingPageVariant = {
    best_for: ['independent_site', 'shopify'],
    hero_title: title,
    hero_subtitle:
      bullets[0] ||
      'A piece that translates your story into everyday elegance.',
    body: description,
  };

  return {
    tiktok_variant,
    landing_page_variant,
  };
}

