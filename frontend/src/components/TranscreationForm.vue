<template>
  <form class="form-root" @submit.prevent="handleSubmit">
    <div class="form-section">
      <h2>商品与市场信息</h2>
      <div class="form-grid-two">
        <div class="form-field">
          <label>目标市场</label>
          <el-select v-model="market" class="form-select">
            <el-option label="美国（US）" value="US" />
            <el-option label="欧洲（EU）" value="EU" />
            <el-option label="英国（UK）" value="UK" />
            <el-option label="日本（JP）" value="JP" />
          </el-select>
        </div>
        <div class="form-field">
          <label>投放平台</label>
          <div class="pill-group">
            <el-button
              :type="platforms.includes('amazon') ? 'primary' : 'default'"
              size="small"
              @click="togglePlatform('amazon')"
            >
              Amazon
            </el-button>
            <el-button
              :type="platforms.includes('tiktok') ? 'primary' : 'default'"
              size="small"
              @click="togglePlatform('tiktok')"
            >
              TikTok
            </el-button>
            <el-button
              :type="platforms.includes('independent_site') ? 'primary' : 'default'"
              size="small"
              @click="togglePlatform('independent_site')"
            >
              独立站
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <div class="form-section">
      <h2>商品中文信息（卖家可理解的表单）</h2>
      <div class="form-field">
        <label>商品名称（中文）</label>
        <el-input v-model="productName" placeholder="例如：改良款旗袍（Cheongsam / Qipao）" />
      </div>
      <div class="form-grid-two">
        <div class="form-field">
          <label>面料 / 材质</label>
          <el-input v-model="materials" placeholder="例如：仿真丝（聚酯），有微弹" />
        </div>
        <div class="form-field">
          <label>颜色（用顿号分隔）</label>
          <el-input v-model="colors" placeholder="例如：酒红、墨绿、黑色" />
        </div>
      </div>
      <div class="form-grid-two">
        <div class="form-field">
          <label>设计要点（用顿号分隔）</label>
          <el-input v-model="design" placeholder="收腰、侧开衩、立领盘扣" />
        </div>
        <div class="form-field">
          <label>使用场景（用顿号分隔）</label>
          <el-input v-model="scenes" placeholder="宴会、约会、拍照、婚礼宾客" />
        </div>
      </div>
      <div class="form-field">
        <label>中文卖点关键词（用顿号分隔）</label>
        <el-input v-model="sellingPoints" placeholder="显瘦、气质、东方韵味" />
      </div>
      <div class="form-grid-two">
        <div class="form-field">
          <label>洗护说明</label>
          <el-input v-model="care" placeholder="例如：可机洗，建议冷水轻柔" />
        </div>
        <div class="form-field">
          <label>尺码（用顿号分隔）</label>
          <el-input v-model="sizes" placeholder="S、M、L、XL" />
        </div>
      </div>
    </div>

    <div class="form-section">
      <h2>品牌调性（用"人话"描述）</h2>
      <div class="form-field">
        <label>品牌调性（用顿号分隔）</label>
        <el-input v-model="brandTone" placeholder="优雅、现代东方、轻奢" />
        <p class="field-hint">例如：优雅、现代东方、轻奢、街头潮流、专业可靠……</p>
      </div>
    </div>

    <div class="form-actions">
      <el-button
        type="primary"
        size="large"
        :loading="submitting"
        native-type="submit"
        class="submit-btn"
      >
        {{ submitting ? '生成中…' : '一键生成 Amazon 文案' }}
      </el-button>
    </div>
  </form>
</template>

<script setup lang="ts">
import { ref } from 'vue'

const props = defineProps<{
  submitting: boolean
}>()

const emit = defineEmits<{
  submit: [payload: any]
}>()

const DEFAULT_PAYLOAD = {
  target_market: 'US',
  target_platforms: ['amazon'],
  product_info: {
    product_name_cn: '改良款旗袍（Cheongsam / Qipao）',
    materials: '仿真丝（聚酯），有微弹',
    design: ['收腰', '侧开衩', '立领盘扣'],
    scenes: ['宴会', '约会', '拍照', '婚礼宾客'],
    colors: ['酒红', '墨绿', '黑色'],
    selling_points_cn: ['显瘦', '气质', '东方韵味'],
    care: '可机洗，建议冷水轻柔',
    sizes: ['S', 'M', 'L', 'XL'],
  },
  brand_tone_input: ['优雅', '现代东方', '轻奢'],
}

const market = ref('US')
const platforms = ref<string[]>(['amazon'])
const productName = ref(DEFAULT_PAYLOAD.product_info.product_name_cn)
const materials = ref(DEFAULT_PAYLOAD.product_info.materials)
const design = ref(DEFAULT_PAYLOAD.product_info.design.join('，'))
const scenes = ref(DEFAULT_PAYLOAD.product_info.scenes.join('，'))
const colors = ref(DEFAULT_PAYLOAD.product_info.colors.join('，'))
const sellingPoints = ref(DEFAULT_PAYLOAD.product_info.selling_points_cn.join('，'))
const care = ref(DEFAULT_PAYLOAD.product_info.care)
const sizes = ref(DEFAULT_PAYLOAD.product_info.sizes.join('，'))
const brandTone = ref(DEFAULT_PAYLOAD.brand_tone_input.join('，'))

function splitByComma(value: string): string[] {
  return value
    .split(/[，,]/)
    .map((v) => v.trim())
    .filter(Boolean)
}

function togglePlatform(code: string) {
  if (platforms.value.includes(code)) {
    platforms.value = platforms.value.filter((p) => p !== code)
  } else {
    platforms.value = [...platforms.value, code]
  }
}

function handleSubmit() {
  const payload = {
    target_market: market.value,
    target_platforms: platforms.value,
    product_info: {
      product_name_cn: productName.value,
      materials: materials.value,
      design: splitByComma(design.value),
      scenes: splitByComma(scenes.value),
      colors: splitByComma(colors.value),
      selling_points_cn: splitByComma(sellingPoints.value),
      care: care.value,
      sizes: splitByComma(sizes.value),
    },
    brand_tone_input: splitByComma(brandTone.value),
  }

  emit('submit', payload)
}
</script>

<style scoped>
.form-root {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-section {
  border-bottom: 1px dashed rgba(221, 226, 236, 0.8);
  padding-bottom: 14px;
}

.form-section:last-of-type {
  border-bottom: none;
  padding-bottom: 4px;
}

.form-section h2 {
  margin: 0 0 10px;
  font-size: 15px;
  font-weight: 600;
  color: #1d4f91;
}

.form-grid-two {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 14px;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.form-field label {
  font-size: 12px;
  font-weight: 500;
  color: #6b7280;
}

.field-hint {
  margin: 0;
  font-size: 11px;
  color: #6b7280;
}

.form-select {
  width: 100%;
}

.pill-group {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  padding-top: 4px;
}

.submit-btn {
  border-radius: 999px;
  padding: 9px 20px;
  font-size: 13px;
  font-weight: 500;
  box-shadow: 0 10px 24px rgba(19, 42, 78, 0.35);
}

.submit-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 14px 32px rgba(19, 42, 78, 0.4);
}
</style>
