import React from 'react';
import { ADRDocument } from '../../domain/types.ts';
import { RelationsSection } from './RelationsSection.tsx';
import { HelpCircle, CheckCircle } from 'lucide-react';

interface ADREditorProps {
  doc: ADRDocument;
  allDocs: ADRDocument[];
  onChange: (updatedDoc: ADRDocument) => void;
  onNavigateToADR: (id: string) => void;
  onRequestCloseDecision: () => void;
}

export const ADREditor: React.FC<ADREditorProps> = ({
  doc,
  allDocs,
  onChange,
  onNavigateToADR,
  onRequestCloseDecision,
}) => {
  const { title, date, openQuestion, decisionNote } = doc.frontmatter;
  const hasOpenQuestion = Boolean(openQuestion && openQuestion.trim().length > 0);

  const handleTitleChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    onChange({
      ...doc,
      frontmatter: {
        ...doc.frontmatter,
        title: e.target.value,
      },
      isDirty: true,
    });
  };

  const handleDateChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    onChange({
      ...doc,
      frontmatter: {
        ...doc.frontmatter,
        date: e.target.value,
      },
      isDirty: true,
    });
  };

  const handleOpenQuestionChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    onChange({
      ...doc,
      frontmatter: {
        ...doc.frontmatter,
        openQuestion: e.target.value,
      },
      isDirty: true,
    });
  };

  const handleDecisionNoteChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    onChange({
      ...doc,
      frontmatter: {
        ...doc.frontmatter,
        decisionNote: e.target.value,
      },
      isDirty: true,
    });
  };

  const handleContentChange = (e: React.ChangeEvent<HTMLTextAreaElement>) => {
    onChange({
      ...doc,
      content: e.target.value,
      isDirty: true,
    });
  };

  const handleRelationsChange = (updatedFrontmatter: ADRDocument['frontmatter']) => {
    onChange({
      ...doc,
      frontmatter: updatedFrontmatter,
      isDirty: true,
    });
  };

  return (
    <div className="form-section">
      {hasOpenQuestion && (
        <div className="open-question-banner">
          <HelpCircle size={20} className="open-question-banner-icon" />
          <div className="open-question-banner-content">
            <div className="open-question-banner-title">Câu hỏi cần chốt:</div>
            <div className="open-question-banner-text">{openQuestion}</div>
          </div>
          <button
            type="button"
            className="btn btn-accent"
            onClick={onRequestCloseDecision}
            style={{ fontSize: 12, padding: '6px 12px' }}
          >
            <CheckCircle size={13} />
            <span>Chốt câu hỏi này</span>
          </button>
        </div>
      )}

      {/* Row: Title & Date */}
      <div className="form-row">
        <div className="form-group" style={{ gridColumn: 'span 2' }}>
          <label className="form-label" htmlFor="field-title">
            <span>Tiêu đề quyết định</span>
          </label>
          <input
            id="field-title"
            type="text"
            className="form-input"
            value={title}
            onChange={handleTitleChange}
            placeholder="Nhập tiêu đề quyết định kiến trúc..."
          />
        </div>

        <div className="form-group">
          <label className="form-label" htmlFor="field-date">
            <span>Ngày tạo (YYYY-MM-DD)</span>
          </label>
          <input
            id="field-date"
            type="date"
            className="form-input"
            value={date}
            onChange={handleDateChange}
          />
        </div>
      </div>

      {/* Open Question & Decision Note */}
      <div className="form-row">
        <div className="form-group">
          <label className="form-label" htmlFor="field-open-question">
            <span>Câu hỏi cần chốt (openQuestion)</span>
          </label>
          <textarea
            id="field-open-question"
            className="form-textarea"
            rows={2}
            value={openQuestion || ''}
            onChange={handleOpenQuestionChange}
            placeholder="Ví dụ: Android: chốt OpenGL ES hay AGSL? minSdk hiện tại là bao nhiêu?"
          />
        </div>

        <div className="form-group">
          <label className="form-label" htmlFor="field-decision-note">
            <span>Ghi chú quyết định (decisionNote)</span>
          </label>
          <textarea
            id="field-decision-note"
            className="form-textarea"
            rows={2}
            value={decisionNote || ''}
            onChange={handleDecisionNoteChange}
            placeholder="Ghi chú lý do hoặc kết quả sau khi đã thống nhất..."
          />
        </div>
      </div>

      {/* Relations Section */}
      <RelationsSection
        currentDoc={doc}
        allDocs={allDocs}
        onChange={handleRelationsChange}
        onNavigateToADR={onNavigateToADR}
      />

      {/* Markdown Body Editor */}
      <div className="form-group">
        <label className="form-label" htmlFor="field-content">
          <span>Nội dung Markdown (Bối cảnh, Quyết định, Hệ quả, Phương án đã loại)</span>
        </label>
        <textarea
          id="field-content"
          className="form-textarea markdown-body-input"
          value={doc.content}
          onChange={handleContentChange}
          placeholder="## Bối cảnh&#10;## Quyết định&#10;## Hệ quả&#10;## Phương án đã loại"
        />
      </div>
    </div>
  );
};
