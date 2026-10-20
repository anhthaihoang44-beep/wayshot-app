export type ADRStatus = 'Proposed' | 'Accepted' | 'Rejected' | 'Superseded';

export interface ADRHistoryEntry {
  date: string; // YYYY-MM-DD
  from: ADRStatus | null;
  to: ADRStatus;
  note?: string;
}

export interface ADRFrontmatter {
  id: string; // e.g. "ADR-004"
  title: string;
  status: ADRStatus;
  date: string;
  supersedes: string[];
  supersededBy: string | null;
  relatedTo: string[];
  openQuestion?: string;
  decisionNote?: string;
  history: ADRHistoryEntry[];
  customFields?: Record<string, unknown>;
}

export interface ADRDocument {
  frontmatter: ADRFrontmatter;
  content: string; // Markdown body below frontmatter
  filename: string; // e.g. "ADR-004-platform-rendering-engine.md"
  originalRaw: string;
  isDirty?: boolean;
  fileHandle?: FileSystemFileHandle;
}

export interface ADRFilter {
  query: string;
  status: ADRStatus | 'ALL';
  hasOpenQuestionOnly: boolean;
}

export interface StorageAdapter {
  isSupported(): boolean;
  openDirectory(): Promise<ADRDocument[]>;
  saveFile(doc: ADRDocument): Promise<void>;
  createFile(doc: ADRDocument): Promise<void>;
  deleteFile(filename: string): Promise<void>;
}
