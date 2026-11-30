import React from 'react';
import { FolderOpen, Plus, Download, Sun, Moon, Layers } from 'lucide-react';

interface HeaderProps {
  directoryName: string | null;
  theme: 'dark' | 'light';
  onOpenDirectory: () => void;
  onNewADR: () => void;
  onOpenExport: () => void;
  onToggleTheme: () => void;
}

export const Header: React.FC<HeaderProps> = ({
  directoryName,
  theme,
  onOpenDirectory,
  onNewADR,
  onOpenExport,
  onToggleTheme,
}) => {
  return (
    <header className="app-header">
      <div className="brand-section">
        <div className="brand-logo" title="WayShot Aesthetic Architecture">
          <Layers size={18} />
        </div>
        <div className="brand-title">
          <span>WayShot</span>
          <span className="brand-tag">ADR Manager</span>
        </div>
        {directoryName && (
          <div className="folder-indicator" title={`Đang làm việc tại: ${directoryName}`}>
            <FolderOpen size={13} />
            <span>{directoryName}</span>
          </div>
        )}
      </div>

      <div className="header-actions">
        <button
          className="btn btn-secondary"
          onClick={onOpenDirectory}
          title="Chọn thư mục docs/adr/ trên máy tính để đọc và ghi trực tiếp"
        >
          <FolderOpen size={14} />
          <span>Mở thư mục</span>
        </button>

        <button
          className="btn btn-secondary"
          onClick={onOpenExport}
          title="Xuất file Markdown gộp toàn bộ ADR"
        >
          <Download size={14} />
          <span>Xuất tệp gộp</span>
        </button>

        <button
          className="btn btn-primary"
          onClick={onNewADR}
          title="Tạo mới một quyết định kiến trúc (tự tăng ID)"
        >
          <Plus size={14} />
          <span>Thêm ADR</span>
        </button>

        <button
          className="btn-icon"
          onClick={onToggleTheme}
          title={`Chuyển sang giao diện ${theme === 'dark' ? 'sáng' : 'tối'}`}
          aria-label="Toggle Theme"
        >
          {theme === 'dark' ? <Sun size={16} /> : <Moon size={16} />}
        </button>
      </div>
    </header>
  );
};
