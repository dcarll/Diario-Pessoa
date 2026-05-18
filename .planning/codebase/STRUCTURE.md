# Structure

## Directory Layout
- `.planning/`: GSD workflow and codebase documentation.
- `src/`: Main source code.
  - `App.tsx`: Central application hub, containing the main layout and all view components.
  - `data.ts`: Mock data for development and demonstration.
  - `types.ts`: Application-wide TypeScript interfaces and enums.
  - `index.css`: Global styles and Tailwind configuration.
  - `main.tsx`: React entry point.
- `public/`: Static assets (if any).
- Root: Configuration files (`vite.config.ts`, `tsconfig.json`, `package.json`, etc.).

## File Responsibilities
- `App.tsx`: Manages navigation state, renders headers, navigation bars, and switches between feature views.
- `types.ts`: Defines `Tab`, `Task`, `Event`, and `Note` structures.
- `data.ts`: Exports `MOCK_TASKS`, `MOCK_EVENTS`, `MOCK_NOTES`.
