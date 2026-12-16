import React, { useState } from 'react';

type Period = 'THIS_MONTH' | 'LAST_3_MONTHS' | 'THIS_YEAR' | 'ALL_TIME';

const PERIOD_LABELS: { id: Period; label: string }[] = [
  { id: 'THIS_MONTH', label: 'Ovaj mjesec' },
  { id: 'LAST_3_MONTHS', label: 'Zadnja 3 mjeseca' },
  { id: 'THIS_YEAR', label: 'Ova godina' },
  { id: 'ALL_TIME', label: 'Sve vrijeme' },
];

const WIREFRAME_MONTHS: { label: string; heightPx: number }[] = [
  { label: 'Jan', heightPx: 54 },
  { label: 'Feb', heightPx: 78 },
  { label: 'Mar', heightPx: 64 },
  { label: 'Apr', heightPx: 92 },
  { label: 'Maj', heightPx: 70 },
  { label: 'Jun', heightPx: 106 },
];

const EXAM_CATEGORIES: { name: string; dotColor: string }[] = [
  { name: 'Teorija (Testovi)', dotColor: '#4f46e5' },
  { name: 'Prva pomoć', dotColor: '#059669' },
  { name: 'Vožnja (Praktični dio)', dotColor: '#64748b' },
];

const PAYMENT_CHANNELS: { label: string; pillClass: string }[] = [
  { label: 'Gotovina', pillClass: 'method-pill method-pill-cash' },
  { label: 'Žiralno', pillClass: 'method-pill method-pill-bank' },
  { label: 'Kartica', pillClass: 'method-pill method-pill-card' },
];

export const StatisticsPage: React.FC = () => {
  // UI-only aktivno stanje period pill dugmadi (bez kalkulacija ili vezanja na bazu)
  const [period, setPeriod] = useState<Period>('ALL_TIME');

  return (
    <div className="payments-body exec-stats-page">
      {/* ROW 1: HERO BANNER SA AMBIJENTALNOM ANIMACIJOM + UI-ONLY FILTER PERIODA */}
      <div className="hero-banner exec-stagger-0" style={{ flexWrap: 'wrap' }}>
        <div className="hero-ambient-shimmer" />
        <div className="hero-decor-1" />
        <div className="hero-decor-2" />
        <div className="hero-decor-3" />
        <div className="hero-icon-emblem">
          <svg width="21" height="21" viewBox="0 0 24 24" fill="none" stroke="white" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
            <line x1="18" y1="20" x2="18" y2="10" />
            <line x1="12" y1="20" x2="12" y2="4" />
            <line x1="6" y1="20" x2="6" y2="14" />
          </svg>
        </div>
        <div>
          <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
            <h2 className="hero-title">Statistika i analitika</h2>
            <span className="hero-role-chip">ADMIN</span>
          </div>
          <p className="hero-subtitle">
            Pregled ključnih pokazatelja poslovanja, prolaznosti i finansijske strukture
          </p>
        </div>
        <div style={{ flex: 1 }} />
        <div className="period-pills-bar" role="group" aria-label="Period prikaza">
          {PERIOD_LABELS.map((p) => (
            <button
              key={p.id}
              type="button"
              aria-pressed={period === p.id}
              className={`period-pill-btn ${period === p.id ? 'period-pill-btn-active' : ''}`}
              onClick={() => setPeriod(p.id)}
            >
              {p.label}
            </button>
          ))}
        </div>
      </div>

      {/* ROW 2: 4 ČISTE EXECUTIVE ELEVATED KPI KARTICE */}
      <div className="kpi-grid-4 exec-bento-grid-gap">
        <div className="exec-kpi-card exec-accent-indigo exec-stagger-1">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">UKUPNA ZARADA</span>
            <div className="exec-kpi-icon-well exec-well-indigo">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <path d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8V7m0 1v8m0 0v1" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">0,00 KM</div>
          <div className="exec-kpi-footer">
            <span className="exec-neutral-pill">—</span>
            <span className="exec-meta-text">Čeka podatke o uplatama</span>
          </div>
        </div>

        <div className="exec-kpi-card exec-accent-slate exec-stagger-2">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">AKTIVNI KANDIDATI</span>
            <div className="exec-kpi-icon-well exec-well-slate">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">0</div>
          <div className="exec-kpi-footer">
            <span className="exec-neutral-pill">0 ukupno</span>
            <span className="exec-meta-text">Nema učitanih kandidata</span>
          </div>
        </div>

        <div className="exec-kpi-card exec-accent-indigo exec-stagger-3">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">ODRŽANI ČASOVI</span>
            <div className="exec-kpi-icon-well exec-well-indigo">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                <path d="M12 8v4l3 3m6-3a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">0</div>
          <div className="exec-kpi-footer">
            <span className="exec-neutral-pill">—</span>
            <span className="exec-meta-text">0 teorija · 0 vožnja</span>
          </div>
        </div>

        <div className="exec-kpi-card exec-accent-emerald exec-stagger-4">
          <div className="exec-kpi-top">
            <span className="exec-kpi-overline">PROLAZNOST ISPITA</span>
            <div className="exec-kpi-icon-well exec-well-emerald">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
              </svg>
            </div>
          </div>
          <div className="exec-kpi-value">0,0%</div>
          <div className="exec-kpi-footer">
            <span className="exec-neutral-pill">0 položeno</span>
            <span className="exec-meta-text">od 0 ocijenjenih ispita</span>
          </div>
        </div>
      </div>

      {/* ROW 3: 60% / 40% BENTO CHARTS WIREFRAME */}
      <div className="bento-charts-row">
        <div className="bento-card exec-stagger-5">
          <div className="bento-card-header-strip">
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <div className="card-badge-icon card-badge-indigo">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M3 3v18h18M7 16v-5M12 16V7M17 16v-8" />
                </svg>
              </div>
              <div>
                <h3 className="panel-title">Mjesečni pregled prihoda (KM)</h3>
                <span className="panel-subtitle">Vizuelni raspored naplate po mjesecima</span>
              </div>
            </div>
            <span className="header-chip">0,00 KM</span>
          </div>

          <div className="wireframe-chart-surface">
            <div className="wireframe-grid-overlay">
              <div className="wireframe-grid-rule" />
              <div className="wireframe-grid-rule" />
              <div className="wireframe-grid-rule" />
              <div className="wireframe-grid-rule" />
            </div>
            <div className="wireframe-bars-grid">
              {WIREFRAME_MONTHS.map((m) => (
                <div key={m.label} className="wireframe-bar-col">
                  <div className="wireframe-bar-slot" style={{ height: m.heightPx }} />
                  <span className="wireframe-axis-tick exec-mono">{m.label}</span>
                </div>
              ))}
            </div>
            <span className="wireframe-empty-badge">Prikaz spreman za povezivanje sa podacima</span>
          </div>
        </div>

        <div className="bento-card exec-stagger-6">
          <div className="bento-card-header-strip">
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <div className="card-badge-icon card-badge-emerald">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z" />
                </svg>
              </div>
              <div>
                <h3 className="panel-title">Prolaznost po tipu ispita</h3>
                <span className="panel-subtitle">Struktura ishoda po kategoriji testa</span>
              </div>
            </div>
            <span className="header-chip">0 ocijenjenih</span>
          </div>

          <div style={{ display: 'flex', alignItems: 'center', justifyContent: 'center', flex: 1, padding: '8px 0' }}>
            <div className="donut-circle-box" style={{ width: 132, height: 132 }}>
              <svg width="132" height="132" viewBox="0 0 132 132">
                <circle cx="66" cy="66" r="46" fill="none" stroke="#e2e8f0" strokeWidth="16" />
              </svg>
              <div className="donut-center">
                <span className="donut-value exec-mono">0%</span>
                <span className="donut-caption">Prolaznost</span>
              </div>
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 6 }}>
            {EXAM_CATEGORIES.map((cat) => (
              <div key={cat.name} className="pie-legend-row">
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <span style={{ width: 9, height: 9, borderRadius: 999, background: cat.dotColor, display: 'inline-block' }} />
                  <span style={{ fontWeight: 700, color: '#0f172a', fontSize: 11 }}>{cat.name}</span>
                </div>
                <span className="exec-mono" style={{ fontSize: 11, fontWeight: 700, color: '#64748b' }}>
                  0 / 0 (—)
                </span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* ROW 4: 50% / 50% STRUCTURAL INSTRUCTOR & FINANCIAL WIREFRAME */}
      <div className="bento-bottom-row">
        <div className="bento-card">
          <div className="bento-card-header-strip">
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <div className="card-badge-icon card-badge-indigo">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M17 20h5v-2a3 3 0 00-5.356-1.857M17 20H7m10 0v-2c0-.656-.126-1.283-.356-1.857M7 20H2v-2a3 3 0 015.356-1.857M7 20v-2c0-.656.126-1.283.356-1.857m0 0a5.002 5.002 0 019.288 0M15 7a3 3 0 11-6 0 3 3 0 016 0z" />
                </svg>
              </div>
              <div>
                <h3 className="panel-title">Pregled po instruktorima</h3>
                <span className="panel-subtitle">Struktura prikaza kandidata, časova i prolaznosti</span>
              </div>
            </div>
            <span className="header-chip">0 instruktora</span>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 9 }}>
            {[1, 2, 3].map((slot) => (
              <div key={slot} className="instructor-bento-row">
                <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
                  <div className="avatar-circle avatar-wireframe">—</div>
                  <div style={{ flex: 1 }}>
                    <div className="cell-name" style={{ color: '#0f172a' }}>Slot instruktora #{slot}</div>
                    <div className="cell-muted">0 aktivnih kandidata · 0 održanih časova</div>
                  </div>
                  <span className="instructor-rate-pill">— %</span>
                </div>
                <div className="stat-progress-track">
                  <div className="stat-progress-fill" style={{ width: '0%' }} />
                </div>
              </div>
            ))}
          </div>
        </div>

        <div className="bento-card">
          <div className="bento-card-header-strip">
            <div style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <div className="card-badge-icon card-badge-slate">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2.1" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M12 8c-1.657 0-3 .895-3 2s1.343 2 3 2 3 .895 3 2-1.343 2-3 2m0-8V7m0 1v8m0 0v1" />
                </svg>
              </div>
              <div>
                <h3 className="panel-title">Finansijska struktura prihoda</h3>
                <span className="panel-subtitle">Pregled ukupne zarade i kanala naplate</span>
              </div>
            </div>
            <span className="header-chip">0,0% naplaćeno</span>
          </div>

          <div className="tuition-hero-box">
            <div className="tuition-metrics-grid">
              <div>
                <div className="tuition-metric-label">UKUPNA ZARADA</div>
                <div className="tuition-metric-value">0,00 KM</div>
              </div>
              <div>
                <div className="tuition-metric-label">NAPLAĆENO</div>
                <div className="tuition-metric-collected">0,00 KM</div>
              </div>
              <div>
                <div className="tuition-metric-label">PREOSTALO</div>
                <div className="tuition-metric-muted">0,00 KM</div>
              </div>
            </div>
            <div className="stat-progress-track">
              <div className="stat-progress-fill" style={{ width: '0%' }} />
            </div>
          </div>

          <div style={{ display: 'flex', flexDirection: 'column', gap: 8 }}>
            {PAYMENT_CHANNELS.map((ch) => (
              <div key={ch.label} className="method-breakdown-row">
                <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
                  <span className={ch.pillClass}>{ch.label}</span>
                  <span className="cell-muted">0 uplata</span>
                  <div style={{ flex: 1 }} />
                  <span className="exec-mono" style={{ fontSize: 12, fontWeight: 700, color: '#0f172a' }}>
                    0,00 KM
                  </span>
                </div>
                <div className="stat-progress-track">
                  <div className="stat-progress-fill" style={{ width: '0%' }} />
                </div>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
};
