/**
 * 面试状态 + 入职状态编辑抽屉（Phase 9）。
 */

import { useEffect, useState } from 'react';
import { Drawer, Form, Select, DatePicker, Button, Space, App as AntApp } from 'antd';
import dayjs, { type Dayjs } from 'dayjs';
import {
  InterviewStatusOptions,
  EntryStatusOptions,
} from '@/types/enums';
import type {
  Interview,
  InterviewStatusCode,
  EntryStatusCode,
} from '@/types/interview';
import { interviewApi } from '@/api/interviewApi';

export interface InterviewStatusEditorProps {
  open: boolean;
  interview: Interview | null;
  onClose: () => void;
  onSaved: () => void;
}

interface FormShape {
  status?: InterviewStatusCode;
  entryStatus?: EntryStatusCode;
  offerJoinDate?: Dayjs | null;
  actualJoinDate?: Dayjs | null;
}

export function InterviewStatusEditor({
  open,
  interview,
  onClose,
  onSaved,
}: InterviewStatusEditorProps) {
  const { message } = AntApp.useApp();
  const [form] = Form.useForm<FormShape>();
  const [saving, setSaving] = useState(false);

  useEffect(() => {
    if (open && interview) {
      form.setFieldsValue({
        status: interview.status,
        entryStatus: interview.entryStatus ?? undefined,
        offerJoinDate: interview.offerJoinDate ? dayjs(interview.offerJoinDate) : null,
        actualJoinDate: interview.actualJoinDate ? dayjs(interview.actualJoinDate) : null,
      });
    }
  }, [open, interview, form]);

  const handleSave = async () => {
    if (!interview) return;
    try {
      const v = await form.validateFields();
      setSaving(true);
      const statusChanged = !!v.status && v.status !== interview.status;
      const entryChanged = (v.entryStatus ?? undefined) !== (interview.entryStatus ?? undefined);
      const offerChanged = (v.offerJoinDate?.format('YYYY-MM-DD') ?? null) !== interview.offerJoinDate;
      const actualChanged = (v.actualJoinDate?.format('YYYY-MM-DD') ?? null) !== interview.actualJoinDate;

      const promises: Promise<unknown>[] = [];
      if (statusChanged && v.status) {
        promises.push(interviewApi.updateStatus(interview.id, { status: v.status }));
      }
      if (entryChanged || offerChanged || actualChanged) {
        promises.push(
          interviewApi.updateOnboarding(interview.id, {
            entryStatus: v.entryStatus as EntryStatusCode,
            offerJoinDate: v.offerJoinDate?.format('YYYY-MM-DD'),
            actualJoinDate: v.actualJoinDate?.format('YYYY-MM-DD'),
          }),
        );
      }
      if (promises.length === 0) {
        message.info('未检测到变更');
        onClose();
        return;
      }
      await Promise.all(promises);
      message.success('面试状态已更新');
      onSaved();
      onClose();
    } catch {
      /* error already toasted / validation */
    } finally {
      setSaving(false);
    }
  };

  return (
    <Drawer
      title={`修改面试状态 · #${interview?.id ?? ''}`}
      placement="right"
      width={420}
      open={open}
      onClose={onClose}
      destroyOnClose
      extra={
        <Space>
          <Button onClick={onClose}>取消</Button>
          <Button type="primary" loading={saving} onClick={handleSave}>
            保存
          </Button>
        </Space>
      }
    >
      <Form layout="vertical" form={form} preserve={false}>
        <Form.Item label="候选人">
          <span style={{ color: 'var(--color-text-primary)', fontWeight: 500 }}>
            {interview?.candidateName ?? '—'}
          </span>
        </Form.Item>
        <Form.Item label="目标岗位">
          <span style={{ color: 'var(--color-text-secondary)' }}>
            {interview?.jobName ?? '—'}
          </span>
        </Form.Item>
        <Form.Item label="面试状态" name="status" rules={[{ required: true }]}>
          <Select options={InterviewStatusOptions} placeholder="选择面试状态" />
        </Form.Item>
        <Form.Item label="入职状态" name="entryStatus">
          <Select
            allowClear
            options={EntryStatusOptions}
            placeholder="选择入职状态"
          />
        </Form.Item>
        <Form.Item label="Offer 入职时间" name="offerJoinDate">
          <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
        </Form.Item>
        <Form.Item label="实际入职时间" name="actualJoinDate">
          <DatePicker style={{ width: '100%' }} format="YYYY-MM-DD" />
        </Form.Item>
      </Form>
    </Drawer>
  );
}