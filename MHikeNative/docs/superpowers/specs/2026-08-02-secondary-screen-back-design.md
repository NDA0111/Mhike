# Secondary Screen Back Button Design

## Goal

Add a visible full-width `Back` button at the bottom of every M-Hike screen except `MainActivity` / `activity_main.xml`.

## Screens

The button is added to:

- `activity_hike_form.xml`
- `activity_hike_list.xml`
- `activity_hike_detail.xml`
- `activity_observation_form.xml`
- `activity_observation_list.xml`
- `activity_search.xml`

`activity_main.xml` remains unchanged.

## Behavior

Each secondary Activity binds `R.id.buttonBack` to `finish()`. This returns to the existing Activity below it in the Android back stack. It performs no database write and discards unsaved form input in the same way as Android system Back.

## Layout

Each `Back` button:

- Is the final control in the screen layout.
- Uses `match_parent` width.
- Uses the same default Material button appearance and minimum height as existing Add/Save buttons.
- Has suitable top/bottom spacing.
- Remains fixed at the bottom on list/search layouts that use weighted `ListView` content.
- Appears after the final action inside scrollable form/detail layouts.

## Error Handling

No special error path is required. `finish()` only closes the current Activity. Existing validation, confirmation, and SQLite behavior remain unchanged.

## Verification

- Build Android debug APK.
- Run existing unit tests.
- Verify every secondary layout contains exactly one `buttonBack`.
- Launch app on emulator and verify Back navigation from at least one form, list, detail, observation, and search path.
