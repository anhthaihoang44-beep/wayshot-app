import { useState, useEffect, useCallback, useRef } from 'react';
import { ADRDocument, ADRFilter, ADRStatus } from '../../domain/types.ts';
import { fileStorage } from '../../data/fileStorage.ts';
import { getSeedADRs } from '../../data/seedData.ts';
import { getNextADRId, generateFilename } from '../../domain/idGenerator.ts';
import { applyStatusTransition } from '../../domain/statusMachine.ts';

export function useADRStore() {
  const [docs, setDocs] = useState<ADRDocument[]>(() => getSeedADRs());
  const [selectedId, setSelectedId] = useState<string | null>('ADR-001');
  const [filter, setFilter] = useState<ADRFilter>({
    query: '',
    status: 'ALL',
    hasOpenQuestionOnly: false,
  });
  const [isSaving, setIsSaving] = useState(false);
  const [lastSaved, setLastSaved] = useState<string | null>(null);
  const [directoryName, setDirectoryName] = useState<string | null>(null);
  const [theme, setTheme] = useState<'dark' | 'light'>(() => {
    if (typeof window !== 'undefined') {
      const savedTheme = localStorage.getItem('wayshot_adr_theme');
      if (savedTheme === 'light' || savedTheme === 'dark') return savedTheme;
      return window.matchMedia('(prefers-color-scheme: light)').matches ? 'light' : 'dark';
    }
    return 'dark';
  });

  const saveTimeoutRef = useRef<number | null>(null);

  // Áp dụng theme vào thẻ HTML
  useEffect(() => {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem('wayshot_adr_theme', theme);
  }, [theme]);

  const toggleTheme = useCallback(() => {
    setTheme((prev) => (prev === 'dark' ? 'light' : 'dark'));
  }, []);

  const selectedDoc = docs.find((d) => d.frontmatter.id === selectedId) || null;

  // Lưu file thực tế
  const persistDoc = useCallback(async (docToSave: ADRDocument) => {
    setIsSaving(true);
    try {
      await fileStorage.saveDocument(docToSave);
      const timeStr = new Date().toLocaleTimeString('vi-VN');
      setLastSaved(`Đã lưu lúc ${timeStr}`);
      setDocs((prevDocs) =>
        prevDocs.map((d) => (d.frontmatter.id === docToSave.frontmatter.id ? { ...docToSave, isDirty: false } : d))
      );
    } catch (err) {
      console.error('Lỗi khi lưu ADR:', err);
    } finally {
      setIsSaving(false);
    }
  }, []);

  // Update doc và trigger debounce lưu
  const updateDoc = useCallback(
    (updatedDoc: ADRDocument, immediateSave = false) => {
      setDocs((prevDocs) =>
        prevDocs.map((d) => (d.frontmatter.id === updatedDoc.frontmatter.id ? { ...updatedDoc, isDirty: true } : d))
      );

      if (saveTimeoutRef.current) {
        clearTimeout(saveTimeoutRef.current);
      }

      if (immediateSave) {
        persistDoc(updatedDoc);
      } else {
        setIsSaving(true);
        saveTimeoutRef.current = window.setTimeout(() => {
          persistDoc(updatedDoc);
        }, 800);
      }
    },
    [persistDoc]
  );

  // Mở thư mục local
  const openDirectory = useCallback(async () => {
    try {
      const loadedDocs = await fileStorage.pickDirectory();
      setDocs(loadedDocs);
      setDirectoryName(fileStorage.getDirectoryName() || 'docs/adr');
      if (loadedDocs.length > 0) {
        setSelectedId(loadedDocs[0].frontmatter.id);
      }
    } catch (err) {
      console.warn((err as Error).message);
    }
  }, []);

  // Thêm mới ADR
  const createNewADR = useCallback(
    async (title: string = 'Quyết định kiến trúc mới') => {
      const existingIds = docs.map((d) => d.frontmatter.id);
      const nextId = getNextADRId(existingIds);
      const filename = generateFilename(nextId, title);
      const today = new Date().toISOString().split('T')[0];

      const newDoc: ADRDocument = {
        frontmatter: {
          id: nextId,
          title,
          status: 'Proposed',
          date: today,
          supersedes: [],
          supersededBy: null,
          relatedTo: [],
          openQuestion: '',
          decisionNote: '',
          history: [{ date: today, from: null, to: 'Proposed' }],
        },
        content: `## Bối cảnh\nMô tả vấn đề và bối cảnh cần ra quyết định.\n\n## Quyết định\nNêu rõ quyết định đã lựa chọn.\n\n## Hệ quả\n- **Tích cực**: \n- **Thách thức**: \n\n## Phương án đã loại\n- \n`,
        filename,
        originalRaw: '',
        isDirty: true,
      };

      try {
        const created = await fileStorage.createDocument(newDoc);
        setDocs((prev) => [...prev, created]);
        setSelectedId(created.frontmatter.id);
      } catch (err) {
        console.error('Lỗi tạo ADR:', err);
      }
    },
    [docs]
  );

  // Xoá ADR
  const deleteADR = useCallback(
    async (docToDelete: ADRDocument) => {
      try {
        await fileStorage.deleteDocument(docToDelete);
        setDocs((prev) => {
          const filtered = prev.filter((d) => d.frontmatter.id !== docToDelete.frontmatter.id);
          if (selectedId === docToDelete.frontmatter.id) {
            setSelectedId(filtered.length > 0 ? filtered[0].frontmatter.id : null);
          }
          return filtered;
        });
      } catch (err) {
        console.error('Lỗi khi xoá ADR:', err);
      }
    },
    [selectedId]
  );

  // Chốt quyết định sang Accepted
  const closeDecision = useCallback(
    (id: string, decisionNote: string) => {
      const doc = docs.find((d) => d.frontmatter.id === id);
      if (!doc) return;

      const updated = applyStatusTransition(doc, 'Accepted', decisionNote);
      updateDoc(updated, true);
    },
    [docs, updateDoc]
  );

  // Chuyển sang Superseded
  const markSuperseded = useCallback(
    (id: string, supersededById: string) => {
      const doc = docs.find((d) => d.frontmatter.id === id);
      if (!doc) return;

      const updated = applyStatusTransition(doc, 'Superseded', undefined, supersededById);
      updateDoc(updated, true);

      // Cập nhật ADR thay thế để thêm id vào supersedes của nó
      const supersedingDoc = docs.find((d) => d.frontmatter.id === supersededById);
      if (supersedingDoc && !supersedingDoc.frontmatter.supersedes.includes(id)) {
        const updatedSuperseding: ADRDocument = {
          ...supersedingDoc,
          frontmatter: {
            ...supersedingDoc.frontmatter,
            supersedes: [...supersedingDoc.frontmatter.supersedes, id],
          },
          isDirty: true,
        };
        updateDoc(updatedSuperseding, true);
      }
    },
    [docs, updateDoc]
  );

  // Thay đổi trạng thái thông thường
  const changeStatus = useCallback(
    (id: string, newStatus: ADRStatus, note?: string) => {
      const doc = docs.find((d) => d.frontmatter.id === id);
      if (!doc) return;

      const updated = applyStatusTransition(doc, newStatus, note);
      updateDoc(updated, true);
    },
    [docs, updateDoc]
  );

  // Lọc danh sách
  const filteredDocs = docs.filter((doc) => {
    // Lọc theo trạng thái
    if (filter.status !== 'ALL' && doc.frontmatter.status !== filter.status) {
      return false;
    }
    // Lọc theo câu hỏi mở
    if (filter.hasOpenQuestionOnly && (!doc.frontmatter.openQuestion || doc.frontmatter.openQuestion.trim() === '')) {
      return false;
    }
    // Lọc theo từ khoá tìm kiếm (full-text)
    if (filter.query.trim()) {
      const q = filter.query.toLowerCase().trim();
      const matchId = doc.frontmatter.id.toLowerCase().includes(q);
      const matchTitle = doc.frontmatter.title.toLowerCase().includes(q);
      const matchOpenQ = (doc.frontmatter.openQuestion || '').toLowerCase().includes(q);
      const matchDecisionNote = (doc.frontmatter.decisionNote || '').toLowerCase().includes(q);
      const matchContent = doc.content.toLowerCase().includes(q);
      return matchId || matchTitle || matchOpenQ || matchDecisionNote || matchContent;
    }
    return true;
  });

  // Thống kê tiến độ
  const totalCount = docs.length;
  const acceptedCount = docs.filter((d) => d.frontmatter.status === 'Accepted').length;
  const proposedCount = docs.filter((d) => d.frontmatter.status === 'Proposed').length;
  const openQuestionsCount = docs.filter(
    (d) => d.frontmatter.openQuestion && d.frontmatter.openQuestion.trim().length > 0
  ).length;

  return {
    docs,
    filteredDocs,
    selectedId,
    selectedDoc,
    filter,
    isSaving,
    lastSaved,
    directoryName,
    theme,
    totalCount,
    acceptedCount,
    proposedCount,
    openQuestionsCount,
    setSelectedId,
    setFilter,
    updateDoc,
    persistDoc,
    openDirectory,
    createNewADR,
    deleteADR,
    closeDecision,
    markSuperseded,
    changeStatus,
    toggleTheme,
  };
}
