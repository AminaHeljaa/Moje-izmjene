export function formatMoney(amount: number | null | undefined): string {
  const safe = typeof amount === 'number' && !Number.isNaN(amount) ? amount : 0;
  return `${safe.toLocaleString('bs-BA', {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  })} KM`;
}

export function formatCompactMoney(amount: number | null | undefined): string {
  const safe = typeof amount === 'number' && !Number.isNaN(amount) ? amount : 0;
  const rounded = Math.round(safe * 100) / 100;
  const isWhole = Math.abs(rounded - Math.round(rounded)) < 0.001;
  return rounded.toLocaleString('bs-BA', {
    minimumFractionDigits: isWhole ? 0 : 2,
    maximumFractionDigits: 2,
  });
}

export function formatDateTime(iso: string | null | undefined): string {
  if (!iso) return '—';
  const normalized = iso.replace(' ', 'T');
  const d = new Date(normalized);
  if (Number.isNaN(d.getTime())) return iso;
  const dd = String(d.getDate()).padStart(2, '0');
  const mm = String(d.getMonth() + 1).padStart(2, '0');
  const yyyy = d.getFullYear();
  const hh = String(d.getHours()).padStart(2, '0');
  const min = String(d.getMinutes()).padStart(2, '0');
  return `${dd}.${mm}.${yyyy}. ${hh}:${min}`;
}

export function formatDateOnly(iso: string | null | undefined): string {
  if (!iso) return '—';
  const datePart = iso.slice(0, 10);
  const parts = datePart.split('-');
  if (parts.length !== 3) return iso;
  return `${parts[2]}.${parts[1]}.${parts[0]}.`;
}

export function formatTimeOnly(iso: string | null | undefined): string {
  if (!iso) return '—';
  const idx = iso.indexOf('T');
  if (idx !== -1) return iso.slice(idx + 1, idx + 6);
  const spaceIdx = iso.indexOf(' ');
  if (spaceIdx !== -1) return iso.slice(spaceIdx + 1, spaceIdx + 6);
  return iso;
}

export function getInitials(firstName?: string, lastName?: string): string {
  const f = firstName && firstName.trim() ? firstName.trim().charAt(0) : '?';
  const l = lastName && lastName.trim() ? lastName.trim().charAt(0) : '';
  return `${f}${l}`.toUpperCase();
}

export function downloadCsv(filename: string, headers: string[], rows: (string | number)[][]): void {
  const escape = (val: string | number) => {
    const s = String(val ?? '');
    if (s.includes(',') || s.includes('"') || s.includes('\n')) {
      return `"${s.replace(/"/g, '""')}"`;
    }
    return s;
  };
  const csv = [headers.map(escape).join(','), ...rows.map((r) => r.map(escape).join(','))].join('\n');
  const blob = new Blob(['\uFEFF' + csv], { type: 'text/csv;charset=utf-8;' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  document.body.removeChild(a);
  URL.revokeObjectURL(url);
}
