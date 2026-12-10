PS C:\Users\iguin\Downloads\renderflow-main> cd .\renderflow-main\renderflow-BarberPlan
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> Get-ChildItem -Recurse -Name
BarberPlan
dados.json
README.md
BarberPlan\src
BarberPlan\src\Agendamento.java
BarberPlan\src\Barbearia.java
BarberPlan\src\Main.java
BarberPlan\src\Servico.java
BarberPlan\src\Usuario.java
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> Move-Item .\BarberPlan\src -Destination .
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> @("*.class", "out/", "bin/", ".vscode/", "dados.json") | Set-Content -Encoding ascii .gitignore
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git init
Initialized empty Git repository in C:/Users/iguin/Downloads/renderflow-main/renderflow-main/renderflow-BarberPlan/.git/
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git add .
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git status
On branch master

No commits yet

Changes to be committed:
  (use "git rm --cached <file>..." to unstage)
        new file:   .gitignore
        new file:   README.md
        new file:   src/Agendamento.java
        new file:   src/Barbearia.java
        new file:   src/Main.java
        new file:   src/Servico.java
        new file:   src/Usuario.java

PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git commit -m "feat: add BarberPlan academic project"
[master (root-commit) 57efe3c] feat: add BarberPlan academic project
 7 files changed, 1010 insertions(+)
 create mode 100644 .gitignore
 create mode 100644 README.md
 create mode 100644 src/Agendamento.java
 create mode 100644 src/Barbearia.java
 create mode 100644 src/Main.java
 create mode 100644 src/Servico.java
 create mode 100644 src/Usuario.java
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git branch -M main
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git remote add origin https://github.com/igorsouza-pixel/barberplan-A3-Unp.git
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git remote add origin https://github.com/igorsouza-pixel/barberplan-A3-Unp.git
error: remote origin already exists.
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> git push -u origin main
Enumerating objects: 10, done.
Counting objects: 100% (10/10), done.
Delta compression using up to 12 threads
Compressing objects: 100% (9/9), done.
Writing objects: 100% (10/10), 13.97 KiB | 2.00 MiB/s, done.
Total 10 (delta 0), reused 0 (delta 0), pack-reused 0 (from 0)
To https://github.com/igorsouza-pixel/barberplan-A3-Unp.git
 * [new branch]      main -> main
branch 'main' set up to track 'origin/main'.
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> Get-Content README.md
# BarberPlan

Sistema de agendamento para barbearia desenvolvido em Java. A aplicaÃ§Ã£o usa
menus no terminal e conceitos bÃ¡sicos de orientaÃ§Ã£o a objetos, sem interface
grÃ¡fica ou bibliotecas externas.

## Funcionalidades

- Cadastro e login de clientes.
- Login separado para administrador e barbeiros.
- Cadastro de barbeiros pelo administrador.
- Agendamentos criados pelo cliente ou pelo administrador.
- Consulta dos prÃ³prios agendamentos pelo cliente.
- Consulta da agenda completa pelo administrador e pelo barbeiro.
- Cancelamento de agendamentos pelo barbeiro, usando o ID.
- Consulta dos serviÃ§os e preÃ§os disponÃveis.
- ExportaÃ§Ã£o de usuÃ¡rios, serviÃ§os e agendamentos para `dados.json`.

## Perfis e permissÃµes

| Perfil | PermissÃµes |
| --- | --- |
| Cliente | Criar agendamentos para si, consultar seus agendamentos e ver serviÃ§os. |
| Administrador | Criar agendamentos para clientes, consultar a agenda, ver serviÃ§os e cadastrar barbeiros. |
| Barbeiro | Consultar a agenda e cancelar agendamentos pelo ID. |

Clientes criam sua prÃ³pria conta pela opÃ§Ã£o **Cadastrar cliente** no menu
inicial. Barbeiros sÃ£o cadastrados pelo administrador; nÃ£o hÃ¡ cadastro pÃºblico
de barbeiros.

## Contas iniciais

| Perfil | Login | Senha |
| --- | --- | --- |
| Administrador | `administrador` | `administrador123` |
| Barbeiro | `barbeiro` | `barbeiro123` |

Essas credenciais sÃ£o padrÃµes de demonstraÃ§Ã£o e devem ser alteradas antes de
qualquer uso real.

## ServiÃ§os iniciais

| ServiÃ§o | PreÃ§o |
| --- | ---: |
| Corte | R$ 25,00 |
| Barba | R$ 20,00 |
| Corte + Barba | R$ 45,00 |

## Como compilar e executar

Execute os comandos abaixo na pasta raiz do repositÃ³rio, onde este README estÃ¡.
Ã‰ necessÃ¡rio ter o JDK instalado e os comandos `javac` e `java` disponÃveis no
terminal.

```powershell
New-Item -ItemType Directory -Force bin
javac -encoding UTF-8 -d bin BarberPlan\src\Agendamento.java BarberPlan\src\Barbearia.java BarberPlan\src\Main.java BarberPlan\src\Servico.java BarberPlan\src\Usuario.java
java -cp bin Main
```

Ao iniciar, escolha o tipo de login apropriado. Para cadastrar um cliente,
escolha **Cadastrar cliente**; para criar uma conta de barbeiro, entre como
administrador e use **Cadastrar barbeiro**.

Agendamentos solicitam a data no formato `dd/MM/aaaa` (por exemplo,
`19/11/2026`) e o horÃ¡rio no formato de 24 horas `HH:mm` (por exemplo,
`14:30`).

## Arquivo `dados.json`

O arquivo contÃ©m listas de `usuarios`, `servicos` e `agendamentos`. Ele Ã©
atualizado quando um usuÃ¡rio Ã© cadastrado, um agendamento Ã© criado ou um
agendamento Ã© cancelado. Abra `dados.json` em um editor de texto ou no VS Code
para visualizar o conteÃºdo.

O JSON Ã© uma exportaÃ§Ã£o para consulta: o programa nÃ£o carrega os dados do
arquivo ao iniciar. UsuÃ¡rios e agendamentos ficam em memÃ³ria durante a execuÃ§Ã£o,
portanto nÃ£o sÃ£o restaurados apÃ³s encerrar e abrir o programa novamente. As
senhas nÃ£o sÃ£o incluÃdas no JSON. O arquivo Ã© gravado na pasta de trabalho
atual; os comandos acima iniciam o programa a partir da raiz do repositÃ³rio.

## Estrutura do projeto

```text
BarberPlan/
  src/
    Agendamento.java  # Dados de um agendamento
    Barbearia.java    # ServiÃ§os, usuÃ¡rios, agenda e exportaÃ§Ã£o JSON
    Main.java         # Menus, login e interaÃ§Ã£o pelo terminal
    Servico.java      # Dados de um serviÃ§o e seu preÃ§o
    Usuario.java      # Dados e autenticaÃ§Ã£o dos usuÃ¡rios
dados.json            # ExportaÃ§Ã£o visual dos dados
README.md
```

## LimitaÃ§Ãµes

- UsuÃ¡rios e agendamentos sÃ£o armazenados em arrays com capacidade para 100
  registros e nÃ£o sÃ£o carregados do JSON.
- A exportaÃ§Ã£o JSON nÃ£o inclui senhas.
- As contas iniciais e suas senhas sÃ£o apenas para demonstraÃ§Ã£o acadÃªmica; o
  sistema nÃ£o implementa armazenamento seguro de senhas.


## Desenvolvido por ##
- Guilherme Gomes
- JoÃ£o Felipe
- Denny Franco
- JosÃ© Henrique
- Igor Souza
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> code README.md
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> # 💈 BarberPlan — A3 UnP
>> 
>> ![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
>> ![JSON](https://img.shields.io/badge/JSON-000000?style=for-the-badge&logo=json&logoColor=white)
>> ![Git](https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColor=white)
>> ![Status](https://img.shields.io/badge/Status-Projeto_Acadêmico-success?style=for-the-badge)
>> 
>> ## 📌 Sobre o projeto
>> 
>> O BarberPlan é um sistema de gerenciamento e agendamento para barbearias, desenvolvido em Java como projeto acadêmico da avaliação A3 da Universidade Potiguar (UnP).
>> 
>> A aplicação tem como objetivo facilitar a organização dos atendimentos, permitindo o gerenciamento de clientes, barbeiros, serviços e agendamentos por meio de uma interface interativa no terminal.
>> 
>> O projeto aplica conceitos de programação orientada a objetos, autenticação, controle de acesso e manipulação de arquivos.
>> 
>> ## 🚀 Funcionalidades
>> 
>> - Cadastro e autenticação de clientes.
>> - Controle de acesso por perfil de usuário.
>> - Cadastro de barbeiros pelo administrador.
>> - Criação e consulta de agendamentos.
>> - Cancelamento de agendamentos por ID.
>> - Consulta de serviços e preços.
>> - Exportação de dados em formato JSON.
>> - Validação e tratamento de entradas.
>> 
>> ## 👥 Perfis de acesso
>> 
>> | Funcionalidade | Cliente | Administrador | Barbeiro |
>> |---|---|---|---|
>> | Criar agendamento | ✅ | ✅ | ❌ |
>> | Consultar próprios agendamentos | ✅ | — | — |
>> | Consultar agenda completa | ❌ | ✅ | ✅ |
>> | Cadastrar barbeiros | ❌ | ✅ | ❌ |
>> | Cancelar agendamentos | ❌ | ❌ | ✅ |
>> | Consultar serviços | ✅ | ✅ | ❌ |
>> 
>> ## 🛠️ Tecnologias e conceitos aplicados
>> 
>> - Java
>> - Programação Orientada a Objetos (POO)
>> - Encapsulamento
>> - Classes, objetos e construtores
>> - Arrays
>> - Estruturas condicionais e de repetição
>> - Tratamento de exceções
>> - Manipulação de arquivos
>> - JSON
>> - LocalDate e LocalTime
>> - Git e GitHub
>> 
>> ## 📂 Estrutura do projeto
>> 
>> ```text
>> barberplan-A3-Unp/
>> ├── src/
>> │   ├── Agendamento.java
>> │   ├── Barbearia.java
>> │   ├── Main.java
>> │   ├── Servico.java
>> │   └── Usuario.java
>> ├── .gitignore
>> └── README.md
>> ```
>> 
>> ## 🧩 Organização das classes
>> 
>> | Classe | Responsabilidade |
>> |---|---|
>> | Main | Interface pelo terminal e gerenciamento dos menus |
>> | Barbearia | Regras de negócio e gerenciamento do sistema |
>> | Agendamento | Representação dos agendamentos |
>> | Usuario | Dados, autenticação e perfis dos usuários |
>> | Servico | Representação dos serviços e seus preços |
>> 
>> ## 💰 Serviços disponíveis
>> 
>> | Serviço | Preço |
>> |---|---:|
>> | Corte | R$ 25,00 |
>> | Barba | R$ 20,00 |
>> | Corte + Barba | R$ 45,00 |
>> 
>> ## ⚙️ Como executar
>> 
>> ### Pré-requisitos
>> 
>> - Java Development Kit (JDK 8 ou superior)
>> - Git
>> 
>> ### 1. Clone o repositório
>> 
>> ```bash
>> git clone https://github.com/igorsouza-pixel/barberplan-A3-Unp.git
>> cd barberplan-A3-Unp
>> ```
>> 
>> ### 2. Compile o projeto
>> 
>> No PowerShell:
>> 
>> ```powershell
>> New-Item -ItemType Directory -Force bin
>> javac -encoding UTF-8 -d bin src/*.java
>> ```
>> 
>> ### 3. Execute a aplicação
>> 
>> ```bash
>> java -cp bin Main
>> ```
>> 
>> ## 🖥️ Menu principal
>> 
>> ```text
>> === BARBERPLAN ===
>> 
>> 1. Login do cliente
>> 2. Login do administrador
>> 3. Login do barbeiro
>> 4. Cadastrar cliente
>> 0. Sair
>> ```
>> 
>> ## 🔐 Contas de demonstração
>> 
>> | Perfil | Login | Senha |
>> |---|---|---|
>> | Administrador | administrador | administrador123 |
>> | Barbeiro | barbeiro | barbeiro123 |
>> 
>> As credenciais acima são exclusivamente demonstrativas e não devem ser utilizadas em ambientes de produção.
>> 
>> ## 📁 Exportação de dados
>> 
>> O sistema gera um arquivo `dados.json` contendo informações de usuários, serviços e agendamentos.
>> 
>> O arquivo é atualizado após operações de cadastro e cancelamento. As senhas não são exportadas.
>> 
>> Por questões de privacidade, o arquivo gerado localmente não é versionado no GitHub.
>> 
>> Nesta versão, os registros são mantidos em memória durante a execução. O sistema não realiza a recuperação dos dados exportados ao reiniciar.
>> 
>> ## 📈 Possíveis melhorias futuras
>> 
>> - Integração com banco de dados.
>> - Desenvolvimento de interface gráfica ou web.
>> - Implementação de API REST.
>> - Criptografia adequada de senhas por meio de hashing.
>> - Validação de conflitos de horários.
>> - Utilização de coleções dinâmicas.
>> - Implementação de testes automatizados.
>> - Persistência e recuperação de dados.
>> 
>> ## 🎓 Contexto acadêmico
>> 
>> **Instituição:** Universidade Potiguar (UnP)
>> 
>> **Avaliação:** A3
>> 
>> **Categoria:** Projeto acadêmico desenvolvido em equipe.
>> 
>> ## 👨‍💻 Equipe de desenvolvimento
>> 
>> - Guilherme Gomes
>> - João Felipe
>> - Denny Franco
>> - José Henrique
>> - [Igor Souza](https://github.com/igorsouza-pixel)
>> 
>> ## 🔗 Repositório original
>> 
>> [RenderFlow — BarberPlan](https://github.com/guilhrmegms/renderflow/tree/main/renderflow-BarberPlan)
>> 
>> Este repositório apresenta o projeto acadêmico desenvolvido em equipe, preservando os créditos dos integrantes e a referência ao trabalho original.
>> 
>> ---
>> 
>> Projeto desenvolvido para fins acadêmicos e educacionais.
No linha:3 caractere:69
+ ... https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=ope ...
+                                                                 ~
O caráter de E comercial (&) não é permitido. O operador & está reservado para uso futuro; coloque um E comercial entre 
aspas duplas ("&") para transmiti-lo como parte de uma cadeia de caracteres.
No linha:3 caractere:82
+ ... hields.io/badge/Java-ED8B00?style=for-the-badge&logo=openjdk&logoColo ...
+                                                                 ~
O caráter de E comercial (&) não é permitido. O operador & está reservado para uso futuro; coloque um E comercial entre 
aspas duplas ("&") para transmiti-lo como parte de uma cadeia de caracteres.
No linha:4 caractere:69
+ ... https://img.shields.io/badge/JSON-000000?style=for-the-badge&logo=jso ...
+                                                                 ~
O caráter de E comercial (&) não é permitido. O operador & está reservado para uso futuro; coloque um E comercial entre 
aspas duplas ("&") para transmiti-lo como parte de uma cadeia de caracteres.
No linha:4 caractere:79
+ ... g.shields.io/badge/JSON-000000?style=for-the-badge&logo=json&logoColo ...
+                                                                 ~
O caráter de E comercial (&) não é permitido. O operador & está reservado para uso futuro; coloque um E comercial entre 
aspas duplas ("&") para transmiti-lo como parte de uma cadeia de caracteres.
No linha:5 caractere:67
+ ... (https://img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git ...
+                                                                 ~
O caráter de E comercial (&) não é permitido. O operador & está reservado para uso futuro; coloque um E comercial entre 
aspas duplas ("&") para transmiti-lo como parte de uma cadeia de caracteres.
No linha:5 caractere:76
+ ... img.shields.io/badge/Git-F05032?style=for-the-badge&logo=git&logoColo ...
+                                                                 ~
O caráter de E comercial (&) não é permitido. O operador & está reservado para uso futuro; coloque um E comercial entre 
aspas duplas ("&") para transmiti-lo como parte de uma cadeia de caracteres.
No linha:18 caractere:2
+ - Cadastro e autenticação de clientes.
+  ~
Expressão ausente após operador unário '-'.
No linha:18 caractere:3
+ - Cadastro e autenticação de clientes.
+   ~~~~~~~~
Token 'Cadastro' inesperado na expressão ou instrução.
No linha:19 caractere:2
+ - Controle de acesso por perfil de usuário.
+  ~
Expressão ausente após operador unário '-'.
No linha:19 caractere:3
+ - Controle de acesso por perfil de usuário.
+   ~~~~~~~~
Token 'Controle' inesperado na expressão ou instrução.
Nem todos os erros de análise foram indicados.  Corrija os erros indicados e tente de novo.
    + CategoryInfo          : ParserError: (:) [], ParentContainsErrorRecordException
    + FullyQualifiedErrorId : AmpersandNotAllowed
 
PS C:\Users\iguin\Downloads\renderflow-main\renderflow-main\renderflow-BarberPlan> 