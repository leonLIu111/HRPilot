import { useEffect } from 'react';
import { Modal, Form, Input, Select, InputNumber, message } from 'antd';
import {
  RecruitTypeOptions,
  JobCategoryOptions,
  JobStatusOptions,
} from '@/types/enums';
import type { JobCreatePayload } from '@/types/job';
import styles from './JobFormModal.module.css';

export interface JobFormModalProps {
  open: boolean;
  submitting?: boolean;
  isEdit?: boolean;
  initial?: Partial<JobCreatePayload>;
  onCancel: () => void;
  onSubmit: (values: JobCreatePayload) => void;
}

interface FormShape {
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

export function JobFormModal({ open, submitting, isEdit, initial, onCancel, onSubmit }: JobFormModalProps) {
  const [form] = Form.useForm<FormShape>();

  useEffect(() => {
    if (open) {
      form.resetFields();
      if (initial) {
        form.setFieldsValue({
          title: initial.title,
          recruitmentType: initial.recruitmentType,
          jobCategory: initial.jobCategory,
          status: initial.status,
          department: initial.department,
          headcount: initial.headcount,
          salaryMin: initial.salaryMin,
          salaryMax: initial.salaryMax,
          jobDescription: initial.jobDescription,
          jobRequirement: initial.jobRequirement,
        });
      } else {
        form.setFieldsValue({
          recruitmentType: 'SOCIAL_RECRUITMENT',
          jobCategory: 'TECH',
          status: 'DRAFT',
          headcount: 1,
          salaryMin: 20,
          salaryMax: 40,
        });
      }
    }
  }, [open, initial, form]);

  const handleOk = async () => {
    try {
      const values = await form.validateFields();
      if (values.salaryMin > values.salaryMax) {
        message.error('salaryMin 必须 ≤ salaryMax');
        return;
      }
      onSubmit({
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
        tags: [],
      });
    } catch {
      // antd validate 会高亮字段
    }
  };

  return (
    <Modal
      title={isEdit ? '编辑岗位' : '新建岗位'}
      open={open}
      onCancel={onCancel}
      onOk={handleOk}
      confirmLoading={submitting}
      okText={isEdit ? '保存' : '创建'}
      cancelText="取消"
      width={720}
      destroyOnClose
      className={styles.modal}
    >
      <Form<FormShape> form={form} layout="vertical" requiredMark="optional">
        <div className={styles.row}>
          <Form.Item
            label="岗位名称"
            name="title"
            rules={[{ required: true, message: '请输入岗位名称' }]}
            className={styles.flex2}
          >
            <Input placeholder="如：高级 Java 工程师" maxLength={100} />
          </Form.Item>
          <Form.Item
            label="部门"
            name="department"
            rules={[{ required: true, message: '请输入部门' }]}
            className={styles.flex1}
          >
            <Input placeholder="如：研发中心" maxLength={100} />
          </Form.Item>
        </div>

        <div className={styles.row}>
          <Form.Item
            label="招聘类型"
            name="recruitmentType"
            rules={[{ required: true, message: '请选择招聘类型' }]}
          >
            <Select options={RecruitTypeOptions} placeholder="选择" />
          </Form.Item>
          <Form.Item
            label="岗位类别"
            name="jobCategory"
            rules={[{ required: true, message: '请选择岗位类别' }]}
          >
            <Select options={JobCategoryOptions} placeholder="选择" />
          </Form.Item>
          <Form.Item
            label="初始状态"
            name="status"
            rules={[{ required: true, message: '请选择状态' }]}
          >
            <Select options={JobStatusOptions} placeholder="选择" />
          </Form.Item>
        </div>

        <div className={styles.row}>
          <Form.Item
            label="招聘人数"
            name="headcount"
            rules={[{ required: true, message: '请输入招聘人数' }]}
          >
            <InputNumber min={1} max={999} style={{ width: '100%' }} placeholder="≥ 1" />
          </Form.Item>
          <Form.Item
            label="薪资下限 (K)"
            name="salaryMin"
            rules={[{ required: true, message: '请输入' }]}
          >
            <InputNumber min={0} max={9999} style={{ width: '100%' }} placeholder="0+" />
          </Form.Item>
          <Form.Item
            label="薪资上限 (K)"
            name="salaryMax"
            rules={[{ required: true, message: '请输入' }]}
          >
            <InputNumber min={0} max={9999} style={{ width: '100%' }} placeholder="0+" />
          </Form.Item>
        </div>

        <Form.Item
          label="岗位描述（JD 职责）"
          name="jobDescription"
          rules={[{ required: true, message: '请填写岗位描述' }]}
        >
          <Input.TextArea rows={4} maxLength={2000} showCount placeholder="负责什么 · 解决什么问题 · 衡量标准" />
        </Form.Item>

        <Form.Item
          label="岗位要求（任职资格）"
          name="jobRequirement"
          rules={[{ required: true, message: '请填写岗位要求' }]}
        >
          <Input.TextArea rows={4} maxLength={2000} showCount placeholder="经验 / 技能 / 加分项" />
        </Form.Item>
      </Form>
    </Modal>
  );
}
