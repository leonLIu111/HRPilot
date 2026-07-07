/**
 * JobAiCreatePage · AI 三步创建岗位
 *
 * Step 0：自然语言需求 → POST /api/v1/ai/jobs/analyze-description
 * Step 1：勾选/新增标签 → POST /api/v1/ai/jobs/fill-form
 * Step 2：编辑 AI 草稿表单 → POST /api/v1/jobs（复用 Phase 5 真实保存接口）
 *
 * 三步状态机：单向 + 允许回到已访问步；保存成功跳转 /app/jobs 并能立即看到。
 */

import { useMemo, useState } from 'react';
import { Button, Form, Input, InputNumber, Select, App as AntApp, Skeleton, message } from 'antd';
import { ArrowLeftOutlined, ArrowRightOutlined, ThunderboltOutlined, CheckCircleOutlined } from '@ant-design/icons';
import { useNavigate } from 'react-router-dom';
import { useMutation, useQueryClient } from '@tanstack/react-query';

import { PageContainer } from '@/components/layout/PageContainer';
import { AiThinkingIndicator } from '@/components/ai/AiThinkingIndicator';
import { AiStepperNav } from '@/components/jobs/AiStepperNav';
import { AiRequirementInput } from '@/components/jobs/AiRequirementInput';
import { AiTagSelector } from '@/components/jobs/AiTagSelector';

import { aiApi } from '@/api/aiApi';
import { jobApi } from '@/api/jobApi';
import {
  JobCategoryOptions,
  JobStatusOptions,
  RecruitTypeOptions,
} from '@/types/enums';
import type {
  AiJobTagPayload,
  AiStep,
  AiTag,
  AnalyzeDescriptionResp,
  FillFormResp,
} from '@/types/ai';
import type { JobCreatePayload } from '@/types/job';

import styles from './JobAiCreatePage.module.css';

interface Step3Form {
  title: string;
  recruitmentType: string;
  jobCategory: string;
  status: string;
  department: string;
  headcount: number;
  salaryMin: number;
  salaryMax: number;
  jobDescription: string;
  jobRequirement: string;
}

function key(t: { type: string; name: string }) {
  return `${t.type}|${t.name}`;
}

export function JobAiCreatePage() {
  const navigate = useNavigate();
  const qc = useQueryClient();

  /* ---------- 状态 ---------- */
  const [step, setStep] = useState<AiStep>(0);
  const [visited, setVisited] = useState<AiStep[]>([0]);

  const [requirementText, setRequirementText] = useState('');

  const [analyzeResp, setAnalyzeResp] = useState<AnalyzeDescriptionResp | null>(null);
  const [selectedKeys, setSelectedKeys] = useState<Set<string>>(new Set());
  const [customTags, setCustomTags] = useState<Array<{ type: AiTag['type']; name: string }>>([]);

  const [draft, setDraft] = useState<FillFormResp | null>(null);
  const [form] = Form.useForm<Step3Form>();

  /* ---------- mutations ---------- */
  const analyzeMut = useMutation({
    mutationFn: () => aiApi.analyzeDescription({ requirementText }),
    onSuccess: (resp) => {
      setAnalyzeResp(resp);
      // 默认全选所有 AI 标签
      setSelectedKeys(new Set(resp.tags.map(key)));
      setStep(1);
      setVisited((v) => (v.includes(1) ? v : [...v, 1]));
    },
  });

  const fillMut = useMutation({
    mutationFn: (selectedTags: AiTag[]) =>
      aiApi.fillForm({ requirementText, selectedTags }),
    onSuccess: (resp) => {
      setDraft(resp);
      form.setFieldsValue({
        title: resp.suggestedTitle,
        recruitmentType: resp.recruitmentType,
        jobCategory: resp.jobCategory,
        status: resp.defaultStatus,
        department: resp.department,
        headcount: resp.headcount,
        salaryMin: resp.salaryMin,
        salaryMax: resp.salaryMax,
        jobDescription: resp.jobDescription,
        jobRequirement: resp.jobRequirement,
      });
      setStep(2);
      setVisited((v) => (v.includes(2) ? v : [...v, 2]));
    },
  });

  const createMut = useMutation({
    mutationFn: (payload: JobCreatePayload) => jobApi.create(payload),
    onSuccess: (job) => {
      message.success(`岗位「${job.title}」已创建`);
      qc.invalidateQueries({ queryKey: ['jobs', 'list'] });
      navigate('/app/jobs');
    },
  });

  /* ---------- handlers ---------- */
  const onAnalyze = () => analyzeMut.mutate();
  const onToggleTag = (k: string) => {
    setSelectedKeys((prev) => {
      const next = new Set(prev);
      if (next.has(k)) next.delete(k);
      else next.add(k);
      return next;
    });
  };
  const onAddCustom = (type: AiTag['type'], name: string) => {
    const trimmed = name.trim();
    if (!trimmed) return;
    const dup = customTags.some((c) => c.type === type && c.name === trimmed);
    if (dup) return;
    setCustomTags((prev) => [...prev, { type, name: trimmed }]);
    setSelectedKeys((prev) => new Set(prev).add(`CUSTOM|${type}|${trimmed}`));
  };
  const onRemoveCustom = (type: AiTag['type'], name: string) => {
    setCustomTags((prev) => prev.filter((c) => !(c.type === type && c.name === name)));
    setSelectedKeys((prev) => {
      const next = new Set(prev);
      next.delete(`CUSTOM|${type}|${name}`);
      return next;
    });
  };

  const onFill = () => {
    const selected: AiTag[] = [];
    if (analyzeResp) {
      for (const t of analyzeResp.tags) {
        if (selectedKeys.has(key(t))) selected.push(t);
      }
    }
    for (const c of customTags) {
      if (selectedKeys.has(`CUSTOM|${c.type}|${c.name}`)) {
        selected.push({ type: c.type, name: c.name, confidence: 1 });
      }
    }
    if (selected.length === 0) {
      message.warning('至少选择 1 个标签');
      return;
    }
    fillMut.mutate(selected);
  };

  const onSubmit = async () => {
    let values: Step3Form;
    try {
      values = await form.validateFields();
    } catch {
      return;
    }
    if (values.salaryMin > values.salaryMax) {
      message.error('salaryMin 必须 ≤ salaryMax');
      return;
    }

    // 合并 AI 标签 + 自定义标签（提交用 backend JobAiTagReq 格式）
    const tagPayload: AiJobTagPayload[] = [];
    if (analyzeResp) {
      for (const t of analyzeResp.tags) {
        if (selectedKeys.has(key(t))) {
          tagPayload.push({
            groupType: t.type,
            tagName: t.name,
            source: 'AI',
            confidence: t.confidence,
          });
        }
      }
    }
    for (const c of customTags) {
      if (selectedKeys.has(`CUSTOM|${c.type}|${c.name}`)) {
        tagPayload.push({ groupType: c.type, tagName: c.name, source: 'CUSTOM' });
      }
    }

    createMut.mutate({
      title: values.title,
      recruitmentType: values.recruitmentType,
      jobCategory: values.jobCategory,
      status: values.status,
      department: values.department,
      headcount: values.headcount,
      salaryMin: values.salaryMin,
      salaryMax: values.salaryMax,
      jobDescription: values.jobDescription,
      jobRequirement: values.jobRequirement,
      tags: tagPayload,
    });
  };

  const summaryCount = useMemo(() => {
    let n = 0;
    if (analyzeResp) {
      for (const t of analyzeResp.tags) if (selectedKeys.has(key(t))) n++;
    }
    for (const c of customTags) if (selectedKeys.has(`CUSTOM|${c.type}|${c.name}`)) n++;
    return n;
  }, [analyzeResp, selectedKeys, customTags]);

  return (
    <PageContainer
      title="AI 创建岗位"
      description="自然语言招聘需求 → AI 标签 → 岗位结构化表单 → 保存到岗位库"
      extra={
        <Button onClick={() => navigate('/app/jobs')} icon={<ArrowLeftOutlined />}>
          返回岗位列表
        </Button>
      }
    >
      <AiStepperNav current={step} visited={visited} onJump={(s) => setStep(s)} />

      <div className={styles.body}>
        {/* ===== Step 0：需求描述 ===== */}
        {step === 0 && (
          <AiRequirementInput
            value={requirementText}
            onChange={setRequirementText}
            onSubmit={onAnalyze}
            loading={analyzeMut.isPending}
          />
        )}

        {step === 0 && analyzeMut.isPending && (
          <AiThinkingIndicator
            message="AI 正在解析你的需求"
            steps={[
              '正在解析自然语言…',
              '正在推理标签维度…',
              '正在生成结构化字段…',
            ]}
          />
        )}

        {/* ===== Step 1：AI 标签选择 ===== */}
        {step === 1 && (
          <>
            {analyzeMut.isPending ? (
              <Skeleton active paragraph={{ rows: 6 }} />
            ) : analyzeResp ? (
              <>
                <div className={styles.banner}>
                  <div className={styles.bannerLeft}>
                    <div className={styles.bannerTitle}>
                      <ThunderboltOutlined style={{ color: 'var(--color-brand-500)' }} />
                      <span>AI 建议 · {analyzeResp.suggestedTitle}</span>
                    </div>
                    <div className={styles.bannerDesc}>
                      分类 <code>{analyzeResp.jobCategory}</code> · 招聘类型 <code>{analyzeResp.recruitmentType}</code> · 综合置信度{' '}
                      <strong>{Math.round(analyzeResp.confidence * 100)}%</strong>
                    </div>
                  </div>
                </div>

                <AiTagSelector
                  tags={analyzeResp.tags}
                  selectedKeys={selectedKeys}
                  onToggle={onToggleTag}
                  customTags={customTags}
                  onAddCustom={onAddCustom}
                  onRemoveCustom={onRemoveCustom}
                />

                <div className={styles.actionBar}>
                  <Button icon={<ArrowLeftOutlined />} onClick={() => setStep(0)}>
                    上一步
                  </Button>
                  <div className={styles.actionBarRight}>
                    <span className={styles.actionHint}>
                      已选 <strong>{summaryCount}</strong> 个标签
                    </span>
                    <Button
                      type="primary"
                      icon={<ArrowRightOutlined />}
                      disabled={summaryCount === 0}
                      loading={fillMut.isPending}
                      onClick={onFill}
                    >
                      下一步：生成岗位草稿
                    </Button>
                  </div>
                </div>
              </>
            ) : (
              <div className={styles.empty}>
                <Button type="primary" onClick={() => setStep(0)} icon={<ArrowLeftOutlined />}>
                  回到上一步
                </Button>
              </div>
            )}

            {fillMut.isPending && (
              <AiThinkingIndicator
                message="AI 正在填充岗位草稿"
                steps={[
                  '整合选中标签…',
                  '推演薪资与部门…',
                  '生成 JD 文本…',
                ]}
              />
            )}
          </>
        )}

        {/* ===== Step 2：表单确认 + 保存 ===== */}
        {step === 2 && (
          <>
            {fillMut.isPending || !draft ? (
              <Skeleton active paragraph={{ rows: 8 }} />
            ) : (
              <Form<Step3Form> form={form} layout="vertical" className={styles.form}>
                <section className={styles.formSection}>
                  <header className={styles.formSectionHead}>
                    <CheckCircleOutlined style={{ color: 'var(--color-brand-500)' }} />
                    <span>基本信息</span>
                  </header>
                  <div className={styles.row}>
                    <Form.Item label="岗位名称" name="title" rules={[{ required: true, message: '请输入岗位名称' }]} className={styles.flex2}>
                      <Input maxLength={100} />
                    </Form.Item>
                    <Form.Item label="部门" name="department" rules={[{ required: true, message: '请输入部门' }]} className={styles.flex1}>
                      <Input maxLength={100} />
                    </Form.Item>
                  </div>
                  <div className={styles.row}>
                    <Form.Item label="招聘类型" name="recruitmentType" rules={[{ required: true }]}>
                      <Select options={RecruitTypeOptions} />
                    </Form.Item>
                    <Form.Item label="岗位类别" name="jobCategory" rules={[{ required: true }]}>
                      <Select options={JobCategoryOptions} />
                    </Form.Item>
                    <Form.Item label="初始状态" name="status" rules={[{ required: true }]}>
                      <Select options={JobStatusOptions} />
                    </Form.Item>
                  </div>
                  <div className={styles.row}>
                    <Form.Item label="招聘人数" name="headcount" rules={[{ required: true }]}>
                      <InputNumber min={1} max={999} style={{ width: '100%' }} />
                    </Form.Item>
                    <Form.Item label="薪资下限 (K)" name="salaryMin" rules={[{ required: true }]}>
                      <InputNumber min={0} max={9999} style={{ width: '100%' }} />
                    </Form.Item>
                    <Form.Item label="薪资上限 (K)" name="salaryMax" rules={[{ required: true }]}>
                      <InputNumber min={0} max={9999} style={{ width: '100%' }} />
                    </Form.Item>
                  </div>
                </section>

                <section className={styles.formSection}>
                  <header className={styles.formSectionHead}>
                    <CheckCircleOutlined style={{ color: 'var(--color-brand-500)' }} />
                    <span>岗位描述 & 要求</span>
                  </header>
                  <Form.Item label="岗位职责" name="jobDescription" rules={[{ required: true }]}>
                    <Input.TextArea rows={5} maxLength={2000} showCount />
                  </Form.Item>
                  <Form.Item label="任职资格" name="jobRequirement" rules={[{ required: true }]}>
                    <Input.TextArea rows={5} maxLength={2000} showCount />
                  </Form.Item>
                </section>

                <section className={styles.formSection}>
                  <header className={styles.formSectionHead}>
                    <CheckCircleOutlined style={{ color: 'var(--color-brand-500)' }} />
                    <span>AI 标签 · 已选 {summaryCount} 个</span>
                  </header>
                  <div className={styles.tagSummary}>
                    {(['SKILL', 'EXPERIENCE', 'GENERAL'] as const).map((g) => {
                      const ai = (analyzeResp?.tags ?? []).filter((t) => t.type === g && selectedKeys.has(key(t)));
                      const custom = customTags.filter((c) => c.type === g && selectedKeys.has(`CUSTOM|${g}|${c.name}`));
                      if (ai.length + custom.length === 0) return null;
                      return (
                        <div key={g} className={styles.tagSummaryGroup}>
                          <div className={styles.tagSummaryLabel}>
                            {g === 'SKILL' ? '技能维度' : g === 'EXPERIENCE' ? '经验维度' : '通用能力'}
                          </div>
                          <div className={styles.tagSummaryList}>
                            {[...ai, ...custom.map((c) => ({ type: g, name: c.name, confidence: 1 }))].map((t) => (
                              <span key={t.name} className={styles.tagSummaryTag}>{t.name}</span>
                            ))}
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </section>

                <div className={styles.actionBar}>
                  <Button icon={<ArrowLeftOutlined />} onClick={() => setStep(1)}>
                    上一步
                  </Button>
                  <div className={styles.actionBarRight}>
                    <Button onClick={() => navigate('/app/jobs')}>取消</Button>
                    <Button
                      type="primary"
                      icon={<CheckCircleOutlined />}
                      loading={createMut.isPending}
                      onClick={onSubmit}
                    >
                      保存岗位
                    </Button>
                  </div>
                </div>
              </Form>
            )}
          </>
        )}
      </div>
    </PageContainer>
  );
}
