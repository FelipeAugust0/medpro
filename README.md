# MedPro

API REST para cadastro de médicos e pacientes e agendamento de consultas. Projeto de Aplicações Web desenvolvido com Java 25, Spring Boot 4.1, Spring Security, JWT, JPA e Flyway.

## Dados para entrega

- Repositório: https://github.com/FelipeAugust0/medpro
- URL base: https://medpro-api-bejf.onrender.com
- Login de avaliação: `andre.roberto@medpro.com`
- Senha de avaliação: `123456`
- Obtenção do JWT: `POST /login`

A API não tem página inicial: use as rotas com um cliente HTTP, como o Insomnia.
Na instância gratuita, a primeira requisição após inatividade pode demorar; aguarde a inicialização.
Mantenha o serviço e o banco disponíveis até o encerramento da avaliação.

## O que a API oferece

- Cadastro, listagem paginada, detalhamento, atualização e exclusão lógica de médicos e pacientes.
- `POST /login` público. Todas as outras rotas exigem `Authorization: Bearer <token>`; o JWT expira em 2 horas.
- Agendamento com médico escolhido ou seleção aleatória de um médico ativo e disponível. A especialidade pode ser informada quando o médico não é escolhido.
- Clínica aberta de segunda a sábado, das 07:00 às 19:00 (horário de São Paulo). Cada consulta dura 1 hora; o último início possível é 18:00.
- Agendamento com antecedência mínima de 30 minutos. Paciente e médico precisam estar ativos. Um paciente só pode ter uma consulta não cancelada por dia. Horários de um mesmo médico não podem se sobrepor.
- Cancelamento com motivo obrigatório (`PACIENTE_DESISTIU`, `MEDICO_CANCELOU` ou `OUTROS`) e antecedência mínima de 24 horas. A consulta permanece na listagem com `motivoCancelamento` preenchido.
- Erros de regra de negócio: 400 com `{ "mensagem": "..." }`; campos inválidos: 400 com lista de `campo` e `mensagem`; IDs inexistentes: 404; sem token ou token inválido: 401.

## Rodar localmente com Docker

É necessário Docker com Compose. Na raiz do projeto:

```bash
docker compose up --build
```

A API escuta em `http://localhost:8080`. O Compose sobe PostgreSQL e aplica as migrations PostgreSQL. O volume `medpro_data` preserva os dados entre reinicializações. O segredo JWT padrão do Compose é apenas para desenvolvimento; defina `JWT_SECRET` no ambiente antes de compartilhar a instância.

## Rodar localmente sem Docker

É necessário Java 25 e MySQL. Crie o banco:

```sql
CREATE DATABASE medpro_api CHARACTER SET utf8mb4;
```

No PowerShell:

```powershell
$env:DB_USER = "root"
$env:DB_PASSWORD = "SUA_SENHA"
$env:JWT_SECRET = "um-segredo-local-longo"
.\mvnw.cmd spring-boot:run
```

`DB_URL` é opcional; o padrão é `jdbc:mysql://localhost:3306/medpro_api`. As migrations MySQL em `src/main/resources/db/migration` são aplicadas automaticamente. Para usar outro PostgreSQL sem Compose, defina `DB_URL` como URL JDBC `jdbc:postgresql://host:5432/banco`, além de `DB_USER`, `DB_PASSWORD` e `FLYWAY_LOCATIONS=classpath:db/postgresql`.

## Autenticação de teste

A migration V6 cria o usuário de avaliação com senha BCrypt:

```http
POST /login
Content-Type: application/json

{"login":"andre.roberto@medpro.com","senha":"123456"}
```

A resposta é `{ "token": "..." }`. Envie esse token no cabeçalho `Authorization: Bearer <token>` de todas as outras requisições. Essas credenciais são conhecidas e servem apenas para a avaliação.

## Rotas

| Método | Rota | Resultado |
| --- | --- | --- |
| POST | `/login` | JWT (200) |
| POST | `/medicos` | Cadastro com `Location` e dados completos (201) |
| GET | `/medicos` | Médicos ativos, 10 por página por nome (200) |
| GET | `/medicos/{id}` | Dados completos (200) |
| PUT | `/medicos` | Atualização parcial pelo `id` do JSON (200) |
| DELETE | `/medicos/{id}` | Inativação (204) |
| POST | `/pacientes` | Cadastro com `Location` e dados completos (201) |
| GET | `/pacientes` | Pacientes ativos, 10 por página por nome (200) |
| GET | `/pacientes/{id}` | Dados completos (200) |
| PUT | `/pacientes` | Atualização parcial pelo `id` do JSON (200) |
| DELETE | `/pacientes/{id}` | Inativação (204) |
| POST | `/consultas` | Agendamento com `Location` e dados da consulta (201) |
| GET | `/consultas` | Todas as consultas, paginadas por data (200) |
| GET | `/consultas/{id}` | Dados da consulta (200) |
| DELETE | `/consultas` | Cancelamento pelo JSON (204) |

As listagens aceitam `page`, `size` e `sort`, como `/consultas?page=0&size=10&sort=data,desc`. `page` começa em zero.

Exemplo de agendamento (data futura no formato local de São Paulo):

```json
{
  "idPaciente": 1,
  "idMedico": 1,
  "data": "2027-01-04T10:00:00"
}
```

Omitir `idMedico` ativa a seleção aleatória. Pode-se enviar `"especialidade": "ORTOPEDIA"` para limitar os candidatos.

Exemplo de cancelamento:

```json
{"idConsulta":1,"motivo":"PACIENTE_DESISTIU"}
```

Os arquivos de requisição de exemplo estão em [`requests/medpro.http`](requests/medpro.http). Ajuste os IDs e a data futura, e execute as inativações somente depois dos testes de consultas. Esse arquivo usa a sintaxe do REST Client do VS Code; no Insomnia, configure o ambiente e o Bearer Token conforme o roteiro do professor.

## Deploy no Render

O repositório contém `Dockerfile`, `.dockerignore` e `render.yaml`. O Blueprint cria o Web Service e o PostgreSQL na região `virginia`, liga `DB_URL`, `DB_USER` e `DB_PASSWORD` à base interna, configura as migrations PostgreSQL e gera um segredo JWT. A aplicação converte a URL interna do Render para JDBC e usa a porta `PORT` fornecida pela plataforma.

1. Publique este commit no GitHub e conecte o repositório ao Render.
2. No Render, crie um Blueprint a partir de `render.yaml` e acompanhe a conclusão das migrations no log do Web Service.
3. Acesse `https://medpro-api-bejf.onrender.com/login` com o usuário de teste acima. Use o token para testar `/medicos`, `/pacientes` e `/consultas`.
4. Entregue o link do repositório, a URL base real do Web Service e as credenciais de teste. Mantenha o serviço e o banco ativos durante a avaliação.

O plano `free` no Blueprint foi escolhido para evitar cobrança automática; confira no painel do Render os limites e a disponibilidade exigidos pela avaliação antes de publicar.

## Testes

```powershell
.\mvnw.cmd test
```

A suíte usa H2 em memória, aplica as migrations MySQL e PostgreSQL em contextos separados e testa cadastro, JWT, agendamento, conflitos, cancelamento, listagem e erros. O teste H2 não substitui uma validação final contra uma instância real de PostgreSQL ou MySQL.

O workflow de integração contínua executa a suíte em H2 e os testes de API contra PostgreSQL real. Também verifica login, proteção JWT, listagens e erros na URL publicada, sem cadastrar ou alterar registros nela.
