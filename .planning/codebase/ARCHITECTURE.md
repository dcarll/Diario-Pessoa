# Architecture

## Pattern
- **Component-Based**: Single-page application (SPA) architecture using React.
- **State Management**: Local state using React `useState` hooks.
- **View Routing**: Conditional rendering based on `activeTab` state (Tab system).

## Design System
- **Mobile-First**: Designed with a `max-w-md` container to simulate a mobile app layout.
- **Glassmorphism**: Heavy use of backdrop-blur, transparency, and semi-transparent borders to create a modern "glass" look.

## Components
- **Views**: Divided into functional views (`EventsView`, `TasksView`, `NotesView`, `CalendarView`, `ProfileView`).
- **Modals**: Overlay components using `AnimatePresence` for smooth transitions.
- **Shared Components**: `NavButton` for navigation.
