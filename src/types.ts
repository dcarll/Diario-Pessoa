export enum Tab {
  EVENTS = 'EVENTS',
  TASKS = 'TASKS',
  CALENDAR = 'CALENDAR',
  NOTES = 'NOTES',
  PROFILE = 'PROFILE'
}

export type Priority = 'Alta' | 'Média' | 'Baixa';

export interface Task {
  id: string;
  title: string;
  description: string;
  completed: boolean;
  priority: Priority;
  date: string;
  category: string;
}

export interface Event {
  id: string;
  title: string;
  time: string;
  date: string;
  type: 'None' | 'Diária' | 'Semanal' | 'Mensal';
}

export interface Note {
  id: string;
  title: string;
  content: string;
  date: string;
  color: string;
  category: string;
  favorite?: boolean;
}
