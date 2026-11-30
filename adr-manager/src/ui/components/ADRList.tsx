import React from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { ADRListItem } from './ADRListItem.tsx';
import { FileQuestion } from 'lucide-react';

interface ADRListProps {
  docs: ADRDocument[];
  selectedId: string | null;
  onSelect: (id: string) => void;
}

export const ADRList: React.FC<ADRListProps> = ({
  docs,
  selectedId,
  onSelect,
}) => {
  if (docs.length === 0) {
    return (
      <div className="adr-list-empty">
        <FileQuestion size={32} style={{ marginBottom: 12, opacity: 0.5 }} />
        <div>Không tìm thấy ADR nào phù hợp với bộ lọc hiện tại.</div>
      </div>
    );
  }

  return (
    <div className="adr-list">
      {docs.map((doc) => (
        <ADRListItem
          key={doc.frontmatter.id}
          doc={doc}
          isSelected={doc.frontmatter.id === selectedId}
          onSelect={() => onSelect(doc.frontmatter.id)}
        />
      ))}
    </div>
  );
};
