# Conventions

## Coding Standards
- **TypeScript**: Strict typing for data structures (`types.ts`).
- **Functional Components**: All React components are functional, using hooks.
- **Naming**: 
  - PascalCase for components (`EventsView`, `AddModal`).
  - camelCase for functions and variables.
  - UPPER_CASE for constants (`MOCK_TASKS`).

## Styling
- **Utility-First**: Tailwind CSS used for layout and spacing.
- **Glassmorphism Classes**: Use of custom classes like `glass` and `glass-card` (defined in `index.css`).
- **Consistent Colors**: Specific hex codes used for brand identity (e.g., `#4f378a` for primary purple).

## UI/UX
- **Interactive Feedback**: Hover and active states (e.g., `active:scale-95`).
- **Animations**: Framer Motion used for page transitions and modal visibility.
