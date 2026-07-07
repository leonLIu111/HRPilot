import { Drawer, Descriptions, Skeleton, Empty, Tag as AntdTag } from 'antd';
import {
  JobStatusLabel,
  JobStatusTone,
  RecruitTypeLabel,
  JobCategoryLabel,
} from '@/types/enums';
import { StatusTag } from '@/components/common/StatusTag';
import type { JobDetail } from '@/types/job';
import styles from './JobDetailDrawer.module.css';

const GROUP_LABEL: Record<string, string> = {
  SKILL: '技能',
  EXPERIENCE: '经验',
  GENERAL: '通用能力',
};

export interface JobDetailDrawerProps {
  open: boolean;
  loading?: boolean;
  detail: JobDetail | null;
  onClose: () => void;
}

export function JobDetailDrawer({ open, loading, detail, onClose }: JobDetailDrawerProps) {
  return (
    <Drawer
      title={detail?.title ?? '岗位详情'}
      placement="right"
      width={560}
      open={open}
      onClose={onClose}
      className={styles.drawer}
    >
      {loading || !detail ? (
        <Skeleton active paragraph={{ rows: 8 }} />
      ) : (
        <>
          <Descriptions
            column={1}
            size="small"
            labelStyle={{ color: 'var(--color-text-tertiary)', width: 100 }}
            contentStyle={{ color: 'var(--color-text-primary)', fontWeight: 500 }}
          >
            <Descriptions.Item label="招聘类型">
              {RecruitTypeLabel[detail.recruitmentType] ?? detail.recruitmentType}
            </Descriptions.Item>
            <Descriptions.Item label="岗位类别">
              {JobCategoryLabel[detail.jobCategory] ?? detail.jobCategory}
            </Descriptions.Item>
            <Descriptions.Item label="部门">{detail.department}</Descriptions.Item>
            <Descriptions.Item label="工作类型">{detail.workType}</Descriptions.Item>
            <Descriptions.Item label="工作地点">{detail.location}</Descriptions.Item>
            <Descriptions.Item label="状态">
              <StatusTag tone={JobStatusTone[detail.status] ?? 'neutral'}>
                {JobStatusLabel[detail.status] ?? detail.status}
              </StatusTag>
            </Descriptions.Item>
            <Descriptions.Item label="招聘人数">
              <span className="miaopin-numeric">{detail.headcount} 人</span>
            </Descriptions.Item>
            <Descriptions.Item label="薪酬">
              <span className="miaopin-numeric">{detail.salaryMin}-{detail.salaryMax}K</span>
            </Descriptions.Item>
            <Descriptions.Item label="开始日期">{detail.startDate}</Descriptions.Item>
          </Descriptions>

          <section className={styles.block}>
            <h4 className={styles.blockTitle}>岗位描述</h4>
            <p className={styles.text}>{detail.jobDescription || '—'}</p>
          </section>

          <section className={styles.block}>
            <h4 className={styles.blockTitle}>岗位要求</h4>
            <p className={styles.text}>{detail.jobRequirement || '—'}</p>
          </section>

          <section className={styles.block}>
            <h4 className={styles.blockTitle}>
              AI 标签 <span className={styles.blockHint}>· {detail.tags.length} 个</span>
            </h4>
            {detail.tags.length === 0 ? (
              <Empty description="暂无 AI 标签" image={Empty.PRESENTED_IMAGE_SIMPLE} />
            ) : (
              <div className={styles.tagGroups}>
                {(['SKILL', 'EXPERIENCE', 'GENERAL'] as const).map((g) => {
                  const items = detail.tags.filter((t) => t.groupType === g);
                  if (items.length === 0) return null;
                  return (
                    <div key={g} className={styles.tagGroup}>
                      <div className={styles.tagGroupLabel}>{GROUP_LABEL[g]}</div>
                      <div className={styles.tagList}>
                        {items.map((t) => (
                          <AntdTag
                            key={t.id}
                            style={{
                              background: 'var(--color-brand-50)',
                              color: 'var(--color-brand-700)',
                              border: 'none',
                              borderRadius: 999,
                              padding: '2px 12px',
                              fontWeight: 500,
                            }}
                          >
                            {t.tagName}
                          </AntdTag>
                        ))}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </>
      )}
    </Drawer>
  );
}
