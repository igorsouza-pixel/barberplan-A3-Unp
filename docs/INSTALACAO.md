# Guia de instalação

Cada barbearia tem a própria instalação, com banco de dados e endereço separados.

> **Este guia ainda não foi executado do início ao fim em um servidor.** Antes da primeira barbearia real, faça uma instalação completa em um servidor de teste, incluindo a
> restauração de um backup (seção 6).

## O que é instalado

| Parte | Função |
|---|---|
| Caddy | Recebe os acessos e cuida do HTTPS, com certificado gratuito e renovação automática |
| BarberPlan | O sistema |
| PostgreSQL | Os dados, sem acesso pela internet |
| Backup | Uma cópia por dia na pasta `backups` |

## 1. O que você precisa

- Um servidor (VPS) com Ubuntu ou Debian, 2 GB de memória e acesso por SSH.
- As portas 80 e 443 liberadas no servidor e no painel do provedor.
- Um domínio ou subdomínio, como `agenda.suabarbearia.com.br`.
- Docker com o plugin Compose, instalado pelo [guia oficial](https://docs.docker.com/engine/install/).

Os comandos abaixo são executados **no servidor**, com um usuário que possa usar o Docker.

## 2. Apontar o domínio

No painel onde o domínio foi registrado, crie um registro do tipo **A** com o endereço IP do servidor.
Não crie registro **AAAA** (IPv6): pelo Docker, esses clientes pareceriam vir todos do mesmo endereço.
O certificado HTTPS só é emitido depois que isso estiver funcionando. Para conferir:

```bash
getent hosts agenda.suabarbearia.com.br
```

## 3. Configurar

```bash
git clone --branch feat/etapa-1-fundacao --single-branch https://github.com/igorsouza-pixel/barberplan-A3-Unp.git barberplan
cd barberplan
cp .env.example .env
chmod 600 .env
nano .env
```

Preencha todos os campos. Guarde uma cópia do `.env` em um gerenciador de senhas.

## 4. Iniciar

```bash
docker compose up -d --build
docker compose ps
```

A primeira vez demora alguns minutos. Depois, abra `https://` seguido do seu domínio.

### Conferência

- [ ] O endereço abre com cadeado, e `http://` leva para `https://`.
- [ ] O barbeiro entra em `/barbeiro/agenda`.
- [ ] Em **Configurações > Geral**, preencha o nome e o **contato**, que aparece para os clientes.
- [ ] Revise serviços, horários e bloqueios.
- [ ] Faça um agendamento pelo celular, usando a rede móvel, e cancele pela agenda.
- [ ] Leia `/privacidade` e confirme que o texto corresponde à barbearia.
- [ ] Depois de alguns minutos, existe um arquivo na pasta `backups`.

Depois do primeiro acesso, apague o valor de `BARBERPLAN_BARBEIRO_SENHA` e de `BARBERPLAN_BARBEIRO_LOGIN` no
`.env`. A conta já está no banco.

## 5. Manutenção

**Trocar a senha do barbeiro:** preencha login e senha no `.env`, execute o comando abaixo e apague os valores.

```bash
docker compose up -d app
```

**Atualizar o sistema**, sempre com um backup antes:

```bash
docker compose run --rm backup agora
git pull
docker compose pull caddy banco backup
docker compose build --pull
docker compose up -d
```

**Mudar da versão 18 do PostgreSQL para outra** exige migração dos dados. Não troque o número em `compose.yaml`.

**Ver mensagens de erro:**

```bash
docker compose logs --tail 100 app
docker compose logs --tail 20 backup
```

> `docker compose down` desliga o sistema e mantém os dados.
> **`docker compose down -v` apaga o banco.** Nunca use `-v` em uma barbearia real.

## 6. Backup

O sistema faz um backup dois minutos depois de iniciar e outro a cada 24 horas, e guarda cada um por `BACKUP_DIAS` dias.

**Copie os backups para fora do servidor.** Se ele for perdido, os backups que estão nele também serão.
No seu computador:

```powershell
scp -r usuario@ip-do-servidor:barberplan/backups C:\Backups\barberplan
```

Os arquivos têm nomes e telefones de clientes: guarde em local protegido e apague as cópias antigas. Se os
arquivos pertencerem ao `root`, copie com esse usuário ou ajuste a permissão no servidor.

**Restaurar** substitui todos os dados atuais:

```bash
ls backups
sudo bash implantacao/restaurar.sh backups/NOME-DO-ARQUIVO.dump
```

**Servidor novo:** instale e inicie o sistema, copie o arquivo `.dump` para fora da pasta `backups` (onde a
limpeza diária o apagaria, se for antigo) e execute o mesmo
`restaurar.sh` com o caminho dele.

Teste a restauração a cada poucos meses, em um servidor de teste. Um backup nunca testado não é garantia.

## 7. Privacidade (LGPD)

- O aviso em `/privacidade` descreve o que o sistema faz. **Peça a revisão de um profissional** antes de vender.
- Agendamentos antigos são excluídos sozinhos, no prazo definido em **Configurações > Geral**.
- Se um cliente pedir a exclusão, use **Configurações > Geral > Excluir dados de um cliente**. Os backups
  continuam com os dados até vencerem. Se restaurar um backup, repita as exclusões feitas depois dele.
- Combine por escrito com a barbearia quem administra o servidor e quem responde aos pedidos dos clientes.

## 8. Problemas comuns

| Sintoma | O que verificar |
|---|---|
| Sem cadeado ou erro de certificado | O registro A do domínio, as portas 80 e 443 e `docker compose logs caddy` |
| Erro 502 | O sistema ainda está iniciando; aguarde um minuto e veja `docker compose logs app` |
| "Preencha ... no arquivo .env" | Falta um valor no `.env` |
| Barbeiro bloqueado no login | Aguarde 15 minutos ou execute `docker compose restart app` |
| Muitos clientes recebem aviso de excesso | Aumente `BARBERPLAN_ENVIOS_POR_DEZ_MINUTOS` e `BARBERPLAN_ENVIOS_POR_DIA` no `.env` e execute `docker compose up -d app` |

**Cloudflare:** use o domínio no modo "somente DNS". No modo proxy, todos os clientes pareceriam vir do mesmo
endereço, e os limites contra abuso bloqueariam pessoas legítimas.
