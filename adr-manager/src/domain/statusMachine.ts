import { ADRDocument, ADRStatus, ADRHistoryEntry } from './types.ts';

export interface TransitionValidationResult {
  allowed: boolean;
  reason?: string;
}

export function validateStatusTransition(
  doc: ADRDocument,
  newStatus: ADRStatus,
  decisionNoteOverride?: string,
  supersededByOverride?: string | null
): TransitionValidationResult {
  const currentStatus = doc.frontmatter.status;
  const note = (decisionNoteOverride !== undefined ? decisionNoteOverride : (doc.frontmatter.decisionNote || '')).trim();
  const openQ = (doc.frontmatter.openQuestion || '').trim();
  const supersededBy = supersededByOverride !== undefined ? supersededByOverride : doc.frontmatter.supersededBy;

  if (currentStatus === newStatus) {
    return { allowed: true };
  }

  // Chốt quyết định sang Accepted: nếu có câu hỏi mở, bắt buộc phải có ghi chú quyết định
  if (newStatus === 'Accepted') {
    if (openQ.length > 0 && note.length === 0) {
      return {
        allowed: false,
        reason: 'Không thể đánh dấu Accepted khi còn câu hỏi mở mà chưa có ghi chú quyết định (decision note).',
      };
    }
  }

  // Chuyển sang Superseded: bắt buộc phải có ADR thay thế (supersededBy)
  if (newStatus === 'Superseded') {
    if (!supersededBy || supersededBy.trim().length === 0) {
      return {
        allowed: false,
        reason: 'Khi đánh dấu một ADR là Superseded, bắt buộc phải chọn ADR thay thế (supersededBy).',
      };
    }
    if (supersededBy === doc.frontmatter.id) {
      return {
        allowed: false,
        reason: 'Một ADR không thể tự thay thế chính nó.',
      };
    }
  }

  return { allowed: true };
}

export function applyStatusTransition(
  doc: ADRDocument,
  newStatus: ADRStatus,
  note?: string,
  supersededBy?: string | null
): ADRDocument {
  const validation = validateStatusTransition(doc, newStatus, note, supersededBy);
  if (!validation.allowed) {
    throw new Error(validation.reason);
  }

  const today = new Date().toISOString().split('T')[0];
  const prevStatus = doc.frontmatter.status;

  const newHistoryEntry: ADRHistoryEntry = {
    date: today,
    from: prevStatus,
    to: newStatus,
    note: note || undefined,
  };

  const updatedFrontmatter = {
    ...doc.frontmatter,
    status: newStatus,
    decisionNote: note !== undefined ? note : doc.frontmatter.decisionNote,
    supersededBy: supersededBy !== undefined ? supersededBy : doc.frontmatter.supersededBy,
    history: [...(doc.frontmatter.history || []), newHistoryEntry],
  };

  return {
    ...doc,
    frontmatter: updatedFrontmatter,
    isDirty: true,
  };
}
