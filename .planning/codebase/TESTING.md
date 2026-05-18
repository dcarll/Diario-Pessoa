# Testing

## Current State
- **Manual Testing**: Primary method of verification.
- **Unit/Integration Tests**: None explicitly defined in the current codebase (no `vitest` or `jest` dependencies in `package.json`).

## Verification Plan
- **UI Consistency**: Verify that the glassmorphism effects render correctly across different views.
- **Navigation**: Ensure the `activeTab` updates correctly and switches views as expected.
- **Modal Interaction**: Confirm the "Add" modal opens, displays context-sensitive titles, and closes on "Cancel" or "Save".
