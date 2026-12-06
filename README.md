# MedCore - Sistema Hospitalar 🏥

Trabalho prático desenvolvido para a disciplina de **Programação Modular**. O sistema visa informatizar a gestão de um hospital, englobando o controle de pacientes, profissionais da saúde, agendamento de consultas e gestão de internações e leitos.

---

## 📄 Documentação (Versão atualizada de acordo com a Sprint2)

- **Diagrama UML:** [Diagrama.UML.TP-PM.drawio-version(2).pdf](artefatos/Diagrama.UML.TP-PM.drawio-version%282%29.pdf)
- **Cartão CRC:** [CartaoCRC-MedCore.pdf](artefatos/CartaoCRC-MedCore.pdf)

---

## 🛠️ Tecnologias Utilizadas

- **Backend:** Java, Spring Boot, Spring Data JPA
- **Banco de Dados:** PostgreSQL
- **Frontend:** React, Vite, CSS Modules

### Justificativa técnica da escolha do banco de dados (PostgreSQL)

Optamos por um banco **relacional** (PostgreSQL) em vez de um banco de documentos (MongoDB) pelos motivos abaixo:

- **Dados fortemente relacionados:** paciente, profissional, atendimento, internação e quarto se relacionam entre si (um atendimento pertence a um paciente e a um profissional; uma internação liga paciente, profissional e quarto). O modelo relacional representa isso de forma natural, com chaves estrangeiras.
- **Integridade referencial:** o banco impede, por exemplo, excluir um paciente que ainda possui atendimentos ou internações, o que atende à regra de integridade dos dados do enunciado.
- **Transações (ACID):** o controle de ocupação dos quartos exige que a internação e a atualização das vagas aconteçam juntas ou não aconteçam. As transações do PostgreSQL garantem essa consistência e evitam ultrapassar a capacidade máxima do quarto.
- **Herança de entidades:** `Profissional` e `Atendimento` têm subtipos (clínico geral, especialista, cirurgião; consulta de rotina, consulta especializada, emergência e cirurgia). O JPA/Hibernate mapeia essa herança em tabelas relacionadas (`JOINED`) sem perder o polimorfismo do modelo orientado a objetos.
- **Consultas de filtragem e indicadores:** as consultas por paciente, profissional, situação e período, e as contagens gerenciais, são naturalmente expressas sobre dados estruturados.
- **Integração com o ecossistema:** Spring Data JPA tem suporte maduro ao PostgreSQL, e o `ddl-auto=update` cria as tabelas automaticamente a partir das entidades.

---

## ⚙️ Como Configurar e Rodar o Projeto

### 1. Pré-requisitos

Certifique-se de ter instalado em sua máquina:

- [Java 17+](https://www.oracle.com/java/technologies/javase-downloads.html)
- [PostgreSQL](https://www.postgresql.org/download/) (e pgAdmin4, se preferir interface gráfica)
- [Node.js](https://nodejs.org/) (para rodar o frontend)

### 2. Configurando o Banco de Dados (PostgreSQL)

Antes de rodar o backend, você precisa criar o banco de dados localmente.

1. Abra o **pgAdmin** ou o terminal do PostgreSQL (`psql`).
2. Crie um novo banco de dados vazio com o nome **exato**: `clinicavida`.

   ```sql
   CREATE DATABASE clinicavida;
   ```

3. No código do projeto, navegue até o arquivo `back/src/main/resources/application.properties`.
4. Altere as credenciais de acesso para corresponderem ao seu usuário e senha do PostgreSQL local:

   ```properties
   spring.datasource.username=SEU_USUARIO_AQUI
   spring.datasource.password=SUA_SENHA_AQUI
   ```

**Observação:** O Hibernate está configurado com `ddl-auto=update`, então as tabelas serão criadas automaticamente quando você rodar o projeto pela primeira vez.

Para não precisar editar o `application.properties` (e evitar commitar a sua senha por engano), você pode informar as credenciais por variáveis de ambiente antes de subir o backend. No PowerShell:

```powershell
$env:SPRING_DATASOURCE_USERNAME = "SEU_USUARIO_AQUI"
$env:SPRING_DATASOURCE_PASSWORD = "SUA_SENHA_AQUI"
```

#### Dados de exemplo

Quando o backend sobe com o banco **vazio** (sem pacientes, profissionais e quartos), ele carrega automaticamente dados de exemplo: 5 pacientes, 5 profissionais (clínico geral, especialistas e cirurgiões), 5 quartos, atendimentos das quatro modalidades (consulta de rotina, consulta especializada, emergência e cirurgia) e 3 internações, sendo uma com alta registrada. Se o banco já tiver dados, nada é inserido.

Para desativar esse carregamento, adicione ao `application.properties`:

```properties
app.seed.enabled=false
```

### 3. Rodando o Backend

O projeto utiliza o Maven Wrapper, então não é necessário ter o Maven instalado globalmente.

Abra o terminal e navegue até a pasta `back`:

```bash
cd back
```

Execute a aplicação:

**Windows:**

```bash
.\mvnw spring-boot:run
```

**Mac/Linux:**

```bash
./mvnw spring-boot:run
```

A API estará rodando em:

`http://localhost:8080`

### 4. Rodando o Frontend

Abra um novo terminal e navegue até a pasta do frontend:

```bash
cd medcore-front
```

Instale as dependências:

```bash
npm install
```

Inicie o servidor de desenvolvimento:

```bash
npm run dev
```

Acesse a interface no navegador pelo endereço informado pelo Vite no terminal, geralmente:

`http://localhost:5173`

---

## 🚀 Entregas da Sprint 2

- Modelagem atualizada com **Polimorfismo e Herança** (Profissional e Atendimento).
- Implementação das camadas **Model, Repository, Service e Controller**.
- Integração de **Internações com ocupação automática de Quartos**.
- Tratamento global de exceções (**HTTP 400** para quebras de regras de negócio).
- Máquina de estados para impedir fluxo incorreto de **Consultas e Procedimentos**.

---

## 🚀 Entregas da Sprint 3

- **Interfaces funcionais:** filtros, ordenação e contagens com `Predicate`, `Comparator` e `Function` (`util/Operacoes` e `util/Filtros`), sem métodos duplicados por critério.
- **Consultas e filtragem:** atendimentos por paciente, por profissional e por situação, quartos disponíveis e emergências ordenadas por prioridade.
- **Indicadores gerenciais:** consultas realizadas em um período, atendimentos por modalidade, quartos disponíveis e ocupados, e atendimentos por profissional.
- **Exceções personalizadas:** `AtendimentoIndisponivelException`, `ProfissionalIncompativelException` e `QuartoSemVagasException`, tratadas no `GlobalExceptionHandler`.
- **Testes JUnit:** regras de agendamento, internações, consultas e indicadores, cobrindo cenários de sucesso e de bloqueio.
- **Integração front-end, API e banco:** todas as telas (pacientes, profissionais, quartos, consultas, internações, histórico e indicadores) consomem a API REST e persistem no PostgreSQL.
- **Dados de exemplo** carregados automaticamente com o banco vazio.
