import React, { useState, useEffect } from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { CheckCircle2, HelpCircle, X, AlertCircle } from 'lucide-react';

interface CloseDecisionModalProps {
  doc: ADRDocument;
  isOpen: boolean;
  onClose: () => void;
  onConfirm: (decisionNote: string) => void;
}

export const CloseDecisionModal: React.FC<CloseDecisionModalProps> = ({
  doc,
  isOpen,
  onClose,
  onConfirm,
}) => {
  const [note, setNote] = useState('');
  const openQ = (doc.frontmatter.openQuestion || '').trim();
  const hasOpenQuestion = openQ.length > 0;

  useEffect(() => {
    if (isOpen) {
      setNote(doc.frontmatter.decisionNote || '');
    }
  }, [isOpen, doc.frontmatter.decisionNote]);

  if (!isOpen) return null;

  const isInvalid = hasOpenQuestion && note.trim().length === 0;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    if (isInvalid) return;
    onConfirm(note.trim());
    onClose();
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div
        className="modal-content"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-labelledby="modal-title"
      >
        <div className="modal-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <CheckCircle2 size={18} style={{ color: 'var(--status-accepted)' }} />
            <h3 id="modal-title" className="modal-title">
              Chốt quyết định: {doc.frontmatter.id}
            </h3>
          </div>
          <button className="btn-icon" onClick={onClose} aria-label="Đóng modal">
            <X size={16} />
          </button>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-body">
            {hasOpenQuestion && (
              <div className="open-question-banner" style={{ margin: 0 }}>
                <HelpCircle size={18} className="open-question-banner-icon" />
                <div className="open-question-banner-content">
                  <div className="open-question-banner-title">Câu hỏi cần chốt:</div>
                  <div className="open-question-banner-text">{openQ}</div>
                </div>
              </div>
            )}

            <div className="form-group">
              <label className="form-label" htmlFor="decision-note-input">
                <span>Ghi chú quyết định / Câu trả lời {hasOpenQuestion && '(Bắt buộc)'}</span>
              </label>
              <textarea
                id="decision-note-input"
                className="form-textarea"
                rows={4}
                placeholder="Nhập lý do, phương án được chọn hoặc câu trả lời cho câu hỏi trên..."
                value={note}
                onChange={(e) => setNote(e.target.value)}
                autoFocus
              />
              {isInvalid && (
                <div
                  style={{
                    display: 'flex',
                    alignItems: 'center',
                    gap: 5,
                    fontSize: 12,
                    color: 'var(--status-rejected)',
                  }}
                >
                  <AlertCircle size={13} />
                  <span>Bắt buộc phải điền ghi chú quyết định trước khi đánh dấu Accepted.</span>
                </div>
              )}
            </div>
          </div>

          <div className="modal-footer">
            <button type="button" className="btn btn-secondary" onClick={onClose}>
              Huỷ bỏ
            </button>
            <button
              type="submit"
              className="btn btn-accent"
              disabled={isInvalid}
              style={{ opacity: isInvalid ? 0.5 : 1, cursor: isInvalid ? 'not-allowed' : 'pointer' }}
            >
              <CheckCircle2 size={14} />
              <span>Chốt và đánh dấu Accepted</span>
            </button>
          </div>
        </form>
      </div>
    </div>
  );
};
