import React from 'react';
import { CheckCircle2, Clock } from 'lucide-react';

interface ProgressBarProps {
  acceptedCount: number;
  proposedCount: number;
  totalCount: number;
}

export const ProgressBar: React.FC<ProgressBarProps> = ({
  acceptedCount,
  proposedCount,
  totalCount,
}) => {
  const percentage = totalCount > 0 ? Math.round((acceptedCount / totalCount) * 100) : 0;

  return (
    <div className="progress-container">
      <div className="progress-header">
        <span className="progress-title">
          <CheckCircle2 size={13} style={{ color: 'var(--status-accepted)' }} />
          <span>Tiến độ Accepted</span>
        </span>
        <span className="progress-stats">
          {acceptedCount}/{totalCount} ({percentage}%)
        </span>
      </div>

      <div className="progress-bar-track">
        <div
          className="progress-bar-fill"
          style={{ width: `${percentage}%` }}
        />
      </div>

      <div className="progress-subtext">
        <span style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
          <Clock size={11} style={{ color: 'var(--status-proposed)' }} />
          {proposedCount} quyết định đang Proposed
        </span>
        <span>{totalCount - acceptedCount - proposedCount} khác</span>
      </div>
    </div>
  );
};
