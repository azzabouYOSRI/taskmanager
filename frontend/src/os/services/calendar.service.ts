import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Task } from '../models';

export interface FixedEvent {
  id: string; title: string; kind: string; startsAt: string; endsAt?: string | null;
  repeatWeekday?: string | null; repeatUntil?: string | null; categoryId?: string | null;
}

export interface CalendarDay {
  date: string; label: string; number: number; today: boolean; inMonth: boolean;
  tasks: Task[]; events: FixedEvent[];
}

@Injectable({ providedIn: 'root' })
export class CalendarService {
  constructor(private readonly http: HttpClient) {}

  loadRange(from: Date, to: Date): Observable<FixedEvent[]> {
    return this.http.get<FixedEvent[]>(`/api/fixed-events?from=${encodeURIComponent(from.toISOString())}&to=${encodeURIComponent(to.toISOString())}`);
  }

  create(title: string, kind: string, localStart: string): Observable<FixedEvent> {
    return this.http.put<FixedEvent>(`/api/fixed-events/${crypto.randomUUID()}`, {
      title: title.trim(), kind, startsAt: new Date(localStart).toISOString()
    });
  }

  monthGridStart(month: Date): string {
    const first = new Date(month);
    const mondayOffset = (first.getDay() + 6) % 7;
    first.setDate(first.getDate() - mondayOffset);
    return this.dateString(first);
  }

  monthDays(month: Date, today: string, tasks: Task[], events: FixedEvent[], addDays: (date: string, amount: number) => string): CalendarDay[] {
    const monthKey = `${month.getFullYear()}-${String(month.getMonth() + 1).padStart(2, '0')}`;
    const start = this.monthGridStart(month);
    return Array.from({ length: 42 }, (_, index) => {
      const date = addDays(start, index);
      return {
        date, number: Number(date.slice(8, 10)),
        label: new Date(`${date}T12:00:00`).toLocaleDateString(undefined, { weekday: 'short' }),
        today: date === today, inMonth: date.slice(0, 7) === monthKey,
        tasks: tasks.filter(task => task.state === 'OPEN' && task.todayDate === date),
        events: events.filter(event => this.eventOccursOn(event, date)).sort((a, b) => a.startsAt.localeCompare(b.startsAt))
      };
    });
  }

  exportMonth(monthKey: string, days: CalendarDay[], addDays: (date: string, amount: number) => string): void {
    const lines = ['BEGIN:VCALENDAR', 'VERSION:2.0', 'PRODID:-//Dayframe//Life Scrum//EN', 'CALSCALE:GREGORIAN'];
    for (const day of days.filter(item => item.inMonth)) {
      for (const task of day.tasks) {
        lines.push('BEGIN:VEVENT', `UID:${task.id}-${day.date}@dayframe.local`, `DTSTAMP:${this.icsDate(new Date())}`, `DTSTART;VALUE=DATE:${day.date.replaceAll('-', '')}`, `DTEND;VALUE=DATE:${addDays(day.date, 1).replaceAll('-', '')}`, `SUMMARY:${this.escapeIcs(task.title)}`, 'END:VEVENT');
      }
      for (const event of day.events) {
        const startsAt = this.eventStartOnDay(event, day.date);
        const duration = event.endsAt ? new Date(event.endsAt).getTime() - new Date(event.startsAt).getTime() : 60 * 60 * 1000;
        const endsAt = new Date(startsAt.getTime() + Math.max(duration, 0));
        lines.push('BEGIN:VEVENT', `UID:${event.id}-${day.date}@dayframe.local`, `DTSTAMP:${this.icsDate(new Date())}`, `DTSTART:${this.icsDate(startsAt)}`, `DTEND:${this.icsDate(endsAt)}`, `SUMMARY:${this.escapeIcs(event.title)}`, 'END:VEVENT');
      }
    }
    lines.push('END:VCALENDAR');
    const blob = new Blob([lines.join('\r\n')], { type: 'text/calendar;charset=utf-8' });
    const url = URL.createObjectURL(blob);
    const anchor = document.createElement('a'); anchor.href = url; anchor.download = `dayframe-calendar-${monthKey}.ics`; anchor.click();
    URL.revokeObjectURL(url);
  }

  private eventOccursOn(event: FixedEvent, day: string): boolean {
    const startDay = this.dateString(new Date(event.startsAt));
    if (!event.repeatWeekday) return startDay === day;
    if (day < startDay || (event.repeatUntil && day > event.repeatUntil)) return false;
    return new Date(`${day}T12:00:00`).toLocaleDateString('en', { weekday: 'short' }).toUpperCase() === event.repeatWeekday.slice(0, 3).toUpperCase();
  }

  private eventStartOnDay(event: FixedEvent, day: string): Date {
    const original = new Date(event.startsAt);
    return new Date(`${day}T${String(original.getHours()).padStart(2, '0')}:${String(original.getMinutes()).padStart(2, '0')}:00`);
  }

  private icsDate(date: Date): string { return date.toISOString().replace(/[-:]/g, '').replace(/\.\d{3}Z$/, 'Z'); }
  private escapeIcs(value: string): string { return value.replace(/\\/g, '\\\\').replace(/\n/g, '\\n').replace(/,/g, '\\,').replace(/;/g, '\\;'); }
  private dateString(date: Date): string { return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`; }
}
