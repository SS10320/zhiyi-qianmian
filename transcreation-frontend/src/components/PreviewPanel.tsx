import { useState } from 'react';
import type { TranscreationResult } from '../App';

interface Props {
  loading: boolean;
  error: string | null;
  result: TranscreationResult | null;
}

type ViewMode = 'amazon' | 'tiktok' | 'landing';

export function PreviewPanel({ loading, error, result }: Props) {
  const [mode, setMode] = useState<ViewMode>('amazon');

  return (
    <div className="preview-root">
      <div className="preview-header">
        <h2>即时预览</h2>
        <p>模拟 Amazon US 商品详情页结构，同时提供专家视图用于校验与调参。</p>
      </div>

      {loading && <div className="preview-placeholder">正在生成文案…</div>}

      {error && !loading && (
        <div className="preview-error">请求失败：{error}</div>
      )}

      {!loading && !error && !result && (
        <div className="preview-placeholder">
          左侧填写商品信息后点击「一键生成」，这里将展示高转化率文案预览。
        </div>
      )}

      {!loading && !error && result && (
        <div className="preview-content">
          <div className="preview-tabs">
            <button
              type="button"
              className={
                'preview-tab ' + (mode === 'amazon' ? 'preview-tab-active' : '')
              }
              onClick={() => setMode('amazon')}
            >
              Amazon 主版
            </button>
            <button
              type="button"
              className={
                'preview-tab ' + (mode === 'tiktok' ? 'preview-tab-active' : '')
              }
              onClick={() => setMode('tiktok')}
            >
              TikTok 脚本
            </button>
            <button
              type="button"
              className={
                'preview-tab ' +
                (mode === 'landing' ? 'preview-tab-active' : '')
              }
              onClick={() => setMode('landing')}
            >
              独立站文案
            </button>
          </div>

          {/* 主 Listing 预览 / 其他变体 */}
          {mode === 'amazon' && (
            <section className="preview-card preview-card-main">
            <div className="preview-badge">Amazon Listing · US</div>
            <h3 className="preview-title">{result.amazon_listing.title}</h3>
            <ul className="preview-bullets">
              {result.amazon_listing.bullet_points.map((bp, idx) => (
                <li key={idx}>{bp}</li>
              ))}
            </ul>
            <p className="preview-description">
              {result.amazon_listing.description}
            </p>
            </section>
          )}

          {mode === 'tiktok' && result.tiktok_variant && (
            <section className="preview-card preview-card-main">
              <div className="preview-badge">TikTok / Reels 脚本</div>
              <h3 className="preview-title">{result.amazon_listing.title}</h3>
              <p className="preview-description">
                开头钩子：{result.tiktok_variant.hook}
              </p>
              <ol className="preview-bullets">
                {result.tiktok_variant.script_steps?.map(
                  (step: string, idx: number) => (
                    <li key={idx}>{step}</li>
                  ),
                )}
              </ol>
              <p className="preview-description">
                收尾 CTA：{result.tiktok_variant.call_to_action}
              </p>
            </section>
          )}

          {mode === 'landing' && result.landing_page_variant && (
            <section className="preview-card preview-card-main">
              <div className="preview-badge">独立站 / Landing Page</div>
              <h3 className="preview-title">
                {result.landing_page_variant.hero_title}
              </h3>
              <p className="preview-description">
                {result.landing_page_variant.hero_subtitle}
              </p>
              <p className="preview-description">
                {result.landing_page_variant.body}
              </p>
            </section>
          )}

          {/* 合规与进度 */}
          {result.compliance_check && (
            <section className="preview-card">
              <div className="preview-section-header">
                <span>合规预校验</span>
                <span className="risk-pill">
                  风险等级：{result.compliance_check.risk_level}
                </span>
              </div>
              {result.compliance_check.notes && (
                <ul className="preview-notes">
                  {result.compliance_check.notes.map(
                    (n: string, idx: number) => (
                      <li key={idx}>{n}</li>
                    ),
                  )}
                </ul>
              )}
            </section>
          )}

          {result.progress_motivation && (
            <section className="preview-card">
              <div className="preview-section-header">
                <span>进度与优化建议</span>
              </div>
              <ul className="preview-progress">
                {result.progress_motivation.map((m: any, idx: number) => (
                  <li key={idx}>
                    <span className={`tag tag-${m.type}`}>{m.type}</span>
                    <span>{m.content}</span>
                  </li>
                ))}
              </ul>
            </section>
          )}

          {/* 专家视图：战场与品牌风格 */}
          <section className="preview-card preview-expert">
            <div className="preview-section-header">
              <span>专家视图 · 战场与品牌风格</span>
            </div>
            <div className="expert-row">
              <div className="expert-block">
                <div className="expert-label">战场判断</div>
                <div className="expert-value">
                  {result.battlefield.matched_battlefield}{' '}
                  <span className="expert-sub">
                    （置信度 {Math.round(result.battlefield.confidence * 100)}%）
                  </span>
                </div>
                <div className="expert-sub">
                  分类：{result.battlefield.inferred_category}
                </div>
              </div>
              <div className="expert-block">
                <div className="expert-label">语言主色调</div>
                <div className="expert-value">
                  {result.brand_style_profile.language_tone.primary}
                </div>
                {result.brand_style_profile.language_tone.secondary && (
                  <div className="expert-sub">
                    {result.brand_style_profile.language_tone.secondary}
                  </div>
                )}
              </div>
            </div>

            {result.brand_style_profile.banned_or_sensitive_terms && (
              <div className="expert-block expert-block-full">
                <div className="expert-label">敏感卖点调整建议</div>
                <ul className="preview-notes">
                  {result.brand_style_profile.banned_or_sensitive_terms.map(
                    (t: any, idx: number) => (
                      <li key={idx}>
                        <strong>{t.cn}</strong> → {t.suggested}{' '}
                        <span className="expert-sub">（{t.risk}）</span>
                      </li>
                    ),
                  )}
                </ul>
              </div>
            )}
          </section>

          {/* 专家视图：原始 JSON 片段 */}
          <section className="preview-card preview-expert">
            <div className="preview-section-header">
              <span>专家视图 · 原始 JSON 片段</span>
            </div>
            <pre className="expert-json">
              {JSON.stringify(result, null, 2).slice(0, 1200)}
              {JSON.stringify(result, null, 2).length > 1200 ? '\n…' : ''}
            </pre>
          </section>
        </div>
      )}
    </div>
  );
}

