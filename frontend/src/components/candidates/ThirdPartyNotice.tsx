import { ApiOutlined, BulbOutlined } from '@ant-design/icons';
import styles from './ThirdPartyNotice.module.css';

const SOURCES = [
  { name: 'Boss 直聘', note: '国内主流招聘平台，对接中需企业授权' },
  { name: '智联招聘', note: '覆盖校园与社招两大场景' },
  { name: '猎聘',       note: '中高端人才库为主' },
];

export function ThirdPartyNotice() {
  return (
    <section className={styles.card}>
      <header className={styles.head}>
        <div className={styles.headLeft}>
          <div className={styles.icon}>
            <ApiOutlined />
          </div>
          <div>
            <h3 className={styles.title}>第三方招聘平台同步</h3>
            <p className={styles.desc}>
              <BulbOutlined style={{ marginRight: 4 }} />
              当前 Demo 版本仅做 UI 演示与流程联通，不接真实第三方平台。
              生产环境需完成企业授权与回调协议对接。
            </p>
          </div>
        </div>
        <span className={styles.tag}>Phase 7 · Mock</span>
      </header>
      <div className={styles.sources}>
        {SOURCES.map((s) => (
          <div key={s.name} className={styles.source}>
            <div className={styles.sourceName}>{s.name}</div>
            <div className={styles.sourceNote}>{s.note}</div>
          </div>
        ))}
      </div>
    </section>
  );
}
