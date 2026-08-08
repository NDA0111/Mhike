# Remove Elevation Gain Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** Remove Elevation gain from UI, code, SQLite schema and report content without losing existing hike or observation data.

**Architecture:** Simplify the Hike model and form contract. Upgrade SQLite from version 1 to 2 using a transactional table-copy migration that retains every remaining hike column and preserves observation foreign keys.

**Tech Stack:** Java, Android XML, SQLiteOpenHelper, JUnit, Gradle.

## Global Constraints
- Work inside `MHikeNative` plus report generator files in parent Coursework folder.
- Preserve existing hikes and observations.
- Keep Estimated duration.
- No Elevation references after completion.

### Task 1: Remove field and migrate
- [ ] Record Elevation references with Grep.
- [ ] Remove UI control, model property/constructor/getter, form binding/validation, confirmation/detail text and DB mappings.
- [ ] Set database version 2 and migrate hikes with a replacement table and copied remaining columns inside a transaction.
- [ ] Remove unused non-negative integer validation/test.
- [ ] Update README and report generator text.
- [ ] Run `testDebugUnitTest assembleDebug lintDebug`.
- [ ] Install over existing app and verify old hike/observation remain while form/detail omit Elevation.
