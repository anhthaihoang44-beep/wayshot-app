export function getNextADRId(existingIds: string[]): string {
  let maxNum = 0;
  for (const id of existingIds) {
    const match = id.match(/^ADR-(\d+)$/i);
    if (match) {
      const num = parseInt(match[1], 10);
      if (!isNaN(num) && num > maxNum) {
        maxNum = num;
      }
    }
  }
  const nextNum = maxNum + 1;
  return `ADR-${nextNum.toString().padStart(3, '0')}`;
}

export function generateFilename(id: string, title: string): string {
  const cleanTitle = title
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '') // Bỏ dấu tiếng Việt
    .toLowerCase()
    .replace(/[^a-z0-9]+/g, '-') // Ký tự đặc biệt thành dấu gạch ngang
    .replace(/^-+|-+$/g, ''); // Cắt gạch ngang ở đầu/cuối
  return `${id}-${cleanTitle || 'new-decision'}.md`;
}
