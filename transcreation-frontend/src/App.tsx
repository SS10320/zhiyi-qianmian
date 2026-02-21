import { useState } from 'react';
import { TranscreationForm } from './components/TranscreationForm';
import { PreviewPanel } from './components/PreviewPanel';

export interface TranscreationResult {
  battlefield: any;
  brand_style_profile: any;
  amazon_listing: {
    title: string;
    bullet_points: string[];
    description: string;
  };
  variant_emotional?: any;
  tiktok_variant?: any;
  landing_page_variant?: any;
  compliance_check?: any;
  progress_motivation?: any[];
}

export function App() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [result, setResult] = useState<TranscreationResult | null>(null);

  async function handleSubmit(payload: any) {
    setLoading(true);
    setError(null);
    try {
      const resp = await fetch('http://localhost:4000/v1/transcreate', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload),
      });
      if (!resp.ok) {
        throw new Error(`HTTP ${resp.status}`);
      }
      const data = await resp.json();
      if (data.code !== 200) {
        throw new Error(data.message || '接口返回异常');
      }
      setResult(data.data);
    } catch (e: any) {
      setError(e.message || '请求失败');
      setResult(null);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="app-root">
      <header className="app-header">
        <div className="app-logo-circle" />
        <div>
          <h1>跨境智能文化转译引擎 · 控制台</h1>
          <p>面向中国中小卖家的 Amazon US 高级文案助手</p>
        </div>
      </header>

      <main className="app-main">
        <section className="app-panel app-panel-left">
          <TranscreationForm onSubmit={handleSubmit} submitting={loading} />
        </section>
        <section className="app-panel app-panel-right">
          <PreviewPanel loading={loading} error={error} result={result} />
        </section>
      </main>
    </div>
  );
}

