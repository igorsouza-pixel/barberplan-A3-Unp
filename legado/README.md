> **Versão original (terminal), mantida para consulta.** O sistema atual está na [raiz do repositório](../README.md).

# 💈 BarberPlan — A3 UnP

![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![JSON](https://img.shields.io/badge/JSON-000000?style=for-the-badge&logo=json)
![Status](https://img.shields.io/badge/Status-Projeto_Academico-success?style=for-the-badge)

## Sobre o projeto

Sistema de gerenciamento e agendamento para barbearias desenvolvido em Java, como projeto acadêmico em equipe para a avaliação A3 da Universidade Potiguar (UnP). A aplicação utiliza uma interface via terminal, sem dependências externas.

## Funcionalidades

- Cadastro e autenticação de clientes.
- Controle de acesso por perfil.
- Cadastro de barbeiros pelo administrador.
- Criação, consulta e cancelamento de agendamentos.
- Consulta de serviços e preços.
- Exportação de dados em JSON.

## Perfis de acesso

| Funcionalidade | Cliente | Administrador | Barbeiro |
|---|---|---|---|
| Criar agendamentos | Sim | Sim | Não |
| Consultar próprios agendamentos | Sim | — | — |
| Consultar agenda completa | Não | Sim | Sim |
| Cadastrar barbeiros | Não | Sim | Não |
| Cancelar agendamentos | Não | Não | Sim |
| Consultar serviços | Sim | Sim | Não |

## Tecnologias e conceitos

Java, programação orientada a objetos (POO), encapsulamento, arrays, tratamento de exceções, manipulação de arquivos, JSON, LocalDate, LocalTime, Git e GitHub.

## Estrutura do projeto

```text
barberplan-A3-Unp/
├── src/
│   ├── Agendamento.java
│   ├── Barbearia.java
│   ├── Main.java
│   ├── Servico.java
│   └── Usuario.java
├── .gitignore
└── README.md
```

| Classe | Responsabilidade |
|---|---|
| Main | Menus e interação pelo terminal |
| Barbearia | Regras de negócio e exportação JSON |
| Agendamento | Dados dos agendamentos |
| Usuario | Dados e autenticação dos usuários |
| Servico | Serviços e preços |

## Como executar

Pré-requisitos: JDK 8 ou superior e Git (para clonar).

```powershell
git clone https://github.com/igorsouza-pixel/barberplan-A3-Unp.git
cd barberplan-A3-Unp/legado
New-Item -ItemType Directory -Force bin
javac -encoding UTF-8 -d bin src/Agendamento.java src/Barbearia.java src/Main.java src/Servico.java src/Usuario.java
java -cp bin Main
```

## Contas de demonstração

| Perfil | Login | Senha |
|---|---|---|
| Administrador | administrador | administrador123 |
| Barbeiro | barbeiro | barbeiro123 |

Credenciais exclusivamente acadêmicas. O sistema não é adequado para uso em produção.

## Serviços disponíveis

| Serviço | Preço |
|---|---:|
| Corte | R$ 25,00 |
| Barba | R$ 20,00 |
| Corte + Barba | R$ 45,00 |

## Exportação de dados e limitações

O arquivo `dados.json` é atualizado após cadastros e cancelamentos, sem exportar senhas. Por privacidade, não é versionado. Os dados são mantidos em memória e não são recuperados ao reiniciar o programa. Os arrays comportam até 100 usuários e 100 agendamentos. As senhas são armazenadas em texto puro durante a execução.

## Melhorias futuras

- Integração com banco de dados e recuperação dos registros.
- Interface web e API REST.
- Hash seguro de senhas.
- Validação de conflitos de horários.
- Coleções dinâmicas e testes automatizados.

## Equipe de desenvolvimento

- Guilherme Gomes
- João Felipe
- Denny Franco
- José Henrique
- [Igor Souza](https://github.com/igorsouza-pixel)

## Repositório original

[RenderFlow — BarberPlan](https://github.com/guilhrmegms/renderflow/tree/main/renderflow-BarberPlan)

Projeto acadêmico desenvolvido em equipe, com os créditos dos integrantes preservados.
