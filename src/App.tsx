import { useState, ReactNode } from 'react';
import { 
  Search, 
  Menu, 
  Plus, 
  Calendar as CalendarIcon, 
  CheckSquare, 
  FileText, 
  ArrowLeft,
  Settings,
  Bell,
  Clock,
  ChevronRight,
  Star
} from 'lucide-react';
import { motion, AnimatePresence } from 'motion/react';
import { Tab, Task, Event, Note } from './types';
import { MOCK_TASKS, MOCK_EVENTS, MOCK_NOTES } from './data';

const AVATAR_URL = "https://lh3.googleusercontent.com/aida-public/AB6AXuDHVFd_PcEjEassXJ_iEi45_HVQ1MyYlj6gEuH1kW4_pRTDnWq9aMzfWkGG5FxNZAUJH-9g1T98GNDhgv0SvG78MWGRnBiDvyI2d6YkHm8SN7fyg1vxbITzo5qgE4M6pvmD_IzjikjUJoHA3Tl4xPNmV3BqPYHRcQi2YhhF57xlqjesYrqw1nXJ4mdxenArPFiY84nVp_QB47QjMkIlVhBu7Im7Rokg0D_iNsdwRw14Lwo61tgLJls8G8ogQHGyZJXiBaWepcDnv-85";

export default function App() {
  const [activeTab, setActiveTab] = useState<Tab>(Tab.EVENTS);
  const [showAddModal, setShowAddModal] = useState(false);
  const [tasks] = useState<Task[]>(MOCK_TASKS);
  const [events] = useState<Event[]>(MOCK_EVENTS);
  const [notes] = useState<Note[]>(MOCK_NOTES);

  const renderContent = () => {
    switch (activeTab) {
      case Tab.EVENTS:
        return <EventsView events={events} />;
      case Tab.TASKS:
        return <TasksView tasks={tasks} />;
      case Tab.CALENDAR:
        return <CalendarView />;
      case Tab.NOTES:
        return <NotesView notes={notes} />;
      case Tab.PROFILE:
        return <ProfileView />;
      default:
        return null;
    }
  };

  return (
    <div className="flex justify-center min-h-screen">
      <div className="w-full max-w-md relative flex flex-col pb-24 overflow-hidden">
        {/* Top bar with glass search */}
        <header className="flex justify-between items-center w-full px-5 py-4 z-50 sticky top-0 bg-transparent">
          <div className="flex-1 mr-4">
            <div className="glass rounded-full flex items-center px-4 py-2 ring-1 ring-white/20">
              <Search className="w-5 h-5 text-[#494551] mr-2" />
              <input 
                className="bg-transparent border-none outline-none w-full text-sm font-sans text-[#1d1b20] placeholder-[#494551]/70 focus:ring-0 p-0" 
                placeholder="Pesquisar..." 
                type="text"
              />
            </div>
          </div>
          <div className="flex items-center gap-3">
            <button onClick={() => setActiveTab(Tab.PROFILE)} className="transition-transform active:scale-95">
              <img 
                src={AVATAR_URL} 
                className="w-9 h-9 rounded-full border-2 border-white/40 object-cover shadow-sm" 
                alt="Profile"
              />
            </button>
            <button className="text-[#1d1b20]">
              <Menu className="w-6 h-6" />
            </button>
          </div>
        </header>

        {/* Main Section */}
        <main className="flex-1 px-5 mt-2">
          {renderContent()}
        </main>

        {/* Floating Action Button */}
        <button 
          onClick={() => setShowAddModal(true)}
          className="fixed bottom-28 right-6 w-14 h-14 bg-[#4f378a] text-white rounded-full flex items-center justify-center shadow-2xl hover:scale-105 active:scale-90 transition-transform z-50"
        >
          <Plus className="w-8 h-8" />
        </button>

        {/* Bottom Navigation */}
        <nav className="fixed bottom-0 left-0 w-full z-50 flex justify-around items-center px-4 py-4 backdrop-blur-3xl border-t border-white/20 bg-white/10 rounded-t-3xl max-w-md mx-auto right-0">
          <NavButton icon={<Bell />} label="Eventos" active={activeTab === Tab.EVENTS} onClick={() => setActiveTab(Tab.EVENTS)} />
          <NavButton icon={<CheckSquare />} label="Tarefas" active={activeTab === Tab.TASKS} onClick={() => setActiveTab(Tab.TASKS)} />
          <NavButton icon={<CalendarIcon />} label="Calendário" active={activeTab === Tab.CALENDAR} onClick={() => setActiveTab(Tab.CALENDAR)} />
          <NavButton icon={<FileText />} label="Notas" active={activeTab === Tab.NOTES} onClick={() => setActiveTab(Tab.NOTES)} />
        </nav>

        {/* Modals */}
        <AnimatePresence>
          {showAddModal && (
            <AddModal onClose={() => setShowAddModal(false)} activeTab={activeTab} />
          )}
        </AnimatePresence>
      </div>
    </div>
  );
}

function NavButton({ icon, label, active, onClick }: { icon: ReactNode, label: string, active: boolean, onClick: () => void }) {
  return (
    <button 
      onClick={onClick} 
      className={`flex flex-col items-center justify-center transition-all duration-300 ${active ? 'text-[#4f378a] scale-110' : 'text-[#494551]/60'}`}
    >
      <div className={`${active ? 'bg-white/20 p-1 rounded-lg' : ''}`}>
        {icon}
      </div>
      <span className="text-[10px] font-sans font-semibold mt-1">{label}</span>
    </button>
  );
}

// --- Views Implementation ---

function EventsView({ events }: { events: Event[] }) {
  return (
    <motion.div 
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className="space-y-6"
    >
      <div className="flex bg-white/10 rounded-full p-1 backdrop-blur-md border border-white/20 shadow-sm">
        <button className="flex-1 py-1.5 text-center rounded-full bg-white text-[#1d1b20] text-xs font-semibold shadow-sm">Hoje</button>
        <button className="flex-1 py-1.5 text-center rounded-full text-[#494551] text-xs font-semibold hover:bg-white/10 transition-colors">Semana</button>
        <button className="flex-1 py-1.5 text-center rounded-full text-[#494551] text-xs font-semibold hover:bg-white/10 transition-colors">Mês</button>
      </div>

      <section className="space-y-4">
        <h2 className="text-xl font-sans font-bold text-[#1d1b20] px-1">Hoje</h2>
        <div className="space-y-3">
          {events.map((event) => (
            <div key={event.id} className="glass-card flex items-center justify-between group hover:bg-white/30 transition-colors">
              <div className="flex items-center gap-4">
                <div className="flex flex-col items-center justify-center w-12 h-12 bg-white/20 rounded-full border border-white/30">
                  <Clock className="w-5 h-5 text-[#494551]" />
                  <span className="text-[9px] text-[#494551] mt-0.5 font-bold uppercase">{event.type}</span>
                </div>
                <div>
                  <h3 className="text-base font-sans font-bold text-[#1d1b20]">{event.title}</h3>
                  <p className="text-xs text-[#494551] opacity-70">{event.date} • {event.time}</p>
                </div>
              </div>
              <button className="text-[#494551]/60 p-2 rounded-full hover:bg-white/20 transition-colors">
                <Bell className="w-5 h-5" />
              </button>
            </div>
          ))}
        </div>
      </section>

      <section className="space-y-4">
        <h2 className="text-xl font-sans font-bold text-[#1d1b20] px-1">Amanhã</h2>
        <div className="glass-card opacity-60">
          <p className="text-center text-sm py-4 italic">Nenhum evento programado.</p>
        </div>
      </section>
    </motion.div>
  );
}

function TasksView({ tasks }: { tasks: Task[] }) {
  const [activeCategory, setActiveCategory] = useState("Pessoal");
  const categories = ["Pessoal", "Trabalho", "Estudos", "Saúde"];

  return (
    <motion.div 
      initial={{ opacity: 0, x: 20 }}
      animate={{ opacity: 1, x: 0 }}
      className="space-y-6"
    >
      <div className="flex overflow-x-auto no-scrollbar gap-6 py-2 border-b border-white/20">
        {categories.map((cat) => (
          <button 
            key={cat}
            onClick={() => setActiveCategory(cat)}
            className={`text-lg font-sans font-bold whitespace-nowrap pb-1 transition-all ${activeCategory === cat ? 'text-[#4f378a] border-b-2 border-[#4f378a]' : 'text-[#494551]/60'}`}
          >
            {cat}
          </button>
        ))}
      </div>

      <div className="space-y-4">
        {tasks.filter(t => t.category === activeCategory).map((task) => (
          <div key={task.id} className="glass-card relative overflow-hidden flex flex-col gap-2 ring-1 ring-white/10 group">
            <div className={`absolute left-0 top-0 bottom-0 w-1.5 ${task.priority === 'Alta' ? 'bg-rose-400' : task.priority === 'Média' ? 'bg-orange-400' : 'bg-emerald-400'}`}></div>
            <div className="flex justify-between items-start pl-2">
              <div className="flex-1">
                <h3 className={`text-lg font-sans font-bold text-[#1d1b20] ${task.completed ? 'line-through opacity-50' : ''}`}>{task.title}</h3>
                <p className={`text-xs text-[#494551] mt-1 ${task.completed ? 'line-through opacity-50' : ''}`}>{task.description}</p>
              </div>
              <button 
                className={`ml-4 transition-colors ${task.completed ? 'text-[#4f378a]' : 'text-white/40'}`}
              >
                <div className={`w-7 h-7 rounded-lg border-2 flex items-center justify-center ${task.completed ? 'bg-[#4f378a] border-transparent' : 'border-white/40'}`}>
                  {task.completed && <CheckSquare className="w-5 h-5 text-white" />}
                </div>
              </button>
            </div>
            <div className="flex items-center gap-3 mt-1 pl-2">
              <span className={`text-[10px] font-bold px-2 py-0.5 rounded-full text-white uppercase tracking-wider ${task.priority === 'Alta' ? 'bg-rose-400' : task.priority === 'Média' ? 'bg-orange-400' : 'bg-emerald-400'}`}>
                {task.priority}
              </span>
              <span className="text-[10px] text-[#494551]/70 flex items-center gap-1">
                <Clock className="w-3 h-3" />
                {task.date}
              </span>
            </div>
          </div>
        ))}
      </div>
    </motion.div>
  );
}

function NotesView({ notes }: { notes: Note[] }) {
  return (
    <motion.div 
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      className="grid grid-cols-2 gap-4"
    >
      {notes.map((note) => (
        <div key={note.id} className="glass p-5 rounded-2xl flex flex-col gap-3 min-h-[160px] relative">
          <div className="absolute top-2 right-2">
            <Star className="w-4 h-4 text-[#494551]/30" />
          </div>
          <h3 className="text-base font-bold text-[#1d1b20] leading-tight pr-4">{note.title}</h3>
          <p className="text-xs text-[#494551]/80 line-clamp-3">{note.content}</p>
          <div className="mt-auto pt-2 border-t border-white/10 flex items-center justify-between">
            <span className="text-[9px] font-bold uppercase text-[#494551]/60 tracking-tighter">{note.category}</span>
            <div className="w-2.5 h-2.5 rounded-full" style={{ backgroundColor: note.color }}></div>
          </div>
        </div>
      ))}
    </motion.div>
  );
}

function CalendarView() {
  const days = ["Lu", "Mo", "Di", "Ju", "Go", "Fr", "Sa"];
  const dates = Array.from({ length: 31 }, (_, i) => i + 1);

  return (
    <motion.div 
      initial={{ opacity: 0, scale: 0.95 }}
      animate={{ opacity: 1, scale: 1 }}
      className="space-y-6"
    >
      <div className="flex justify-between items-center px-2">
        <button className="p-2 rounded-full hover:bg-white/10"><ArrowLeft className="w-5 h-5" /></button>
        <h2 className="text-xl font-bold">Outubro 2021</h2>
        <button className="p-2 rounded-full hover:bg-white/10"><ChevronRight className="w-5 h-5 rotate-180" /></button>
      </div>

      <div className="grid grid-cols-7 gap-1 text-center">
        {days.map(d => <span key={d} className="text-xs font-bold text-[#494551]/60">{d}</span>)}
        {Array.from({ length: 3 }).map((_, i) => <span key={`empty-${i}`} className="text-sm py-2 opacity-20">29</span>)}
        {dates.map(d => (
          <div key={d} className={`relative py-3 text-sm font-sans font-bold flex items-center justify-center ${d === 26 ? 'bg-[#4f378a] text-white rounded-full shadow-lg' : ''}`}>
            {d}
            {[2, 4, 5, 6, 8, 10, 14, 15, 21, 24].includes(d) && d !== 26 && (
              <div className="absolute bottom-1 w-1 h-1 rounded-full bg-[#4f378a]/40"></div>
            )}
          </div>
        ))}
      </div>

      <div className="glass p-6 rounded-3xl mt-4 space-y-6 ring-1 ring-white/10">
        <div>
          <h4 className="text-[10px] font-bold text-[#494551]/60 uppercase tracking-[0.2em] mb-3">TAREFAS DO DIA</h4>
          <ul className="space-y-3">
            <li className="flex items-center gap-3 text-sm">
              <div className="w-4 h-4 rounded border border-[#494551]/40"></div>
              Comprar café
            </li>
            <li className="flex items-center gap-3 text-sm">
              <div className="w-4 h-4 rounded border border-[#494551]/40"></div>
              Reunião de equipe
            </li>
          </ul>
        </div>
      </div>
    </motion.div>
  );
}

function ProfileView() {
  return (
    <motion.div 
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      className="space-y-6"
    >
      <section className="glass p-6 rounded-3xl flex flex-col items-center text-center">
        <div className="relative w-24 h-24 mb-4">
          <img 
            src={AVATAR_URL} 
            className="w-full h-full rounded-full object-cover border-4 border-white/50 shadow-xl" 
            alt="Profile"
          />
          <button className="absolute bottom-1 right-1 bg-[#4f378a] text-white rounded-full p-1.5 shadow-lg">
            <Plus className="w-3 h-3 rotate-45" />
          </button>
        </div>
        <h2 className="text-2xl font-bold text-[#1d1b20]">Maria Silva</h2>
        <p className="text-sm text-[#494551] mt-1 italic">"Encontrando a beleza no cotidiano."</p>
        <button className="mt-4 glass px-6 py-2 rounded-full text-xs font-bold text-[#4f378a] hover:bg-white/40 transition-colors">
          Editar Perfil
        </button>
      </section>

      <div className="grid grid-cols-3 gap-3">
        <div className="glass p-4 rounded-2xl flex flex-col items-center text-center">
          <Bell className="w-6 h-6 text-[#4f378a] mb-2" />
          <span className="text-xl font-bold">142</span>
          <span className="text-[9px] font-bold text-[#494551]/60 uppercase">Dias Ativos</span>
        </div>
        <div className="glass p-4 rounded-2xl flex flex-col items-center text-center">
          <FileText className="w-6 h-6 text-[#4f378a] mb-2" />
          <span className="text-xl font-bold">305</span>
          <span className="text-[9px] font-bold text-[#494551]/60 uppercase">Notas</span>
        </div>
        <div className="glass p-4 rounded-2xl flex flex-col items-center text-center">
          <CheckSquare className="w-6 h-6 text-[#4f378a] mb-2" />
          <span className="text-xl font-bold">12</span>
          <span className="text-[9px] font-bold text-[#494551]/60 uppercase">Metas</span>
        </div>
      </div>

      <section className="glass rounded-3xl overflow-hidden divide-y divide-white/10">
        <div className="p-4 flex items-center justify-between">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-full bg-white/20 flex items-center justify-center text-[#4f378a]"><Bell className="w-5 h-5" /></div>
            <span className="text-sm font-bold">Notificações</span>
          </div>
          <div className="w-10 h-5 bg-[#4f378a] rounded-full relative"><div className="absolute right-1 top-1 w-3 h-3 bg-white rounded-full"></div></div>
        </div>
        <div className="p-4 flex items-center justify-between group">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-full bg-white/20 flex items-center justify-center text-[#4f378a]"><Settings className="w-5 h-5" /></div>
            <span className="text-sm font-bold">Idioma</span>
          </div>
          <div className="flex items-center gap-1 text-[#494551]/60">
            <span className="text-xs">Português</span>
            <ChevronRight className="w-4 h-4" />
          </div>
        </div>
      </section>
    </motion.div>
  );
}

function AddModal({ onClose, activeTab }: { onClose: () => void, activeTab: Tab }) {
  return (
    <motion.div 
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      exit={{ opacity: 0 }}
      className="fixed inset-0 z-[100] flex items-center justify-center p-6 bg-black/30 backdrop-blur-md"
      onClick={onClose}
    >
      <motion.div 
        initial={{ scale: 0.9, y: 20 }}
        animate={{ scale: 1, y: 0 }}
        exit={{ scale: 0.9, y: 20 }}
        className="w-full bg-white/40 backdrop-blur-3xl border border-white/50 shadow-2xl rounded-[32px] p-8 space-y-6"
        onClick={e => e.stopPropagation()}
      >
        <div className="flex items-center justify-between">
          <h2 className="text-2xl font-sans font-extrabold text-[#1d1b20]">Nova {activeTab === Tab.NOTES ? 'Nota' : activeTab === Tab.TASKS ? 'Tarefa' : 'Evento'}</h2>
          <button className="p-2 border border-white/20 rounded-full hover:bg-white/20 transition-colors">
            <Star className="w-5 h-5" />
          </button>
        </div>

        <input 
          className="w-full bg-white/30 border border-white/40 rounded-2xl px-5 py-4 text-lg font-bold placeholder-[#494551]/60 focus:bg-white/50 ring-0 outline-none transition-all"
          placeholder="Título..."
        />

        <textarea 
          className="w-full bg-white/30 border border-white/40 rounded-2xl px-5 py-4 text-base placeholder-[#494551]/60 focus:bg-white/50 ring-0 outline-none transition-all h-32 resize-none"
          placeholder="Comece a escrever..."
        />

        <div className="flex gap-3 pt-4">
          <button onClick={onClose} className="flex-1 py-4 text-sm font-bold text-[#494551] hover:bg-white/20 rounded-2xl transition-all">Cancelar</button>
          <button onClick={onClose} className="flex-1 bg-[#4f378a] py-4 text-sm font-bold text-white rounded-2xl shadow-xl hover:scale-105 active:scale-95 transition-all">Salvar</button>
        </div>
      </motion.div>
    </motion.div>
  );
}
