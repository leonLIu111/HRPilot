import { Button } from 'antd';
import {
  ArrowRightOutlined,
  CalendarOutlined,
  FileSearchOutlined,
  UserAddOutlined,
} from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';

import { PageContainer } from '@/components/layout/PageContainer';
import { SoftCard } from '@/components/common/SoftCard';
import { SectionHeader } from '@/components/common/SectionHeader';
import styles from './HelpCenterPage.module.css';

const QUICK_START_STEPS = [
  {
    number: '01',
    icon: <UserAddOutlined />,
    title: '新建招聘岗位',
    description: '进入岗位管理，选择「新建岗位 → 手动创建」，补全岗位职责、任职要求和招聘人数。',
    action: '前往岗位管理',
    path: '/app/jobs',
  },
  {
    number: '02',
    icon: <FileSearchOutlined />,
    title: '导入并评估候选人',
    description: '在候选人管理中关联目标岗位并上传简历，让 AI 先完成基础匹配与信息提取。',
    action: '前往候选人管理',
    path: '/app/candidates',
  },
  {
    number: '03',
    icon: <CalendarOutlined />,
    title: '安排面试，沉淀人才资产',
    description: '为通过初筛的候选人安排面试；合适但暂不推进的人才可转入人才池持续跟进。',
    action: '前往面试管理',
    path: '/app/interviews',
  },
];

const FAQS = [
  {
    q: '怎样手动新增一个岗位？',
    a: '在岗位管理点击「新建岗位」，从下拉菜单选择「手动创建」，填写岗位信息后提交即可。',
  },
  {
    q: 'AI 评估会替代人工判断吗？',
    a: '不会。AI 用于提取简历信息、辅助匹配和生成建议，是否推进候选人仍由招聘负责人决定。',
  },
  {
    q: '如何切到 MySQL？',
    a: 'dev profile 改 application-dev.yml 的 url 与 dialect 即可，schema.sql 已 MySQL 兼容。',
  },
];

export function HelpCenterPage() {
  const navigate = useNavigate();

  return (
    <PageContainer
      title="帮助中心"
      description="快速上手 · 常见问题 · 设计语言说明"
    >
      <SectionHeader
        eyebrow="Onboarding"
        title="快速上手"
        description="3 分钟跑通从岗位到人才资产的一次招聘闭环。"
      />
      <SoftCard padding="lg">
        <div className={styles.quickStartLead}>
          <span className={styles.quickStartKicker}>从第一个岗位开始</span>
          <p>按下面三步操作，就能完成一次清晰、可追踪的招聘流程。</p>
        </div>
        <div className={styles.steps}>
          {QUICK_START_STEPS.map((step, index) => (
            <article className={styles.step} key={step.number}>
              <div className={styles.stepMarker} aria-hidden="true">
                <span>{step.number}</span>
                <div className={styles.stepIcon}>{step.icon}</div>
              </div>
              <div className={styles.stepContent}>
                <h3>{step.title}</h3>
                <p>{step.description}</p>
                <Button
                  type={index === 0 ? 'primary' : 'default'}
                  icon={<ArrowRightOutlined />}
                  iconPosition="end"
                  onClick={() => navigate(step.path)}
                >
                  {step.action}
                </Button>
              </div>
            </article>
          ))}
        </div>
      </SoftCard>

      <div className={styles.sectionGap} />

      <SectionHeader title="常见问题" />
      <div className={styles.faqList}>
        {FAQS.map((f, i) => (
          <SoftCard key={i} padding="md" hoverable>
            <h3 className={styles.faqQuestion}>{f.q}</h3>
            <p className={styles.faqAnswer}>{f.a}</p>
          </SoftCard>
        ))}
      </div>
    </PageContainer>
  );
}
