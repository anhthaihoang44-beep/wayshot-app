import { describe, it, expect } from 'vitest';
import { parseADR } from '../data/parser.ts';
import { serializeADR } from '../data/serializer.ts';
import { SEED_RAW_FILES } from '../data/seedData.ts';

describe('ADR Parser & Serializer (Round-trip & Preservation)', () => {
  it('thực hiện round-trip thành công trên các seed file', () => {
    for (const [filename, rawText] of Object.entries(SEED_RAW_FILES)) {
      const doc = parseADR(rawText, filename);

      expect(doc.frontmatter.id).toMatch(/^ADR-\d{3}$/);
      expect(doc.frontmatter.title.length).toBeGreaterThan(0);
      expect(['Proposed', 'Accepted', 'Rejected', 'Superseded']).toContain(doc.frontmatter.status);

      const serialized = serializeADR(doc);
      const reParsed = parseADR(serialized, filename);

      expect(reParsed.frontmatter.id).toBe(doc.frontmatter.id);
      expect(reParsed.frontmatter.title).toBe(doc.frontmatter.title);
      expect(reParsed.frontmatter.status).toBe(doc.frontmatter.status);
      expect(reParsed.frontmatter.openQuestion).toBe(doc.frontmatter.openQuestion);
      expect(reParsed.frontmatter.decisionNote).toBe(doc.frontmatter.decisionNote);
      expect(reParsed.frontmatter.supersedes).toEqual(doc.frontmatter.supersedes);
      expect(reParsed.frontmatter.supersededBy).toBe(doc.frontmatter.supersededBy);
      expect(reParsed.frontmatter.relatedTo).toEqual(doc.frontmatter.relatedTo);
      expect(reParsed.content.trim()).toBe(doc.content.trim());
    }
  });

  it('bảo toàn các trường tùy chỉnh lạ (custom fields) không bị mất', () => {
    const rawWithCustom = `---
id: ADR-999
title: Thử nghiệm custom field
status: Proposed
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: []
openQuestion: ""
decisionNote: ""
history: []
author: "Nguyen Van A"
priority: "High"
reviewedBy:
  - "Dev Lead"
  - "Security Engineer"
---

## Bối cảnh
Nội dung thử nghiệm.
`;

    const doc = parseADR(rawWithCustom, 'ADR-999-custom.md');
    expect(doc.frontmatter.customFields).toBeDefined();
    expect(doc.frontmatter.customFields?.author).toBe('Nguyen Van A');
    expect(doc.frontmatter.customFields?.priority).toBe('High');

    const serialized = serializeADR(doc);
    expect(serialized).toContain('author: Nguyen Van A');
    expect(serialized).toContain('priority: High');

    const reParsed = parseADR(serialized, 'ADR-999-custom.md');
    expect(reParsed.frontmatter.customFields?.author).toBe('Nguyen Van A');
  });

  it('xử lý an toàn file thiếu frontmatter và gán giá trị mặc định hợp lệ', () => {
    const rawNoFrontmatter = `# Tiêu đề file thuần Markdown

## Bối cảnh
Nội dung bối cảnh không có frontmatter.
`;

    const doc = parseADR(rawNoFrontmatter, 'ADR-042-test.md');
    expect(doc.frontmatter.id).toBe('ADR-042');
    expect(doc.frontmatter.title).toBe('Tiêu đề file thuần Markdown');
    expect(doc.frontmatter.status).toBe('Proposed');
    expect(doc.frontmatter.openQuestion).toBe('');
    expect(doc.frontmatter.decisionNote).toBe('');
  });
});
