import { Task, Event, Note } from './types';

export const MOCK_TASKS: Task[] = [
  {
    id: '1',
    title: 'Comprar café',
    description: 'Descrição completa sobre a necessidade de grãos frescos.',
    completed: true,
    priority: 'Alta',
    date: '26/11/2023, 18:00',
    category: 'Pessoal'
  },
  {
    id: '2',
    title: 'Reunião de equipe',
    description: 'Discutir o progresso do projeto Luminous.',
    completed: false,
    priority: 'Média',
    date: '26/11/2023, 10:00',
    category: 'Trabalho'
  },
  {
    id: '3',
    title: 'Trabalho de equipe',
    description: 'Finalizar os assets para a apresentação.',
    completed: false,
    priority: 'Alta',
    date: '07/10/2023, 18:00',
    category: 'Estudos'
  }
];

export const MOCK_EVENTS: Event[] = [
  {
    id: '1',
    title: 'Almoço com Ana',
    time: '18:00 PM',
    date: 'Oct 26',
    type: 'None'
  },
  {
    id: '2',
    title: 'Eventor semanal',
    time: '18:00 PM',
    date: 'Oct 20',
    type: 'Semanal'
  },
  {
    id: '3',
    title: 'Mensor mensal',
    time: '10:00 PM',
    date: 'Oct 20',
    type: 'Mensal'
  }
];

export const MOCK_NOTES: Note[] = [
  {
    id: '1',
    title: 'Notes de Yellow',
    content: 'Contern ama em que contenta: consectetur ado....',
    date: '27/01/2022, 12:38',
    color: '#FFD700',
    category: 'Pessoal'
  },
  {
    id: '2',
    title: 'Pianoo de prendipos',
    content: 'Content forsa a consento de consectator ado....',
    date: '23/01/2022, 12:45',
    color: '#87CEEB',
    category: 'Estudos'
  },
  {
    id: '3',
    title: 'Notes de Idéias',
    content: 'Content onesco sit amat, consectator e content ama ano...',
    date: '07/01/2022, 12:58',
    color: '#FFB6C1',
    category: 'Ideias'
  }
];
