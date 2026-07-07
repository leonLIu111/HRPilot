import { useState } from 'react';
import { Input, Button, Alert } from 'antd';
import { ThunderboltOutlined } from '@ant-design/icons';
import styles from './AiRequirementInput.module.css';

const SAMPLES = [
  { label: 'HRBP', text: '我需要招聘一个 HRBP，负责员工关系、组织发展和业务部门沟通，5 年以上经验。' },
  { label: 'Java 后端', text: '招一个 Java 后端工程师，要求熟悉 Spring Boot、MySQL、Redis，3-5 年经验。' },
  { label: '产品经理', text: '需要一个产品经理负责 B 端 SaaS 产品，懂需求调研和原型设计，3 年以上。' },
  { label: 'UI 设计师', text: '招 UI 设计师，熟练使用 Figma，有 B 端设计系统经验，3 年以上。' },
];

export interface AiRequirementInputProps {
  value: string;
  onChange: (v: string) => void;
  onSubmit: () => void;
  loading?: boolean;
}

export function AiRequirementInput({ value, onChange, onSubmit, loading }: AiRequirementInputProps) {
  const [count, setCount] = useState(0);
  const tooShort = value.trim().length > 0 && value.trim().length < 10;

  return (
    <div className={styles.wrap}>
      <div className={styles.heading}>
        <ThunderboltOutlined className={styles.icon} />
        <span>用一段自然语言描述你要招的人</span>
      </div>

      <Input.TextArea
        value={value}
        onChange={(e) => { onChange(e.target.value); setCount(e.target.value.length); }}
        placeholder="例：我需要一个 HRBP，负责员工关系、组织发展和业务部门沟通，5 年以上经验，本科及以上学历。"
        autoSize={{ minRows: 5, maxRows: 10 }}
        maxLength={1000}
        showCount
        className={styles.textarea}
      />

      {tooShort && (
        <Alert
          type="info"
          showIcon
          className={styles.tip}
          message="信息较少，AI 结果可能不稳定，建议补充更多上下文"
        />
      )}

      <div className={styles.samples}>
        <span className={styles.samplesLabel}>试试：</span>
        {SAMPLES.map((s) => (
          <button
            key={s.label}
            type="button"
            className={styles.chip}
            onClick={() => onChange(s.text)}
          >
            {s.label}
          </button>
        ))}
      </div>

      <div className={styles.footer}>
        <Button
          type="primary"
          size="large"
          icon={<ThunderboltOutlined />}
          disabled={value.trim().length === 0}
          loading={loading}
          onClick={onSubmit}
        >
          开始 AI 分析
        </Button>
        <span className={styles.hint}>{count} / 1000 字</span>
      </div>
    </div>
  );
}
