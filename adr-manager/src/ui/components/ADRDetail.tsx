import React, { useState } from 'react';
import { ADRDocument, ADRStatus } from '../../domain/types.ts';
import { ADREditor } from './ADREditor.tsx';
import { ADRPreview } from './ADRPreview.tsx';
import { HistoryTimeline } from './HistoryTimeline.tsx';
import { serializeADR } from '../../data/serializer.ts';
import {
  CheckCircle2,
  Trash2,
  Check,
  Loader2,
  Edit3,
  Eye,
  History,
  Code,
  ArrowLeft,
  FileQuestion,
} from 'lucide-react';

interface ADRDetailProps {
  doc: ADRDocument | null;
  allDocs: ADRDocument[];
  isSaving: boolean;
  lastSaved: string | null;
  onChange: (updatedDoc: ADRDocument) => void;
  onStatusChange: (id: string, status: ADRStatus) => void;
  onRequestCloseDecision: () => void;
  onRequestDelete: () => void;
  onNavigateToADR: (id: string) => void;
  onBackToList?: () => void;
}

type TabType = 'edit' | 'preview' | 'history' | 'raw';

export const ADRDetail: React.FC<ADRDetailProps> = ({
  doc,
  allDocs,
  isSaving,
  lastSaved,
  onChange,
  onStatusChange,
  onRequestCloseDecision,
  onRequestDelete,
  onNavigateToADR,
  onBackToList,
}) => {
  const [activeTab, setActiveTab] = useState<TabType>('edit');

  if (!doc) {
    return (
      <div className="detail-area" style={{ alignItems: 'center', justifyContent: 'center' }}>
        <FileQuestion size={40} style={{ opacity: 0.3, marginBottom: 12 }} />
        <div style={{ color: 'var(--text-muted)', fontSize: 14 }}>
          Chọn một ADR từ danh sách bên trái hoặc tạo mới để bắt đầu.
        </div>
      </div>
    );
  }

  const { id, title, status, history, openQuestion } = doc.frontmatter;
  const hasOpenQuestion = Boolean(openQuestion && openQuestion.trim().length > 0);

  const handleTitleInlineChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    onChange({
      ...doc,
      frontmatter: {
        ...doc.frontmatter,
        title: e.target.value,
      },
      isDirty: true,
    });
  };

  const handleStatusSelect = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const newStatus = e.target.value as ADRStatus;
    if (newStatus === 'Accepted' && hasOpenQuestion) {
      onRequestCloseDecision();
    } else {
      onStatusChange(id, newStatus);
    }
  };

  return (
    <div className="detail-area">
      {/* Top Header */}
      <div className="detail-header">
        <div className="detail-header-left">
          <div className="detail-id-row">
            {onBackToList && (
              <button className="btn-icon mobile-back-btn" onClick={onBackToList} title="Quay lại danh sách">
                <ArrowLeft size={16} />
              </button>
            )}
            <span className="detail-id-label">{id}</span>
            <span className="adr-card-date">Tệp: {doc.filename}</span>
          </div>

          <input
            type="text"
            className="detail-title-input"
            value={title}
            onChange={handleTitleInlineChange}
            placeholder="Tiêu đề quyết định kiến trúc..."
          />
        </div>

        <div className="detail-header-right">
          <div className="save-indicator">
            {isSaving ? (
              <span className="save-indicator saving">
                <Loader2 size={13} className="spin" />
                <span>Đang lưu...</span>
              </span>
            ) : lastSaved ? (
              <span className="save-indicator saved" title={lastSaved}>
                <Check size={13} />
                <span>Đã lưu</span>
              </span>
            ) : null}
          </div>

          {/* Status selector */}
          <select
            className={`form-select status-badge ${status.toLowerCase()}`}
            style={{ fontWeight: 600, padding: '6px 10px', height: 34 }}
            value={status}
            onChange={handleStatusSelect}
          >
            <option value="Proposed">Proposed</option>
            <option value="Accepted">Accepted</option>
            <option value="Rejected">Rejected</option>
            <option value="Superseded">Superseded</option>
          </select>

          {status !== 'Accepted' && (
            <button
              className="btn btn-accent"
              onClick={onRequestCloseDecision}
              title="Chốt quyết định và chuyển trạng thái sang Accepted"
            >
              <CheckCircle2 size={14} />
              <span>Chốt Accepted</span>
            </button>
          )}

          <button
            className="btn btn-danger"
            onClick={onRequestDelete}
            title="Xoá quyết định này"
          >
            <Trash2 size={14} />
          </button>
        </div>
      </div>

      {/* Tabs */}
      <div className="detail-tabs-bar">
        <div className="detail-tabs">
          <button
            className={`detail-tab ${activeTab === 'edit' ? 'active' : ''}`}
            onClick={() => setActiveTab('edit')}
          >
            <Edit3 size={14} />
            <span>Chỉnh sửa</span>
          </button>

          <button
            className={`detail-tab ${activeTab === 'preview' ? 'active' : ''}`}
            onClick={() => setActiveTab('preview')}
          >
            <Eye size={14} />
            <span>Xem trước Markdown</span>
          </button>

          <button
            className={`detail-tab ${activeTab === 'history' ? 'active' : ''}`}
            onClick={() => setActiveTab('history')}
          >
            <History size={14} />
            <span>Lịch sử ({history?.length || 0})</span>
          </button>

          <button
            className={`detail-tab ${activeTab === 'raw' ? 'active' : ''}`}
            onClick={() => setActiveTab('raw')}
          >
            <Code size={14} />
            <span>YAML & RAW</span>
          </button>
        </div>
      </div>

      {/* Tab Body */}
      <div className="detail-body">
        {activeTab === 'edit' && (
          <ADREditor
            doc={doc}
            allDocs={allDocs}
            onChange={onChange}
            onNavigateToADR={onNavigateToADR}
            onRequestCloseDecision={onRequestCloseDecision}
          />
        )}

        {activeTab === 'preview' && (
          <ADRPreview doc={doc} onNavigateToADR={onNavigateToADR} />
        )}

        {activeTab === 'history' && <HistoryTimeline history={history || []} />}

        {activeTab === 'raw' && (
          <div className="form-group">
            <div style={{ display: 'flex', justifyContent: 'space-between', marginBottom: 6 }}>
              <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>
                Nội dung Markdown nguyên bản kèm YAML frontmatter sẽ được lưu vào file:
              </span>
            </div>
            <textarea
              className="form-textarea"
              style={{
                height: 500,
                fontFamily: 'var(--font-mono)',
                fontSize: 12,
                background: 'var(--bg-input)',
                whiteSpace: 'pre',
              }}
              readOnly
              value={serializeADR(doc)}
            />
          </div>
        )}
      </div>
    </div>
  );
};
