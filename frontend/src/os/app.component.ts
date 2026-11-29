import { CommonModule, DatePipe } from '@angular/common';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { ChangeDetectorRef, Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { concatMap, forkJoin, from, Observable, toArray } from 'rxjs';
import { DayCheckin, FloorItem, FloorLog, Task, TodayData } from './models';
import { CalendarDay, CalendarService, FixedEvent } from './services/calendar.service';
import { TaskApiService } from './services/task-api.service';

type View = 'dashboard' | 'today' | 'calendar' | 'calm' | 'habits' | 'inbox' | 'backlog' | 'week' | 'review' | 'done';
type CalmMood = 'ANXIOUS' | 'UNEASY' | 'NEUTRAL' | 'CALM' | 'PEACEFUL';
interface CalmSpaceEntry { day: string; mood?: CalmMood | null; morningAnchor?: string | null; eveningRelease?: string | null; triggerMoment?: string | null; physicalSensation?: string | null; reframedThought?: string | null; copingTools?: string | null; affirmation?: string | null; kindToSelf?: boolean | null; reachedOut?: boolean | null; }
type CalmSpaceDraft = Omit<CalmSpaceEntry, 'day'>;
interface Category { id: string; name: string; color?: string; sortOrder: number; archived: boolean; }
interface WeeklyReview { weekOf: string; focus?: string; win1?: string; win2?: string; win3?: string; challenge?: string; learned?: string; overall?: number; }
interface WeekPlan { task: Task; weekOf: string; todayDate: string | null; override: boolean; }
interface Momentum { totalEffort: number; effortToday: number; }
type SupportKind = 'STRENGTH' | 'POWER_UP' | 'HELPFUL_STRATEGY';
interface SupportItem { id: string; title: string; note?: string | null; kind: SupportKind; active: boolean; rev: number; }
interface SupportPlan { id: string; taskId?: string | null; cue: string; tryResponse: string; fallbackResponse?: string | null; active: boolean; rev: number; }
interface SupportPlanDraft { taskId: string; cue: string; tryResponse: string; fallbackResponse: string; }
interface QuestPathStep { id: string; pathId: string; taskId?: string | null; title: string; sortOrder: number; rev: number; }
interface QuestPath { id: string; title: string; description?: string | null; active: boolean; rev: number; steps: QuestPathStep[]; }
interface Celebration { title: string; message: string; }
interface GeoResult { name: string; latitude: number; longitude: number; admin1?: string; country?: string; }
interface WeatherSnapshot { temperature: number; apparentTemperature: number; code: number; wind: number; humidity: number; }
interface SyncResponse { since: number; nextSince: number; latestRev: number; hasMore: boolean; resetRequired: boolean; changes: { entityType: string; id: string; rev: number; updatedAt?: string | null; deleted: boolean; data: unknown }[]; }

@Component({
  selector: 'os-root', standalone: true, imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './app.component.html'
})
export class AppComponent implements OnInit, OnDestroy {
  view: View = 'today';
  darkMode = localStorage.getItem('dayframe.theme') === 'dark';
  isSmallScreen = window.matchMedia('(max-width: 760px)').matches;
  mobileMoreOpen = false;
  private readonly mobileScreenQuery = window.matchMedia('(max-width: 760px)');
  private readonly onMobileScreenChange = (event: MediaQueryListEvent): void => { this.isSmallScreen = event.matches; this.changeDetector.markForCheck(); };
  today = new Date().toISOString().slice(0, 10);
  tasks: Task[] = [];
  categories: Category[] = [];
  reviews: WeeklyReview[] = [];
  floorItems: FloorItem[] = [];
  inactiveFloorItems: FloorItem[] = [];
  floorLogs: FloorLog[] = [];
  checkin: DayCheckin | null = null;
  calmSpaceEntry: CalmSpaceEntry | null = null;
  calmDraft: CalmSpaceDraft = {};
  readonly calmMoods: { id: CalmMood; label: string; face: string }[] = [
    { id: 'ANXIOUS', label: 'Anxious', face: '😟' }, { id: 'UNEASY', label: 'Uneasy', face: '🙁' },
    { id: 'NEUTRAL', label: 'Neutral', face: '😐' }, { id: 'CALM', label: 'Calm', face: '😌' },
    { id: 'PEACEFUL', label: 'Peaceful', face: '😇' }
  ];
  loading = true;
  busy = false;
  busyLabel = '';
  error = '';
  notice = '';
  newTitle = '';
  newFloorTitle = '';
  newNotes = '';
  energy: 'LOW' | 'OK' | 'GOOD' | '' = '';
  win = '';
  weekOffset = 0;
  todayCap = 3;
  momentum: Momentum = { totalEffort: 0, effortToday: 0 };
  supportItems: SupportItem[] = [];
  supportDrafts: Record<string, string> = {};
  supportNoteDrafts: Record<string, string> = {};
  newSupportTitle = '';
  newSupportNote = '';
  newSupportKind: SupportKind = 'POWER_UP';
  selectedSupportId: string | null = null;
  supportPlans: SupportPlan[] = [];
  supportPlanDrafts: Record<string, SupportPlanDraft> = {};
  newPlanTaskId = '';
  newPlanCue = '';
  newPlanResponse = '';
  newPlanFallback = '';
  selectedSupportPlanId: string | null = null;
  questPaths: QuestPath[] = [];
  questPathTitle = '';
  questPathDescription = '';
  questPathDrafts: Record<string, { title: string; description: string }> = {};
  questStepDrafts: Record<string, { title: string; taskId: string }> = {};
  questStepEdits: Record<string, { title: string; taskId: string }> = {};
  celebration: Celebration | null = null;
  reviewWeek = '';
  selectedCategory: Record<string, string> = {};
  selectedImportant: Record<string, string> = {};
  selectedUrgent: Record<string, string> = {};
  dueDates: Record<string, string> = {};
  reviewDraft: WeeklyReview = { weekOf: '' };
  contextFilter: 'ALL' | 'HOME' | 'OUTSIDE' = 'ALL';
  selectedPlace: Record<string, string> = {};
  selectedDestination = 'Public library';
  customDestination = '';
  destinations = ['Public library', 'Park or walk', 'Low-cost cafe', 'Coworking space (if affordable)'];
  sceneSteps = [false, false, false];
  studyMinutes = 10;
  studySecondsLeft = 0;
  studyRunning = false;
  studyFinished = false;
  private studyInterval?: ReturnType<typeof setInterval>;
  clockNow = new Date();
  readonly clockTicks = Array.from({ length: 12 }, (_, index) => index + 1);
  private clockInterval?: ReturnType<typeof setInterval>;
  fixedEvents: FixedEvent[] = [];
  calendarMonthOffset = 0;
  calendarSelectedDate = this.today;
  newEventTitle = '';
  newEventStart = '';
  newEventKind = 'OTHER';
  weatherQuery = 'Rome';
  weatherLocation = '';
  weatherSnapshot: WeatherSnapshot | null = null;
  weatherBusy = false;
  weatherError = '';
  private weatherCoordinates: { latitude: number; longitude: number } | null = null;
  musicPlaylistUrl = '';
  musicLaunchUrl = 'https://music.youtube.com';
  musicEmbedUrl: SafeResourceUrl | null = null;
  musicError = '';
  seedingCategories = false;
  syncCursor = 0;
  private pendingSyncRevision = 0;
  private syncInterval?: ReturnType<typeof setInterval>;
  private syncRequestActive = false;
  private readonly onAppFocus = (): void => this.checkForRemoteChanges();
  selectedTimerTaskId = '';
  pomodoroMinutes = 25;
  pomodoroBreakMinutes = 5;
  pomodoroMode: 'FOCUS' | 'BREAK' = 'FOCUS';
  pomodoroSecondsLeft = 25 * 60;
  pomodoroRunning = false;
  pomodoroMessage = '';
  pomodoroWorkFinished = false;
  private pomodoroEndsAt = 0;
  private pomodoroInterval?: ReturnType<typeof setInterval>;
  capPrompt: WeekPlan | null = null;
  readonly starterCategories = [
    { name: 'Cleaning', color: '#82a58a' }, { name: 'Self care', color: '#d29b85' },
    { name: 'Study', color: '#7e94b7' }, { name: 'Italian', color: '#8b9c64' },
    { name: 'Events', color: '#b38caf' }, { name: 'Friends', color: '#d2a65f' }
  ];
  readonly views: { id: View; label: string; icon: string }[] = [
    { id: 'dashboard', label: 'Dashboard', icon: '⌂' }, { id: 'today', label: 'Daily scrum', icon: '◷' },
    { id: 'calendar', label: 'Calendar', icon: '▦' }, { id: 'calm', label: 'Calm space', icon: '♡' }, { id: 'habits', label: 'Flexible routine', icon: '✳' }, { id: 'inbox', label: 'Inbox', icon: '↘' },
    { id: 'backlog', label: 'Backlog', icon: '▤' }, { id: 'week', label: 'Weekly plan', icon: '▦' },
    { id: 'review', label: 'Weekly review', icon: '↺' }, { id: 'done', label: 'Done', icon: '✓' }
  ];

  constructor(private readonly http: HttpClient, private readonly changeDetector: ChangeDetectorRef, private readonly sanitizer: DomSanitizer,
              private readonly taskApi: TaskApiService, private readonly calendarService: CalendarService) {}
  ngOnInit(): void {
    this.mobileScreenQuery.addEventListener('change', this.onMobileScreenChange);
    this.applyTheme();
    this.refresh();
    this.loadCalendar();
    this.syncCursor = Number(localStorage.getItem('dayframe.sync-rev') ?? '0') || 0;
    this.syncInterval = setInterval(() => this.checkForRemoteChanges(), 20_000);
    window.addEventListener('focus', this.onAppFocus);
    document.addEventListener('visibilitychange', this.onAppFocus);
    this.clockInterval = setInterval(() => { this.clockNow = new Date(); this.changeDetector.markForCheck(); }, 1000);
    this.weatherQuery = localStorage.getItem('dayframe.weather-location') ?? 'Rome';
    if (this.weatherQuery === 'My location') {
      try { this.weatherCoordinates = JSON.parse(localStorage.getItem('dayframe.weather-coordinates') ?? 'null'); } catch { this.weatherCoordinates = null; }
      if (this.weatherCoordinates) { this.weatherLocation = 'Your current area'; this.fetchWeather(this.weatherCoordinates.latitude, this.weatherCoordinates.longitude); }
      else this.weatherQuery = 'Rome';
    } else this.searchWeather();
    this.musicPlaylistUrl = localStorage.getItem('dayframe.music-playlist') ?? '';
    if (this.musicPlaylistUrl) this.setMusicPlaylist(this.musicPlaylistUrl, false);
    this.selectedTimerTaskId = localStorage.getItem('dayframe.pomodoro-task') ?? '';
    this.restorePomodoro();
    const saved = localStorage.getItem('dayframe.destinations');
    if (saved) { try { this.destinations = JSON.parse(saved); } catch { /* ignore malformed local preferences */ } }
    const chosen = localStorage.getItem('dayframe.destination');
    if (chosen && this.destinations.includes(chosen)) this.selectedDestination = chosen;
    const steps = localStorage.getItem('dayframe.scene-steps');
    if (steps) { try { this.sceneSteps = JSON.parse(steps); } catch { /* start with a fresh launch checklist */ } }
  }
  ngOnDestroy(): void {
    if (this.studyInterval) clearInterval(this.studyInterval);
    if (this.clockInterval) clearInterval(this.clockInterval);
    if (this.pomodoroInterval) clearInterval(this.pomodoroInterval);
    if (this.syncInterval) clearInterval(this.syncInterval);
    window.removeEventListener('focus', this.onAppFocus);
    document.removeEventListener('visibilitychange', this.onAppFocus);
    this.mobileScreenQuery.removeEventListener('change', this.onMobileScreenChange);
  }

  get visibleTasks(): Task[] {
    let found: Task[];
    if (this.view === 'inbox') found = this.tasks.filter(task => task.state === 'INBOX');
    else if (this.view === 'backlog') found = this.tasks.filter(task => this.isBacklog(task));
    else if (this.view === 'done') found = this.tasks.filter(task => task.state === 'DONE');
    else if (this.view === 'week') found = this.tasks.filter(task => task.state === 'OPEN' && task.weekOf === this.selectedWeekOf);
    else if (this.view === 'review') found = this.tasks.filter(task => task.state === 'OPEN' && task.weekOf === this.reviewWeek);
    else found = this.tasks.filter(task => task.state === 'OPEN' && task.todayDate === this.today);
    return this.contextFilter === 'ALL' || this.view === 'inbox' || this.view === 'done' || this.view === 'review' ? found : found.filter(task => this.matchesContext(task));
  }
  get currentWeekOf(): string { return this.mondayOf(this.today); }
  get dailyScrumDone(): boolean { return localStorage.getItem('dayframe.daily-done') === this.today; }
  get inboxSessionDone(): boolean { return localStorage.getItem('dayframe.inbox-done') === this.today; }
  get weeklyReviewDone(): boolean { return localStorage.getItem('dayframe.review-done') === this.reviewWeek; }
  get nextWeekOf(): string { return this.addDays(this.currentWeekOf, 7); }
  get selectedWeekOf(): string { return this.weekOffset ? this.nextWeekOf : this.currentWeekOf; }
  get weekTitle(): string { return this.weekOffset ? 'Next week' : 'This week'; }
  get inboxCount(): number { return this.tasks.filter(task => task.state === 'INBOX').length; }
  get backlogCount(): number { return this.tasks.filter(task => this.isBacklog(task)).length; }
  get doneCount(): number { return this.tasks.filter(task => task.state === 'DONE').length; }
  get thisWeekTasks(): Task[] { return this.tasks.filter(task => task.state === 'OPEN' && task.weekOf === this.currentWeekOf); }
  get floorDone(): number { return this.floorLogs.filter(log => log.day === this.today).length; }
  get floorPercent(): number { return this.floorItems.length ? Math.round(this.floorDone / this.floorItems.length * 100) : 0; }
  get floorItemsInactive(): FloorItem[] { return this.inactiveFloorItems; }
  get viewTitle(): string { return this.views.find(item => item.id === this.view)?.label ?? 'Today'; }
  get encouragement(): string {
    if (this.momentum.totalEffort === 0) return 'Your first spark can be tiny. Showing up is enough.';
    if (this.momentum.totalEffort < 5) return 'Every bit of effort counts, including a partial step.';
    if (this.momentum.totalEffort < 15) return 'You’re building a collection of effort, one moment at a time.';
    return 'Look at all the effort you’ve gathered. It stays yours on quiet days, too.';
  }
  get sceneStepCount(): number { return this.sceneSteps.filter(Boolean).length; }
  get studyClock(): string { return `${Math.floor(this.studySecondsLeft / 60).toString().padStart(2, '0')}:${(this.studySecondsLeft % 60).toString().padStart(2, '0')}`; }
  get daySuggestions(): { label: string; task?: Task; category: string }[] {
    const pool = this.tasks.filter(task => task.state === 'OPEN' && task.todayDate !== this.today && (!task.weekOf || task.weekOf === this.currentWeekOf));
    const home = pool.find(task => this.placeGroup(task.place) === 'HOME');
    const outside = pool.find(task => this.placeGroup(task.place) === 'OUTSIDE');
    const forYou = pool.find(task => ['study', 'italian', 'self care'].includes(this.categoryName(task.categoryId).toLowerCase()));
    return [{ label: 'One thing at home', task: home, category: 'HOME' }, { label: 'A reason to step outside', task: outside, category: 'OUTSIDE' }, { label: 'Something for you', task: forYou, category: 'YOU' }];
  }
  get clockDisplay(): string { return new Intl.DateTimeFormat(undefined, { hour: '2-digit', minute: '2-digit' }).format(this.clockNow); }
  get clockSecondAngle(): number { return this.clockNow.getSeconds() * 6; }
  get clockMinuteAngle(): number { return this.clockNow.getMinutes() * 6 + this.clockNow.getSeconds() / 10; }
  get clockHourAngle(): number { return (this.clockNow.getHours() % 12) * 30 + this.clockNow.getMinutes() / 2; }
  get calendarMonthDate(): Date { const date = new Date(`${this.today}T12:00:00`); date.setDate(1); date.setMonth(date.getMonth() + this.calendarMonthOffset); return date; }
  get calendarMonthIso(): string { return `${this.calendarMonthDate.getFullYear()}-${String(this.calendarMonthDate.getMonth() + 1).padStart(2, '0')}`; }
  get calendarMonthTitle(): string { return this.calendarMonthDate.toLocaleDateString(undefined, { month: 'long', year: 'numeric' }); }
  get calendarGridStart(): string { return this.calendarService.monthGridStart(this.calendarMonthDate); }
  get calendarWeekOf(): string { return this.mondayOf(this.calendarSelectedDate); }
  get selectedCalendarDay(): CalendarDay | undefined { return this.calendarDays.find(day => day.date === this.calendarSelectedDate); }
  get calendarDays(): CalendarDay[] {
    return this.calendarService.monthDays(this.calendarMonthDate, this.today, this.tasks, this.fixedEvents, (date, amount) => this.addDays(date, amount));
  }
  get floatingWeekTasks(): Task[] { return this.tasks.filter(task => task.state === 'OPEN' && task.weekOf === this.calendarWeekOf && !task.todayDate); }
  get timerTasks(): Task[] { return this.tasks.filter(task => task.state === 'OPEN'); }
  get pomodoroClock(): string { return `${Math.floor(this.pomodoroSecondsLeft / 60).toString().padStart(2, '0')}:${(this.pomodoroSecondsLeft % 60).toString().padStart(2, '0')}`; }
  get weatherSummary(): string { return this.weatherSnapshot ? this.weatherDescription(this.weatherSnapshot.code) : ''; }
  get activeSupportItems(): SupportItem[] { return this.supportItems.filter(item => item.active); }
  get selectedSupport(): SupportItem | undefined { return this.activeSupportItems.find(item => item.id === this.selectedSupportId); }
  get activeSupportPlans(): SupportPlan[] { return this.supportPlans.filter(plan => plan.active); }
  get selectedSupportPlan(): SupportPlan | undefined { return this.activeSupportPlans.find(plan => plan.id === this.selectedSupportPlanId); }

  addSupportItem(): void {
    const title = this.newSupportTitle.trim();
    if (!title || this.busy) return;
    const id = crypto.randomUUID();
    this.run(this.http.put<SupportItem>(`/api/support-items/${id}`, { title, note: this.newSupportNote.trim() || null, kind: this.newSupportKind, active: true }), 'Added to your support shelf.', () => {
      this.newSupportTitle = ''; this.newSupportNote = ''; this.newSupportKind = 'POWER_UP';
    }, 'Adding support…');
  }
  saveSupportItem(item: SupportItem): void {
    const title = (this.supportDrafts[item.id] ?? '').trim();
    const note = (this.supportNoteDrafts[item.id] ?? '').trim();
    if (!title || (title === item.title && note === (item.note ?? '')) || this.busy) return;
    this.run(this.http.patch<SupportItem>(`/api/support-items/${item.id}`, { title, note }), 'Support item updated.');
  }
  toggleSupportItem(item: SupportItem): void {
    this.run(this.http.patch<SupportItem>(`/api/support-items/${item.id}`, { active: !item.active }), item.active ? 'Paused. You can bring it back anytime.' : 'Added back to your shelf.');
  }
  deleteSupportItem(item: SupportItem): void {
    this.run(this.http.delete<void>(`/api/support-items/${item.id}`), 'Removed from your support shelf.', () => {
      if (this.selectedSupportId === item.id) this.selectedSupportId = null;
    });
  }
  showSupportSuggestion(): void {
    const items = this.activeSupportItems;
    if (!items.length) return;
    const current = items.findIndex(item => item.id === this.selectedSupportId);
    this.selectedSupportId = items[(current + 1) % items.length].id;
  }
  dismissSupportSuggestion(): void { this.selectedSupportId = null; }
  supportKindLabel(kind: SupportKind): string {
    return kind === 'STRENGTH' ? 'Strength' : kind === 'HELPFUL_STRATEGY' ? 'Helpful strategy' : 'Power-up';
  }
  addSupportPlan(): void {
    const cue = this.newPlanCue.trim(), tryResponse = this.newPlanResponse.trim();
    if (!cue || !tryResponse || this.busy) return;
    const id = crypto.randomUUID();
    this.run(this.http.put<SupportPlan>(`/api/support-plans/${id}`, {
      taskId: this.newPlanTaskId || null, cue, tryResponse, fallbackResponse: this.newPlanFallback.trim() || null, active: true
    }), 'Saved as an option for another time.', () => {
      this.newPlanTaskId = ''; this.newPlanCue = ''; this.newPlanResponse = ''; this.newPlanFallback = '';
    }, 'Saving a support plan…');
  }
  saveSupportPlan(plan: SupportPlan): void {
    const draft = this.supportPlanDrafts[plan.id];
    if (!draft || this.busy) return;
    this.run(this.http.patch<SupportPlan>(`/api/support-plans/${plan.id}`, {
      taskId: draft.taskId, cue: draft.cue, tryResponse: draft.tryResponse, fallbackResponse: draft.fallbackResponse
    }), 'Support plan updated.');
  }
  toggleSupportPlan(plan: SupportPlan): void {
    this.run(this.http.patch<SupportPlan>(`/api/support-plans/${plan.id}`, { active: !plan.active }), plan.active ? 'Support plan paused.' : 'Support plan brought back.');
  }
  deleteSupportPlan(plan: SupportPlan): void {
    this.run(this.http.delete<void>(`/api/support-plans/${plan.id}`), 'Support plan removed.', () => {
      if (this.selectedSupportPlanId === plan.id) this.selectedSupportPlanId = null;
    });
  }
  chooseSupportPlan(plan: SupportPlan): void { this.selectedSupportPlanId = plan.id; }
  dismissSupportPlan(): void { this.selectedSupportPlanId = null; }
  supportPlanTaskTitle(plan: SupportPlan): string | null {
    return plan.taskId ? this.tasks.find(task => task.id === plan.taskId)?.title ?? 'Linked task' : null;
  }
  createQuestPath(): void {
    const title = this.questPathTitle.trim();
    if (!title || this.busy) return;
    const id = crypto.randomUUID();
    this.run(this.http.put<QuestPath>(`/api/quest-paths/${id}`, { title, description: this.questPathDescription.trim() || null, active: true }), 'Quest path created. Add any steps you like.', () => {
      this.questPathTitle = ''; this.questPathDescription = '';
    }, 'Creating quest path…');
  }
  saveQuestPath(path: QuestPath): void {
    const draft = this.questPathDrafts[path.id];
    if (!draft || !draft.title.trim() || this.busy) return;
    this.run(this.http.patch<QuestPath>(`/api/quest-paths/${path.id}`, { title: draft.title.trim(), description: draft.description.trim() }), 'Quest path updated.');
  }
  toggleQuestPath(path: QuestPath): void {
    this.run(this.http.patch<QuestPath>(`/api/quest-paths/${path.id}`, { active: !path.active }), path.active ? 'Quest path paused.' : 'Quest path brought back.');
  }
  deleteQuestPath(path: QuestPath): void {
    this.run(this.http.delete<void>(`/api/quest-paths/${path.id}`), 'Quest path removed. Its tasks are unchanged.');
  }
  addQuestStep(path: QuestPath): void {
    const draft = this.questStepDrafts[path.id] ?? { title: '', taskId: '' };
    const title = draft.title.trim();
    if (!title && !draft.taskId || this.busy) return;
    const id = crypto.randomUUID();
    this.run(this.http.put<QuestPathStep>(`/api/quest-paths/${path.id}/steps/${id}`, { taskId: draft.taskId || null, title: title || null }), 'Added an optional step.', () => {
      this.questStepDrafts[path.id] = { title: '', taskId: '' };
    }, 'Adding step…');
  }
  editQuestStep(step: QuestPathStep): void {
    this.questStepEdits[step.id] = { title: step.title, taskId: step.taskId ?? '' };
  }
  saveQuestStep(step: QuestPathStep): void {
    const draft = this.questStepEdits[step.id];
    if (!draft || (!draft.title.trim() && !draft.taskId) || this.busy) return;
    this.run(this.http.patch<QuestPathStep>(`/api/quest-paths/${step.pathId}/steps/${step.id}`, { taskId: draft.taskId, title: draft.title.trim() }), 'Step updated.');
  }
  deleteQuestStep(step: QuestPathStep): void {
    this.run(this.http.delete<void>(`/api/quest-paths/${step.pathId}/steps/${step.id}`), 'Step removed.');
  }
  moveQuestStep(path: QuestPath, step: QuestPathStep, delta: number): void {
    const ordered = [...path.steps].sort((a, b) => a.sortOrder - b.sortOrder);
    const fromIndex = ordered.findIndex(item => item.id === step.id), toIndex = fromIndex + delta;
    if (toIndex < 0 || toIndex >= ordered.length || this.busy) return;
    [ordered[fromIndex], ordered[toIndex]] = [ordered[toIndex], ordered[fromIndex]];
    const save = from(ordered).pipe(concatMap((item, index) => this.http.patch<QuestPathStep>(`/api/quest-paths/${path.id}/steps/${item.id}`, { sortOrder: index * 10 })), toArray());
    this.run(save, 'Step order changed.');
  }
  questStepTaskTitle(step: QuestPathStep): string | null {
    return step.taskId ? this.tasks.find(task => task.id === step.taskId)?.title ?? 'Linked task' : null;
  }

  refresh(): void {
    this.loading = true; this.error = '';
    forkJoin({ today: this.http.get<TodayData>('/api/today'), tasks: this.taskApi.list(), categories: this.http.get<Category[]>('/api/categories'), reviews: this.http.get<WeeklyReview[]>('/api/reviews'), floorItems: this.http.get<FloorItem[]>('/api/floor-items'), settings: this.http.get<{todayCap: number}>('/api/settings/today-cap'), momentum: this.http.get<Momentum>('/api/momentum'), supportItems: this.http.get<SupportItem[]>('/api/support-items'), supportPlans: this.http.get<SupportPlan[]>('/api/support-plans'), questPaths: this.http.get<QuestPath[]>('/api/quest-paths') }).subscribe({
      next: ({ today, tasks, categories, reviews, floorItems, settings, momentum, supportItems, supportPlans, questPaths }) => {
        this.today = today.day; this.tasks = tasks ?? []; this.floorItems = (floorItems ?? []).filter(item => item.active);
        this.inactiveFloorItems = (floorItems ?? []).filter(item => !item.active);
        this.loadCalmSpace();
        this.floorLogs = today.floorLogs ?? []; this.checkin = today.checkin ?? null;
        this.energy = this.checkin?.energy ?? ''; this.win = this.checkin?.win ?? '';
        this.categories = categories.filter(category => !category.archived);
        this.reviews = reviews ?? [];
        this.todayCap = settings.todayCap ?? 3;
        this.momentum = momentum ?? { totalEffort: 0, effortToday: 0 };
        this.supportItems = supportItems ?? [];
        this.supportDrafts = Object.fromEntries(this.supportItems.map(item => [item.id, item.title]));
        this.supportNoteDrafts = Object.fromEntries(this.supportItems.map(item => [item.id, item.note ?? '']));
        if (this.selectedSupportId && !this.supportItems.some(item => item.id === this.selectedSupportId && item.active)) this.selectedSupportId = null;
        this.supportPlans = supportPlans ?? [];
        this.supportPlanDrafts = Object.fromEntries(this.supportPlans.map(plan => [plan.id, { taskId: plan.taskId ?? '', cue: plan.cue, tryResponse: plan.tryResponse, fallbackResponse: plan.fallbackResponse ?? '' }]));
        if (this.selectedSupportPlanId && !this.supportPlans.some(plan => plan.id === this.selectedSupportPlanId && plan.active)) this.selectedSupportPlanId = null;
        this.questPaths = questPaths ?? [];
        this.questPathDrafts = Object.fromEntries(this.questPaths.map(path => [path.id, { title: path.title, description: path.description ?? '' }]));
        this.questStepDrafts = Object.fromEntries(this.questPaths.map(path => [path.id, this.questStepDrafts[path.id] ?? { title: '', taskId: '' }]));
        this.questStepEdits = Object.fromEntries(this.questPaths.flatMap(path => path.steps.map(step => [step.id, this.questStepEdits[step.id] ?? { title: step.title, taskId: step.taskId ?? '' }] as const)));
        if (!this.reviewWeek) this.reviewWeek = this.addDays(this.currentWeekOf, -7);
        this.reviewDraft = { ...this.reviews.find(review => review.weekOf === this.reviewWeek) ?? { weekOf: this.reviewWeek } };
        this.loading = false;
        if (this.view === 'today' && this.dailyScrumDone) this.view = 'dashboard';
        this.changeDetector.markForCheck();
        if (this.pendingSyncRevision > this.syncCursor) {
          this.syncCursor = this.pendingSyncRevision; this.pendingSyncRevision = 0;
          localStorage.setItem('dayframe.sync-rev', String(this.syncCursor));
        }
        this.seedStarterCategories();
        this.loadCalendar();
      },
      error: err => { this.loading = false; this.error = this.message(err); this.changeDetector.markForCheck(); }
    });
  }

  private checkForRemoteChanges(): void {
    if (this.syncRequestActive || !navigator.onLine || document.visibilityState === 'hidden') return;
    this.syncRequestActive = true;
    this.http.get<SyncResponse>(`/api/sync?since=${this.syncCursor}&limit=1`).subscribe({
      next: response => {
        this.syncRequestActive = false;
        if (response.resetRequired) {
          this.syncCursor = 0; localStorage.setItem('dayframe.sync-rev', '0');
          this.pendingSyncRevision = response.latestRev;
          this.refresh();
        } else if (response.latestRev > this.syncCursor) {
          this.pendingSyncRevision = Math.max(this.pendingSyncRevision, response.latestRev);
          this.refresh();
        }
      },
      error: () => { this.syncRequestActive = false; }
    });
  }

  loadCalendar(): void {
    const from = new Date(`${this.calendarGridStart}T00:00:00`);
    const to = new Date(`${this.addDays(this.calendarGridStart, 42)}T00:00:00`);
    this.calendarService.loadRange(from, to).subscribe({
      next: events => { this.fixedEvents = events ?? []; this.changeDetector.markForCheck(); },
      error: () => { this.fixedEvents = []; this.changeDetector.markForCheck(); }
    });
  }
  changeCalendarMonth(offset: number): void {
    this.calendarMonthOffset = offset;
    this.calendarSelectedDate = offset === 0 ? this.today : `${this.calendarMonthIso}-01`;
    this.loadCalendar();
  }
  selectCalendarDate(date: string): void { this.calendarSelectedDate = date; this.changeDetector.markForCheck(); }
  createCalendarEvent(): void {
    if (!this.newEventTitle.trim() || !this.newEventStart || this.busy) return;
    this.busy = true; this.busyLabel = 'Adding calendar event…'; this.error = '';
    this.calendarService.create(this.newEventTitle, this.newEventKind, this.newEventStart).subscribe({
      next: event => { this.fixedEvents = [...this.fixedEvents, event]; this.newEventTitle = ''; this.newEventStart = ''; this.busy = false; this.busyLabel = ''; this.flash('Added to your calendar'); this.loadCalendar(); this.changeDetector.markForCheck(); },
      error: err => { this.busy = false; this.busyLabel = ''; this.error = this.message(err); this.changeDetector.markForCheck(); }
    });
  }
  searchWeather(): void {
    const query = this.weatherQuery.trim(); if (!query) return;
    this.weatherBusy = true; this.weatherError = '';
    this.http.get<{ results?: GeoResult[] }>(`https://geocoding-api.open-meteo.com/v1/search?name=${encodeURIComponent(query)}&count=1&language=en&format=json`).subscribe({
      next: result => {
        const place = result.results?.[0];
        if (!place) { this.weatherBusy = false; this.weatherError = 'I couldn’t find that place. Try a nearby city.'; this.changeDetector.markForCheck(); return; }
        this.weatherLocation = [place.name, place.admin1, place.country].filter(Boolean).join(', ');
        this.weatherCoordinates = { latitude: place.latitude, longitude: place.longitude };
        localStorage.setItem('dayframe.weather-location', query); this.fetchWeather(place.latitude, place.longitude);
      },
      error: () => { this.weatherBusy = false; this.weatherError = 'Weather is taking a breather. Try again later.'; this.changeDetector.markForCheck(); }
    });
  }
  useCurrentLocation(): void {
    if (!navigator.geolocation) { this.weatherError = 'Location isn’t available in this browser.'; return; }
    this.weatherBusy = true; this.weatherError = '';
    navigator.geolocation.getCurrentPosition(position => {
      this.weatherQuery = 'My location'; this.weatherLocation = 'Your current area';
      this.weatherCoordinates = { latitude: position.coords.latitude, longitude: position.coords.longitude };
      localStorage.setItem('dayframe.weather-location', this.weatherQuery); localStorage.setItem('dayframe.weather-coordinates', JSON.stringify(this.weatherCoordinates)); this.fetchWeather(position.coords.latitude, position.coords.longitude);
    }, () => { this.weatherBusy = false; this.weatherError = 'Location permission was not available. You can search for a city instead.'; this.changeDetector.markForCheck(); }, { timeout: 10000, maximumAge: 30 * 60 * 1000 });
  }
  setMusicPlaylist(value = this.musicPlaylistUrl, persist = true): void {
    const trimmed = value.trim();
    this.musicError = '';
    if (!trimmed) { this.musicLaunchUrl = 'https://music.youtube.com'; this.musicEmbedUrl = null; return; }
    let launchUrl = '';
    let embedUrl = '';
    try {
      const parsed = new URL(trimmed);
      if (!['youtube.com', 'www.youtube.com', 'music.youtube.com', 'youtu.be', 'www.youtu.be'].includes(parsed.hostname)) throw new Error('Use a YouTube Music or YouTube link.');
      const playlistId = parsed.searchParams.get('list');
      const videoId = parsed.searchParams.get('v');
      if (playlistId && /^[A-Za-z0-9_-]{10,}$/.test(playlistId)) {
        launchUrl = `https://music.youtube.com/playlist?list=${encodeURIComponent(playlistId)}`;
        embedUrl = `https://www.youtube.com/embed/videoseries?list=${encodeURIComponent(playlistId)}`;
      } else if (videoId && /^[A-Za-z0-9_-]{10,}$/.test(videoId)) {
        launchUrl = `https://music.youtube.com/watch?v=${encodeURIComponent(videoId)}`;
        embedUrl = `https://www.youtube.com/embed/${encodeURIComponent(videoId)}`;
      }
      else throw new Error('That link needs to be a playlist or video.');
    } catch (error) {
      if (error instanceof TypeError && /^[A-Za-z0-9_-]{10,}$/.test(trimmed)) {
        launchUrl = `https://music.youtube.com/playlist?list=${encodeURIComponent(trimmed)}`;
        embedUrl = `https://www.youtube.com/embed/videoseries?list=${encodeURIComponent(trimmed)}`;
      }
      else { this.musicError = error instanceof Error ? error.message : 'That does not look like a YouTube Music link.'; return; }
    }
    this.musicPlaylistUrl = trimmed; this.musicLaunchUrl = launchUrl;
    this.musicEmbedUrl = this.sanitizer.bypassSecurityTrustResourceUrl(embedUrl);
    if (persist) localStorage.setItem('dayframe.music-playlist', trimmed);
  }
  clearMusicPlaylist(): void { this.musicPlaylistUrl = ''; this.musicLaunchUrl = 'https://music.youtube.com'; this.musicEmbedUrl = null; this.musicError = ''; localStorage.removeItem('dayframe.music-playlist'); }
  setTimerTask(id: string): void { this.selectedTimerTaskId = id; localStorage.setItem('dayframe.pomodoro-task', id); }
  setPomodoroMinutes(minutes: number): void { if (this.pomodoroRunning) return; this.pomodoroMinutes = minutes; this.pomodoroMode = 'FOCUS'; this.pomodoroSecondsLeft = minutes * 60; this.pomodoroWorkFinished = false; this.savePomodoro(); }
  startPomodoro(): void {
    if (this.pomodoroRunning || (this.pomodoroMode === 'FOCUS' && !this.selectedTimerTaskId)) return;
    if (this.pomodoroSecondsLeft <= 0) this.pomodoroSecondsLeft = (this.pomodoroMode === 'FOCUS' ? this.pomodoroMinutes : this.pomodoroBreakMinutes) * 60;
    this.pomodoroEndsAt = Date.now() + this.pomodoroSecondsLeft * 1000; this.pomodoroRunning = true; this.pomodoroMessage = ''; this.savePomodoro();
    this.pomodoroInterval = setInterval(() => this.tickPomodoro(), 1000);
  }
  pausePomodoro(): void { if (this.pomodoroInterval) clearInterval(this.pomodoroInterval); this.pomodoroInterval = undefined; this.pomodoroRunning = false; this.savePomodoro(); this.changeDetector.markForCheck(); }
  stopPomodoro(): void { this.pausePomodoro(); this.pomodoroMode = 'FOCUS'; this.pomodoroSecondsLeft = this.pomodoroMinutes * 60; this.pomodoroWorkFinished = false; this.pomodoroMessage = ''; this.savePomodoro(); }
  startPomodoroBreak(): void { this.pomodoroMode = 'BREAK'; this.pomodoroSecondsLeft = this.pomodoroBreakMinutes * 60; this.pomodoroWorkFinished = false; this.startPomodoro(); }
  startAnotherPomodoro(): void { this.pomodoroMode = 'FOCUS'; this.pomodoroSecondsLeft = this.pomodoroMinutes * 60; this.pomodoroWorkFinished = false; this.startPomodoro(); }
  exportCalendar(): void {
    this.calendarService.exportMonth(this.calendarMonthIso, this.calendarDays, (date, amount) => this.addDays(date, amount));
  }

  toggleTheme(): void { this.darkMode = !this.darkMode; localStorage.setItem('dayframe.theme', this.darkMode ? 'dark' : 'light'); this.applyTheme(); }
  private applyTheme(): void {
    document.documentElement.dataset['theme'] = this.darkMode ? 'dark' : 'light';
    document.querySelector<HTMLMetaElement>('meta[name=theme-color]')?.setAttribute('content', this.darkMode ? '#151a17' : '#f7f7f4');
  }

  isMobileSecondary(view: View): boolean { return ['calendar', 'calm', 'habits', 'backlog', 'review', 'done'].includes(view); }
  chooseMobileView(view: View): void { this.mobileMoreOpen = false; this.setView(view); }
  setView(view: View): void {
    this.mobileMoreOpen = false;
    this.view = view;
    if (view === 'review') this.loadReviewDraft();
    if (view === 'inbox') setTimeout(() => document.querySelector<HTMLInputElement>('input[name="newTitle"]')?.focus(), 0);
  }
  private loadCalmSpace(): void {
    this.http.get<CalmSpaceEntry | null>(`/api/calm-space/${this.today}`).subscribe({
      next: entry => { this.calmSpaceEntry = entry; this.calmDraft = entry ? { ...entry } : {}; this.changeDetector.markForCheck(); },
      error: () => { this.calmSpaceEntry = null; this.calmDraft = {}; this.changeDetector.markForCheck(); }
    });
  }
  saveCalmSpace(): void {
    if (this.busy) return;
    const firstEntryToday = !this.calmSpaceEntry;
    this.busy = true; this.busyLabel = 'Saving calm space…'; this.error = '';
    this.http.put<CalmSpaceEntry>(`/api/calm-space/${this.today}`, this.calmDraft).subscribe({
      next: entry => {
        this.calmSpaceEntry = entry; this.calmDraft = { ...entry };
        this.busy = false; this.busyLabel = '';
        if (firstEntryToday) {
          this.momentum = { ...this.momentum, totalEffort: this.momentum.totalEffort + 1, effortToday: this.momentum.effortToday + 1 };
          this.flash('Calm-space moment saved · +1 spark ✨');
        } else this.flash('Calm-space check-in saved.');
        this.http.get<Momentum>('/api/momentum').subscribe(value => { this.momentum = value; this.changeDetector.markForCheck(); });
        this.changeDetector.markForCheck();
      },
      error: err => { this.busy = false; this.busyLabel = ''; this.error = this.message(err); this.changeDetector.markForCheck(); }
    });
  }
  markDailyScrumDone(): void { localStorage.setItem('dayframe.daily-done', this.today); this.view = 'dashboard'; this.flash('Daily scrum done. You can come back any time.'); }
  markInboxSessionDone(): void { localStorage.setItem('dayframe.inbox-done', this.today); this.view = 'dashboard'; this.flash('Inbox session done. You can add more whenever.'); }
  markWeeklyReviewDone(): void {
    this.run(this.http.put(`/api/reviews/${this.reviewWeek}`, this.reviewDraft), 'Weekly review done. You can revisit it any time.', () => {
      localStorage.setItem('dayframe.review-done', this.reviewWeek);
      this.view = 'dashboard';
    }, 'Finishing review…');
  }
  setContext(filter: 'ALL' | 'HOME' | 'OUTSIDE'): void { this.contextFilter = filter; }
  saveDestination(): void {
    const value = this.customDestination.trim(); if (!value || this.destinations.some(place => place.toLowerCase() === value.toLowerCase())) return;
    this.destinations = [...this.destinations, value]; this.selectedDestination = value; this.customDestination = '';
    localStorage.setItem('dayframe.destinations', JSON.stringify(this.destinations)); localStorage.setItem('dayframe.destination', value);
  }
  chooseDestination(place: string): void { this.selectedDestination = place; localStorage.setItem('dayframe.destination', place); }
  toggleSceneStep(index: number): void { this.sceneSteps[index] = !this.sceneSteps[index]; localStorage.setItem('dayframe.scene-steps', JSON.stringify(this.sceneSteps)); }
  resetSceneSteps(): void { this.sceneSteps = [false, false, false]; localStorage.setItem('dayframe.scene-steps', JSON.stringify(this.sceneSteps)); }
  createOutingTask(): void { this.createNamedInboxTask(`Go to ${this.selectedDestination}`, 'Outside'); }
  updatePlace(task: Task, place: string): void {
    const body = place ? { place } : { clearPlace: true };
    this.run(this.taskApi.patch(task.id, body), place === 'Home' ? 'Saved for home' : place ? `Saved for ${place}` : 'Place cleared');
  }
  startStudySession(): void {
    if (this.studyRunning) return;
    if (this.studySecondsLeft <= 0) this.studySecondsLeft = this.studyMinutes * 60;
    this.studyFinished = false; this.studyRunning = true;
    this.studyInterval = setInterval(() => {
      if (this.studySecondsLeft > 0) this.studySecondsLeft--;
      if (this.studySecondsLeft <= 0) {
        this.pauseStudySession(); this.studyFinished = true;
        this.flash('You gave your study some attention. That counts. ✨');
      }
      this.changeDetector.markForCheck();
    }, 1000);
  }
  chooseStudyMinutes(minutes: number): void { if (this.studyRunning) return; this.studyMinutes = minutes; this.studySecondsLeft = 0; this.studyFinished = false; }
  pauseStudySession(): void { if (this.studyInterval) clearInterval(this.studyInterval); this.studyInterval = undefined; this.studyRunning = false; this.changeDetector.markForCheck(); }
  stopStudySession(): void { this.pauseStudySession(); this.studySecondsLeft = 0; this.studyFinished = false; this.flash('Session closed. Any time you gave it still counts.'); }
  studyDoneForNow(): void { this.pauseStudySession(); this.studySecondsLeft = 0; this.studyFinished = true; this.flash('You showed up for your study. That counts. ✨'); }
  createTask(): void {
    const title = this.newTitle.trim(); if (!title || this.busy) return;
    this.run(this.taskApi.create(title, this.newNotes.trim() || null), 'Added to your inbox', () => { this.newTitle = ''; this.newNotes = ''; }, 'Adding…');
  }
  scheduleToWeek(task: Task): void {
    this.prepareOpenTask(task, () => this.sendPlan({ task, weekOf: this.selectedWeekOf, todayDate: null, override: true }));
  }
  pickForToday(task: Task): void {
    this.prepareOpenTask(task, () => this.sendPlan({ task, weekOf: this.currentWeekOf, todayDate: this.today, override: false }));
  }
  confirmCapOverride(): void {
    if (!this.capPrompt) return;
    const pending = { ...this.capPrompt, override: true }; this.capPrompt = null; this.sendPlan(pending);
  }
  cancelCapOverride(): void { this.capPrompt = null; this.changeDetector.markForCheck(); }
  moveToBacklog(task: Task): void {
    this.run(this.taskApi.unplan(task.id), 'Moved to backlog. You can pick it up again any time.');
  }
  moveToNextWeek(task: Task): void {
    this.run(this.taskApi.plan(task.id, this.nextWeekOf, null, true), 'Saved for next week');
  }
  triageToBacklog(task: Task): void {
    const important = this.selectedImportant[task.id];
    const urgent = this.selectedUrgent[task.id];
    const body = { categoryId: this.selectedCategory[task.id] || null, important: important === '' || important === undefined ? null : important === 'true', urgent: urgent === '' || urgent === undefined ? null : urgent === 'true', place: this.selectedPlace[task.id] || null };
    this.run(this.taskApi.triage(task.id, body), 'Sorted into your backlog');
  }
  setTaskCategory(task: Task, categoryId: string): void {
    this.run(this.taskApi.patch(task.id, { categoryId: categoryId || null, clearCategory: !categoryId }), 'Category updated');
  }
  setPriority(task: Task, value: string): void {
    this.run(this.taskApi.patch(task.id, value === '' ? { clearImportant: true } : { important: value === 'true' }), value === '' ? 'Priority cleared' : 'Priority updated');
  }
  setUrgency(task: Task, value: string): void {
    this.run(this.taskApi.patch(task.id, value === '' ? { clearUrgent: true } : { urgent: value === 'true' }), value === '' ? 'Urgency set from due date' : value === 'true' ? 'Marked urgent' : 'Marked not urgent');
  }
  setDueDate(task: Task): void {
    const dueDate = this.dueDates[task.id];
    if (!dueDate) return;
    this.run(this.taskApi.patch(task.id, { dueDate }), 'Due date saved');
  }
  clearDueDate(task: Task): void {
    this.dueDates[task.id] = '';
    this.run(this.taskApi.patch(task.id, { clearDueDate: true }), 'Due date cleared');
  }
  finish(task: Task): void { this.recordEffort(task, 'DONE'); }
  finishEasy(task: Task): void { this.recordEffort(task, 'DONE_EASY'); }
  partial(task: Task): void { this.recordEffort(task, 'PARTIAL', `${task.title} · continue`); }
  dismissCelebration(): void { this.celebration = null; this.changeDetector.markForCheck(); }
  postpone(task: Task): void { this.run(this.taskApi.postpone(task.id), 'Moved back to this week'); }
  drop(task: Task): void { this.run(this.taskApi.drop(task.id), 'Taken off your list'); }
  reopen(task: Task): void { this.run(this.taskApi.reopen(task.id), 'Task reopened'); }
  floorMark(item: FloorItem, mark: 'HALF' | 'FULL' | null): void {
    if (this.busy || this.floorMarkFor(item) === mark) return;
    const firstMarkToday = this.floorMarkFor(item) === null && mark !== null;
    const previous = this.momentum.totalEffort;
    const request = mark === null
      ? this.http.delete(`/api/floor-logs/${item.id}/${this.today}`)
      : this.http.put(`/api/floor-logs/${item.id}/${this.today}`, { mark });
    this.busy = true; this.busyLabel = 'Saving your routine…'; this.error = '';
    request.subscribe({
      next: () => {
        this.busy = false; this.busyLabel = '';
        if (mark === null) this.floorLogs = this.floorLogs.filter(log => !(log.floorItemId === item.id && log.day === this.today));
        else {
          const existing = this.floorLogs.find(log => log.floorItemId === item.id && log.day === this.today);
          if (existing) existing.mark = mark;
          else this.floorLogs = [...this.floorLogs, { floorItemId: item.id, day: this.today, mark }];
        }
        if (firstMarkToday) {
          this.momentum = { totalEffort: previous + 1, effortToday: this.momentum.effortToday + 1 };
          this.celebration = { title: mark === 'HALF' ? 'A small effort, noticed.' : 'You chose your full version.', message: mark === 'HALF' ? `You gave ${item.title} a little attention. Small counts.` : `You chose the full version of ${item.title}. That effort is yours to keep.` };
          this.flash('Routine effort noticed · +1 spark ✨');
        } else this.flash(mark === null ? 'Skipped. No catch-up needed.' : 'Routine mark updated.');
        this.changeDetector.markForCheck();
        if (this.pendingSyncRevision > this.syncCursor) { this.syncCursor = this.pendingSyncRevision; this.pendingSyncRevision = 0; localStorage.setItem('dayframe.sync-rev', String(this.syncCursor)); }
      },
      error: err => { this.busy = false; this.busyLabel = ''; this.error = this.message(err); this.changeDetector.markForCheck(); }
    });
  }
  floorMarkFor(item: FloorItem): 'HALF' | 'FULL' | null { return this.floorLogs.find(log => log.floorItemId === item.id && log.day === this.today)?.mark ?? null; }
  addFloorItem(): void {
    const title = this.newFloorTitle.trim();
    if (!title || this.busy) return;
    const id = crypto.randomUUID();
    this.run(this.http.put(`/api/floor-items/${id}`, { title, sortOrder: this.floorItems.length, active: true }), 'Added to your routine menu');
    this.newFloorTitle = '';
  }
  renameFloorItem(item: FloorItem, title: string): void {
    const value = title.trim();
    if (!value || value === item.title || this.busy) return;
    this.run(this.http.patch(`/api/floor-items/${item.id}`, { title: value }), 'Routine item renamed');
  }
  pauseFloorItem(item: FloorItem): void { this.run(this.http.patch(`/api/floor-items/${item.id}`, { active: false }), 'Paused. You can add it back whenever'); }
  resumeFloorItem(item: FloorItem): void { this.run(this.http.patch(`/api/floor-items/${item.id}`, { active: true }), 'Added back to your routine menu'); }
  saveCheckin(): void { this.run(this.http.put('/api/checkins/' + this.today, { energy: this.energy || null, win: this.win.trim() || null }), 'Check-in saved', undefined, 'Saving…'); }
  saveReview(): void {
    this.run(this.http.put(`/api/reviews/${this.reviewWeek}`, this.reviewDraft), 'Review saved', undefined, 'Saving…');
  }
  isMarked(item: FloorItem): boolean { return this.floorLogs.some(log => log.floorItemId === item.id && log.day === this.today); }
  isBacklog(task: Task): boolean { return task.state === 'OPEN' && !task.weekOf && !task.todayDate; }
  categoryName(id?: string | null): string { return this.categories.find(category => category.id === id)?.name ?? 'No category'; }
  quadrant(task: Task): string {
    const urgent = task.urgent ?? (!!task.dueDate && task.dueDate <= this.addDays(this.today, 3));
    if (task.important == null) return urgent ? 'Urgent · importance undecided' : 'Needs a quick sort';
    if (task.important && urgent) return 'Do · urgent + important';
    if (task.important) return 'Schedule · important';
    if (urgent) return 'Quick · urgent';
    return 'Drop · neither';
  }
  quadrantClass(task: Task): string {
    if (task.important == null) return 'quadrant-undecided';
    const urgent = task.urgent ?? (!!task.dueDate && task.dueDate <= this.addDays(this.today, 3));
    return task.important ? (urgent ? 'quadrant-do' : 'quadrant-schedule') : (urgent ? 'quadrant-quick' : 'quadrant-drop');
  }
  previousWeekLabel(): string { return `${this.reviewWeek} · unfinished`; }
  trackTask(_: number, task: Task): string { return task.id; }
  trackFloor(_: number, item: FloorItem): string { return item.id; }

  private seedStarterCategories(): void {
    if (this.seedingCategories) return;
    const missing = this.starterCategories.filter(seed => !this.categories.some(category => category.name.toLowerCase() === seed.name.toLowerCase()));
    if (!missing.length) return;
    this.seedingCategories = true;
    from(missing.map((category, index) => ({ category, index }))).pipe(
      concatMap(({ category, index }) => this.http.put<Category>(`/api/categories/${crypto.randomUUID()}`, { ...category, sortOrder: this.categories.length + index })),
      toArray()
    ).subscribe({
      next: created => { this.categories = [...this.categories, ...created]; this.seedingCategories = false; this.changeDetector.markForCheck(); },
      error: err => { this.seedingCategories = false; this.error = `Could not prepare starter categories: ${this.message(err)}`; this.changeDetector.markForCheck(); }
    });
  }
  private loadReviewDraft(): void {
    this.reviewDraft = { ...this.reviews.find(review => review.weekOf === this.reviewWeek) ?? { weekOf: this.reviewWeek } };
  }
  private prepareOpenTask(task: Task, next: () => void): void {
    if (task.state !== 'INBOX') { next(); return; }
    this.busy = true; this.busyLabel = 'Sorting…';
    const rawImportant = this.selectedImportant[task.id];
    const rawUrgent = this.selectedUrgent[task.id];
    this.taskApi.triage(task.id, { categoryId: this.selectedCategory[task.id] || null, important: rawImportant === '' || rawImportant === undefined ? null : rawImportant === 'true', urgent: rawUrgent === '' || rawUrgent === undefined ? null : rawUrgent === 'true', place: this.selectedPlace[task.id] || null }).subscribe({
      next: () => { this.changeDetector.markForCheck(); next(); },
      error: err => { this.busy = false; this.busyLabel = ''; this.error = this.message(err); this.changeDetector.markForCheck(); }
    });
  }
  private sendPlan(plan: WeekPlan): void {
    this.busy = true; this.busyLabel = plan.todayDate ? 'Picking for today…' : 'Adding to the week…'; this.error = '';
    this.taskApi.plan(plan.task.id, plan.weekOf, plan.todayDate, plan.override).subscribe({
      next: () => { this.busy = false; this.busyLabel = ''; this.changeDetector.markForCheck(); this.flash(plan.todayDate ? 'Added to today. It’s a plan, not a promise.' : 'Added to your week'); this.refresh(); },
      error: err => {
        this.busy = false; this.busyLabel = '';
        if (err instanceof HttpErrorResponse && err.status === 409 && err.error?.todayCapWarning) this.capPrompt = plan;
        else this.error = this.message(err);
        this.changeDetector.markForCheck();
      }
    });
  }
  private recordEffort(task: Task, outcome: 'DONE' | 'DONE_EASY' | 'PARTIAL', followUpTitle?: string): void {
    if (this.busy) return;
    const previous = this.momentum.totalEffort;
    this.busy = true; this.busyLabel = outcome === 'PARTIAL' ? 'Saving your progress…' : 'Celebrating this win…'; this.error = '';
    this.taskApi.recordOutcome(task.id, outcome, followUpTitle).subscribe({
      next: () => {
        this.busy = false; this.busyLabel = '';
        this.momentum = { totalEffort: previous + 1, effortToday: this.momentum.effortToday + 1 };
        this.celebration = outcome === 'PARTIAL'
          ? { title: 'A start is a real win.', message: 'You moved it forward. The next step is safely in your backlog.' }
          : outcome === 'DONE_EASY'
            ? { title: 'That went smoothly!', message: 'A lovely little win. Keep that good feeling.' }
            : { title: this.pickCompletionLine(), message: this.pickCompletionNote() };
        this.flash(outcome === 'PARTIAL' ? 'Progress saved · +1 spark ✨' : 'Win collected · +1 spark ✨');
        this.changeDetector.markForCheck(); this.refresh();
      },
      error: err => { this.busy = false; this.busyLabel = ''; this.error = this.message(err); this.changeDetector.markForCheck(); }
    });
  }
  private createNamedInboxTask(title: string, place: string): void {
    if (this.busy) return;
    this.run(this.taskApi.create(title, `A gentle outing plan · ${place}`), 'Outing idea saved to your inbox. Whenever you’re ready.', undefined, 'Saving outing…');
  }
  private placeGroup(place?: string | null): 'HOME' | 'OUTSIDE' | 'UNKNOWN' {
    const normalized = (place ?? '').trim().toLowerCase();
    if (!normalized) return 'UNKNOWN';
    return normalized === 'home' ? 'HOME' : 'OUTSIDE';
  }
  private matchesContext(task: Task): boolean { return this.placeGroup(task.place) === this.contextFilter; }
  private fetchWeather(latitude: number, longitude: number): void {
    this.weatherBusy = true; this.weatherError = '';
    const url = `https://api.open-meteo.com/v1/forecast?latitude=${latitude}&longitude=${longitude}&current=temperature_2m,apparent_temperature,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto`;
    this.http.get<{ current?: { temperature_2m: number; apparent_temperature: number; relative_humidity_2m: number; weather_code: number; wind_speed_10m: number } }>(url).subscribe({
      next: response => {
        const current = response.current;
        if (current) this.weatherSnapshot = { temperature: Math.round(current.temperature_2m), apparentTemperature: Math.round(current.apparent_temperature), humidity: current.relative_humidity_2m, code: current.weather_code, wind: Math.round(current.wind_speed_10m) };
        this.weatherBusy = false; this.changeDetector.markForCheck();
      },
      error: () => { this.weatherBusy = false; this.weatherError = 'Weather is temporarily unavailable.'; this.changeDetector.markForCheck(); }
    });
  }
  private weatherDescription(code: number): string {
    if (code === 0) return 'Clear sky';
    if ([1, 2, 3].includes(code)) return 'Partly cloudy';
    if ([45, 48].includes(code)) return 'Foggy';
    if ([51, 53, 55, 56, 57].includes(code)) return 'Drizzle';
    if ([61, 63, 65, 66, 67, 80, 81, 82].includes(code)) return 'Rain';
    if ([71, 73, 75, 77, 85, 86].includes(code)) return 'Snow';
    if ([95, 96, 99].includes(code)) return 'Thunderstorms';
    return 'Current weather';
  }
  private tickPomodoro(): void {
    this.pomodoroSecondsLeft = Math.max(0, Math.ceil((this.pomodoroEndsAt - Date.now()) / 1000));
    if (this.pomodoroSecondsLeft === 0) {
      if (this.pomodoroInterval) clearInterval(this.pomodoroInterval);
      this.pomodoroInterval = undefined; this.pomodoroRunning = false; this.pomodoroEndsAt = 0;
      if (this.pomodoroMode === 'FOCUS') {
        const task = this.timerTasks.find(item => item.id === this.selectedTimerTaskId);
        this.pomodoroWorkFinished = true; this.pomodoroMessage = `Focus block complete${task ? ` for “${task.title}”` : ''}. Take a break, or count any progress you made.`;
        this.flash('Focus block complete. That time was yours. ✨');
      } else { this.pomodoroMessage = 'Break finished. Continue, or call it enough for now.'; this.pomodoroMode = 'FOCUS'; this.pomodoroSecondsLeft = this.pomodoroMinutes * 60; }
      this.savePomodoro();
    }
    this.changeDetector.markForCheck();
  }
  private savePomodoro(): void {
    localStorage.setItem('dayframe.pomodoro', JSON.stringify({ minutes: this.pomodoroMinutes, breakMinutes: this.pomodoroBreakMinutes, mode: this.pomodoroMode, secondsLeft: this.pomodoroSecondsLeft, endsAt: this.pomodoroEndsAt, running: this.pomodoroRunning, workFinished: this.pomodoroWorkFinished }));
  }
  private restorePomodoro(): void {
    try {
      const saved = JSON.parse(localStorage.getItem('dayframe.pomodoro') ?? 'null');
      if (!saved) return;
      this.pomodoroMinutes = saved.minutes ?? 25; this.pomodoroBreakMinutes = saved.breakMinutes ?? 5; this.pomodoroMode = saved.mode ?? 'FOCUS';
      this.pomodoroSecondsLeft = saved.secondsLeft ?? this.pomodoroMinutes * 60; this.pomodoroWorkFinished = !!saved.workFinished;
      if (saved.running && saved.endsAt > Date.now()) { this.pomodoroEndsAt = saved.endsAt; this.pomodoroRunning = true; this.pomodoroInterval = setInterval(() => this.tickPomodoro(), 1000); }
      else if (saved.running && saved.endsAt <= Date.now()) { this.pomodoroRunning = true; this.pomodoroEndsAt = saved.endsAt; this.tickPomodoro(); }
    } catch { localStorage.removeItem('dayframe.pomodoro'); }
  }
  private pickCompletionLine(): string {
    const lines = ['You did the thing!', 'One less thing taking up brain space.', 'Look at you, making it happen.', 'That counts. You count.', 'A real win, right there.', 'Nicely done, human.'];
    return lines[this.momentum.totalEffort % lines.length];
  }
  private pickCompletionNote(): string {
    const lines = ['You showed up for yourself.', 'No need to do more to earn this win.', 'Take a second and let that feel good.', 'Effort noticed. Spark collected.', 'You made room for something else now.'];
    return lines[this.momentum.totalEffort % lines.length];
  }
  private run<T>(request: Observable<T>, message: string, after?: () => void, busyLabel = 'Saving…'): void {
    this.busy = true; this.busyLabel = busyLabel; this.error = '';
    request.subscribe({ next: () => { this.busy = false; this.busyLabel = ''; this.changeDetector.markForCheck(); this.flash(message); after?.(); this.refresh(); }, error: err => { this.busy = false; this.busyLabel = ''; this.error = this.message(err); this.changeDetector.markForCheck(); } });
  }
  private flash(message: string): void {
    this.notice = message; this.changeDetector.markForCheck();
    setTimeout(() => { if (this.notice === message) { this.notice = ''; this.changeDetector.markForCheck(); } }, 2800);
  }
  private message(err: HttpErrorResponse): string {
    if (err.error?.message) return err.error.message;
    if (err.error?.errors) return Object.values(err.error.errors).join(', ');
    if (err.message?.includes('Http failure')) return 'Could not reach the local API. Start Spring Boot first, then restart the Angular dev server.';
    return err.message ?? 'Something went wrong.';
  }
  private mondayOf(day: string): string {
    const date = new Date(`${day}T12:00:00`); date.setDate(date.getDate() - ((date.getDay() + 6) % 7)); return this.dateString(date);
  }
  private addDays(day: string, amount: number): string {
    const date = new Date(`${day}T12:00:00`); date.setDate(date.getDate() + amount); return this.dateString(date);
  }
  private dateString(date: Date): string { return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`; }
}
