export type TaskState = 'INBOX' | 'OPEN' | 'DONE' | 'DROPPED';
export interface Task {
  id: string; title: string; notes?: string | null; state: TaskState;
  weekOf?: string | null; todayDate?: string | null; categoryId?: string | null;
  important?: boolean | null; urgent?: boolean | null; dueDate?: string | null; size?: string | null;
  energy?: string | null; postponedCount: number; rev: number;
  place?: string | null;
}
export interface FloorItem { id: string; title: string; sortOrder: number; active: boolean; }
export interface FloorLog { floorItemId: string; day: string; mark: 'FULL' | 'HALF'; }
export interface DayCheckin { day: string; energy?: 'LOW' | 'OK' | 'GOOD' | null; nightOut: boolean; win?: string | null; }
export interface TodayData { day: string; tasks: Task[]; floorItems: FloorItem[]; floorLogs: FloorLog[]; checkin?: DayCheckin | null; }
