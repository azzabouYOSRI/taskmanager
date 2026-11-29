# Gameful design guide for Dayframe

Working notes from *SuperBetter* by Jane McGonigal, organized chapter by chapter for deciding what Dayframe should use. This is a design digest in original wording, not a replacement for the book. The book's suggested exercises and health claims are not copied here.

## How to use this guide

- Read one chapter at a time and record the ideas that fit Dayframe.
- Keep source ideas distinct from our product decisions.
- Treat the book as inspiration, not as a clinical intervention or a promise of outcomes.
- No streak-loss mechanics, shame language, catch-up debt, forced disclosure, or compulsory social features.
- Keep game elements opt-in and easy to ignore when they stop helping.

## Book map

| Part | Chapters | Dayframe focus |
|---|---|---|
| 1. Why games can help | 1–4 | Strengths, support, identity, and making real-life actions feel more playable |
| 2. How to be gameful | 5–12 | Challenge framing, power-ups, obstacles, quests, allies, identity, big wins, and scorekeeping |
| 3. Adventures | Three examples | Possible future templates; inspect only after the core model is settled |

## Part 1 — Why games make us gameful

### Chapter 1 — You Are Stronger Than You Know

**Chapter notes (reviewed):** The chapter uses attention as a limited spotlight: an absorbing, active task can pull attention toward itself. It distinguishes active engagement from passive distraction and presents game play as a way to practice directing focus. Its examples include high-engagement activity during medical care; those clinical examples should not be translated into a claim that Dayframe can control pain or treat symptoms.

**Dayframe adaptation:** Offer short, optional focus containers—music, a timer, a tiny next action—without treating distraction or low focus as a character flaw. Make it easy to stop, switch tasks, or take a regulating break. Phrase the feature as “give your attention somewhere useful to land,” never as suppressing or defeating thoughts and feelings.

**Possible features:**
- “Help me start” launch panel: pick a task, pick a small time box, choose a focus aid.
- A clear pause/change-task action, with no failed-session count.
- A personal list of focus aids that the user reports work for them.

**Avoid:** Claims that app use treats ADHD, bipolar disorder, depression, anxiety, pain, or other health conditions.

**Decision status:** Keep existing Pomodoro, music, and “choose one tiny next action” as focus supports. Do not add a required focus session or a distraction score. Consider an optional dashboard prompt that lets the user pick a task and one focus aid, then start or dismiss it.

### Chapter 2 — You Are Surrounded by Potential Allies

**Chapter notes (reviewed):** The chapter focuses on shared play and everyday synchronization as ways people can feel more connected. It also emphasizes that support can be practical and relational, not limited to advice. The book’s claims about biological synchronization belong to its cited research; Dayframe should not present them as guaranteed effects.

**Dayframe adaptation:** For this app, “ally” should include low-pressure co-presence, not only a friend using the app. The existing **Friends** and **Events** categories can hold social quests. A **place/context** is separate from a category: café, library, coworking space, or university can support a quest in any category, or be the whole quest by itself. A message to a trusted person is another option, never a requirement.

**Possible features:**
- Optional “with people” context for tasks and quests.
- One-tap “change the scene” quests: get ready, step outside, reach a place such as a library, university, café, or coworking space, settle in, then decide whether to do a task. Going there counts as its own win; doing extra work is optional.
- Optional “with people / body-doubling” context for tasks, with no account or invitation flow.
- Keep place cost visible or selectable (free / low-cost / paid) so suggestions can respect the user's budget; never assume coworking is affordable.
- An optional user-authored list of places and people that tend to help; no automatic messaging or contact access.

**Avoid:** Social leaderboards, contact scraping, automatic messaging, or implying the user must disclose personal details.

**Decision status:** Friends and Events remain task categories. University, library, café, and coworking space are place/context values, not categories. An outing can be logged as its own completed quest without requiring a second task.

### Chapter 3 — You Are the Hero of Your Own Story

**Chapter notes (reviewed):** The chapter distinguishes general self-worth from task-specific self-efficacy: confidence that one can take useful action in a particular situation. It describes skill-building through choosing a challenge, trying, getting feedback, learning a strategy, and succeeding over time. Its medical-game example is context-specific and should not be generalized into a health claim for Dayframe.

**Dayframe adaptation:** Help the user notice concrete evidence of agency: choosing a task, adjusting it, asking for support, making a start, or completing it. The app should not claim the user can control every outcome or impose a heroic narrative on illness, trauma, disability, or hardship.

**Possible features:**
- A private optional “what matters to me” direction, linked to tasks only when useful.
- After a task or review, an optional prompt: “What helped this feel possible?”
- A personal evidence collection of starts, adaptations, asks for help, and completions—not a score of character or worth.
- Optional task splitting that makes the next step clearer while allowing the user to choose another level of effort.
- Language that honors effort without saying every setback is beneficial or that effort guarantees an outcome.

**Decision status:** Connect this idea to existing areas rather than adding a separate reflection system: Calm Space can capture what support or state the user notices; Daily Scrum can help choose a flexible next action; Weekly Review can help recognize what worked, what changed, and what the user learned. Show specific evidence of action and adaptation. Keep reflection optional and short; do not add automatic escalating difficulty or force a long-term narrative.

### Chapter 4 — You Can Make the Leap from Games to Gameful

**Chapter notes (reviewed):** The chapter asks whether an activity is being used with an intended benefit or mainly to avoid something. It calls attention to the purpose and mindset behind the activity, rather than judging the activity by appearance or duration. It describes purposeful play as a way to carry learning or energy into other parts of life.

**Dayframe adaptation:** Help the user choose what they want from this moment—rest, comfort, connection, focus, or a step toward something—without labeling any activity as automatically good or bad. A break can be worthwhile on its own; if the user wants a transition afterward, offer one small next step. Don't shame or police social media use.

**Possible features:**
- Optional dashboard prompt: “What would help right now?” with user-editable choices such as rest, connect, reset, focus, go out, or do one thing.
- Optional “what do I want this break to give me?” check-in and an equally optional transition suggestion.
- A quest is a task or outing the user chooses to frame as meaningful; any task can stay a plain task.
- Flexible effort labels and a forgiving “change the plan” path. The game layer must never become a second productivity demand.

**Avoid:** Inferring avoidance from screen time, app usage, task delays, or a user's mood. Do not force a productivity task after rest or leisure.

**Decision status:** Ask what the user wants an activity or moment to provide, if useful. Preserve rest as a valid choice. Let the user decide whether something feels restorative, connecting, avoidant, or simply enjoyable; Dayframe should not make that judgment for them.

## Part 2 — How to be gameful

### Chapter 5 — Challenge Yourself

**Chapter notes (reviewed):** The chapter centers on voluntary choice and distinguishes a challenge mindset (looking for useful actions and resources while acknowledging risk) from a threat mindset (feeling danger, loss, or pressure dominate). It also introduces reappraisal—changing how one interprets a situation. This should not be confused with denying real risks or forcing positive feelings.

**Dayframe adaptation:** Phrase a quest as an invitation, not an order. The user chooses whether to engage today and can revise the plan as energy or circumstances change. Support realistic agency: identify one action and available resources without suggesting the user controls the outcome or that serious hardship is a growth opportunity.

**Possible features:**
- A brief “What would make this feel more possible?” action offering smaller steps, a different place, more time, a break, or support.
- Optional choice of framing: “I want to try,” “I’m unsure,” “I need a smaller step,” or “not today.”
- Distinguish user-chosen aspirations from unavoidable stressors; never require users to call a hardship a challenge.
- Daily and weekly plans remain soft; no challenge score, streak expectations, or forced enthusiasm.

**Decision status:** Use realistic, user-chosen invitations and resource-finding. Do not automatically reframe anxiety as excitement or assume a positive outlook is appropriate. Users can acknowledge risk, uncertainty, or not being ready.

### Chapter 6 — Power-ups

**Chapter notes (reviewed):** A power-up is framed as a small, available action someone can choose to use for a desired benefit. The chapter stresses personal experimentation: different actions help different people. It also discusses positive-emotion ratios and physiological effects; Dayframe should not turn those claims into a metric or promise of benefit.

**Dayframe adaptation:** Let the user collect and try supports that are personal, accessible, and usually low-cost. Separate the power-up shelf visually from the habit routine: a power-up is an optional tool to activate when wanted, not a repeated behavior to maintain. Don’t label these as treatment or assume a particular action works for everyone.

**Possible features:**
- User-authored power-up shelf with categories such as body, senses, connection, environment, or focus; examples can include favorite music, opening a window, changing into comfortable clothes, stepping outside, or sending a message.
- At a chosen moment: “Would one of your supports help?” with “not now” always available.
- After trying one, an optional “helped / no difference / not for me” response, so suggestions reflect the user's own experience.
- A budget/accessibility note when useful; suggest a free option alongside paid destinations or services.

**Avoid:** Recommending vigorous activity, dietary changes, or health routines without user choice and context.

**Avoid:** Positive-emotion quotas, mood scores framed as a target, or claims that using a power-up changes the nervous system or treats a condition. More positive feeling is not always better; do not gamify elevated mood.

**Decision status:** Keep power-ups as optional, user-defined, one-time supports, visually separate from routines and tasks. The goal is choice and learning what the user personally finds useful—not collecting a daily count or maintaining regular activation.

### Chapter 7 — Bad Guys

**Chapter notes (reviewed):** The chapter treats obstacles as something to notice, then suggests building a flexible response repertoire rather than relying on one approach. Its examples include preventing an obstacle, reducing its effect, adapting around it, testing one's assumptions, or reframing it. It also says that retreating, regrouping, and learning from an unsuccessful attempt can be part of flexibility.

**Dayframe adaptation:** Use neutral **friction** language by default. Let the user name what made an action harder without turning symptoms, emotions, people, or circumstances into enemies. Help find another response, including pausing or letting the task go.

**Possible features:**
- Optional “What got in the way?” tags: unclear next step, too large, low energy, cost, location, time, interruption, need support, other.
- Response choices: prevent/remove friction, reduce its impact, adapt the task or setting, try a small experiment, pause, or let go.
- Optional learning note: “What did this tell me about what I need?” No requirement to find a silver lining.
- Reuse user-confirmed strategies in Daily Scrum or Weekly Review when similar friction appears; do not infer a pattern from one occurrence.
- Record helpful responses as information, never as a win/loss record or a measure of character.

**Avoid:** Calling moods, symptoms, people, or circumstances “bad guys”; treating procrastination or low energy as moral failings; or prompting “do it anyway” when health, disability, safety, money, or other real limits matter.

**Decision status:** Build a neutral, opt-in friction flow with several valid responses. Respect retreat, rest, outside constraints, and releasing a task. Track what the user says helped, not battles won and lost.

### Chapter 8 — Quests

**Chapter notes (reviewed):** A quest is presented as a specific near-term action with personal meaning. The chapter emphasizes designing actions that fit the player’s situation and have a good chance of success. It describes small wins as useful feedback and offers optional chains of actions that can build skills over time.

**Dayframe adaptation:** A quest can frame any task, routine anchor, outing, social action, or self-care action—but it should not duplicate the task system. The user may choose to make an action feel like a quest, or just do it as a normal task. “Meaningful” can be immediate (comfort, getting out, caring for something) and need not tie to a large life goal.

**Possible features:**
- “Frame as a quest” from an existing task, routine anchor, or outing, optionally noting why it matters.
- Every quest can have a minimum step and a fuller version, with the amount chosen that day; no automatic increase.
- Optional context for when/where; account for energy, cost, and available support.
- “Try it,” “change it,” “pause,” and “let it go” responses. Skipping is not failure and doesn’t create catch-up debt.
- Optional user-controlled quest chain for a project or skill. Offer the next step only when the user wants it; no forced sequence.
- If an action repeatedly helps, offer “save as a power-up” or “add to routine”; never auto-convert it.

**Avoid:** A required daily quest, a quota, a willpower meter, auto-escalating difficulty, or a separate duplicate list that adds planning work.

**Decision status:** Build quest framing on top of the existing task, routine, and outing features. Every action can be small or expanded by choice. The quest board can be empty; quests are invitations, not the price of a successful day.

### Chapter 9 — Allies

**Chapter notes (reviewed):** The chapter presents support as practical and relational: someone might suggest a next action, do something together, help think through friction, check in, or celebrate progress. It also recognizes that asking for help can feel vulnerable, and that support can be offered as a specific, low-pressure invitation.

**Dayframe adaptation:** Keep allies optional and under the user’s control. The current solo app can help the user choose what kind of support would feel useful—company, a body double, a suggestion, practical help, a check-in, or celebration—without making the other person use the app. Friends and Events remain available as categories; a library, café, coworking space, or university remains a context for shared or solo activity.

**Possible features:**
- Optional “what kind of support would help?” choices: company, work alongside me, suggest an idea, practical help, check in, celebrate, or none.
- Optional wording help for a message or ask, which the user copies and sends themselves.
- “Do this with someone” or “be around people” quest context; no requirement to share a goal.
- If sharing is added later, user picks exactly what to share and with whom; never expose the task list, mood, Calm Space, or health-related notes by default.
- Include reciprocal social quests, such as offering company or sending an encouraging message, only when the user chooses.

**Avoid:** Social leaderboards, contact scraping, automatic messaging, persistent check-in obligations, or implying the user must disclose personal details or ask for help to succeed.

**Decision status:** Social support is one optional route among several. Dayframe can reduce the effort of deciding what to ask for, but the user controls whether to contact anyone, and the app never sends messages automatically.

### Chapter 10 — Secret Identity

**Chapter notes (reviewed):** The chapter uses a playful persona to help people recognize and intentionally draw on strengths they admire. It also emphasizes that strengths vary from person to person and that someone might want different strengths for different challenges. Sharing the persona is optional.

**Dayframe adaptation:** Offer a small, optional strength cue rather than a required superhero identity or fixed personality profile. The user can choose a quality to “borrow” for one moment, and can choose differently later. This should invite self-recognition without defining the user or suggesting they must always be brave, persistent, or positive.

**Possible features:**
- Optional prompt in Daily Scrum or before a quest: “Which quality might help right now?” with editable choices such as curiosity, humor, kindness, resourcefulness, asking for help, or patience.
- Optional reflection in Calm Space or Weekly Review: “What strength did you notice in yourself?”
- Let the user add, rename, remove, or skip strengths; avoid formal personality tests and automatic trait inference.
- If the user wants a playful name or avatar, make it private, editable, and purely for fun.

**Avoid:** Treating a chosen strength as a permanent identity or using it to shame the user when they cannot access it. Never imply that perseverance is always the right response; adapting, resting, or asking for support are strengths too.

**Decision status:** Use “borrow a strength” as an optional cue that connects to Calm Space, Daily Scrum, and Weekly Review. No mandatory avatar or fixed heroic story.

### Chapter 11 — Epic Wins

**Chapter notes (reviewed):** A personally meaningful, vivid goal can create direction and make progress feel exciting. A good goal should remain attainable and forgiving if plans change.

**Dayframe adaptation:** Let users name a long-term “north star” or milestone, then connect it to ordinary tasks when useful. Keep it optional, flexible, and supportive of the user's changing priorities. Progress should not depend on a single all-or-nothing achievement.

**Possible features:**
- Optional “big thing I’d love to make possible” card.
- Show small steps that support it, while allowing unrelated daily needs.
- Celebrate a milestone when the user says it matters; allow editing, postponing, or replacing it.
- Review it in Weekly Review as a direction check: “Does this still matter to me?” The user can keep it, reshape it, pause it, or let it go without losing credit for past effort.

**Avoid:** Making the north star a required life goal, tying worth or rewards to reaching it, or treating a change in direction as failure.

**Decision status:** Keep an optional, user-defined north star or milestone connected to flexible steps and Weekly Review. Changing or releasing it is a valid outcome.

### Chapter 12 — Keeping Score

**Chapter notes (reviewed):** Recording actions can make them easier to remember and help people learn which approaches work. A score can recognize different kinds of effort, rather than counting only completed goals.

**Dayframe adaptation:** Keep the effort collection as a cumulative archive of effort, choices, support, and learning—not as a measure of worth, consistency, or productivity. Let the user see progress without making them maintain it every day.

**Possible features:**
- Sparks or other recognition for distinct, user-valued moments: starting, adapting, resting intentionally, going out, asking for support, or completing something.
- A personal history of “what helped?” notes and milestones, which can be browsed without requiring daily review.
- Correcting or changing a record updates that record; it does not award duplicate credit or erase unrelated progress.
- No streaks, rank, comparison, missed-day penalty, decay, or daily quota. Quiet days leave the collection as it is.

**Avoid:** A single score that implies a person is doing well or poorly, rewarding only output, or making recognition conditional on logging every action.

**Decision status:** Keep the effort collection cumulative and forgiving. Recognition can include meaningful effort and learning; it never decays and does not depend on daily use.

## Part 3 — Adventures

The book closes with three prebuilt examples: **Love Connection**, **Ninja Body Transformation**, and **Time Rich**. These illustrate how its gameful components are assembled into themed programs. Treat them as examples of assembly, not templates to import wholesale. If we adapt this part, build user-editable “quest paths” around the user's priorities—such as leaving home, reconnecting socially, or restarting study—without prescribing a fixed duration or completion schedule. The examples' health, body, relationship, or productivity goals are not defaults for Dayframe.

## Supplement — useful ideas beyond the chapter summaries

These are additions from checking the book's structure and related research; they are not claims that the app should reproduce the book's full program.

### A quest path can be a set of components, not a rigid course

The three Adventures show how challenges, power-ups, allies, quests, and reflections can be combined around a theme. For Dayframe, offer a few optional starting bundles built from existing features, then let the user change the steps, duration, and supports. Avoid a fixed 30-day challenge, preset body or weight goals, or a sequence that becomes overdue. A path can be paused, reshaped, or ended at any point.

### Make planning specific, with a graceful alternative

Research on implementation intentions suggests that a concrete “if this situation happens, then I’ll try this response” plan can help connect a cue to an action. Dayframe can offer this as an optional coping plan for friction, for example: “If leaving home feels like too much, I’ll only get dressed and decide again.” Let the user author the cue and response, include an alternate response such as rest or asking for support, and keep the plan easy to edit. It is a support for action, not a promise of success or a commitment contract.

### Design for autonomy and competence

Motivation research supports protecting the user’s sense of choice and capability. In practice: offer meaningful choices, explain why a suggestion appears, let users dismiss or change it, and show specific evidence of progress. Avoid controlling prompts, rewards that feel like payment for compliance, and designs that make users feel less capable after an off day. Relatedness can be supported through optional company or allies without making social participation mandatory.

### Keep the evidence modest

SuperBetter has been studied, but its findings should not be generalized into a promise that Dayframe improves mental health. One early randomized trial reported promising results while also noting high attrition and a motivated, self-selected sample. Dayframe should describe its features as planning and encouragement tools, not treatment. If evaluating the app later, measure usability and user-valued outcomes, include people who stop using it, and avoid optimizing only for daily engagement.

**Supplement decision:** Keep these as design guardrails and optional interaction patterns. Do not add rigid programs, streaks, clinical promises, or engagement-maximizing mechanics.

## Dayframe design decisions so far

1. Keep tasks, routine anchors, and optional quests visually distinct, while allowing a task or anchor to be framed as a quest.
2. Make effort selectable per action and per day; do not require stable amounts.
3. Let the user change, pause, skip, or discard a quest without loss of accumulated progress.
4. Keep the spark collection cumulative. Changing a mark does not create another spark.
5. Make power-ups and allies optional, private, and user-defined.
6. Celebrate meaningful effort and learning, not just finished tasks.
7. Keep wellbeing language supportive but avoid presenting the app as medical care.
8. Optional quest paths are user-editable bundles, not fixed-duration challenges.
9. Planning support can include user-authored if-then alternatives, including rest or support.
10. Suggestions should preserve choice and help the user see specific evidence of capability.

## Prioritized Dayframe wiring backlog

This backlog connects the reviewed ideas to the current Dayframe app. It is a flexible menu of possible work, not a required sequence. Each item should be independently useful, optional where possible, and easy to change or remove. No item creates streak debt, overdue quests, or a new daily quota.

### Current app pieces to preserve

- **Daily Scrum, Weekly Plan, Weekly Review, Inbox, Backlog, Done:** existing task flow and review points.
- **Dashboard, Calm Space, Flexible Routine, monthly Calendar:** distinct places for orientation, reflection, routine anchors, and date-based plans.
- **Friends and Events categories; place/context fields:** support social and out-of-home actions without requiring a social account.
- **Task outcomes, floor marks, Calm Space entries, and momentum endpoint:** existing sources for effort recognition. Keep this history cumulative and correctable.
- **Task cap warning, pause/change paths, “nothing resets” language:** keep these as soft guidance rather than enforcement.

### Priority 1 — Make encouragement personal and genuinely optional

**Status:** First slice implemented: an editable, synced Dashboard support shelf is available for user-authored strengths, power-ups, and helpful strategies. Suggestions appear only on request, can be dismissed, and sparks remain cumulative without automatic badge milestones. Optional “what helped?” feedback and links from Calm Space/Weekly Review remain follow-up work.

**Why first:** The Dashboard already has “power-up collection” and sparks, but current titles are generic and based only on total count. This is the smallest step toward motivation that reflects the user rather than a preset level ladder.

**Wire into:** Dashboard motivation card and the existing effort collection; Calm Space and Weekly Review can offer optional reflections.

**Behavior:** Let the user optionally save a few personally meaningful strengths, supports, and “what helped” notes. Offer one at a time as a dismissible suggestion; never infer traits or require a response. Keep celebration copy tied to the actual action (including adapting, going out, asking for help, or resting intentionally) and let the user turn it down.

**Data direction:** Add a small user-owned `SupportItem` (or equivalent) with editable label, kind, optional note, active flag, and sync metadata. If this is too much for a first pass, keep a local editable list until multi-device sync is needed; do not silently treat local-only data as synced.

**Done when:** User can add/edit/pause/remove an item, skip suggestions, and sees no generic rank or next-level pressure. Existing spark history remains intact.

### Priority 2 — Add an optional “if this, then maybe that” support plan

**Status:** Implemented in Daily Scrum. Users can save, edit, pause, restore, remove, and manually choose a plan to keep in mind today. A plan can optionally link to one task; it is never sent as a reminder or treated as a promise.

**Why:** Gives the user a flexible response for a known friction point, grounded in the supplementary planning research and the existing friction/Calm Space concepts.

**Wire into:** Optional task detail and Daily Scrum; offer “save this for next time” after the user says a strategy helped.

**Behavior:** User writes a cue and one or more possible responses (smaller step, change setting, ask someone, pause/rest, or release task). Show it only when the user chooses to use it. The alternative is explicitly “a possibility,” not a commitment.

**Data direction:** Add an editable, soft-deletable synced `SupportPlan` with cue, responses, optional linked category/context, active, timestamps/rev/deleted. Avoid automated mood inference or location monitoring.

**Done when:** User can change the plan, ignore it, or choose another response without warning or penalty; no automatic reminders in the first pass.

### Priority 3 — Offer user-built quest bundles, not prescribed programs

**Status:** Implemented in the Dashboard as user-authored quest paths with optional freeform steps and links to existing tasks. Paths and steps are synced, editable, reorderable, pausable, and soft-deletable; tasks remain independent and no completion gate or schedule is imposed.

**Why:** Connects the book’s Adventures to real-life aims without importing fixed courses or goals.

**Wire into:** Dashboard as an optional “choose a path” entry; tasks and existing quest framing remain the source of work.

**Behavior:** A user may group existing tasks or write optional steps under a theme such as leaving home, reconnecting, study, or making home easier. Steps can be reordered, skipped, edited, paused, or removed. No duration, quota, forced next step, weight/body objective, or program completion requirement.

**Data direction:** Start with a minimal `QuestPath` plus optional ordered references to tasks. Keep paths separate from task state; a path never changes task scheduling on its own.

**Done when:** A path can be empty, paused, or deleted; its tasks remain usable independently; completion is not required to keep past effort.

### Priority 4 — Improve review as a gentle planning bridge

**Why:** User already asked to see unfinished tasks and decide whether to reschedule them or leave them in backlog.

**Wire into:** Weekly Review and Weekly Plan.

**Behavior:** Present unfinished tasks in a calm, review-only list with choices: move to next week, return to backlog, edit/split, drop, or leave unchanged. Permit bulk selection only when user chooses. No automatic carry-over.

**Data direction:** Reuse current task planning actions and TaskEvents; add no new mandatory review fields.

**Done when:** User can finish review without assigning every task, and next week can be planned from backlog or fresh captures.

### Priority 5 — Make motivation and routine details inspectable

**Why:** Recognition should feel trustworthy and user-controlled.

**Wire into:** Effort collection and Flexible Routine history.

**Behavior:** Explain what counts as a spark, show its source/date, and let the user correct a mistaken mark. Keep routine completion visibly separate from task progress. Editing an existing mark must update that day’s credit rather than duplicate it.

**Data direction:** Consider a stable effort ledger only if derived counts cannot explain the display reliably. Do not introduce a balance that can decrease over time.

**Done when:** User can understand each recognition, quiet days have no effect, and editing a mark cannot create duplicate effort.

### Implementation guardrails

- Build one small item at a time; the user can choose a different priority or pause at any point.
- Ask before adding push notifications, background tracking, contacts, location history, calendar write access, or public/social sharing.
- Prefer user-authored and user-confirmed suggestions over automatic inference.
- Keep task planning, routine anchors, Calm Space, motivation, and quest paths distinct in the interface.
- Preserve user data and make migrations additive; no destructive schema/data changes without a separate backup plan.
- After the user selects an item, implement that slice end-to-end: entity/data, repository/service/API, UI, and error/empty states.

## Reading progress

- [x] PDF structure and chapter list extracted.
- [x] First-pass design digest for chapters 1–12 and Part 3.
- [x] Review Chapter 1 notes and capture a provisional app adaptation.
- [x] Review Chapter 2 notes and capture a provisional app adaptation.
- [x] Review Chapter 3 notes and capture a provisional app adaptation.
- [x] Review Chapter 4 notes and capture a provisional app adaptation.
- [x] Review Chapter 5 notes and capture a provisional app adaptation.
- [x] Review Chapter 6 notes and capture a provisional app adaptation.
- [x] Review Chapter 7 notes and capture a provisional app adaptation.
- [x] Review Chapter 8 notes and capture a provisional app adaptation.
- [x] Review Chapter 9 notes and capture a provisional app adaptation.
- [x] Review Chapter 10 notes and capture a provisional app adaptation.
- [x] Review Chapter 11 notes and capture a provisional app adaptation.
- [x] Review Chapter 12 notes and capture a provisional app adaptation.
- [x] Check the book's Adventure section and compare the guide with relevant primary research.
- [ ] Turn selected concepts into a prioritized Dayframe feature backlog.

## External references checked

- [Penguin Random House — SuperBetter](https://www.penguinrandomhouse.com/books/317563/superbetter-by-jane-mcgonigal/9780698185500/) — publisher overview and book description.
- [Roepke et al. (2015), randomized trial of SuperBetter](https://pubmed.ncbi.nlm.nih.gov/26182069/) — trial abstract, including limitations noted by the authors.
- [Sheeran et al. (2020), self-determination theory intervention meta-analysis](https://pubmed.ncbi.nlm.nih.gov/32437175/) — evidence on autonomy and perceived competence in behavior-change interventions.
- [Gollwitzer & Sheeran (2025), Psychology of Planning](https://doi.org/10.1146/annurev-psych-021524-110536) — review of if-then planning and flexible goal pursuit.
- [Digital behavior change interventions for habit formation (2024)](https://pmc.ncbi.nlm.nih.gov/articles/PMC11161714/) — systematic review of digital habit-formation design techniques.

## Source reference

Jane McGonigal, *SuperBetter: A Revolutionary Approach to Getting Stronger, Happier, Braver and More Resilient*, Penguin Press, 2015. Chapter names and page starts in the supplied edition: ch. 1 p. 39, ch. 2 p. 65, ch. 3 p. 93, ch. 4 p. 124, ch. 5 p. 151, ch. 6 p. 184, ch. 7 p. 213, ch. 8 p. 243, ch. 9 p. 275, ch. 10 p. 302, ch. 11 p. 342, ch. 12 p. 373.
