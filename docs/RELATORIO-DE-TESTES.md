# Relatório de testes

**Data:** 02/01/2027 · **Versão:** 0.1.0-SNAPSHOT (branch `feat/etapa-1-fundacao`)

## Resultado

| | |
|---|---|
| Testes automatizados | **130 de 130 passaram** |
| Pedidos inválidos ou adulterados | **114 enviados, nenhum erro interno** |
| Segurança, uso simultâneo e limites | **24 de 24 verificações passaram** |
| Erros encontrados | **12, todos corrigidos** |
| Ainda não testado | Instalação completa em VPS, HTTPS público, carga externa e testes em dispositivos físicos |

**Conclusão:** não há erro conhecido em aberto nos testes realizados. O Docker, a construção da imagem, a comunicação local pelo Caddy e os scripts de backup e restauração foram testados. Antes do uso real, ainda falta validar a instalação completa em um servidor, com domínio e HTTPS público.

## Erros encontrados e corrigidos

Gravidade: **alta** derruba o sistema ou pode perder dados; **média** atrapalha o uso; **baixa** é incômodo ou
só ocorre com pedidos adulterados.

| # | Gravidade | Problema | Correção |
|---|---|---|---|
| 1 | Alta | Um preço como `1e999999999`, na área do barbeiro, deixava o servidor sem responder | O preço só aceita dígitos e até duas casas decimais |
| 2 | Alta | Ao restaurar um backup antigo, o próprio arquivo podia ser apagado antes da leitura | O backup feito antes da restauração não apaga mais nada |
| 3 | Média | Telefone com zero antes do DDD (`084 99999-0000`) era recusado | O zero é retirado e o telefone é aceito |
| 4 | Média | Se o barbeiro desativasse um serviço enquanto o cliente preenchia os dados, o cliente via "página não encontrada" | O cliente volta à escolha, com um aviso |
| 5 | Média | Nome comprido, sem espaços, alargava a página no celular | O texto quebra em linhas |
| 6 | Média | Em telas de 320 px, os campos de horário passavam da borda | Os campos se ajustam à tela |
| 7 | Média | Um caractere inválido no nome causava erro interno | O texto é limpo antes de ser salvo |
| 8 | Média | Era possível agendar com um nome só de caracteres invisíveis | O sistema pede o nome |
| 9 | Baixa | Datas absurdas e campos adulterados causavam erro interno na área do barbeiro | O pedido é recusado |
| 10 | Baixa | Era possível bloquear o ano 2207 por engano | O bloqueio pode começar em até dois anos |
| 11 | Baixa | `/barbeiro` mostrava página não encontrada | Abre a agenda |
| 12 | Baixa | Toda página de erro dizia "verifique o endereço" | A mensagem diferencia página expirada, falha do sistema e endereço errado |

**Melhorias feitas junto:**

- A tela em que o cliente confirma os dados agora mostra o preço.
- Dois cadastros simultâneos do mesmo serviço recebem a mensagem de nome repetido, mesmo que o banco recuse o
  segundo. É uma prevenção: o erro não chegou a ocorrer nos testes.
- A demonstração reaproveita conexões com o banco, como a versão de produção.

## O que foi testado

### Regras de agendamento
- 10 pedidos simultâneos para horários sobrepostos, com serviços de durações diferentes: só 1 foi aceito.
- 10 pedidos simultâneos para horários diferentes: todos aceitos.
- Horário ocupado some da lista; ao cancelar, volta.
- Dia bloqueado ou serviço desativado durante o preenchimento: nada é agendado.
- Cancelar, salvar horários, bloquear e desbloquear 10 vezes ao mesmo tempo: sem erro.

### Segurança
- Visitantes não acessam nem alteram nada da área do barbeiro.
- Todo envio sem o código de proteção do formulário (CSRF) é recusado.
- HTML digitado em nome, serviço, contato, motivo e nome da barbearia aparece como texto e não é executado.
- A sessão muda de código no login e deixa de valer ao sair.
- As páginas de erro não mostram detalhes internos.
- O login bloqueia após 5 erros em 15 minutos, e o cliente é limitado a 10 envios em 10 minutos.

### Telas
- 14 páginas verificadas em 320 px, com os maiores textos permitidos: sem rolagem lateral após as correções.
- Rótulos dos campos, contraste das cores e títulos: sem problemas.

### Programa final em modo de produção
- Login, agendamento e reinício: o agendamento continuou salvo.
- Depois de apagar o login e a senha do ambiente, como o guia recomenda, a conta continuou funcionando.
- 1.000 consultas de horários, 50 por vez: todas respondidas em 3,8 s e 6,8 s, em duas execuções. A medição não
  passa pela rede.

## O que não foi testado

| Item | Motivo | Como resolver |
|---|---|---|
| Instalação completa, domínio e certificado HTTPS público | Foram feitos testes locais com Docker e Caddy, mas não uma implantação completa em servidor público | Instalar em uma VPS e validar o acesso externo |
| Backup e restauração em produção | `pg_dump` e `pg_restore` foram testados com PostgreSQL real em ambiente isolado; o fluxo completo do script também foi executado. A restauração do sistema real em servidor ainda não foi validada | Repetir o procedimento em uma instalação de teste do BarberPlan |
| Carga pela rede | Muitas conexões locais travaram até um servidor mínimo, **sem o BarberPlan**. A causa provável é o antivírus, o que não foi confirmado | Repetir no servidor de teste |
| Celulares físicos, Safari e leitores de tela | Foi usado um navegador em tamanho de celular | Testar em um Android e um iPhone |

## Como repetir os testes

```powershell
.\mvnw.cmd test
```

Os testes criados nesta revisão estão em `EntradasInvalidasTest` e `CargaTest`.
