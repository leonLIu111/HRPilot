/**
 * AI 评估报告 · 顶部条
 * 报告编号 / 生成时间 / 模型版本 / 下载 / 分享 / 关闭
 */

import { useState } from 'react';
import { Button, Tooltip, message } from 'antd';
import { CloudDownloadOutlined, ShareAltOutlined, CloseOutlined } from '@ant-design/icons';
import dayjs from 'dayjs';
import { evaluationApi } from '@/api/evaluationApi';
import styles from './ReportHeader.module.css';

export interface ReportHeaderProps {
  reportId: number;
  reportNo: string;
  generatedAt: string | null;
  modelVersion: string;
  onClose?: () => void;
}

function formatTime(iso: string | null): string {
  if (!iso) return '—';
  const d = dayjs(iso);
  return d.isValid() ? d.format('YYYY-MM-DD HH:mm') : '—';
}

export function ReportHeader({
  reportId,
  reportNo,
  generatedAt,
  modelVersion,
  onClose,
}: ReportHeaderProps) {
  const [downloading, setDownloading] = useState(false);
  const [sharing, setSharing] = useState(false);

  const handleDownload = async () => {
    setDownloading(true);
    try {
      const resp = await evaluationApi.download(reportId);
      message.success(
        `报告 ${resp.reportNo} 已准备下载（${(resp.sizeBytes / 1024).toFixed(1)} KB）`,
      );
    } catch {
      /* error already toasted by axios interceptor */
    } finally {
      setDownloading(false);
    }
  };

  const handleShare = async () => {
    setSharing(true);
    try {
      const resp = await evaluationApi.share(reportId, 24);
      message.success(
        `分享链接已生成 · ${resp.shareToken.slice(0, 10)}… · 24h 内有效`,
      );
    } catch {
      /* error already toasted */
    } finally {
      setSharing(false);
    }
  };

  return (
    <div className={styles.root}>
      <div className={styles.left}>
        <div className={styles.eyebrow}>AI 评估报告</div>
        <div className={styles.title}>
          <span className={styles.reportNo}>{reportNo}</span>
          <span className={styles.meta}>生成于 {formatTime(generatedAt)}</span>
        </div>
        <div className={styles.tags}>
          <span className={styles.modelTag}>模型版本 · {modelVersion}</span>
        </div>
      </div>
      <div className={styles.right}>
        <Tooltip title="下载 PDF 报告">
          <Button
            icon={<CloudDownloadOutlined />}
            loading={downloading}
            onClick={handleDownload}
          >
            下载
          </Button>
        </Tooltip>
        <Tooltip title="生成分享短链">
          <Button
            icon={<ShareAltOutlined />}
            loading={sharing}
            onClick={handleShare}
          >
            分享
          </Button>
        </Tooltip>
        {onClose && (
          <Button
            type="text"
            icon={<CloseOutlined />}
            onClick={onClose}
            aria-label="关闭"
          />
        )}
      </div>
    </div>
  );
}