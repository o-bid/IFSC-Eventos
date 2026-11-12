# IFSC-EVENTOS — autenticação, inscrições, QR Code e certificados

## O que foi acrescentado
- Cadastro/login com JWT e senha armazenada por BCrypt.
- Cadastro público sempre cria perfil `STUDENT`; não é possível escolher papel privilegiado no endpoint público.
- Papéis suportados: `STUDENT`, `PROFESSOR`, `ORGANIZER`, `ADMIN`.
- Regras de autorização no Spring Security e em endpoints de dados pessoais.
- Capacidade por atividade (`capacity`, padrão 100) e verificação transacional com bloqueio pessimista.
- QR Code PNG individual por inscrição; check-in só para `ADMIN`/`ORGANIZER`; presença duplicada é recusada.
- Certificado PDF disponível somente após check-in confirmado.

## Configuração local
1. Copie `.env.example` para `.env`.
2. Gere uma chave forte para `APP_JWT_SECRET` (mínimo 32 bytes). PowerShell:
   ```powershell
   $bytes = New-Object byte[] 48
   [System.Security.Cryptography.RandomNumberGenerator]::Fill($bytes)
   [Convert]::ToBase64String($bytes)
   ```
   Copie o resultado para `.env`; nunca faça commit do `.env`.
3. Rode `docker compose up --build`.
4. Cadastre um estudante:
   ```http
   POST /api/auth/register
   Content-Type: application/json

   {"name":"Estudante Teste","email":"estudante@exemplo.com","password":"SenhaForte123"}
   ```
5. Faça login:
   ```http
   POST /api/auth/login
   {"email":"estudante@exemplo.com","password":"SenhaForte123"}
   ```
   Use `Authorization: Bearer <accessToken>` nas rotas protegidas.
6. Inscrição:
   ```http
   POST /api/enrollments
   Authorization: Bearer <token>
   {"contentId":1}
   ```
7. O aluno autenticado consulta suas inscrições em `GET /api/students/{studentId}/enrollments`, onde `studentId` é o ID do registro de estudante criado no cadastro.
8. QR individual: `GET /api/enrollments/{enrollmentId}/qr` (resposta PNG).
9. Operador autenticado com papel `ADMIN` ou `ORGANIZER` registra presença com `POST /api/check-in/{token}`. O token é o conteúdo codificado no QR; em uma operação real, o leitor deve extrair o valor e enviar ao endpoint.
10. Após presença confirmada, o aluno baixa o certificado em `GET /api/enrollments/{enrollmentId}/certificate`.

## Papéis administrativos
Por segurança, não existe endpoint público para transformar usuários em `ADMIN` ou `ORGANIZER`.
A atribuição inicial de papéis deve ser feita por procedimento administrativo protegido (migration/seed executado fora da API pública) ou ferramenta de administração autenticada. Não altere papel via cadastro público.

## Observações importantes antes de produção
- O código de demonstração ainda precisa de testes de integração completos e revisão de segurança.
- O QR Code contém um token de check-in opaco; mantenha a rota de validação acessível apenas a organizadores/admins.
- O certificado usa código de validação interno baseado no ID. Para validação pública robusta, acrescente endpoint público que confira assinatura/hash e estado do certificado.
- Não exponha dados de entidades JPA diretamente em APIs de produção; prefira DTOs para evitar ciclos e vazamento de campos.
- Revise os demais controladores existentes e proteja qualquer endpoint de escrita que ainda não esteja explicitamente autorizado.
- A associação atual entre a conta e o perfil de estudante usa e-mail; se o e-mail institucional mudar, implemente fluxo de atualização consistente.
