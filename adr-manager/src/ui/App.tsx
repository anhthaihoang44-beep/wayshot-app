import React, { useState, useEffect } from 'react';
import { useADRStore } from './hooks/useADRStore.ts';
import { Header } from './components/Header.tsx';
import { ProgressBar } from './components/ProgressBar.tsx';
import { SearchFilter } from './components/SearchFilter.tsx';
import { ADRList } from './components/ADRList.tsx';
import { ADRDetail } from './components/ADRDetail.tsx';
import { CloseDecisionModal } from './components/CloseDecisionModal.tsx';
import { DeleteConfirmModal } from './components/DeleteConfirmModal.tsx';
import { ExportModal } from './components/ExportModal.tsx';

export const App: React.FC = () => {
  const {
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
    changeStatus,
    toggleTheme,
  } = useADRStore();

  const [isCloseModalOpen, setIsCloseModalOpen] = useState(false);
  const [isDeleteModalOpen, setIsDeleteModalOpen] = useState(false);
  const [isExportModalOpen, setIsExportModalOpen] = useState(false);

  // Phím tắt toàn cục: Ctrl+S để lưu ngay, Phím mũi tên lên/xuống chuyển ADR
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      // Ctrl+S / Cmd+S
      if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === 's') {
        e.preventDefault();
        if (selectedDoc) {
          persistDoc(selectedDoc);
        }
      }

      // Phím mũi tên khi không gõ trong input/textarea
      const activeTag = document.activeElement?.tagName.toLowerCase();
      if (activeTag !== 'input' && activeTag !== 'textarea' && activeTag !== 'select') {
        if (e.key === 'ArrowDown') {
          e.preventDefault();
          const currentIndex = filteredDocs.findIndex((d) => d.frontmatter.id === selectedId);
          if (currentIndex < filteredDocs.length - 1) {
            setSelectedId(filteredDocs[currentIndex + 1].frontmatter.id);
          }
        } else if (e.key === 'ArrowUp') {
          e.preventDefault();
          const currentIndex = filteredDocs.findIndex((d) => d.frontmatter.id === selectedId);
          if (currentIndex > 0) {
            setSelectedId(filteredDocs[currentIndex - 1].frontmatter.id);
          }
        }
      }
    };

    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [selectedDoc, filteredDocs, selectedId, persistDoc, setSelectedId]);

  return (
    <div className="app-container">
      {/* Header */}
      <Header
        directoryName={directoryName}
        theme={theme}
        onOpenDirectory={openDirectory}
        onNewADR={() => createNewADR()}
        onOpenExport={() => setIsExportModalOpen(true)}
        onToggleTheme={toggleTheme}
      />

      {/* Main split view */}
      <div className={`main-content ${selectedId ? 'has-selection' : ''}`}>
        {/* Left Sidebar */}
        <aside className="sidebar">
          <div className="sidebar-header">
            <ProgressBar
              acceptedCount={acceptedCount}
              proposedCount={proposedCount}
              totalCount={totalCount}
            />
            <SearchFilter
              filter={filter}
              openQuestionsCount={openQuestionsCount}
              onFilterChange={setFilter}
            />
          </div>

          <ADRList
            docs={filteredDocs}
            selectedId={selectedId}
            onSelect={(id) => setSelectedId(id)}
          />
        </aside>

        {/* Right Detail Panel */}
        <main className="detail-area">
          <ADRDetail
            doc={selectedDoc}
            allDocs={docs}
            isSaving={isSaving}
            lastSaved={lastSaved}
            onChange={(updated) => updateDoc(updated)}
            onStatusChange={(id, status) => changeStatus(id, status)}
            onRequestCloseDecision={() => setIsCloseModalOpen(true)}
            onRequestDelete={() => setIsDeleteModalOpen(true)}
            onNavigateToADR={(id) => setSelectedId(id)}
            onBackToList={() => setSelectedId(null)}
          />
        </main>
      </div>

      {/* Modals */}
      {selectedDoc && (
        <>
          <CloseDecisionModal
            doc={selectedDoc}
            isOpen={isCloseModalOpen}
            onClose={() => setIsCloseModalOpen(false)}
            onConfirm={(note) => closeDecision(selectedDoc.frontmatter.id, note)}
          />

          <DeleteConfirmModal
            doc={selectedDoc}
            isOpen={isDeleteModalOpen}
            onClose={() => setIsDeleteModalOpen(false)}
            onConfirm={() => deleteADR(selectedDoc)}
          />
        </>
      )}

      <ExportModal
        docs={docs}
        isOpen={isExportModalOpen}
        onClose={() => setIsExportModalOpen(false)}
      />
    </div>
  );
};
