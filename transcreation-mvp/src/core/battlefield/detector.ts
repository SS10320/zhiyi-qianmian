import { BattlefieldCode, BattlefieldInference, ProductInfo } from '../../types';

/**
 * 简单的基于关键词的战场识别器（MVP）
 * 后续可以接数据库 / 模型，这里先用规则保证流程跑通
 */

// 品类关键词库（扩展版）
// 高感知身份型：服装、配饰、美妆、时尚用品
const IDENTITY_KEYWORDS = [
  // 服装类
  '裙', '连衣裙', '旗袍', 'qipao', 'cheongsam', '服装', '上衣', '外套', '裤子', '牛仔裤', 't恤', '衬衫',
  '卫衣', '毛衣', '大衣', '羽绒服', '风衣', '西装', '礼服', '泳衣', '内衣', '睡衣',
  // 配饰类
  '鞋', '包', '背包', '手提包', '钱包', '皮带', '手表', '手链', '项链', '耳环', '戒指', '眼镜', '太阳镜',
  '帽子', '围巾', '手套', '袜子',
  // 美妆类
  '妆', '口红', '唇膏', '唇彩', '唇釉', '粉底', '粉底液', '粉饼', '散粉', '定妆', '眼影', '眼线', '眼线笔',
  '睫毛膏', '睫毛夹', '假睫毛', '腮红', '修容', '高光', '阴影', '眉笔', '眉粉', '染眉膏', '美甲', '指甲油',
  '香水', '香氛', '护肤', '面膜', '精华', '精华液', '面霜', '乳液', '洁面', '洗面奶', '卸妆', '卸妆水',
  '卸妆油', '化妆', '彩妆', 'makeup', 'cosmetic', 'beauty',
  // 时尚用品
  '时尚', '潮流', '风格', '设计感', '个性', '定制'
];

// 生活方式场景型：家居、日用、母婴、宠物、户外休闲
const LIFESTYLE_KEYWORDS = [
  // 家居类
  '家居', '沙发', '靠垫', '抱枕', '床品', '床单', '被套', '被子', '枕头', '床垫', '床架', '床头柜',
  '窗帘', '地毯', '桌布', '桌旗', '装饰', '摆件', '花瓶', '相框', '墙纸', '壁纸', '墙贴',
  '灯具', '台灯', '落地灯', '吊灯', '壁灯', '射灯', '灯带',
  '厨房', '厨具', '锅具', '炒锅', '汤锅', '平底锅', '不粘锅', '刀具', '菜刀', '砧板',
  '卫浴', '浴室', '花洒', '水龙头', '毛巾', '浴巾', '浴帘', '置物架', '浴室柜',
  // 日用类
  '杯', '水杯', '保温杯', '餐具', '碗', '盘子', '筷子', '勺子', '刀叉', '收纳', '收纳盒', '收纳箱',
  '衣架', '挂钩', '置物架', '储物', '整理', '清洁', '拖把', '扫帚', '垃圾桶',
  // 香氛类
  '香薰', '蜡烛', '精油', '香氛', '空气清新', '除味',
  // 母婴类
  '婴儿', '宝宝', '儿童', '母婴', '奶瓶', '尿不湿', '纸尿裤', '玩具', '童装', '学步车', '婴儿车',
  '安全座椅', '儿童座椅', '早教', '益智',
  // 宠物类
  '宠物', '猫', '狗', '宠物用品', '猫粮', '狗粮', '宠物玩具', '宠物窝', '牵引绳',
  // 户外休闲
  '野餐', '露营', '帐篷', '睡袋', '户外', '休闲', '旅行', '行李箱', '旅行箱'
];

// 功能增值体验型：3C、小家电、工具、运动健身
const FUNCTIONAL_KEYWORDS = [
  // 3C数码
  '手机', '手机壳', '手机膜', '手机支架', '充电器', '充电宝', '数据线', '充电线', '转接头', '扩展坞',
  '耳机', '耳麦', '音响', '音箱', '蓝牙', '无线', '蓝牙耳机', '真无线', 'tws',
  '键盘', '鼠标', '鼠标垫', '显示器', '屏幕', '平板', '平板电脑', '电脑', '笔记本', '台式机',
  '相机', '镜头', '单反', '微单', '摄像机', '存储', 'u盘', '硬盘', '移动硬盘', '内存卡', 'sd卡',
  '智能', '智能家居', '智能设备', '智能手表', '智能手环', '智能音箱', 'iot', '电子', '数码',
  '投影仪', '投影', '打印机', '扫描仪', '路由器', '交换机',
  // 小家电
  '电饭煲', '电水壶', '电压力锅', '榨汁机', '破壁机', '咖啡机', '面包机', '烤箱', '微波炉', '电磁炉',
  '空气炸锅', '电饼铛', '电火锅', '电风扇', '加湿器', '除湿器', '净化器', '空气净化器', '新风',
  '吸尘器', '扫地机器人', '拖地机器人', '电熨斗', '挂烫机', '蒸汽机',
  '吹风机', '卷发棒', '直发器', '电动牙刷', '剃须刀', '理发器', '按摩器', '按摩椅', '暖风机', '取暖器',
  '电热毯', '暖手宝', '热水器', '净水器', '饮水机',
  // 工具类
  '工具', '螺丝刀', '扳手', '钳子', '锤子', '电钻', '切割', '测量', '尺子', '水平仪',
  // 运动健身
  '运动', '健身', '跑步', '瑜伽', '瑜伽垫', '瑜伽球', '哑铃', '杠铃', '跑步机', '动感单车', '椭圆机',
  '划船机', '跳绳', '球类', '篮球', '足球', '乒乓球', '羽毛球', '网球', '高尔夫',
  '运动服', '运动鞋', '跑鞋', '护膝', '护腕', '护肘', '护踝', '筋膜枪', '运动水壶', '蛋白粉',
  '健身器材', '力量训练', '有氧运动', '器械', '杠铃片', '弹力带', '阻力带'
];

// 专业功能信任型：医疗、安防、工业、汽车
const PROFESSIONAL_KEYWORDS = [
  // 医疗类
  '认证', 'medical', '医用', 'surgical', '医疗', '医疗器械', '医用级', 'fda', 'ce', '医疗认证',
  '健康', '保健', '理疗', '康复', '血压', '血糖', '体温', '听诊器', '口罩', '防护',
  // 标准认证
  '标准', 'iso', 'astm', 'en', '检测', '认证', '质量认证', '安全认证', '环保认证',
  // 工业类
  'industrial', '工业', '工业级', '工程', '机械', '设备', '仪器', '仪表', '传感器',
  // 安防类
  '安防', '监控', '摄像头', '报警器', '门锁', '智能锁', '安全', '防护', '防盗',
  // 汽车类
  '汽车', '车载', '车用', '汽车配件', '轮胎', '机油', '汽车用品'
];

export interface BattlefieldDetectorInput {
  market: string;
  platforms: string[];
  product: ProductInfo;
}

export function detectBattlefield(
  input: BattlefieldDetectorInput,
): BattlefieldInference {
  const { product } = input;
  const textPool: string[] = [];

  textPool.push(product.product_name_cn);
  if (product.materials) textPool.push(product.materials);
  if (product.design) textPool.push(...product.design);
  if (product.scenes) textPool.push(...product.scenes);
  if (product.selling_points_cn) textPool.push(...product.selling_points_cn);

  const haystack = textPool.join(' ').toLowerCase();

  let code: BattlefieldCode = 'functional_value';
  let confidence = 0.6;

  // 优先级：专业信任 > 身份表达 > 生活方式 > 功能价值
  if (containsAny(haystack, PROFESSIONAL_KEYWORDS)) {
    code = 'professional_trust';
    confidence = 0.85;
  } else if (containsAny(haystack, IDENTITY_KEYWORDS)) {
    code = 'identity_expressive';
    confidence = 0.9;
  } else if (containsAny(haystack, LIFESTYLE_KEYWORDS)) {
    code = 'lifestyle_scene';
    confidence = 0.8;
  } else if (containsAny(haystack, FUNCTIONAL_KEYWORDS)) {
    code = 'functional_value';
    confidence = 0.75;
  }

  const inferred_category = inferCategoryFromProduct(product, code);

  return {
    inferred_category,
    matched_battlefield: code,
    confidence,
    secondary_tags: [],
  };
}

function containsAny(haystack: string, keywords: string[]): boolean {
  return keywords.some((kw) => haystack.includes(kw.toLowerCase()));
}

function inferCategoryFromProduct(
  product: ProductInfo,
  battlefield: BattlefieldCode,
): string {
  const name = product.product_name_cn.toLowerCase();
  const haystack = name + ' ' + (product.materials || '') + ' ' + (product.selling_points_cn?.join(' ') || '');

  // 根据关键词推断具体品类
  if (battlefield === 'identity_expressive') {
    if (name.includes('裙') || name.includes('dress') || name.includes('连衣裙')) {
      return 'apparel_dress';
    }
    if (name.includes('鞋') || name.includes('shoe') || name.includes('boot')) {
      return 'apparel_footwear';
    }
    if (name.includes('包') || name.includes('bag') || name.includes('backpack')) {
      return 'apparel_bags';
    }
    if (name.includes('妆') || name.includes('makeup') || name.includes('cosmetic') || name.includes('口红') || name.includes('lipstick')) {
      return 'beauty_cosmetics';
    }
    if (name.includes('护肤') || name.includes('skincare') || name.includes('面膜') || name.includes('mask')) {
      return 'beauty_skincare';
    }
    return 'apparel_generic';
  }

  if (battlefield === 'lifestyle_scene') {
    if (name.includes('婴儿') || name.includes('baby') || name.includes('儿童') || name.includes('kids')) {
      return 'baby_kids';
    }
    if (name.includes('宠物') || name.includes('pet') || name.includes('猫') || name.includes('狗')) {
      return 'pet_supplies';
    }
    if (name.includes('家居') || name.includes('home') || name.includes('furniture') || name.includes('decor')) {
      return 'home_living';
    }
    if (name.includes('户外') || name.includes('outdoor') || name.includes('camping') || name.includes('travel')) {
      return 'outdoor_travel';
    }
    return 'home_living';
  }

  if (battlefield === 'functional_value') {
    if (name.includes('手机') || name.includes('phone') || name.includes('充电') || name.includes('charger')) {
      return 'electronics_mobile';
    }
    if (name.includes('电脑') || name.includes('computer') || name.includes('laptop') || name.includes('键盘') || name.includes('keyboard')) {
      return 'electronics_computer';
    }
    if (name.includes('耳机') || name.includes('headphone') || name.includes('音响') || name.includes('speaker')) {
      return 'electronics_audio';
    }
    if (name.includes('电饭煲') || name.includes('电水壶') || name.includes('小家电') || name.includes('appliance')) {
      return 'home_appliances';
    }
    if (name.includes('运动') || name.includes('sport') || name.includes('fitness') || name.includes('健身')) {
      return 'sports_fitness';
    }
    return 'electronics_generic';
  }

  if (battlefield === 'professional_trust') {
    if (name.includes('医疗') || name.includes('medical') || name.includes('医用') || name.includes('health')) {
      return 'healthcare_medical';
    }
    if (name.includes('汽车') || name.includes('car') || name.includes('auto') || name.includes('vehicle')) {
      return 'automotive';
    }
    if (name.includes('安防') || name.includes('security') || name.includes('监控') || name.includes('camera')) {
      return 'security_surveillance';
    }
    return 'professional_equipment';
  }

  return 'generic';
}
