import { useNavigate } from 'react-router-dom';
import { motion } from 'framer-motion';
import styles from './LandingPage.module.css';

const NAV_LINKS = [
  { label: '产品', href: '#product' },
  { label: '能力', href: '#capability' },
  { label: '客户', href: '#customers' },
  { label: '价格', href: '#pricing' },
];

const STATS = [
  { value: '60', suffix: 's', label: '端到端 demo', desc: '从创建岗位到入职回流的完整链路' },
  { value: '8',  suffix: '×', label: '评估效率', desc: 'AI 评估 + 雷达匹配度报告' },
  { value: '12', suffix: '',  label: '核心页面', desc: '覆盖招聘全流程的精致工作台' },
];

const FEATURES = [
  {
    title: 'AI 一键建岗',
    desc: '输入一段招聘需求，AI 自动抽取岗位标签、薪资范围、任职资格，生成可编辑的岗位表单。',
    icon: (
      <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
        <path d="M12 4V20M4 12H20" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
      </svg>
    ),
  },
  {
    title: '候选人评估报告',
    desc: '多维度雷达图、匹配优势、风险提示、面试建议，所有结论均可追溯、可解释。',
    icon: (
      <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
        <path d="M3 12L7 16L21 4" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round"/>
      </svg>
    ),
  },
  {
    title: '人才资产沉淀',
    desc: '面试与候选人数据自动回流到人才池，AI 等级、入库来源、简历版本一站式管理。',
    icon: (
      <svg width="22" height="22" viewBox="0 0 24 24" fill="none">
        <circle cx="9" cy="9" r="5" stroke="currentColor" strokeWidth="2"/>
        <path d="M14 14L20 20" stroke="currentColor" strokeWidth="2" strokeLinecap="round"/>
      </svg>
    ),
  },
];

export function LandingPage() {
  const navigate = useNavigate();

  return (
    <div className={styles.page}>
      {/* Atmosphere layers */}
      <div className={styles.atmosphere} />
      <div className={styles.gridPattern} />

      {/* Header */}
      <header className={styles.header}>
        <div className={styles.brand}>
          <div className={styles.brandMark}>
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
              <path d="M5 12L10 7L10 10L19 10L19 14L10 14L10 17L5 12Z" fill="#FFFFFF" />
            </svg>
          </div>
          <span className={styles.brandName}>AI 秒聘</span>
        </div>
        <nav className={styles.nav}>
          {NAV_LINKS.map((l) => (
            <a key={l.href} href={l.href} className={styles.navLink}>
              {l.label}
            </a>
          ))}
        </nav>
        <div className={styles.headerRight}>
          <button className={styles.langBtn}>中 / EN</button>
          <button className={styles.loginBtn} onClick={() => navigate('/login')}>登录</button>
        </div>
      </header>

      {/* Hero */}
      <main className={styles.hero}>
        <motion.div
          className={styles.heroInner}
          initial={{ opacity: 0, y: 16 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.6, ease: [0.16, 1, 0.3, 1] }}
        >
          <div className={styles.eyebrow}>
            <span className={styles.eyebrowDot} />
            Recruit OS · v1.1
          </div>

          <h1 className={styles.display}>
            AI{' '}
            <span className={styles.displayGradient}>秒聘</span>
          </h1>

          <p className={styles.subtitle}>
            让招聘流程从「人工筛选」变成「AI 辅助推进」
          </p>

          <div className={styles.ctaRow}>
            <button
              className={styles.ctaPrimary}
              onClick={() => navigate('/login')}
            >
              开启秒聘
              <svg width="14" height="14" viewBox="0 0 16 16" fill="none">
                <path d="M3 8H13M13 8L8.5 3.5M13 8L8.5 12.5" stroke="currentColor" strokeWidth="1.6" strokeLinecap="round" strokeLinejoin="round" />
              </svg>
            </button>
            <button className={styles.ctaGhost}>查看演示</button>
          </div>

          <p className={styles.heroFooter}>
            无需信用卡 · 30 秒进入后台 · 数据可一键清空
          </p>
        </motion.div>
      </main>

      {/* Stats band */}
      <motion.section
        className={styles.stats}
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.6, delay: 0.15, ease: [0.16, 1, 0.3, 1] }}
      >
        {STATS.map((s) => (
          <div key={s.label} className={styles.statCell}>
            <div className={styles.statValue}>
              {s.value}
              {s.suffix && <span className={styles.statValueSuffix}>{s.suffix}</span>}
            </div>
            <div className={styles.statLabel}>{s.label}</div>
            <div className={styles.statDesc}>{s.desc}</div>
          </div>
        ))}
      </motion.section>

      {/* Features */}
      <motion.section
        className={styles.features}
        initial={{ opacity: 0, y: 16 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.6, delay: 0.3, ease: [0.16, 1, 0.3, 1] }}
      >
        {FEATURES.map((f) => (
          <div key={f.title} className={styles.featureCard}>
            <div className={styles.featureIcon}>{f.icon}</div>
            <div className={styles.featureTitle}>{f.title}</div>
            <div className={styles.featureDesc}>{f.desc}</div>
          </div>
        ))}
      </motion.section>

      <footer className={styles.footer}>
        <span>© 2026 PowerOnLabs · AI 秒聘</span>
        <span className={styles.footerDot}>·</span>
        <span>v1.1 · 单体全栈 MVP · 演示数据由 H2 持久化</span>
      </footer>
    </div>
  );
}
