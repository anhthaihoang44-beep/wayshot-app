import React, { useState } from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { fileStorage } from '../../data/fileStorage.ts';
import { Download, Copy, Check, X, FileText } from 'lucide-react';

interface ExportModalProps {
  docs: ADRDocument[];
  isOpen: boolean;
  onClose: () => void;
}

export const ExportModal: React.FC<ExportModalProps> = ({
  docs,
  isOpen,
  onClose,
}) => {
  const [copied, setCopied] = useState(false);

  if (!isOpen) return null;

  const consolidatedText = fileStorage.exportConsolidatedMarkdown(docs);

  const handleCopy = async () => {
    try {
      await navigator.clipboard.writeText(consolidatedText);
      setCopied(true);
      setTimeout(() => setCopied(false), 2000);
    } catch (err) {
      console.error('Không thể sao chép:', err);
    }
  };

  const handleDownload = () => {
    fileStorage.downloadFile('ALL-ADRS.md', consolidatedText);
  };

  return (
    <div className="modal-overlay" onClick={onClose}>
      <div
        className="modal-content"
        style={{ maxWidth: 720 }}
        onClick={(e) => e.stopPropagation()}
        role="dialog"
        aria-labelledby="export-modal-title"
      >
        <div className="modal-header">
          <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
            <FileText size={18} style={{ color: 'var(--accent-primary)' }} />
            <h3 id="export-modal-title" className="modal-title">
              Xuất tệp gộp: Toàn bộ {docs.length} ADRs
            </h3>
          </div>
          <button className="btn-icon" onClick={onClose} aria-label="Đóng modal">
            <X size={16} />
          </button>
        </div>

        <div className="modal-body">
          <p style={{ fontSize: 13, color: 'var(--text-secondary)' }}>
            Nội dung dưới đây đã được gộp từ toàn bộ danh sách ADR với đầy đủ YAML frontmatter và các phần nội dung:
          </p>
          <textarea
            className="form-textarea"
            style={{
              height: 340,
              fontFamily: 'var(--font-mono)',
              fontSize: 12,
              background: 'var(--bg-input)',
              whiteSpace: 'pre',
            }}
            readOnly
            value={consolidatedText}
          />
        </div>

        <div className="modal-footer">
          <button type="button" className="btn btn-secondary" onClick={handleCopy}>
            {copied ? <Check size={14} style={{ color: 'var(--status-accepted)' }} /> : <Copy size={14} />}
            <span>{copied ? 'Đã sao chép vào bộ nhớ tạm!' : 'Sao chép Markdown'}</span>
          </button>
          <button type="button" className="btn btn-primary" onClick={handleDownload}>
            <Download size={14} />
            <span>Tải về file ALL-ADRS.md</span>
          </button>
        </div>
      </div>
    </div>
  );
};
