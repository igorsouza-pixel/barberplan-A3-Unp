# BarberPlan

Sistema web de agendamentos para barbearias, em Java com Spring Boot e PostgreSQL.

> A versão original, de terminal, está em [`legado/`](legado/README.md).

## Etapas

- [x] **1. Fundação e horários:** serviços com duração própria e consulta dos horários de atendimento
- [x] **2. Agendamento público:** nome, telefone, bloqueio de conflitos e proteção contra spam
- [x] **3. Área do barbeiro:** login, agenda diária e semanal, cancelamento
- [x] **4. Configurações:** serviços, horários, dias e datas bloqueadas
- [x] **5. Preparação para uso real:** visual final, HTTPS, backup, privacidade e guia de instalação

## Como executar

É necessário o JDK 25 ou superior. O Maven é baixado pelo próprio projeto na primeira execução.

### Demonstração, sem instalar o PostgreSQL

Usa um PostgreSQL temporário: **os dados são apagados ao encerrar**.

```powershell
.\mvnw.cmd spring-boot:test-run
```

Abra <http://localhost:8080>. A área do barbeiro fica em <http://localhost:8080/barbeiro/agenda>;
nesta demonstração, o login é `barbeiro` e a senha é `demonstracao`.

### Com PostgreSQL instalado

1. Instale o PostgreSQL pelo [site oficial](https://www.postgresql.org/download/) e guarde a senha do usuário `postgres`.
2. No programa **SQL Shell (psql)**, crie o usuário e o banco, escolhendo uma senha própria:

```sql
CREATE ROLE barberplan LOGIN PASSWORD 'sua-senha';
CREATE DATABASE barberplan OWNER barberplan;
```

3. Informe a mesma senha por variável de ambiente, escolha o login e a senha do barbeiro e execute:

```powershell
$env:BARBERPLAN_DB_SENHA = "sua-senha"
$env:BARBERPLAN_BARBEIRO_LOGIN = "login-do-barbeiro"
$env:BARBERPLAN_BARBEIRO_SENHA = "senha-do-barbeiro"
.\mvnw.cmd spring-boot:run
```

| Variável | Padrão |
|---|---|
| `BARBERPLAN_DB_URL` | `jdbc:postgresql://localhost:5432/barberplan` |
| `BARBERPLAN_DB_USUARIO` | `barberplan` |
| `BARBERPLAN_DB_SENHA` | sem padrão; sem ela, um banco protegido por senha recusa a conexão |
| `BARBERPLAN_BARBEIRO_LOGIN` | sem padrão |
| `BARBERPLAN_BARBEIRO_SENHA` | sem padrão; no mínimo 10 caracteres |
| `BARBERPLAN_ENVIOS_POR_DEZ_MINUTOS` | `10` |
| `BARBERPLAN_ENVIOS_POR_DIA` | `30` |

As duas variáveis do barbeiro só são necessárias na primeira execução, que cria a conta.
Para trocar o login ou a senha, inclusive se forem esquecidos, defina-as de novo e reinicie o sistema.

As tabelas e os dados iniciais são criados automaticamente pelo Flyway.

### Proteção contra spam

Não há limite por telefone, nem para o barbeiro que entrou na conta. Para clientes, o limite é por conexão de internet, ajustável por variáveis de ambiente. O padrão é de
10 envios a cada 10 minutos e 30 por dia, contando os recusados por horário ocupado. Um campo invisível também barra robôs simples.

O login aceita 5 tentativas erradas a cada 15 minutos por conexão.

### Erro de certificado (`PKIX path building failed`)

Antivírus que inspecionam conexões HTTPS, como o AVG, impedem o Java de baixar as dependências.
Faça o Java usar os certificados do Windows antes de executar o Maven, no mesmo terminal:

```powershell
$env:MAVEN_OPTS = "-Djavax.net.ssl.trustStoreType=WINDOWS-ROOT"
```

### Testes

```powershell
.\mvnw.cmd test
```

## Instalação em uma barbearia

O [guia de instalação](docs/INSTALACAO.md) cobre servidor, domínio, HTTPS, backup e privacidade.
O [relatório de testes](docs/RELATORIO-DE-TESTES.md) mostra o que foi verificado e o que ainda falta.

## Autoria

Evolução do projeto acadêmico A3 da Universidade Potiguar (UnP), criado por Guilherme Gomes, João Felipe,
Denny Franco, José Henrique e [Igor Souza](https://github.com/igorsouza-pixel).
Repositório original: [RenderFlow — BarberPlan](https://github.com/guilhrmegms/renderflow/tree/main/renderflow-BarberPlan).
