import React, { useRef, useEffect } from 'react';
import { Search, X, HelpCircle } from 'lucide-react';
import { ADRFilter, ADRStatus } from '../../domain/types.ts';

interface SearchFilterProps {
  filter: ADRFilter;
  openQuestionsCount: number;
  onFilterChange: (newFilter: ADRFilter) => void;
}

export const SearchFilter: React.FC<SearchFilterProps> = ({
  filter,
  openQuestionsCount,
  onFilterChange,
}) => {
  const inputRef = useRef<HTMLInputElement>(null);

  // Lắng nghe phím tắt Ctrl+K / Cmd+K để focus vào ô tìm kiếm
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 'k') {
        e.preventDefault();
        inputRef.current?.focus();
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, []);

  const handleQueryChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    onFilterChange({ ...filter, query: e.target.value });
  };

  const clearQuery = () => {
    onFilterChange({ ...filter, query: '' });
    inputRef.current?.focus();
  };

  const handleStatusChange = (status: ADRStatus | 'ALL') => {
    onFilterChange({ ...filter, status });
  };

  const handleToggleOpenQ = () => {
    onFilterChange({ ...filter, hasOpenQuestionOnly: !filter.hasOpenQuestionOnly });
  };

  const statusOptions: Array<{ id: ADRStatus | 'ALL'; label: string }> = [
    { id: 'ALL', label: 'Tất cả' },
    { id: 'Proposed', label: 'Proposed' },
    { id: 'Accepted', label: 'Accepted' },
    { id: 'Rejected', label: 'Rejected' },
    { id: 'Superseded', label: 'Superseded' },
  ];

  return (
    <div style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
      <div className="search-box">
        <Search size={15} className="search-icon" />
        <input
          ref={inputRef}
          type="text"
          className="search-input"
          placeholder="Tìm kiếm ID, tiêu đề, nội dung..."
          value={filter.query}
          onChange={handleQueryChange}
        />
        {filter.query ? (
          <button
            onClick={clearQuery}
            style={{
              position: 'absolute',
              right: 8,
              top: '50%',
              transform: 'translateY(-50%)',
              color: 'var(--text-muted)',
            }}
          >
            <X size={14} />
          </button>
        ) : (
          <span className="search-shortcut">Ctrl K</span>
        )}
      </div>

      <div className="filter-tabs">
        {statusOptions.map((opt) => (
          <button
            key={opt.id}
            className={`filter-tab ${filter.status === opt.id ? 'active' : ''}`}
            onClick={() => handleStatusChange(opt.id)}
          >
            {opt.label}
          </button>
        ))}
      </div>

      <label className="open-q-filter-toggle">
        <input
          type="checkbox"
          checked={filter.hasOpenQuestionOnly}
          onChange={handleToggleOpenQ}
        />
        <HelpCircle size={13} style={{ color: 'var(--flag-open-question)' }} />
        <span>Chỉ hiện ADR có câu hỏi cần chốt</span>
        {openQuestionsCount > 0 && (
          <span
            style={{
              fontFamily: 'var(--font-mono)',
              fontSize: 10,
              padding: '1px 5px',
              borderRadius: 'var(--radius-full)',
              background: 'var(--flag-open-question-bg)',
              color: 'var(--flag-open-question)',
            }}
          >
            {openQuestionsCount}
          </span>
        )}
      </label>
    </div>
  );
};
