import React from 'react';
import { ADRHistoryEntry } from '../../domain/types.ts';
import { ArrowRight, History } from 'lucide-react';

interface HistoryTimelineProps {
  history: ADRHistoryEntry[];
}

export const HistoryTimeline: React.FC<HistoryTimelineProps> = ({ history }) => {
  if (!history || history.length === 0) {
    return (
      <div style={{ padding: '20px 0', color: 'var(--text-muted)', fontSize: 13, textAlign: 'center' }}>
        <History size={24} style={{ opacity: 0.4, marginBottom: 8 }} />
        <div>Chưa có lịch sử thay đổi trạng thái nào được ghi lại.</div>
      </div>
    );
  }

  // Sắp xếp lịch sử từ mới nhất đến cũ nhất
  const sortedHistory = [...history].reverse();

  return (
    <div className="history-timeline">
      {sortedHistory.map((entry, idx) => (
        <div key={idx} className="history-item">
          <div className="history-dot" />
          <div className="history-content">
            <div className="history-header">
              <div className="history-transition">
                {entry.from ? (
                  <>
                    <span className={`status-badge ${entry.from.toLowerCase()}`}>{entry.from}</span>
                    <ArrowRight size={13} style={{ color: 'var(--text-muted)' }} />
                  </>
                ) : (
                  <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>Khởi tạo</span>
                )}
                <span className={`status-badge ${entry.to.toLowerCase()}`}>{entry.to}</span>
              </div>
              <span className="history-date">{entry.date}</span>
            </div>

            {entry.note && <div className="history-note">{entry.note}</div>}
          </div>
        </div>
      ))}
    </div>
  );
};
