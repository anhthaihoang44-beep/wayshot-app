import React from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { AlertTriangle, Trash2, X } from 'lucide-react';

interface DeleteConfirmModalProps {
  doc: ADRDocument | null;
  isOpen: boolean;
  onClose: () => void;
  onConfirm: () => void;
}

export const DeleteConfirmModal: React.FC<DeleteConfirmModalProps> = ({
  doc,
  isOpen,
  onClose,
  onConfirm,
}) => {
  if (!isOpen || !doc) return null;

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div
        className="modal-content"
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-labelledby="delete-modal-title"
      >
        <div className="modal-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <AlertTriangle size={18} style={{ color: 'var(--status-rejected)' }} />
            <h3 id="delete-modal-title" className="modal-title">
              Xác nhận xoá ADR
            </h3>
          </div>
          <button className="btn-icon" onClick={onClose} aria-label="Đóng modal">
            <X size={16} />
          </button>
        </div>

        <div className="modal-body">
          <p style={{ fontSize: 14, color: 'var(--text-primary)', lineHeight: 1.5 }}>
            Bạn có chắc chắn muốn xoá quyết định kiến trúc{' '}
            <strong>{doc.frontmatter.id}: {doc.frontmatter.title}</strong>?
          </p>
          <p style={{ fontSize: 13, color: 'var(--text-muted)' }}>
            Tệp tin <code>{doc.filename}</code> sẽ bị xoá khỏi danh sách và ổ đĩa nếu đang kết nối thư mục. Hành động này không thể hoàn tác.
          </p>
        </div>

        <div className="modal-footer">
          <button type="button" className="btn btn-secondary" onClick={onClose}>
            Huỷ bỏ
          </button>
          <button
            type="button"
            className="btn btn-danger"
            style={{ background: 'var(--status-rejected)', color: 'white' }}
            onClick={() => {
              onConfirm();
              onClose();
            }}
          >
            <Trash2 size={14} />
            <span>Xoá vĩnh viễn</span>
          </button>
        </div>
      </div>
    </div>
  );
};
