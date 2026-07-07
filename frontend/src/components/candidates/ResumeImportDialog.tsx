import { useState } from 'react';
import { Modal, Form, Select, Upload, Button, Alert, message } from 'antd';
import { InboxOutlined, ThunderboltOutlined, FilePdfOutlined, FileWordOutlined } from '@ant-design/icons';
import type { UploadFile } from 'antd';
import { resumeApi } from '@/api/candidateApi';
import type { Job } from '@/types/job';
import type { ResumeImportResp } from '@/types/candidate';
import styles from './ResumeImportDialog.module.css';

const { Dragger } = Upload;

export interface ResumeImportDialogProps {
  open: boolean;
  jobs: Job[];
  onCancel: () => void;
  onSuccess: () => void;
}

const ACCEPT = '.pdf,.docx';

function fmtSize(n: number): string {
  if (n < 1024) return `${n} B`;
  if (n < 1024 * 1024) return `${(n / 1024).toFixed(1)} KB`;
  return `${(n / 1024 / 1024).toFixed(2)} MB`;
}

export function ResumeImportDialog({ open, jobs, onCancel, onSuccess }: ResumeImportDialogProps) {
  const [targetJobId, setTargetJobId] = useState<number | undefined>(undefined);
  const [fileList, setFileList] = useState<UploadFile[]>([]);
  const [submitting, setSubmitting] = useState(false);
  const [result, setResult] = useState<ResumeImportResp | null>(null);

  const reset = () => {
    setTargetJobId(undefined);
    setFileList([]);
    setResult(null);
  };

  const handleCancel = () => {
    if (submitting) return;
    reset();
    onCancel();
  };

  const handleOk = async () => {
    if (!targetJobId) {
      message.warning('请先选择目标岗位');
      return;
    }
    if (fileList.length === 0) {
      message.warning('请上传至少 1 份简历');
      return;
    }
    const files = fileList
      .map((f) => f.originFileObj)
      .filter((f): f is NonNullable<typeof f> => !!f);
    if (files.length === 0) {
      message.warning('文件未就绪，请重试');
      return;
    }
    setSubmitting(true);
    try {
      const resp = await resumeApi.import(targetJobId, files);
      setResult(resp);
      if (resp.success > 0) {
        message.success(`导入 ${resp.success}/${resp.total} 份简历成功`);
        onSuccess();
      } else {
        message.error(`全部 ${resp.total} 份简历均失败`);
      }
    } catch (e) {
      message.error((e as Error).message);
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <Modal
      title="导入简历"
      open={open}
      onCancel={handleCancel}
      footer={null}
      width={640}
      destroyOnClose
      className={styles.modal}
    >
      <Form layout="vertical" className={styles.form}>
        <Form.Item label="目标岗位" required>
          <Select
            placeholder="选择目标岗位"
            value={targetJobId}
            onChange={setTargetJobId}
            options={jobs.map((j) => ({ value: j.id, label: `${j.title} · ${j.department}` }))}
            showSearch
            optionFilterProp="label"
            className={styles.jobSelect}
          />
        </Form.Item>

        <Form.Item label="简历文件" required>
          <Dragger
            multiple
            accept={ACCEPT}
            fileList={fileList}
            beforeUpload={(file) => {
              const ext = '.' + file.name.split('.').pop()?.toLowerCase();
              if (ext !== '.pdf' && ext !== '.docx') {
                message.error(`${file.name}：仅支持 PDF / DOCX`);
                return Upload.LIST_IGNORE;
              }
              if (file.size > 5 * 1024 * 1024) {
                message.error(`${file.name}：超过 5MB 上限`);
                return Upload.LIST_IGNORE;
              }
              setFileList((prev) => [...prev, { uid: String(Date.now()) + Math.random(), name: file.name, status: 'done', originFileObj: file }]);
              return false;
            }}
            onRemove={(file) => {
              setFileList((prev) => prev.filter((f) => f.uid !== file.uid));
            }}
            className={styles.dragger}
          >
            <p className={styles.dragIcon}>
              <InboxOutlined />
            </p>
            <p className={styles.dragTitle}>点击或拖拽 PDF / DOCX 文件到此区域</p>
            <p className={styles.dragHint}>单文件最大 5MB · 单次最多 50 份</p>
          </Dragger>
        </Form.Item>

        {fileList.length > 0 && (
          <div className={styles.preview}>
            <div className={styles.previewLabel}>已选择 {fileList.length} 份</div>
            <ul className={styles.previewList}>
              {fileList.slice(0, 5).map((f) => (
                <li key={f.uid} className={styles.previewItem}>
                  {f.name?.toLowerCase().endsWith('.pdf') ? <FilePdfOutlined /> : <FileWordOutlined />}
                  <span className={styles.previewName}>{f.name}</span>
                  <span className={styles.previewSize}>{fmtSize(f.size ?? 0)}</span>
                </li>
              ))}
              {fileList.length > 5 && <li className={styles.previewMore}>... 还有 {fileList.length - 5} 份</li>}
            </ul>
          </div>
        )}

        {result && (
          <Alert
            type={result.success > 0 ? 'success' : 'error'}
            showIcon
            className={styles.result}
            message={`导入完成：${result.success} 成功 · ${result.failed} 失败 / 共 ${result.total}`}
            description={
              result.failed > 0 ? (
                <ul>
                  {result.items.filter((i) => !i.ok).map((i) => (
                    <li key={i.fileName}>{i.fileName} · {i.message}</li>
                  ))}
                </ul>
              ) : null
            }
          />
        )}

        <div className={styles.footer}>
          <Button onClick={handleCancel}>取消</Button>
          <Button
            type="primary"
            icon={<ThunderboltOutlined />}
            loading={submitting}
            disabled={fileList.length === 0 || !targetJobId}
            onClick={handleOk}
          >
            上传并触发 AI 评估
          </Button>
        </div>
      </Form>
    </Modal>
  );
}
