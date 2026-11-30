import React from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { marked } from 'marked';
import { HelpCircle, CheckCircle, Clock, XCircle, RefreshCw, Calendar } from 'lucide-react';

interface ADRPreviewProps {
  doc: ADRDocument;
  onNavigateToADR: (id: string) => void;
}

export const ADRPreview: React.FC<ADRPreviewProps> = ({ doc, onNavigateToADR }) => {
  const { id, title, status, date, openQuestion, decisionNote, supersedes, supersededBy, relatedTo } = doc.frontmatter;

  // Render markdown body sang HTML
  const parsedHtml = marked.parse(doc.content, {
    gfm: true,
    breaks: true,
  });

  const getStatusIcon = () => {
    switch (status) {
      case 'Accepted':
        return <CheckCircle size={13} />;
      case 'Proposed':
        return <Clock size={13} />;
      case 'Rejected':
        return <XCircle size={13} />;
      case 'Superseded':
        return <RefreshCw size={13} />;
    }
  };

  return (
    <div className="markdown-preview">
      <div style={{ marginBottom: 24 }}>
        <div style={{ display: 'flex', alignItems: 'center', gap: 10, marginBottom: 8 }}>
          <span style={{ fontFamily: 'var(--font-mono)', fontSize: 16, fontWeight: 800, color: 'var(--accent-primary)' }}>
            {id}
          </span>
          <span className={`status-badge ${status.toLowerCase()}`}>
            {getStatusIcon()}
            <span>{status}</span>
          </span>
          <span style={{ display: 'flex', alignItems: 'center', gap: 4, fontSize: 12, color: 'var(--text-muted)' }}>
            <Calendar size={12} />
            {date}
          </span>
        </div>

        <h1 style={{ margin: 0 }}>{title}</h1>
      </div>

      {openQuestion && openQuestion.trim().length > 0 && (
        <div className="open-question-banner">
          <HelpCircle size={20} className="open-question-banner-icon" />
          <div className="open-question-banner-content">
            <div className="open-question-banner-title">Câu hỏi cần chốt:</div>
            <div className="open-question-banner-text">{openQuestion}</div>
          </div>
        </div>
      )}

      {decisionNote && decisionNote.trim().length > 0 && (
        <div
          style={{
            background: 'var(--status-accepted-bg)',
            border: '1px solid var(--status-accepted-border)',
            borderRadius: 'var(--radius-md)',
            padding: 14,
            marginBottom: 20,
          }}
        >
          <div style={{ fontSize: 12, fontWeight: 700, color: 'var(--status-accepted)', marginBottom: 4 }}>
            Ghi chú quyết định:
          </div>
          <div style={{ fontSize: 14, color: 'var(--text-primary)', lineHeight: 1.5 }}>
            {decisionNote}
          </div>
        </div>
      )}

      {/* Relations summary */}
      {(relatedTo.length > 0 || supersedes.length > 0 || supersededBy) && (
        <div
          style={{
            display: 'flex',
            flexWrap: 'wrap',
            gap: 12,
            padding: '12px 16px',
            background: 'var(--bg-surface)',
            border: '1px solid var(--border-subtle)',
            borderRadius: 'var(--radius-md)',
            marginBottom: 24,
            fontSize: 12,
          }}
        >
          {supersededBy && (
            <div>
              <span style={{ color: 'var(--text-muted)' }}>Được thay thế bởi: </span>
              <button
                className="relation-chip"
                onClick={() => onNavigateToADR(supersededBy)}
                style={{ marginLeft: 4 }}
              >
                {supersededBy}
              </button>
            </div>
          )}

          {supersedes.length > 0 && (
            <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
              <span style={{ color: 'var(--text-muted)' }}>Thay thế cho: </span>
              {supersedes.map((supId) => (
                <button
                  key={supId}
                  className="relation-chip"
                  onClick={() => onNavigateToADR(supId)}
                >
                  {supId}
                </button>
              ))}
            </div>
          )}

          {relatedTo.length > 0 && (
            <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
              <span style={{ color: 'var(--text-muted)' }}>Liên quan: </span>
              {relatedTo.map((relId) => (
                <button
                  key={relId}
                  className="relation-chip"
                  onClick={() => onNavigateToADR(relId)}
                >
                  {relId}
                </button>
              ))}
            </div>
          )}
        </div>
      )}

      {/* Markdown Body Content */}
      <div
        dangerouslySetInnerHTML={{ __html: parsedHtml as string }}
        style={{ marginTop: 20 }}
      />
    </div>
  );
};
