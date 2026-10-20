import yaml from 'js-yaml';
import { ADRDocument, ADRFrontmatter, ADRStatus, ADRHistoryEntry } from '../domain/types.ts';

/**
 * Phân tích tệp tin Markdown chứa YAML frontmatter.
 * Bảo toàn unknown fields và markdown body, tự động điền giá trị mặc định cho trường thiếu.
 */
export function parseADR(rawText: string, filename: string): ADRDocument {
  const normalized = rawText.replace(/\r\n/g, '\n');
  const frontmatterRegex = /^---\n([\s\S]*?)\n---\n?([\s\S]*)$/;
  const match = normalized.match(frontmatterRegex);

  if (!match) {
    // Trường hợp file không có frontmatter chuẩn
    const fallbackIdMatch = filename.match(/ADR-(\d+)/i);
    const fallbackId = fallbackIdMatch ? `ADR-${fallbackIdMatch[1].padStart(3, '0')}` : 'ADR-000';
    const fallbackTitleMatch = normalized.match(/^#\s+(.+)$/m);
    const fallbackTitle = fallbackTitleMatch ? fallbackTitleMatch[1].trim() : filename.replace(/\.md$/i, '');

    const defaultFm: ADRFrontmatter = {
      id: fallbackId,
      title: fallbackTitle,
      status: 'Proposed',
      date: new Date().toISOString().split('T')[0],
      supersedes: [],
      supersededBy: null,
      relatedTo: [],
      openQuestion: '',
      decisionNote: '',
      history: [{ date: new Date().toISOString().split('T')[0], from: null, to: 'Proposed' }],
    };

    return {
      frontmatter: defaultFm,
      content: normalized,
      filename,
      originalRaw: rawText,
      isDirty: false,
    };
  }

  const yamlStr = match[1];
  const content = match[2];

  let parsedYaml: Record<string, unknown> = {};
  try {
    const loaded = yaml.load(yamlStr);
    if (loaded && typeof loaded === 'object') {
      parsedYaml = loaded as Record<string, unknown>;
    }
  } catch (err) {
    console.warn(`Lỗi parse YAML trong file ${filename}:`, err);
  }

  const knownKeys = new Set([
    'id',
    'title',
    'status',
    'date',
    'supersedes',
    'supersededBy',
    'relatedTo',
    'openQuestion',
    'decisionNote',
    'history',
  ]);

  const customFields: Record<string, unknown> = {};
  for (const [key, value] of Object.entries(parsedYaml)) {
    if (!knownKeys.has(key)) {
      customFields[key] = value;
    }
  }

  const parseString = (val: unknown, fallback: string): string =>
    typeof val === 'string' ? val : val !== undefined && val !== null ? String(val) : fallback;

  const parseStatus = (val: unknown): ADRStatus => {
    const s = String(val).trim();
    if (s === 'Accepted' || s === 'Rejected' || s === 'Superseded') return s;
    return 'Proposed';
  };

  const parseStringArray = (val: unknown): string[] => {
    if (Array.isArray(val)) {
      return val.map((item) => String(item).trim()).filter(Boolean);
    }
    if (typeof val === 'string' && val.trim().length > 0) {
      return [val.trim()];
    }
    return [];
  };

  const parseHistory = (val: unknown): ADRHistoryEntry[] => {
    if (!Array.isArray(val)) return [];
    return val
      .map((entry) => {
        if (!entry || typeof entry !== 'object') return null;
        const e = entry as Record<string, unknown>;
        const date = parseString(e.date, new Date().toISOString().split('T')[0]);
        const from = e.from ? parseStatus(e.from) : null;
        const to = parseStatus(e.to || 'Proposed');
        const note = e.note ? String(e.note) : undefined;
        return { date, from, to, note } as ADRHistoryEntry;
      })
      .filter((e): e is ADRHistoryEntry => e !== null);
  };

  const frontmatter: ADRFrontmatter = {
    id: parseString(parsedYaml.id, filename.match(/ADR-(\d+)/i)?.[0]?.toUpperCase() || 'ADR-000'),
    title: parseString(parsedYaml.title, 'Chưa đặt tiêu đề'),
    status: parseStatus(parsedYaml.status),
    date: parseString(parsedYaml.date, new Date().toISOString().split('T')[0]),
    supersedes: parseStringArray(parsedYaml.supersedes),
    supersededBy: parsedYaml.supersededBy ? String(parsedYaml.supersededBy).trim() : null,
    relatedTo: parseStringArray(parsedYaml.relatedTo),
    openQuestion: parseString(parsedYaml.openQuestion, ''),
    decisionNote: parseString(parsedYaml.decisionNote, ''),
    history: parseHistory(parsedYaml.history),
    customFields: Object.keys(customFields).length > 0 ? customFields : undefined,
  };

  return {
    frontmatter,
    content,
    filename,
    originalRaw: rawText,
    isDirty: false,
  };
}
