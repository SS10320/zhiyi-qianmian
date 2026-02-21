<template>
  <div class="logo-wrapper" :class="[size, variant]">
    <img
      v-if="logoPath"
      :src="logoPath"
      :alt="alt"
      class="logo-image"
      @error="handleImageError"
    />
    <div v-else class="logo-fallback">
      {{ fallbackText }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { getLogoImage } from '@/utils/logo'

interface Props {
  /** Logo 类型 */
  type?: 'header' | 'circle' | 'small'
  /** 尺寸变体 */
  size?: 'default' | 'small' | 'large'
  /** 样式变体 */
  variant?: 'default' | 'circle'
  /** 替代文本 */
  alt?: string
  /** 图片加载失败时的回退文字 */
  fallbackText?: string
}

const props = withDefaults(defineProps<Props>(), {
  type: 'header',
  size: 'default',
  variant: 'default',
  alt: '智译千面 Logo',
  fallbackText: '智'
})

const logoPath = ref<string>('')
const imageError = ref(false)

// 尝试加载 Logo 图片
// 由于用户只有一个logo，所有类型都使用同一个logo文件
onMounted(async () => {
  // 只尝试导入实际存在的文件（logo-hearder.png）
  // 如果导入失败，会使用回退文字显示
  try {
    // 导入用户上传的文件（logo-hearder.png）
    const module = await import('@/assets/images/logo/logo-hearder.png?url')
    if (module && (module.default || module)) {
      logoPath.value = module.default || module
    }
  } catch (error) {
    // 如果导入失败，logoPath 保持为空，会显示回退文字
    // 不输出错误，因为这是预期的行为（文件可能不存在）
  }
})

// 图片加载错误处理
const handleImageError = () => {
  imageError.value = true
  logoPath.value = ''
}
</script>

<style scoped lang="scss">
.logo-wrapper {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  
  &.default {
    max-width: 56px;
    max-height: 56px;
  }
  
  &.small {
    max-width: 56px;
    max-height: 56px;
  }
  
  &.large {
    max-width: 72px;
    max-height: 72px;
  }
  
  &.circle {
    border-radius: 50%;
    overflow: hidden;
    background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
    padding: 1px;
    display: flex;
    align-items: center;
    justify-content: center;
    position: relative;
    
    .logo-image {
      border-radius: 50%;
      width: 100%;
      height: 100%;
      object-fit: cover;
      transform: scale(2.757888) translateY(0%);
      position: relative;
    }
  }
}

.logo-image {
  max-width: 100%;
  max-height: 100%;
  width: auto;
  height: auto;
  display: block;
  object-fit: contain;
  
  .logo-wrapper.circle & {
    object-fit: cover;
  }
}

.logo-fallback {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 26px;
  font-weight: bold;
  
  .logo-wrapper.small & {
    width: 56px;
    height: 56px;
    font-size: 26px;
  }
  
  .logo-wrapper.large & {
    width: 72px;
    height: 72px;
    font-size: 36px;
  }
  
  .logo-wrapper.default & {
    width: 56px;
    height: 56px;
    font-size: 26px;
  }
}
</style>
