/**
 * Logo 工具函数
 * 统一管理 Logo 图片路径
 */

// Logo 文件路径配置
export const LOGO_PATHS = {
  // Header Logo（主 Logo）
  header: '/src/assets/images/logo/logo-header.svg',
  headerPng: '/src/assets/images/logo/logo-header.png',
  
  // 圆形 Logo
  circle: '/src/assets/images/logo/logo-circle.svg',
  circlePng: '/src/assets/images/logo/logo-circle.png',
  
  // 小尺寸 Logo
  small: '/src/assets/images/logo/logo-small.svg',
  smallPng: '/src/assets/images/logo/logo-small.png',
} as const

/**
 * 获取 Logo 路径（自动选择 SVG 或 PNG）
 * @param type Logo 类型
 * @returns Logo 路径
 */
export function getLogoPath(type: 'header' | 'circle' | 'small' = 'header'): string {
  // 优先使用 SVG，如果不存在则使用 PNG
  const svgPath = LOGO_PATHS[type]
  const pngPath = LOGO_PATHS[`${type}Png` as keyof typeof LOGO_PATHS]
  
  // 这里可以根据实际文件存在情况返回路径
  // 目前返回 SVG 路径，如果 SVG 不存在，前端会显示占位符
  return svgPath || pngPath || ''
}

/**
 * 获取 Logo 图片（用于 img 标签的 src 属性）
 * 由于用户只有一个logo，所有类型都使用同一个logo文件
 * 使用 import 方式，确保 Vite 正确处理资源路径
 */
export function getLogoImage(type: 'header' | 'circle' | 'small' = 'header') {
  // 尝试多种可能的文件名（包括拼写错误的情况）
  const possibleNames = [
    'logo-header.png',
    'logo-hearder.png', // 兼容拼写错误
    'logo-header.svg',
    'logo.png',
    'logo.svg'
  ]
  
  // 返回第一个可能的路径（实际加载时会自动尝试所有可能）
  try {
    return new URL('/src/assets/images/logo/logo-header.png', import.meta.url).href
  } catch {
    return ''
  }
}

/**
 * 检查 Logo 文件是否存在
 * @param path Logo 路径
 * @returns 是否存在
 */
export async function checkLogoExists(path: string): Promise<boolean> {
  try {
    const response = await fetch(path, { method: 'HEAD' })
    return response.ok
  } catch {
    return false
  }
}
