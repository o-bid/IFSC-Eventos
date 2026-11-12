# API rápida

Base URL: `http://localhost:8080/api`

| Método | Rota | Objetivo |
|---|---|---|
| GET | `/public/content` | Todo conteúdo publicado |
| GET | `/public/courses` | Cursos |
| GET | `/public/events` | Eventos |
| GET | `/public/lectures` | Palestras |
| GET | `/public/news` | Notícias |
| GET | `/admin/content` | Conteúdo para administração |
| POST | `/admin/content` | Criar conteúdo |
| PUT | `/admin/content/{id}` | Editar conteúdo |
| DELETE | `/admin/content/{id}` | Excluir conteúdo |
| POST | `/students` | Cadastrar aluno |
| GET | `/students` | Listar alunos |
| GET | `/students/ranking` | Ranking por cursos concluídos |
| POST | `/enrollments` | Inscrever aluno: `{"studentId":1,"contentId":1}` |
| GET | `/students/{id}/enrollments` | Inscrições do aluno |
| PATCH | `/enrollments/{id}/complete` | Marcar atividade como concluída |
| GET | `/students/{id}/tasks` | Tarefas do aluno |
| POST | `/tasks` | Criar tarefa: `{"studentId":1,"title":"Revisar módulo"}` |
| PATCH | `/tasks/{id}/complete` | Concluir tarefa |
| GET | `/students/{id}/summary` | Resumo e pontuação |

Valores aceitos para `type`: `COURSE`, `EVENT`, `LECTURE`, `NEWS`.
