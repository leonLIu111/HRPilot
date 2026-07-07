import { useMemo, useState } from 'react';
import { Input, Tag as AntdTag, Button, Empty } from 'antd';
import { PlusOutlined, CheckOutlined, CloseOutlined } from '@ant-design/icons';
import { AI_TAG_GROUP_LABEL, type AiTag } from '@/types/ai';
import styles from './AiTagSelector.module.css';

export interface AiTagSelectorProps {
  /** 后端返回的 AI 推荐标签（含 confidence） */
  tags: AiTag[];
  /** 已选标签的 type|name 集合（key） */
  selectedKeys: Set<string>;
  onToggle: (key: string) => void;
  /** 自定义标签（合并展示 + 可删除） */
  customTags: Array<{ type: AiTag['type']; name: string }>;
  onAddCustom: (type: AiTag['type'], name: string) => void;
  onRemoveCustom: (type: AiTag['type'], name: string) => void;
}

const GROUPS: AiTag['type'][] = ['SKILL', 'EXPERIENCE', 'GENERAL'];

function key(t: { type: string; name: string }) {
  return `${t.type}|${t.name}`;
}

export function AiTagSelector({
  tags,
  selectedKeys,
  onToggle,
  customTags,
  onAddCustom,
  onRemoveCustom,
}: AiTagSelectorProps) {
  const [draft, setDraft] = useState<Record<AiTag['type'], string>>({
    SKILL: '', EXPERIENCE: '', GENERAL: '',
  });

  const grouped = useMemo(() => {
    const map: Record<AiTag['type'], AiTag[]> = { SKILL: [], EXPERIENCE: [], GENERAL: [] };
    for (const t of tags) map[t.type].push(t);
    return map;
  }, [tags]);

  const customGrouped = useMemo(() => {
    const map: Record<AiTag['type'], Array<{ name: string }>> = {
      SKILL: [], EXPERIENCE: [], GENERAL: [],
    };
    for (const c of customTags) customGrouped[c.type].push(c);
    return map;
  }, [customTags]);

  return (
    <div className={styles.wrap}>
      {GROUPS.map((g) => {
        const aiList = grouped[g];
        const customList = customGrouped[g];
        return (
          <section key={g} className={styles.group}>
            <header className={styles.groupHead}>
              <span className={styles.groupLabel}>{AI_TAG_GROUP_LABEL[g]}</span>
              <span className={styles.groupCount}>
                {aiList.length + customList.length} 个标签
              </span>
            </header>

            <div className={styles.tagList}>
              {aiList.length === 0 && customList.length === 0 ? (
                <Empty
                  image={Empty.PRESENTED_IMAGE_SIMPLE}
                  description={<span style={{ fontSize: 12 }}>暂无</span>}
                />
              ) : (
                <>
                  {aiList.map((t) => {
                    const k = key(t);
                    const on = selectedKeys.has(k);
                    const pct = Math.round((t.confidence ?? 0) * 100);
                    return (
                      <button
                        key={k}
                        type="button"
                        onClick={() => onToggle(k)}
                        className={[styles.tag, on ? styles.tagOn : ''].filter(Boolean).join(' ')}
                      >
                        <span className={styles.tagIcon}>{on ? <CheckOutlined /> : <PlusOutlined />}</span>
                        <span className={styles.tagName}>{t.name}</span>
                        <span className={styles.tagPct}>{pct}%</span>
                      </button>
                    );
                  })}
                  {customList.map((c) => {
                    const k = `CUSTOM|${g}|${c.name}`;
                    const on = selectedKeys.has(k);
                    return (
                      <span key={k} className={[styles.tag, on ? styles.tagOn : styles.tagCustom].filter(Boolean).join(' ')}>
                        <span className={styles.tagName}>{c.name}</span>
                        <span className={styles.tagBadge}>自定义</span>
                        <button
                          type="button"
                          className={styles.tagRemove}
                          onClick={(e) => { e.stopPropagation(); onRemoveCustom(g, c.name); }}
                          aria-label="删除自定义标签"
                        >
                          <CloseOutlined />
                        </button>
                      </span>
                    );
                  })}
                </>
              )}
            </div>

            <div className={styles.addRow}>
              <Input
                size="small"
                placeholder={`为 ${AI_TAG_GROUP_LABEL[g]} 添加自定义标签`}
                value={draft[g]}
                onChange={(e) => setDraft((prev) => ({ ...prev, [g]: e.target.value }))}
                onPressEnter={() => {
                  const v = draft[g].trim();
                  if (!v) return;
                  onAddCustom(g, v);
                  setDraft((prev) => ({ ...prev, [g]: '' }));
                }}
                className={styles.addInput}
                maxLength={20}
              />
              <Button
                size="small"
                type="text"
                icon={<PlusOutlined />}
                disabled={draft[g].trim().length === 0}
                onClick={() => {
                  const v = draft[g].trim();
                  if (!v) return;
                  onAddCustom(g, v);
                  setDraft((prev) => ({ ...prev, [g]: '' }));
                }}
              >
                添加
              </Button>
            </div>
          </section>
        );
      })}
    </div>
  );
}
