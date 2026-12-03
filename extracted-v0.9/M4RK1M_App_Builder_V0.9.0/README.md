# M4RK1M App Builder V0.9.0 — Real Output Foundation

## What changed in this source update

- Carries forward the V0.8.7 editor, screen/section structure, local image handling, and template-specific preview renderers.
- Adds project-persisted `templatePreviewValues` for editable values displayed in the template Live Preview.
- Tapping a supported Live Preview metric or content row opens a value editor; saving updates the rendered preview immediately.
- Saves these values with the project when Save customization is used, and restores them when the project is reopened.
- Wires editable preview values for key Business Manager, Inventory Manager, Expense Tracker, and Business Card fields.
- Updates Android version metadata to 0.9.0 (versionCode 20).

## Scope and limitations

This is a foundation milestone, not V1.0. It does not yet implement a standalone APK generator/exporter, and it does not make every template a fully operational business application with database-backed transactions. The current Live Preview value editor stores display values in the local project; it is not a replacement for full inventory, sales, or accounting workflows.

## Verification

- ZIP integrity and Java delimiter-balance checks should be performed on the final archive.
- Android Gradle compilation and on-device behavior have **not** been verified in this environment because Gradle/Android SDK are not installed here. Run the repository GitHub Actions workflow before installing the APK.
