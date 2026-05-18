# Concerns

## Architecture
- **Monolithic App.tsx**: The file is quite large (~400 lines) and contains many distinct views. As the app grows, these should be moved to a `components/` or `views/` directory.
- **State management**: All state is currently kept in the root `App` component. For a larger app, a more robust state management solution (Context API or Redux) might be needed.

## Performance
- **Asset Loading**: Avatar images are loaded from external URLs without fallbacks.
- **Animations**: Heavy use of `AnimatePresence` and blurs might impact performance on lower-end mobile devices.

## Technical Debt
- **Mock Data**: Hardcoded data in `data.ts` needs to be replaced with a real persistence layer (e.g., LocalStorage, Firebase, or a dedicated backend).
- **Incomplete Features**: The "Add" modal is currently a UI shell and doesn't actually save data to the state.
- **Backend/AI**: `Express` and `@google/genai` are in `package.json` but not actively used in the frontend logic.
