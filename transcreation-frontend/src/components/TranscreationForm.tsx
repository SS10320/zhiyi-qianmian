import { useState } from 'react';

interface Props {
  onSubmit: (payload: any) => void;
  submitting: boolean;
}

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
};

export function TranscreationForm({ onSubmit, submitting }: Props) {
  const [market, setMarket] = useState('US');
  const [platforms, setPlatforms] = useState<string[]>(['amazon']);
  const [productName, setProductName] = useState(
    DEFAULT_PAYLOAD.product_info.product_name_cn,
  );
  const [materials, setMaterials] = useState(
    DEFAULT_PAYLOAD.product_info.materials,
  );
  const [design, setDesign] = useState(
    DEFAULT_PAYLOAD.product_info.design.join('，'),
  );
  const [scenes, setScenes] = useState(
    DEFAULT_PAYLOAD.product_info.scenes.join('，'),
  );
  const [colors, setColors] = useState(
    DEFAULT_PAYLOAD.product_info.colors.join('，'),
  );
  const [sellingPoints, setSellingPoints] = useState(
    DEFAULT_PAYLOAD.product_info.selling_points_cn.join('，'),
  );
  const [care, setCare] = useState(DEFAULT_PAYLOAD.product_info.care);
  const [sizes, setSizes] = useState(
    DEFAULT_PAYLOAD.product_info.sizes.join('，'),
  );
  const [brandTone, setBrandTone] = useState(
    DEFAULT_PAYLOAD.brand_tone_input.join('，'),
  );

  function togglePlatform(code: string) {
    setPlatforms((prev) =>
      prev.includes(code) ? prev.filter((p) => p !== code) : [...prev, code],
    );
  }

  function handleSubmit(e: React.FormEvent) {
    e.preventDefault();

    const payload = {
      target_market: market,
      target_platforms: platforms,
      product_info: {
        product_name_cn: productName,
        materials,
        design: splitByComma(design),
        scenes: splitByComma(scenes),
        colors: splitByComma(colors),
        selling_points_cn: splitByComma(sellingPoints),
        care,
        sizes: splitByComma(sizes),
      },
      brand_tone_input: splitByComma(brandTone),
    };

    onSubmit(payload);
  }

  return (
    <form className="form-root" onSubmit={handleSubmit}>
      <div className="form-section">
        <h2>商品与市场信息</h2>
        <div className="form-grid-two">
          <div className="form-field">
            <label>目标市场</label>
            <select
              value={market}
              onChange={(e) => setMarket(e.target.value)}
              className="input"
            >
              <option value="US">美国（US）</option>
              <option value="EU">欧洲（EU）</option>
              <option value="UK">英国（UK）</option>
              <option value="JP">日本（JP）</option>
            </select>
          </div>
          <div className="form-field">
            <label>投放平台</label>
            <div className="pill-group">
              <button
                type="button"
                className={
                  'pill ' + (platforms.includes('amazon') ? 'pill-active' : '')
                }
                onClick={() => togglePlatform('amazon')}
              >
                Amazon
              </button>
              <button
                type="button"
                className={
                  'pill ' + (platforms.includes('tiktok') ? 'pill-active' : '')
                }
                onClick={() => togglePlatform('tiktok')}
              >
                TikTok
              </button>
              <button
                type="button"
                className={
                  'pill ' +
                  (platforms.includes('independent_site') ? 'pill-active' : '')
                }
                onClick={() => togglePlatform('independent_site')}
              >
                独立站
              </button>
            </div>
          </div>
        </div>
      </div>

      <div className="form-section">
        <h2>商品中文信息（卖家可理解的表单）</h2>
        <div className="form-field">
          <label>商品名称（中文）</label>
          <input
            className="input"
            value={productName}
            onChange={(e) => setProductName(e.target.value)}
          />
        </div>
        <div className="form-grid-two">
          <div className="form-field">
            <label>面料 / 材质</label>
            <input
              className="input"
              value={materials}
              onChange={(e) => setMaterials(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>颜色（用顿号分隔）</label>
            <input
              className="input"
              value={colors}
              onChange={(e) => setColors(e.target.value)}
            />
          </div>
        </div>
        <div className="form-grid-two">
          <div className="form-field">
            <label>设计要点（用顿号分隔）</label>
            <input
              className="input"
              value={design}
              onChange={(e) => setDesign(e.target.value)}
              placeholder="收腰、侧开衩、立领盘扣"
            />
          </div>
          <div className="form-field">
            <label>使用场景（用顿号分隔）</label>
            <input
              className="input"
              value={scenes}
              onChange={(e) => setScenes(e.target.value)}
              placeholder="宴会、约会、拍照、婚礼宾客"
            />
          </div>
        </div>
        <div className="form-field">
          <label>中文卖点关键词（用顿号分隔）</label>
          <input
            className="input"
            value={sellingPoints}
            onChange={(e) => setSellingPoints(e.target.value)}
            placeholder="显瘦、气质、东方韵味"
          />
        </div>
        <div className="form-grid-two">
          <div className="form-field">
            <label>洗护说明</label>
            <input
              className="input"
              value={care}
              onChange={(e) => setCare(e.target.value)}
            />
          </div>
          <div className="form-field">
            <label>尺码（用顿号分隔）</label>
            <input
              className="input"
              value={sizes}
              onChange={(e) => setSizes(e.target.value)}
              placeholder="S、M、L、XL"
            />
          </div>
        </div>
      </div>

      <div className="form-section">
        <h2>品牌调性（用“人话”描述）</h2>
        <div className="form-field">
          <label>品牌调性（用顿号分隔）</label>
          <input
            className="input"
            value={brandTone}
            onChange={(e) => setBrandTone(e.target.value)}
            placeholder="优雅、现代东方、轻奢"
          />
          <p className="field-hint">
            例如：优雅、现代东方、轻奢、街头潮流、专业可靠……
          </p>
        </div>
      </div>

      <div className="form-actions">
        <button
          type="submit"
          className="btn-primary"
          disabled={submitting}
        >
          {submitting ? '生成中…' : '一键生成 Amazon 文案'}
        </button>
      </div>
    </form>
  );
}

function splitByComma(value: string): string[] {
  return value
    .split(/[，,]/)
    .map((v) => v.trim())
    .filter(Boolean);
}

