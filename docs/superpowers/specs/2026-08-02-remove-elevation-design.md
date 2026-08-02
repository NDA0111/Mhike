# Remove Elevation Gain Design

## Goal
Remove Elevation gain completely from the native M-Hike project and generated report content.

## Changes
- Remove `inputElevation` from `activity_hike_form.xml`.
- Remove elevation state, validation, model constructor arguments, confirmation and detail text.
- Remove `elevationGainM` from `Hike`.
- Remove `elevation_gain_m` from SQLite schema and ContentValues/cursor mapping.
- Increase database version to 2 and migrate safely by creating a replacement hikes table, copying all remaining columns, replacing the old table and recreating the observation index while foreign keys are temporarily disabled.
- Remove now-unused `parseNonNegativeInt` and its tests.
- Update README and report generator text so elevation is not claimed.

## Verification
Run unit tests, assemble debug APK, install on emulator, verify form no longer shows Elevation gain, and verify existing hike/observation data survives version-2 migration.
