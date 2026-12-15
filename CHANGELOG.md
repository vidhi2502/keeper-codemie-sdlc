# Changelog

## [2026-12-15]
### Added
- KEEP-143: Inline edit/rename task titles from the UI (Edit button or double-click, Enter to save, Esc to cancel).
- KEEP-144: Extended `PATCH /api/tasks/{id}` to support updating `title` (optionally together with `done`).
- KEEP-147: Added Gherkin scenarios and initial automated coverage for rename (unit/API + E2E scaffolding).

### Changed
- KEEP-145: Refactored task update flow in the service layer to support atomic partial updates (title/done) while preserving creation order.

### Fixed
- KEEP-144: Improved PATCH request validation (rejects empty update requests).

# Changelog

## [Unreleased]
### Added
- Added the Keeper task web app and its eight-stage agentic SDLC pipeline.
