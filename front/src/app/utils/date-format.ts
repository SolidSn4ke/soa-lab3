export function formatCreationDate(raw: string | null | undefined): Date | null {
    if (!raw) return null;
    const iso = raw.replace(/\[.+\]$/, '');
    const date = new Date(iso);
    return isNaN(date.getTime()) ? null : date;
}

export function toJavaZonedDateTime(date: Date | null | undefined): string {
    if (!date || isNaN(date.getTime())) return '';

    // сдвигаем на +3 часа и берём ISO без "Z"
    const shifted = new Date(date.getTime() + 3 * 60 * 60 * 1000);
    const iso = shifted.toISOString(); // "2026-11-07T15:54:59.022Z"

    // "2026-11-07T15:54:59.022" + "000" + "+03:00[Europe/Moscow]"
    return `${iso.slice(0, 23)}000+03:00[Europe/Moscow]`;
}