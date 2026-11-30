import React from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { Link2, X, Plus } from 'lucide-react';

interface RelationsSectionProps {
  currentDoc: ADRDocument;
  allDocs: ADRDocument[];
  onChange: (updatedFrontmatter: ADRDocument['frontmatter']) => void;
  onNavigateToADR: (id: string) => void;
}

export const RelationsSection: React.FC<RelationsSectionProps> = ({
  currentDoc,
  allDocs,
  onChange,
  onNavigateToADR,
}) => {
  const { supersedes, supersededBy, relatedTo } = currentDoc.frontmatter;

  // Lọc danh sách các ADR khác (không phải chính nó)
  const otherDocs = allDocs.filter((d) => d.frontmatter.id !== currentDoc.frontmatter.id);

  const handleAddRelated = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const val = e.target.value;
    if (!val || relatedTo.includes(val)) return;
    onChange({
      ...currentDoc.frontmatter,
      relatedTo: [...relatedTo, val],
    });
    e.target.value = '';
  };

  const handleRemoveRelated = (idToRemove: string) => {
    onChange({
      ...currentDoc.frontmatter,
      relatedTo: relatedTo.filter((id) => id !== idToRemove),
    });
  };

  const handleAddSupersedes = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const val = e.target.value;
    if (!val || supersedes.includes(val)) return;
    onChange({
      ...currentDoc.frontmatter,
      supersedes: [...supersedes, val],
    });
    e.target.value = '';
  };

  const handleRemoveSupersedes = (idToRemove: string) => {
    onChange({
      ...currentDoc.frontmatter,
      supersedes: supersedes.filter((id) => id !== idToRemove),
    });
  };

  const handleSupersededByChange = (e: React.ChangeEvent<HTMLSelectElement>) => {
    const val = e.target.value || null;
    onChange({
      ...currentDoc.frontmatter,
      supersededBy: val,
    });
  };

  return (
    <div className="relations-card">
      <div style={{ display: 'flex', alignItems: 'center', gap: 6, fontWeight: 700, fontSize: 13 }}>
        <Link2 size={15} style={{ color: 'var(--accent-primary)' }} />
        <span>Quan hệ giữa các quyết định kiến trúc</span>
      </div>

      {/* Related To */}
      <div className="form-group">
        <label className="form-label">
          <span>Liên quan tới (relatedTo):</span>
        </label>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <div className="relation-chips" style={{ flex: 1 }}>
            {relatedTo.length === 0 && (
              <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>Không có liên kết</span>
            )}
            {relatedTo.map((id) => (
              <span key={id} className="relation-chip">
                <span onClick={() => onNavigateToADR(id)} title="Xem ADR này">
                  {id}
                </span>
                <X size={12} className="relation-chip-remove" onClick={() => handleRemoveRelated(id)} />
              </span>
            ))}
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
            <Plus size={14} style={{ color: 'var(--text-muted)' }} />
            <select className="form-select" style={{ padding: '4px 8px', fontSize: 12 }} onChange={handleAddRelated} value="">
              <option value="">Thêm liên kết...</option>
              {otherDocs
                .filter((d) => !relatedTo.includes(d.frontmatter.id))
                .map((d) => (
                  <option key={d.frontmatter.id} value={d.frontmatter.id}>
                    {d.frontmatter.id}: {d.frontmatter.title}
                  </option>
                ))}
            </select>
          </div>
        </div>
      </div>

      {/* Superseded By */}
      <div className="form-group">
        <label className="form-label">
          <span>Được thay thế bởi (supersededBy):</span>
        </label>
        <select
          className="form-select"
          value={supersededBy || ''}
          onChange={handleSupersededByChange}
        >
          <option value="">(Không có - Vẫn còn hiệu lực)</option>
          {otherDocs.map((d) => (
            <option key={d.frontmatter.id} value={d.frontmatter.id}>
              {d.frontmatter.id}: {d.frontmatter.title}
            </option>
          ))}
        </select>
      </div>

      {/* Supersedes */}
      <div className="form-group">
        <label className="form-label">
          <span>Thay thế cho các ADR cũ (supersedes):</span>
        </label>
        <div style={{ display: 'flex', gap: 8, alignItems: 'center' }}>
          <div className="relation-chips" style={{ flex: 1 }}>
            {supersedes.length === 0 && (
              <span style={{ fontSize: 12, color: 'var(--text-muted)' }}>Chưa thay thế ADR nào</span>
            )}
            {supersedes.map((id) => (
              <span key={id} className="relation-chip">
                <span onClick={() => onNavigateToADR(id)} title="Xem ADR này">
                  {id}
                </span>
                <X size={12} className="relation-chip-remove" onClick={() => handleRemoveSupersedes(id)} />
              </span>
            ))}
          </div>

          <div style={{ display: 'flex', alignItems: 'center', gap: 4 }}>
            <Plus size={14} style={{ color: 'var(--text-muted)' }} />
            <select className="form-select" style={{ padding: '4px 8px', fontSize: 12 }} onChange={handleAddSupersedes} value="">
              <option value="">Thêm ADR bị thay thế...</option>
              {otherDocs
                .filter((d) => !supersedes.includes(d.frontmatter.id))
                .map((d) => (
                  <option key={d.frontmatter.id} value={d.frontmatter.id}>
                    {d.frontmatter.id}: {d.frontmatter.title}
                  </option>
                ))}
            </select>
          </div>
        </div>
      </div>
    </div>
  );
};
