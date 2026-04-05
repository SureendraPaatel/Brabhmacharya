#!/usr/bin/env bash
# setup_branches.sh
# Creates and pushes all 20 priority-wise feature branches to origin.
# Run this script once from the root of the repository.

set -e

BASE=$(git rev-parse HEAD)
REMOTE="origin"

echo "🌿 Creating and pushing priority-wise feature branches..."
echo "   Base commit: $BASE"
echo ""

create_branch() {
  local name=$1
  local priority=$2
  local description=$3

  if git show-ref --verify --quiet "refs/heads/$name"; then
    echo "  ⚠️  Branch '$name' already exists locally – skipping create"
  else
    git branch "$name"
    echo "  ✅ Created: $name"
  fi

  git push "$REMOTE" "$name" 2>&1 | tail -1
  echo "  🚀 Pushed:  $name  ($priority – $description)"
  echo ""
}

echo "━━━ 🔴 PRIORITY 1 – MUST HAVE ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
create_branch "feature/p1-bottom-navigation-bar"   "P1" "Bottom Navigation Bar (15 min)"
create_branch "feature/p1-journal-detail-screen"   "P1" "Journal Detail Screen (30 min)"
create_branch "feature/p1-calendar-view-streaks"   "P1" "Calendar View for Streaks (45 min)"
create_branch "feature/p1-notifications-system"    "P1" "Notifications System (30 min)"
create_branch "feature/p1-data-backup-export"      "P1" "Data Backup / Export (45 min)"
create_branch "feature/p1-onboarding-flow"         "P1" "Onboarding Flow (45 min)"

echo "━━━ 🟡 PRIORITY 2 – SHOULD HAVE ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
create_branch "feature/p2-milestone-celebration-screen" "P2" "Milestone Celebration Screen (30 min)"
create_branch "feature/p2-goal-templates"               "P2" "Goal Templates (20 min)"
create_branch "feature/p2-reminder-time-picker"         "P2" "Reminder Time Picker (15 min)"
create_branch "feature/p2-profile-about-me"             "P2" "Profile / About Me (30 min)"
create_branch "feature/p2-statistics-charts"            "P2" "Statistics Charts (60 min)"
create_branch "feature/p2-search-filters"               "P2" "Search Filters (30 min)"
create_branch "feature/p2-tags-system"                  "P2" "Tags System for Journals (30 min)"

echo "━━━ 🟢 PRIORITY 3 – NICE TO HAVE ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
create_branch "feature/p3-home-screen-widgets"    "P3" "Home Screen Widgets (90 min)"
create_branch "feature/p3-motivational-quotes"    "P3" "Motivational Quotes (20 min)"
create_branch "feature/p3-progress-photos"        "P3" "Progress Photos (45 min)"
create_branch "feature/p3-habit-stacking"         "P3" "Habit Stacking (60 min)"
create_branch "feature/p3-community-features"     "P3" "Community Features (3+ hrs)"
create_branch "feature/p3-export-reports"         "P3" "Export Reports / PDF (60 min)"
create_branch "feature/p3-dark-mode-scheduling"   "P3" "Dark Mode Scheduling (20 min)"

echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "✅ Done! All 20 feature branches created and pushed to $REMOTE."
echo ""
echo "Start with the P1 branches (highest priority):"
echo "  git checkout feature/p1-bottom-navigation-bar"
