import { PageContainer } from '@/components/layout/PageContainer';
import { SoftCard } from '@/components/common/SoftCard';
import { SectionHeader } from '@/components/common/SectionHeader';
import { EmptyState } from '@/components/common/EmptyState';

const FAQS = [
  {
    q: '如何切换真实 AI 模型？',
    a: '替换 AiService 实现，保留 4 个方法签名（analyzeJobDescription / generateTags / fillJobForm / evaluateCandidate）。',
  },
  {
    q: 'Dashboard 数据为什么没动？',
    a: '本阶段 Phase 3 仅占位。Phase 4 会从 /api/v1/dashboard/* 真实拉数，路径与字段已锁定。',
  },
  {
    q: '如何切到 MySQL？',
    a: 'dev profile 改 application-dev.yml 的 url 与 dialect 即可，schema.sql 已 MySQL 兼容。',
  },
];

export function HelpCenterPage() {
  return (
    <PageContainer
      title="帮助中心"
      description="快速上手 · 常见问题 · 设计语言说明"
    >
      <SectionHeader
        eyebrow="Onboarding"
        title="快速上手"
        description="3 分钟了解 AI 秒聘的产品边界与设计语言。"
      />
      <SoftCard padding="md">
        <EmptyState
          variant="document"
          title="新手引导文档占位"
          description="Phase 11 精修时填充：上传 logo / 视频教程 / 交互式 walkthrough"
        />
      </SoftCard>

      <div style={{ height: 24 }} />

      <SectionHeader title="常见问题" />
      <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        {FAQS.map((f, i) => (
          <SoftCard key={i} padding="md" hoverable>
            <div style={{ fontFamily: 'var(--font-display)', fontWeight: 600, fontSize: 15, color: 'var(--color-text-primary)', marginBottom: 6 }}>
              {f.q}
            </div>
            <div style={{ color: 'var(--color-text-secondary)', fontSize: 14, lineHeight: 1.6 }}>
              {f.a}
            </div>
          </SoftCard>
        ))}
      </div>
    </PageContainer>
  );
}
