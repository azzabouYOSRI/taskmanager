import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { Task } from '../models';

export type TaskOutcome = 'DONE' | 'DONE_EASY' | 'DONE_HARD' | 'PARTIAL' | 'NOT_TODAY';

@Injectable({ providedIn: 'root' })
export class TaskApiService {
  constructor(private readonly http: HttpClient) {}

  list(): Observable<Task[]> { return this.http.get<Task[]>('/api/tasks'); }

  create(title: string, notes: string | null = null): Observable<Task> {
    return this.http.put<Task>(`/api/tasks/${crypto.randomUUID()}`, {
      eventId: crypto.randomUUID(), title, notes
    });
  }

  patch(id: string, patch: Record<string, unknown>): Observable<Task> {
    return this.http.patch<Task>(`/api/tasks/${id}`, { eventId: crypto.randomUUID(), ...patch });
  }

  triage(id: string, details: Record<string, unknown>): Observable<Task> {
    return this.http.post<Task>(`/api/tasks/${id}/triage`, { eventId: crypto.randomUUID(), ...details });
  }

  plan(id: string, weekOf: string, todayDate: string | null = null, override = false): Observable<unknown> {
    return this.http.post(`/api/tasks/${id}/plan`, { eventId: crypto.randomUUID(), weekOf, todayDate, override });
  }

  unplan(id: string, clearWeek = true): Observable<Task> {
    return this.http.post<Task>(`/api/tasks/${id}/unplan?clearWeek=${clearWeek}`, { eventId: crypto.randomUUID() });
  }

  postpone(id: string, detail = 'Moved from today'): Observable<unknown> {
    return this.http.post(`/api/tasks/${id}/postpone`, { eventId: crypto.randomUUID(), detail });
  }

  drop(id: string, detail = 'Dropped by user'): Observable<unknown> {
    return this.http.post(`/api/tasks/${id}/drop`, { eventId: crypto.randomUUID(), detail });
  }

  reopen(id: string): Observable<Task> {
    return this.http.post<Task>(`/api/tasks/${id}/reopen`, { eventId: crypto.randomUUID() });
  }

  recordOutcome(id: string, outcome: TaskOutcome, followUpTitle?: string): Observable<unknown> {
    const body: Record<string, unknown> = { eventId: crypto.randomUUID(), outcome };
    if (outcome === 'PARTIAL') {
      body.followUpId = crypto.randomUUID();
      body.followUpEventId = crypto.randomUUID();
      body.followUpTitle = followUpTitle;
    }
    return this.http.post(`/api/tasks/${id}/outcome`, body);
  }
}
