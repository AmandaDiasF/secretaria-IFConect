# IF Conect — Backend de Documentos Acadêmicos (Secretaria)

API em Spring Boot 4 / Java 21 para emissão de documentos acadêmicos e atendimento da secretaria.
Não tem login nem cadastro de usuários próprios: valida o token do **ifsistem-auth** (SSO do IFSISTEM).

## Como funciona

- **Imediatos** (Declaração de Matrícula, Duração e Integralização, Atestado de Frequência, Comprovante de
  Matrícula, Comprovante de Situação, Histórico para Simples Conferência): saem prontos, com código de autenticação.
- **Manuais** (Declaração para Estágio 2 d.u., Ementa 4, Histórico Final 5, Certificado/Diploma Digital 10):
  `AGUARDANDO_VALIDACAO → EM_ANALISE → FINALIZADA`, com o desvio `CORRECAO_SOLICITADA`.
- Os dados do documento vêm do **registro acadêmico** cadastrado pela secretaria (ligado ao CPF do login).
  O aluno nunca digita matrícula, curso ou notas.
- A validação pública (`/public/validar/{codigo}`) mostra só nome e matrícula mascarados e limita 10 tentativas/min por IP.

## Rodar local (sem Postgres e sem o auth)

```powershell
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

O perfil `dev` usa H2 em memória, cadastra 2 alunos de teste (CPFs `11111111111` e `33333333333`) e habilita
`POST /dev/token` para gerar tokens de teste. **Nunca use o perfil `dev` na Render.**

```powershell
# token de aluno e de secretaria
$aluno = (Invoke-RestMethod -Method Post http://localhost:8080/dev/token -ContentType 'application/json' `
  -Body '{"cpf":"11111111111","nome":"Mariana Souza Mendes","perfil":"ALUNO"}').access_token
$sec = (Invoke-RestMethod -Method Post http://localhost:8080/dev/token -ContentType 'application/json' `
  -Body '{"cpf":"22222222222","nome":"Secretaria Campus","perfil":"SERVIDOR"}').access_token

# pedir um documento imediato e ver o resultado
Invoke-RestMethod -Method Post http://localhost:8080/solicitacoes -Headers @{Authorization="Bearer $aluno"} `
  -ContentType 'application/json' -Body '{"tipo":"DECLARACAO_MATRICULA","finalidade":"USO_PESSOAL"}'
Invoke-RestMethod http://localhost:8080/solicitacoes/minhas -Headers @{Authorization="Bearer $aluno"}
```

Testes: `.\mvnw.cmd test`

## Endpoints

| Quem | Endpoint |
|---|---|
| Público | `GET /health`, `GET /public/validar/{codigo}` |
| Logado | `GET /me`, `GET /tipos-documento`, `GET /solicitacoes/minhas`, `GET /solicitacoes/{protocolo}`, `GET /solicitacoes/{protocolo}/documento`, `GET /notificacoes`, `PATCH /notificacoes/ler-todas` |
| ALUNO | `POST /solicitacoes` `{tipo, finalidade, observacoes}` |
| SERVIDOR / ADMINISTRADOR | `GET /atendimento/fila?status=PENDENTES\|TODOS\|<STATUS>&page=0&size=20`, `POST /atendimento/{protocolo}/iniciar-analise`, `/pedir-correcao` `{motivo}`, `/emitir`, `GET /atendimento/indicadores`, `GET\|PUT /atendimento/registros-academicos/{cpf}` |

Erros: `{"status": 422, "erro": "mensagem"}` (mesmo formato do auth).

## Produção (Render + Supabase)

Variáveis de ambiente (nunca commitar valores):

| Variável | Valor |
|---|---|
| `DB_URL` | `jdbc:postgresql://<host-do-session-pooler>:5432/postgres?sslmode=require` |
| `DB_USERNAME` | `postgres.<ref-do-projeto>` |
| `DB_PASSWORD` | senha do banco |
| `DB_SCHEMA` | `documentos` (padrão). Crie antes: `create schema if not exists documentos;` |
| `AUTH_URL` | `https://ifsistem-auth.onrender.com` (padrão) |
| `CORS_ORIGINS` | URL do front na Vercel (sem barra final), separadas por vírgula |
| `VALIDACAO_URL_BASE` | URL do front que abre a validação, ex.: `https://SEU-FRONT.vercel.app/` |

- Deploy na Render por **Docker** (há `Dockerfile`). Health check: `/health`.
- Cron (cron-job.org): `GET https://SEU-BACKEND.onrender.com/health` com `*/5 7-18 * * 1-5`.
- Pool do Hikari: 4 conexões (limite do Supabase: 15 por projeto).

## Pedido de cadastro no auth (enviar à coordenação)

```
auth.clientes[N].client-id=documentos
auth.clientes[N].redirect-uris=<URL_FRONT>/callback.html,http://localhost:<PORTA>/callback.html
auth.clientes[N].post-logout-redirect-uris=<URL_FRONT>/,http://localhost:<PORTA>/
```

## Limitações conhecidas (MVP)

- Documentos acadêmicos só para ALUNO (egresso = aluno com situação CONCLUIDO). Troca de perfil não existe.
- Os dados do aluno vêm do registro acadêmico cadastrado pela secretaria (`PUT /atendimento/registros-academicos/{cpf}`).
  Quando o auth expuser matrícula/curso no token ou em `/me`, dá para trocar essa fonte.
- A lista de disciplinas do histórico é lida do registro no momento da consulta; os dados de identificação
  (nome, matrícula, curso, período) ficam congelados na emissão.
- O PDF/QR Code é montado pelo front a partir de `GET /solicitacoes/{protocolo}/documento`.
- Prazos contam dias úteis (seg–sex), sem feriados. Notificações apenas dentro do sistema (sem e-mail ainda).
- Limite de tentativas da validação pública é por instância (em memória).
