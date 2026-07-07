import { Input, Select, Button, Space } from 'antd';
import { SearchOutlined, ReloadOutlined } from '@ant-design/icons';
import { CandidateStatusOptions, AiGradeOptions } from '@/types/enums';
import type { CandidateQuery } from '@/types/candidate';
import styles from './CandidateFilter.module.css';

export interface CandidateFilterProps {
  value: CandidateQuery;
  onChange: (next: CandidateQuery) => void;
  onSearch: () => void;
  onReset: () => void;
}

export function CandidateFilter({ value, onChange, onSearch, onReset }: CandidateFilterProps) {
  return (
    <div className={styles.bar}>
      <Input
        allowClear
        prefix={<SearchOutlined style={{ color: 'var(--color-text-tertiary)' }} />}
        placeholder="姓名 / 联系方式"
        className={styles.keyword}
        value={value.keyword ?? ''}
        onChange={(e) => onChange({ ...value, keyword: e.target.value || undefined })}
        onPressEnter={onSearch}
      />
      <Select
        allowClear
        placeholder="面试状态"
        className={styles.select}
        options={CandidateStatusOptions}
        value={value.status}
        onChange={(v) => onChange({ ...value, status: v })}
      />
      <Select
        allowClear
        placeholder="AI 评估等级"
        className={styles.select}
        options={AiGradeOptions}
        value={value.evaluationGrade}
        onChange={(v) => onChange({ ...value, evaluationGrade: v })}
      />
      <Space size={8}>
        <Button type="primary" icon={<SearchOutlined />} onClick={onSearch}>
          查询
        </Button>
        <Button icon={<ReloadOutlined />} onClick={onReset}>
          重置
        </Button>
      </Space>
    </div>
  );
}
