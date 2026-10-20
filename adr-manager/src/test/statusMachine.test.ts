import { describe, it, expect } from 'vitest';
import { validateStatusTransition, applyStatusTransition } from '../domain/statusMachine.ts';
import { parseADR } from '../data/parser.ts';

describe('ADR Status State Machine', () => {
  const sampleDoc = parseADR(
    `---
id: ADR-004
title: Render Engine
status: Proposed
date: 2026-10-20
supersedes: []
supersededBy: null
relatedTo: []
openQuestion: "Android dùng OpenGL ES hay AGSL?"
decisionNote: ""
history:
  - { date: 2026-10-20, from: null, to: Proposed }
---

## Bối cảnh
Chọn render engine.
`,
    'ADR-004-render.md'
  );

  it('chặn chuyển sang Accepted nếu còn câu hỏi mở mà chưa có decision note', () => {
    const result = validateStatusTransition(sampleDoc, 'Accepted', '');
    expect(result.allowed).toBe(false);
    expect(result.reason).toContain('Không thể đánh dấu Accepted');

    expect(() => applyStatusTransition(sampleDoc, 'Accepted', '')).toThrow();
  });

  it('cho phép chuyển sang Accepted khi đã điền decision note', () => {
    const note = 'Đã chốt chọn OpenGL ES 2.0/3.0 với custom shader.';
    const result = validateStatusTransition(sampleDoc, 'Accepted', note);
    expect(result.allowed).toBe(true);

    const updated = applyStatusTransition(sampleDoc, 'Accepted', note);
    expect(updated.frontmatter.status).toBe('Accepted');
    expect(updated.frontmatter.decisionNote).toBe(note);
    expect(updated.frontmatter.history.length).toBe(2);
    expect(updated.frontmatter.history[1].to).toBe('Accepted');
    expect(updated.frontmatter.history[1].from).toBe('Proposed');
    expect(updated.frontmatter.history[1].note).toBe(note);
    expect(updated.isDirty).toBe(true);
  });

  it('chặn chuyển sang Superseded nếu chưa chọn ADR thay thế', () => {
    const result = validateStatusTransition(sampleDoc, 'Superseded', undefined, null);
    expect(result.allowed).toBe(false);
    expect(result.reason).toContain('bắt buộc phải chọn ADR thay thế');
  });

  it('chặn ADR tự thay thế chính nó (supersededBy === id)', () => {
    const result = validateStatusTransition(sampleDoc, 'Superseded', undefined, 'ADR-004');
    expect(result.allowed).toBe(false);
    expect(result.reason).toContain('không thể tự thay thế chính nó');
  });

  it('cho phép chuyển sang Superseded khi có ADR thay thế hợp lệ', () => {
    const result = validateStatusTransition(sampleDoc, 'Superseded', undefined, 'ADR-010');
    expect(result.allowed).toBe(true);

    const updated = applyStatusTransition(sampleDoc, 'Superseded', undefined, 'ADR-010');
    expect(updated.frontmatter.status).toBe('Superseded');
    expect(updated.frontmatter.supersededBy).toBe('ADR-010');
  });
});
