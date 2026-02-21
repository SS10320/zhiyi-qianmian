<template>
  <div class="preview-root">
    <div class="preview-header">
      <h2>即时预览</h2>
      <p>模拟 Amazon US 商品详情页结构，同时提供专家视图用于校验与调参。</p>
    </div>

    <div v-if="loading" class="preview-placeholder">正在生成文案…</div>

    <div v-if="error && !loading" class="preview-error">请求失败：{{ error }}</div>

    <div v-if="!loading && !error && !result" class="preview-placeholder">
      左侧填写商品信息后点击「一键生成」，这里将展示高转化率文案预览。
    </div>

    <div v-if="!loading && !error && result" class="preview-content">
      <div class="preview-tabs">
        <el-button
          :type="mode === 'amazon' ? 'primary' : 'default'"
          size="small"
          @click="mode = 'amazon'"
        >
          Amazon 主版
        </el-button>
        <el-button
          :type="mode === 'tiktok' ? 'primary' : 'default'"
          size="small"
          @click="mode = 'tiktok'"
        >
          TikTok 脚本
        </el-button>
        <el-button
          :type="mode === 'landing' ? 'primary' : 'default'"
          size="small"
          @click="mode = 'landing'"
        >
          独立站文案
        </el-button>
      </div>

      <!-- 主 Listing 预览 / 其他变体 -->
      <section v-if="mode === 'amazon'" class="preview-card preview-card-main">
        <div class="preview-badge">Amazon Listing · US</div>
        <h3 class="preview-title">{{ result.amazon_listing.title }}</h3>
        <ul class="preview-bullets">
          <li v-for="(bp, idx) in result.amazon_listing.bullet_points" :key="idx">
            {{ bp }}
          </li>
        </ul>
        <p class="preview-description">{{ result.amazon_listing.description }}</p>
      </section>

      <section v-if="mode === 'tiktok' && result.tiktok_variant" class="preview-card preview-card-main">
        <div class="preview-badge">TikTok / Reels 脚本</div>
        <h3 class="preview-title">{{ result.amazon_listing.title }}</h3>
        <p class="preview-description">开头钩子：{{ result.tiktok_variant.hook }}</p>
        <ol class="preview-bullets">
          <li v-for="(step, idx) in result.tiktok_variant.script_steps" :key="idx">
            {{ step }}
          </li>
        </ol>
        <p class="preview-description">收尾 CTA：{{ result.tiktok_variant.call_to_action }}</p>
      </section>

      <section
        v-if="mode === 'landing' && result.landing_page_variant"
        class="preview-card preview-card-main"
      >
        <div class="preview-badge">独立站 / Landing Page</div>
        <h3 class="preview-title">{{ result.landing_page_variant.hero_title }}</h3>
        <p class="preview-description">{{ result.landing_page_variant.hero_subtitle }}</p>
        <p class="preview-description">{{ result.landing_page_variant.body }}</p>
      </section>

      <!-- 合规与进度 -->
      <section v-if="result.compliance_check" class="preview-card">
        <div class="preview-section-header">
          <span>合规预校验</span>
          <span class="risk-pill">风险等级：{{ result.compliance_check.risk_level }}</span>
        </div>
        <ul v-if="result.compliance_check.notes" class="preview-notes">
          <li v-for="(note, idx) in result.compliance_check.notes" :key="idx">{{ note }}</li>
        </ul>
      </section>

      <section v-if="result.progress_motivation" class="preview-card">
        <div class="preview-section-header">
          <span>进度与优化建议</span>
        </div>
        <ul class="preview-progress">
          <li v-for="(m, idx) in result.progress_motivation" :key="idx">
            <el-tag :type="getTagType(m.type)" size="small">{{ m.type }}</el-tag>
            <span>{{ m.content }}</span>
          </li>
        </ul>
      </section>

      <!-- 专家视图：战场与品牌风格 -->
      <section class="preview-card preview-expert">
        <div class="preview-section-header">
          <span>专家视图 · 战场与品牌风格</span>
        </div>
        <div class="expert-row">
          <div class="expert-block">
            <div class="expert-label">战场判断</div>
            <div class="expert-value">
              {{ result.battlefield.matched_battlefield }}
              <span class="expert-sub">
                （置信度 {{ Math.round(result.battlefield.confidence * 100) }}%）
              </span>
            </div>
            <div class="expert-sub">分类：{{ result.battlefield.inferred_category }}</div>
          </div>
          <div class="expert-block">
            <div class="expert-label">语言主色调</div>
            <div class="expert-value">{{ result.brand_style_profile.language_tone.primary }}</div>
            <div v-if="result.brand_style_profile.language_tone.secondary" class="expert-sub">
              {{ result.brand_style_profile.language_tone.secondary }}
            </div>
          </div>
        </div>

        <div
          v-if="result.brand_style_profile.banned_or_sensitive_terms"
          class="expert-block expert-block-full"
        >
          <div class="expert-label">敏感卖点调整建议</div>
          <ul class="preview-notes">
            <li
              v-for="(term, idx) in result.brand_style_profile.banned_or_sensitive_terms"
              :key="idx"
            >
              <strong>{{ term.cn }}</strong> → {{ term.suggested }}
              <span class="expert-sub">（{{ term.risk }}）</span>
            </li>
          </ul>
        </div>
      </section>

      <!-- 专家视图：原始 JSON 片段 -->
      <section class="preview-card preview-expert">
        <div class="preview-section-header">
          <span>专家视图 · 原始 JSON 片段</span>
        </div>
        <pre class="expert-json">{{ jsonPreview }}</pre>
      </section>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

const props = defineProps<{
  loading: boolean
  error: string | null
  result: any
}>()

const mode = ref<'amazon' | 'tiktok' | 'landing'>('amazon')

const jsonPreview = computed(() => {
  if (!props.result) return ''
  const jsonStr = JSON.stringify(props.result, null, 2)
  if (jsonStr.length > 1200) {
    return jsonStr.slice(0, 1200) + '\n…'
  }
  return jsonStr
})

function getTagType(type: string): string {
  const typeMap: Record<string, string> = {
    preview: 'info',
    insight: 'success',
    score: 'warning',
  }
  return typeMap[type] || 'info'
}
</script>

<style scoped>
.preview-root {
  display: flex;
  flex-direction: column;
  gap: 12px;
  height: 100%;
}

.preview-header h2 {
  margin: 0 0 4px;
  font-size: 15px;
  font-weight: 600;
}

.preview-header p {
  margin: 0;
  font-size: 12px;
  color: #6b7280;
}

.preview-placeholder,
.preview-error {
  margin-top: 12px;
  padding: 14px 12px;
  border-radius: 12px;
  border: 1px dashed rgba(205, 214, 232, 0.9);
  font-size: 13px;
  color: #6b7280;
  background: #f8faff;
}

.preview-error {
  border-color: rgba(192, 57, 43, 0.45);
  color: #c0392b;
  background: #fff5f5;
}

.preview-content {
  margin-top: 8px;
  display: flex;
  flex-direction: column;
  gap: 10px;
  overflow: auto;
}

.preview-tabs {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.preview-card {
  border-radius: 14px;
  border: 1px solid rgba(221, 226, 236, 0.9);
  padding: 12px 14px;
  background: radial-gradient(circle at top, #fdfefe 0, #f7f9ff 40%, #f5f7fc 100%);
}

.preview-card-main {
  border-width: 2px;
  border-color: rgba(76, 126, 219, 0.4);
}

.preview-badge {
  display: inline-flex;
  align-items: center;
  padding: 3px 8px;
  border-radius: 999px;
  background: rgba(76, 126, 219, 0.08);
  color: #4c7edb;
  font-size: 11px;
  font-weight: 500;
  margin-bottom: 6px;
}

.preview-title {
  margin: 0 0 8px;
  font-size: 15px;
  font-weight: 600;
}

.preview-bullets {
  margin: 0 0 8px 16px;
  padding: 0;
  font-size: 13px;
}

.preview-bullets li + li {
  margin-top: 2px;
}

.preview-description {
  margin: 0;
  font-size: 13px;
  color: #1f2933;
}

.preview-section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
  font-size: 13px;
  font-weight: 500;
}

.risk-pill {
  font-size: 11px;
  border-radius: 999px;
  padding: 2px 8px;
  background: rgba(250, 204, 21, 0.15);
  color: #92400e;
}

.preview-notes,
.preview-progress {
  margin: 0;
  padding-left: 16px;
  font-size: 12px;
  color: #6b7280;
}

.preview-progress li {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 3px;
}

.preview-expert {
  background: linear-gradient(135deg, rgba(240, 244, 255, 0.95), rgba(246, 250, 255, 0.98));
}

.expert-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 4px;
}

.expert-block {
  flex: 1 1 180px;
}

.expert-block-full {
  margin-top: 6px;
}

.expert-label {
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.04em;
  color: #6b7280;
  margin-bottom: 2px;
}

.expert-value {
  font-size: 13px;
  font-weight: 500;
  color: #1d4f91;
}

.expert-sub {
  font-size: 11px;
  color: #6b7280;
}

.expert-json {
  margin: 4px 0 0;
  padding: 8px 10px;
  border-radius: 10px;
  background: rgba(15, 23, 42, 0.96);
  color: #e5e7eb;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, 'Liberation Mono',
    'Courier New', monospace;
  font-size: 11px;
  max-height: 180px;
  overflow: auto;
}
</style>
