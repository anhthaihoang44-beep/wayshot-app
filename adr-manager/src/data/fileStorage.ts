import { ADRDocument } from '../domain/types.ts';
import { parseADR } from './parser.ts';
import { serializeADR } from './serializer.ts';
import { getSeedADRs } from './seedData.ts';

export class FileSystemStorage {
  private directoryHandle: FileSystemDirectoryHandle | null = null;

  public isSupported(): boolean {
    return typeof window !== 'undefined' && 'showDirectoryPicker' in window;
  }

  public getDirectoryName(): string | null {
    return this.directoryHandle ? this.directoryHandle.name : null;
  }

  public async pickDirectory(): Promise<ADRDocument[]> {
    if (!this.isSupported()) {
      throw new Error('Trình duyệt hiện tại không hỗ trợ File System Access API. Dùng chế độ xem seed / xuất file.');
    }

    try {
      this.directoryHandle = await (window as unknown as {
        showDirectoryPicker: (options?: { mode?: 'read' | 'readwrite' }) => Promise<FileSystemDirectoryHandle>;
      }).showDirectoryPicker({ mode: 'readwrite' });
    } catch (err) {
      if ((err as Error).name === 'AbortError') {
        throw new Error('Đã huỷ chọn thư mục.');
      }
      throw err;
    }

    return this.readCurrentDirectory();
  }

  public async readCurrentDirectory(): Promise<ADRDocument[]> {
    if (!this.directoryHandle) {
      return getSeedADRs();
    }

    const docs: ADRDocument[] = [];
    // Iterate entries
    const dir = this.directoryHandle as unknown as {
      values: () => AsyncIterable<FileSystemHandle>;
    };

    for await (const entry of dir.values()) {
      if (entry.kind === 'file' && entry.name.toLowerCase().endsWith('.md')) {
        // Chỉ đọc các file bắt đầu bằng ADR- hoặc là file Markdown
        if (/^ADR-/i.test(entry.name)) {
          const fileHandle = entry as unknown as FileSystemFileHandle;
          const file = await fileHandle.getFile();
          const text = await file.text();
          const doc = parseADR(text, entry.name);
          doc.fileHandle = fileHandle;
          docs.push(doc);
        }
      }
    }

    // Sắp xếp theo ID tự nhiên
    docs.sort((a, b) => {
      const numA = parseInt(a.frontmatter.id.replace(/\D/g, ''), 10) || 0;
      const numB = parseInt(b.frontmatter.id.replace(/\D/g, ''), 10) || 0;
      return numA - numB;
    });

    return docs;
  }

  public async saveDocument(doc: ADRDocument): Promise<void> {
    const rawContent = serializeADR(doc);

    if (doc.fileHandle) {
      const writable = await (doc.fileHandle as unknown as {
        createWritable: () => Promise<FileSystemWritableFileStream>;
      }).createWritable();
      await writable.write(rawContent);
      await writable.close();
      doc.originalRaw = rawContent;
      doc.isDirty = false;
      return;
    }

    if (this.directoryHandle) {
      const fileHandle = await this.directoryHandle.getFileHandle(doc.filename, { create: true });
      const writable = await (fileHandle as unknown as {
        createWritable: () => Promise<FileSystemWritableFileStream>;
      }).createWritable();
      await writable.write(rawContent);
      await writable.close();
      doc.fileHandle = fileHandle;
      doc.originalRaw = rawContent;
      doc.isDirty = false;
      return;
    }

    // Fallback: Tải file về máy nếu không có directory handle
    this.downloadFile(doc.filename, rawContent);
    doc.originalRaw = rawContent;
    doc.isDirty = false;
  }

  public async createDocument(doc: ADRDocument): Promise<ADRDocument> {
    const rawContent = serializeADR(doc);

    if (this.directoryHandle) {
      const fileHandle = await this.directoryHandle.getFileHandle(doc.filename, { create: true });
      const writable = await (fileHandle as unknown as {
        createWritable: () => Promise<FileSystemWritableFileStream>;
      }).createWritable();
      await writable.write(rawContent);
      await writable.close();
      return {
        ...doc,
        fileHandle,
        originalRaw: rawContent,
        isDirty: false,
      };
    }

    // Fallback
    this.downloadFile(doc.filename, rawContent);
    return {
      ...doc,
      originalRaw: rawContent,
      isDirty: false,
    };
  }

  public async deleteDocument(doc: ADRDocument): Promise<void> {
    if (this.directoryHandle) {
      await this.directoryHandle.removeEntry(doc.filename);
      return;
    }
  }

  public downloadFile(filename: string, content: string): void {
    const blob = new Blob([content], { type: 'text/markdown;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = filename;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    URL.revokeObjectURL(url);
  }

  public exportConsolidatedMarkdown(docs: ADRDocument[]): string {
    const today = new Date().toISOString().split('T')[0];
    const lines: string[] = [
      '# WayShot: Toàn Bộ Quyết Định Kiến Trúc (Architecture Decision Records)',
      '',
      `> *Tài liệu gộp tự động tạo ngày: ${today}*`,
      '',
      '---',
      '',
    ];

    for (const doc of docs) {
      const serialized = serializeADR(doc);
      lines.push(serialized);
      lines.push('');
      lines.push('---');
      lines.push('');
    }

    return lines.join('\n');
  }
}

export const fileStorage = new FileSystemStorage();
