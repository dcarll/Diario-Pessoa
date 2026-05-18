# Requisitos: Diário Pessoal (Android Studio + Java)

## Requisitos Funcionais (RF)

### RF01: Calendário (Principal)
- Visualização mensal com destaque para a data atual.
- Indicadores visuais de tarefas e eventos no dia selecionado.
- Navegação fluida entre meses.

### RF02: Gestão de Tarefas (Tasks)
- CRUD completo (Criar, Ler, Atualizar, Excluir).
- Campos: Título, Descrição, Categoria (Pessoal, Trabalho, Estudos, Saúde), Prioridade (Baixa, Média, Alta), Data/Hora, Lembrete, Status (Concluído).
- Filtro por categoria e status.

### RF03: Gestão de Eventos (Events)
- CRUD completo.
- Campos: Título, Descrição, Categoria, Data/Hora, Lembrete, Repetição (Nenhuma, Diária, Semanal, Mensal).

### RF04: Gestão de Anotações (Notes)
- CRUD completo.
- Campos: Título, Conteúdo, Categoria (Ideias, Importante, etc), Cor de destaque, Favorito.
- Notas favoritas devem aparecer no topo da lista.

### RF05: Pesquisa Global
- Barra de pesquisa persistente no topo para busca em tempo real em tarefas, eventos e notas.

### RF06: Notificações e Lembretes
- Alertas configuráveis (no horário, 5min antes, 15min antes, 1h antes).
- Uso de AlarmManager para agendamento offline.

### RF07: Backup
- Exportação e importação de dados em formato JSON ou SQLite.

---

## Requisitos Não Funcionais (RNF)

### RNF01: Design & Estética
- Estilo **Glassmorphism**: Uso de transparências, blur (quando possível via overlays), e gradientes (`#8748FF` a `#55D9D7`).
- Bordas arredondadas e sombras suaves em todos os cards.

### RNF02: Performance
- Carregamento assíncrono do SQLite para evitar travamentos na UI.
- Animações suaves (fade, scale, slide) em transições de fragments.

### RNF03: Arquitetura
- Padrão **Single Activity + Fragments** para navegação otimizada.
- Organização de pacotes: `fragments`, `adapters`, `database`, `services`, `utils`.

### RNF04: Compatibilidade
- Suporte a celulares e tablets com diferentes resoluções.
- Suporte a Tema Escuro e Claro.
