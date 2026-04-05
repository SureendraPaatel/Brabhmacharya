# 🕉️ Brahmacharya App – Priority-Wise Branch Plan

This document lists all feature branches to create, organized by implementation priority.

---

## 🔴 Priority 1 – MUST HAVE (MVP Critical)

| Branch | Feature | Est. Time | Impact |
|--------|---------|-----------|--------|
| `feature/p1-bottom-navigation-bar` | Bottom Navigation Bar | 15 min | **Critical** – users can't navigate |
| `feature/p1-journal-detail-screen` | Journal Detail Screen | 30 min | Users can't view/edit journals |
| `feature/p1-calendar-view-streaks` | Calendar View for Streaks | 45 min | No visual streak history |
| `feature/p1-notifications-system` | Notifications System | 30 min | No daily reminders |
| `feature/p1-data-backup-export` | Data Backup / Export | 45 min | No data safety |
| `feature/p1-onboarding-flow` | Onboarding Flow | 45 min | No guided introduction |

### P1 Feature Details

#### `feature/p1-bottom-navigation-bar`
- Bottom `NavigationBar` (Compose) with 5–6 tabs
- Route-based tab switching: Dashboard · Tracker · Journal · Goals · Resources
- Active tab highlight; singleTop navigation to avoid stack duplication

#### `feature/p1-journal-detail-screen`
- Full journal entry view screen
- Edit existing journal entry
- Delete journal with confirmation dialog
- Share journal option

#### `feature/p1-calendar-view-streaks`
- Monthly calendar visualization using Compose
- Streak markers on checked-in dates
- Mood color indicators on each date cell
- Tap a date to see that day's entry details

#### `feature/p1-notifications-system`
- Daily reminder notification at user-configured time
- Milestone achievement push notification
- WorkManager-based scheduling
- Notification click deep-links to Tracker screen

#### `feature/p1-data-backup-export`
- Export all data to JSON file (streaks, journals, goals)
- Import / restore from a JSON backup file
- Save backup to device Downloads folder
- User-facing progress feedback

#### `feature/p1-onboarding-flow`
- 3–4 intro screens (Welcome, Features, Set First Goal, Enable Notifications)
- "Skip" option on every page
- Shown only on first launch (DataStore flag)
- Direct link to Tracker/Goals after completion

---

## 🟡 Priority 2 – SHOULD HAVE

| Branch | Feature | Est. Time |
|--------|---------|-----------|
| `feature/p2-milestone-celebration-screen` | Milestone Celebration Screen | 30 min |
| `feature/p2-goal-templates` | Goal Templates | 20 min |
| `feature/p2-reminder-time-picker` | Reminder Time Picker | 15 min |
| `feature/p2-profile-about-me` | Profile / About Me Section | 30 min |
| `feature/p2-statistics-charts` | Statistics Charts | 60 min |
| `feature/p2-search-filters` | Search Filters | 30 min |
| `feature/p2-tags-system` | Tags System for Journals | 30 min |

### P2 Feature Details

#### `feature/p2-milestone-celebration-screen`
- Full-screen overlay/animation when a milestone is reached
- Lottie or Canvas confetti animation
- "Share Achievement" button
- Dismiss and return to Dashboard

#### `feature/p2-goal-templates`
- Pre-defined goal templates (Morning Routine, Meditation, Exercise, etc.)
- One-tap create from template
- Template preview card
- Custom template saving

#### `feature/p2-reminder-time-picker`
- Time picker dialog (Material3 `TimePickerDialog`)
- Multiple reminder times support
- Per-reminder custom message
- Saved to DataStore / drives WorkManager schedule

#### `feature/p2-profile-about-me`
- User name and optional avatar
- Journey start date (auto-set on first check-in)
- Personal motivation statement
- Personal notes / diary summary

#### `feature/p2-statistics-charts`
- Line chart: streak count over time
- Bar chart: mood trend by day-of-week
- Pie chart: goal categories distribution
- Heatmap calendar (GitHub contribution-style)
- Uses `Vico` or `MPAndroidChart` library

#### `feature/p2-search-filters`
- Filter journals by date range (date picker)
- Filter by mood level (chip row)
- Filter by tags (multi-select)
- Filter goals by category enum

#### `feature/p2-tags-system`
- Tag input with autocomplete suggestions
- Tag chips on journal entry cards
- Tag-based filtering in journal list
- Popular/recent tags display

---

## 🟢 Priority 3 – NICE TO HAVE

| Branch | Feature | Est. Time |
|--------|---------|-----------|
| `feature/p3-home-screen-widgets` | Home Screen Widgets | 90 min |
| `feature/p3-motivational-quotes` | Motivational Quotes | 20 min |
| `feature/p3-progress-photos` | Progress Photos | 45 min |
| `feature/p3-habit-stacking` | Habit Stacking | 60 min |
| `feature/p3-community-features` | Community Features | 3+ hrs |
| `feature/p3-export-reports` | Export Reports (PDF) | 60 min |
| `feature/p3-dark-mode-scheduling` | Dark Mode Scheduling | 20 min |

### P3 Feature Details

#### `feature/p3-home-screen-widgets`
- Streak counter Glance widget
- Quick check-in widget (1×1)
- Quote of the day widget (2×1)

#### `feature/p3-motivational-quotes`
- Daily quote rotation from bundled list
- Displayed on Dashboard
- "Favorite" and "Share" actions
- Brahmacharya-themed quotes

#### `feature/p3-progress-photos`
- Attach photo(s) to a journal entry
- In-app gallery view
- Before/after comparison slider

#### `feature/p3-habit-stacking`
- Link multiple sub-habits under one entry
- Habit chains with dependency tracking
- Compound progress view

#### `feature/p3-community-features`
- Anonymous milestone feed
- Streak leaderboard (opt-in)
- Accountability partner pairing
- *Requires backend / Firebase*

#### `feature/p3-export-reports`
- Generate PDF monthly summary
- Charts embedded in PDF
- Share via system share sheet

#### `feature/p3-dark-mode-scheduling`
- Auto-switch at user-set times
- Sunrise/sunset based switching (location)
- Integrated with existing theme DataStore

---

## 🚀 Recommended Implementation Order

```
Phase 1 (Week 1) – MVP
  └── feature/p1-bottom-navigation-bar      ← start here
  └── feature/p1-journal-detail-screen
  └── feature/p1-notifications-system
  └── feature/p1-calendar-view-streaks
  └── feature/p1-data-backup-export
  └── feature/p1-onboarding-flow

Phase 2 (Week 2) – Polish
  └── feature/p2-milestone-celebration-screen
  └── feature/p2-statistics-charts
  └── feature/p2-reminder-time-picker
  └── feature/p2-goal-templates
  └── feature/p2-search-filters
  └── feature/p2-tags-system
  └── feature/p2-profile-about-me

Phase 3 (Week 3+) – Advanced
  └── feature/p3-*  (in any order)
```

---

## 📋 How to Set Up Branches Locally

Run `setup_branches.sh` at the root of the repository:

```bash
chmod +x setup_branches.sh
./setup_branches.sh
```

This script creates and pushes all 20 feature branches to `origin`.
