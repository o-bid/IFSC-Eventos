# IFSC-EVENTOS — plataforma de eventos acadêmicos

Monorepo de demonstração com:
- **API:** Java 21 + Spring Boot 3.5, Spring Security, JPA, validação Bean Validation e MySQL.
- **Administração:** Angular 20, interface responsiva para servidores/profissionais gerenciarem notícias, cursos, eventos e palestras.
- **Aluno:** aplicativo Android nativo em Kotlin, com catálogo, inscrições, tarefas e ranking.
- **Infra:** Docker Compose, MySQL com healthcheck, dados fake via `data.sql` e testes automatizados da API.

> Projeto demonstrativo. Antes de produção, revise credenciais, CORS, autenticação, LGPD, observabilidade, migrações e políticas de autorização.

## Subir a API e o banco

Requisitos: Docker Desktop + Docker Compose v2.

```bash
docker compose up --build -d
docker compose ps
docker compose logs -f api
```

- API: http://localhost:8080/api
- Health: http://localhost:8080/actuator/health
- MySQL no host: `localhost:3307`
- Banco: `ifsc_eventos`
- Usuário de desenvolvimento: `ifsc`
- Senha de desenvolvimento: `ifsc_dev_123`
- Admin de demonstração: `admin@ifsc.local` / `Admin123!`

As credenciais acima são **somente para ambiente local**. O compose define `SPRING_PROFILES_ACTIVE=docker`.

## Administração Angular

Requisitos: Node.js 20.19+ ou 22.12+, npm.

```bash
cd frontend
npm install
npm start
```

Abra http://localhost:4200. A interface consome a API em `http://localhost:8080/api`. O painel usa um fluxo de login demonstrativo para facilitar a avaliação local; não use esse fluxo em produção sem integrar a autenticação real.

## Aplicativo Android Kotlin


Abra a pasta `android` no Android Studio (JDK 17/21 e Android SDK instalados), sincronize o Gradle e execute o app em emulador. O endereço padrão é `http://10.0.2.2:8080/api` para o emulador Android. Em aparelho físico, informe o IP local do computador na configuração Gradle `IFSC_API_BASE_URL`, por exemplo `-PIFSC_API_BASE_URL=http://192.168.0.10:8080/api`. O celular e o computador devem estar na mesma rede e a porta 8080 deve estar acessível.
 
Abra a pasta `android` no Android Studio (JDK 17/21 e Android SDK instalados), sincronize o Gradle e execute o app em emulador. O app usa `http://10.0.2.2:8080/api` para acessar a API a partir do emulador Android. Em aparelho físico, altere `BASE_URL` em `ApiClient.kt` para o IP local do computador e permita acesso na rede.


## Testes

API (requer Java 21 e Maven ou wrapper disponível):

```bash
cd backend
mvn test
```

Frontend:

```bash
cd frontend
npm install
npm test -- --watch=false
```

Checagem rápida do serviço depois de subir:

```bash
curl http://localhost:8080/actuator/health
curl http://localhost:8080/api/public/courses
curl http://localhost:8080/api/public/events
```

## Regras de negócio incluídas

- Catálogo público de cursos, eventos, palestras e notícias.
- Cadastro de aluno e inscrição em atividade.
- Lista de tarefas do aluno, conclusão e pontuação.
- Ranking por quantidade de cursos concluídos (não apenas tarefas concluídas).
- CRUD de conteúdo administrativo.
- Validações de campos, duplicidade de e-mail e inscrição duplicada.
- Dados de demonstração com cursos, eventos, palestras, notícias e alunos.


## Segurança, inscrições e certificados
Consulte [`docs/SEGURANCA-INSCRICOES-CERTIFICADOS.md`](docs/SEGURANCA-INSCRICOES-CERTIFICADOS.md) para configurar JWT, perfis, controle de vagas, check-in por QR Code e certificados PDF. Configure `.env` localmente antes de iniciar os containers.

## Atualização visual do Android

O app Android foi atualizado com uma interface em tons de verde, cartões arredondados, ações rápidas, hierarquia visual mais clara, estados de carregamento/erro e cartões de atividades com categoria, descrição, local e carga horária. A implementação mantém Android Views/Kotlin e não adiciona dependências de UI, preservando a configuração Gradle existente.

Para abrir: importe a pasta `android` no Android Studio e aguarde a sincronização do Gradle. A compilação não pôde ser validada neste ambiente porque o wrapper precisa baixar o Gradle e a conexão externa não estava disponível. Antes de executar em um celular físico, confira o endereço `BASE_URL` em `android/app/src/main/java/br/edu/ifsc/eventos/ApiClient.kt` e use o IPv4 atual do computador na rede Wi-Fi.

## Melhorias implementadas

- **Ciclo de vida/publicação:** a API valida datas de início e término, capacidade e impede publicar atividades já encerradas. A inscrição verifica publicação, vagas e duplicidade.

- **QR Code no Android:** a ação “Ler QR Code / Check-in” agora apresenta login por e-mail e senha usando `POST /api/auth/login`; somente perfis `ADMIN` e `ORGANIZER` podem abrir o scanner. O token JWT é armazenado criptografado com AndroidX Security/Android Keystore, reutilizado entre sessões e apagado se o servidor responder 401/403. O check-in continua validado pelo backend em `POST /api/check-in/{token}`.

- **QR Code no Android:** ação “Ler QR Code / Check-in” usa a câmera e envia o token ao endpoint protegido `POST /api/check-in/{token}`. É necessário informar um JWT de usuário com perfil `ADMIN` ou `ORGANIZER`.

- **Validação pública de certificados:** `GET /api/public/certificates/{codigo}` retorna validade, titular, atividade, carga horária e motivo. O código corresponde ao ID da inscrição/certificado; só é válido após check-in confirmado.
- **Dashboard e exportação:** `GET /api/admin/dashboard` fornece indicadores reais; `GET /api/admin/dashboard/export.csv` exporta inscrições, presença e elegibilidade de certificado em CSV compatível com Excel. Na interface administrativa, use “Indicadores reais” e “Exportar CSV / Excel”.
- **Notificações e lembretes:** `GET /api/notifications` lista notificações do estudante autenticado e `PATCH /api/notifications/{id}/read` marca como lida. Uma tarefa agendada verifica de hora em hora inscrições em eventos que começam em aproximadamente 24 horas e cria lembretes no app.


### Configurar acesso do organizador no Android

1. Inicie o backend e confirme que `/actuator/health` está saudável.
2. Entre no aplicativo e toque em “Ler QR Code / Check-in”.
3. Informe e-mail e senha de uma conta com perfil `ADMIN` ou `ORGANIZER`.
4. O backend devolve o JWT; o aplicativo verifica o perfil antes de permitir o scanner.
5. Para sair, abra novamente a área de check-in e use “Sair da conta”.

Novos usuários registrados recebem o perfil `STUDENT`. Para promover uma conta autorizada em ambiente local, execute manualmente a instrução em `backend/src/main/resources/db/manual/promote-user-role.sql`, substituindo o e-mail pelo usuário correto. Nunca exponha essa operação por uma rota pública. A senha não é armazenada no aplicativo.


### Configurar token no painel web

Depois de obter um JWT pela API de autenticação, defina-o no armazenamento do navegador antes de abrir as funções administrativas:

```js
localStorage.setItem('ifsc_jwt', 'COLE_SEU_JWT_AQUI');
```


Remova-o ao terminar a sessão com `localStorage.removeItem('ifsc_jwt')`. Não compartilhe o token. No Android, utilize o login de organizador descrito acima; não é necessário copiar ou colar o JWT manualmente.

Remova-o ao terminar a sessão com `localStorage.removeItem('ifsc_jwt')`. Não compartilhe o token. Para o Android, informe o JWT de organizador quando tocar em “Ler QR Code / Check-in”.


### Rotas novas

- `GET /api/public/certificates/{codigo}` — validação pública.
- `GET /api/admin/dashboard` — métricas (ADMIN/ORGANIZER).
- `GET /api/admin/dashboard/export.csv` — relatório CSV (ADMIN/ORGANIZER).
- `GET /api/notifications` — notificações do estudante autenticado.
- `PATCH /api/notifications/{id}/read` — marcar notificação como lida.

> Observação: o lembrete é uma notificação interna persistida no backend, exibida ao consultar `/api/notifications`; envio push para Android (Firebase Cloud Messaging) não está configurado neste pacote. A compilação automatizada não pôde ser executada neste ambiente porque Maven/Gradle/Node não estão instalados.



## Melhorias Angular para professores e profissionais de TI

- O painel permite alternar entre as visualizações Gestão, Professor e Profissional de TI para adaptar os textos e atalhos da página.
- A visão Professor destaca cursos, capacitações, palestras, ensino, pesquisa e extensão.
- A visão Profissional de TI destaca conteúdos sobre desenvolvimento, software, infraestrutura, redes, dados, segurança da informação e cibersegurança. O filtro por TI pesquisa palavras-chave nos títulos, descrições e locais cadastrados.
- Foram adicionados atalhos de navegação, filtros rápidos, limpeza de filtros e layout responsivo para telas menores.
- A listagem não apresenta mais conteúdos de exemplo silenciosamente quando a API falha; agora o erro é mostrado pela interface para evitar confundir dados fictícios com dados reais.

**Importante:** a alternância de visualização serve para personalizar a interface, não concede nem valida permissões. O backend deve continuar sendo a autoridade para autenticação e autorização. A listagem administrativa exige token válido em `localStorage` sob a chave `ifsc_jwt`; integre o login real antes de disponibilizar a administração em produção.
