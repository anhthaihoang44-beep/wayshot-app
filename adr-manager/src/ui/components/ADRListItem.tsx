import React from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { HelpCircle, CheckCircle, Clock, XCircle, RefreshCw } from 'lucide-react';

interface ADRListItemProps {
  doc: ADRDocument;
  isSelected: boolean;
  onSelect: () => void;
}

export const ADRListItem: React.FC<ADRListItemProps> = ({
  doc,
  isSelected,
  onSelect,
}) => {
  const { id, title, status, date, openQuestion } = doc.frontmatter;
  const hasOpenQuestion = Boolean(openQuestion && openQuestion.trim().length > 0);

  const getStatusIcon = () => {
    switch (status) {
      case 'Accepted':
        return <CheckCircle size={11} />;
      case 'Proposed':
        return <Clock size={11} />;
      case 'Rejected':
        return <XCircle size={11} />;
      case 'Superseded':
        return <RefreshCw size={11} />;
    }
  };

  return (
    <div
      className={`adr-card ${isSelected ? 'active' : ''}`}
      onClick={onSelect}
      role="button"
      tabIndex={0}
      onKeyDown={(e) => {
        if (e.key === 'Enter' || e.key === ' ') {
          e.preventDefault();
          onSelect();
        }
      }}
    >
      <div className="adr-card-top">
        <span className="adr-card-id">{id}</span>
        <span className={`status-badge ${status.toLowerCase()}`}>
          {getStatusIcon()}
          <span>{status}</span>
        </span>
      </div>

      <div className="adr-card-title">{title}</div>

      <div className="adr-card-bottom">
        <span className="adr-card-date">{date}</span>
        {hasOpenQuestion && (
          <span className="open-q-badge" title={openQuestion}>
            <span className="pulse-dot" />
            <HelpCircle size={10} />
            <span>Cần chốt</span>
          </span>
        )}
      </div>
    </div>
  );
};
