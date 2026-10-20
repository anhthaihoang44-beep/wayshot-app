import yaml from 'js-yaml';
import { ADRDocument } from '../domain/types.ts';

function formatYamlString(str: string): string {
  if (str === '') return '""';
  if (/[:?#[\]{},&*!|>'"%@`\n]/.test(str) || /^\s|\s$/.test(str)) {
    return JSON.stringify(str);
  }
  return str;
}

function formatFlowArray(arr: string[]): string {
  if (!arr || arr.length === 0) return '[]';
  const items = arr.map((item) => (/[^a-zA-Z0-9_-]/.test(item) ? JSON.stringify(item) : item));
  return `[${items.join(', ')}]`;
}

/**
 * Chuyển đổi đối tượng ADRDocument thành chuỗi Markdown hoàn chỉnh.
 * Bảo tồn định dạng chuẩn, không làm biến đổi vô cớ các dòng không liên quan, giữ git diff sạch.
 */
export function serializeADR(doc: ADRDocument): string {
  const { frontmatter, content } = doc;
  const lines: string[] = ['---'];

  lines.push(`id: ${frontmatter.id}`);
  lines.push(`title: ${formatYamlString(frontmatter.title)}`);
  lines.push(`status: ${frontmatter.status}`);
  lines.push(`date: ${frontmatter.date}`);
  lines.push(`supersedes: ${formatFlowArray(frontmatter.supersedes)}`);
  lines.push(`supersededBy: ${frontmatter.supersededBy ? frontmatter.supersededBy : 'null'}`);
  lines.push(`relatedTo: ${formatFlowArray(frontmatter.relatedTo)}`);
  lines.push(`openQuestion: ${formatYamlString(frontmatter.openQuestion || '')}`);
  lines.push(`decisionNote: ${formatYamlString(frontmatter.decisionNote || '')}`);

  // Format history
  if (frontmatter.history && frontmatter.history.length > 0) {
    lines.push('history:');
    for (const h of frontmatter.history) {
      const fromVal = h.from ? h.from : 'null';
      const notePart = h.note ? `, note: ${formatYamlString(h.note)}` : '';
      lines.push(`  - { date: ${h.date}, from: ${fromVal}, to: ${h.to}${notePart} }`);
    }
  } else {
    lines.push('history: []');
  }

  // Format custom fields nếu có
  if (frontmatter.customFields && Object.keys(frontmatter.customFields).length > 0) {
    const customYaml = yaml.dump(frontmatter.customFields, { indent: 2, lineWidth: -1 }).trim();
    if (customYaml) {
      lines.push(customYaml);
    }
  }

  lines.push('---');

  const body = content.startsWith('\n') ? content : `\n${content}`;
  return `${lines.join('\n')}${body}`;
}
