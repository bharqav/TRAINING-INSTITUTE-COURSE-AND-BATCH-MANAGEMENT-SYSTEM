import { Entity, Field } from './models';

/** Protect spreadsheet users from formula injection while retaining ordinary text. */
export function csvCell(value: unknown): string {
  let text = String(value ?? '');
  if (/^[\s\u0000-\u001f]*[=+\-@]/.test(text)) text = "'" + text;
  return '"' + text.replace(/"/g, '""') + '"';
}

export function makeCsv(rows: Entity[], fields: Field[], display: (row: Entity, field: Field) => unknown): string {
  return '\ufeff' + [fields.map(f => csvCell(f.label)).join(','),
    ...rows.map(row => fields.map(field => csvCell(display(row, field))).join(','))].join('\r\n') + '\r\n';
}

function calendarText(value: unknown): string {
  return String(value ?? '').replace(/\\/g, '\\\\').replace(/\r?\n/g, '\\n').replace(/,/g, '\\,').replace(/;/g, '\\;');
}

export function makeBatchCalendar(batch: Entity, course: string, trainer: string): string {
  const date = (value: string) => value.replace(/-/g, '');
  const end = new Date(batch['endDate'] + 'T00:00:00Z');
  if (!/^\d{4}-\d{2}-\d{2}$/.test(batch['startDate'] || '') || Number.isNaN(end.getTime())) throw new Error('This batch needs valid start and end dates.');
  end.setUTCDate(end.getUTCDate() + 1); // Calendar end dates are exclusive.
  const stamp = new Date().toISOString().replace(/[-:]/g, '').replace(/\.\d{3}Z$/, 'Z');
  const lines = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//Fieldnote//Training Institute//EN', 'CALSCALE:GREGORIAN',
    'BEGIN:VEVENT', `UID:batch-${batch.id}@fieldnote.local`, `DTSTAMP:${stamp}`,
    `DTSTART;VALUE=DATE:${date(batch['startDate'])}`, `DTEND;VALUE=DATE:${end.toISOString().slice(0, 10).replace(/-/g, '')}`,
    `SUMMARY:${calendarText(course + ' - ' + batch['batchCode'])}`,
    `DESCRIPTION:${calendarText('Trainer: ' + trainer + '\nMode: ' + batch['mode'] + '\nStatus: ' + batch['status'])}`,
    'END:VEVENT', 'END:VCALENDAR'];
  return lines.join('\r\n') + '\r\n';
}

export function downloadFile(name: string, contents: string, type: string): void {
  const url = URL.createObjectURL(new Blob([contents], {type}));
  const link = document.createElement('a');
  link.href = url; link.download = name; link.click();
  setTimeout(() => URL.revokeObjectURL(url), 1000);
}
