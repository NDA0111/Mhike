# Secondary Screen Back Button Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a visible full-width Back button at the bottom of every secondary screen while leaving the main screen unchanged.

**Architecture:** Each secondary layout owns one `@+id/buttonBack` as its final control. Its matching Activity binds that view to `finish()`, preserving Android back-stack behavior without new abstractions or dependencies.

**Tech Stack:** Java 11, Android XML layouts, AppCompat Activity.

## Global Constraints

- Modify exactly six secondary layouts and their six matching Activities.
- Do not modify `activity_main.xml` or `MainActivity.java`.
- Use shared resource ID `buttonBack` in each layout.
- Back performs no database write and uses `finish()`.
- Project is not a Git repository; no commit steps.

---

### Task 1: Add Back controls and behavior

**Files:** six secondary layouts and their six matching Activity Java files.

**Interfaces:** Produces `R.id.buttonBack`; consumes Android `Activity.finish()`.

- [ ] Search for `@+id/buttonBack`; expected initial result: zero layout matches.
- [ ] Add final full-width `Button` to each secondary layout with ID `buttonBack`, 52dp minimum height, 8dp top margin, 16dp bottom margin, text `Back`.
- [ ] Keep weighted list content above Back on list/search screens; place Back after final action inside ScrollView child on form/detail screens.
- [ ] Bind `findViewById(R.id.buttonBack).setOnClickListener(v -> finish());` in each matching `onCreate`.
- [ ] Verify exactly six XML declarations and six Java listener bindings; verify no Back changes in main layout/Activity.
- [ ] Run `.\gradlew.bat testDebugUnitTest assembleDebug`; expect `BUILD SUCCESSFUL`.
- [ ] Install APK on emulator, open secondary screen, tap Back, verify previous screen returns without crash or data write.

## Plan Self-Review

All six secondary layouts and Activities covered. Main explicitly excluded. Shared ID/listener consistent. No placeholders or unrelated refactoring.
