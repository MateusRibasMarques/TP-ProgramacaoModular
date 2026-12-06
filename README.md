# MedCore - Sistema Hospitalar 🏥

Trabalho prático desenvolvido para a disciplina de **Programação Modular**. O sistema visa informatizar a gestão de um hospital, englobando o controle de pacientes, profissionais da saúde, agendamento de consultas e gestão de internações e leitos.

**MedCore** é o nome do sistema; **ClínicaVida** é o hospital fictício que o utiliza, por isso esse é o nome exibido na interface. O backend fica em `back/` e o frontend em `medcore-front/`.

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

3. Informe as credenciais do seu PostgreSQL por variáveis de ambiente antes de subir o backend. Sem elas, o backend usa o usuário `postgres` com a senha `postgres`. No PowerShell:

   ```powershell
   $env:DB_USERNAME = "SEU_USUARIO_AQUI"
   $env:DB_PASSWORD = "SUA_SENHA_AQUI"
   ```

   Para usar outro endereço de banco, defina também `DB_URL` (padrão: `jdbc:postgresql://localhost:5432/clinicavida`).

**Observação:** O Hibernate está configurado com `ddl-auto=update`, então as tabelas serão criadas automaticamente quando você rodar o projeto pela primeira vez.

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

Observações sobre o frontend:

- Ele consome a API em `http://localhost:8080`. Para usar outro endereço, defina a variável `VITE_API_URL` antes de rodar.
- O backend libera requisições (CORS) apenas da origem `http://localhost:5173`, que é a porta padrão do Vite.
- A fonte **IBM Plex Sans** é carregada do Google Fonts; sem internet, o navegador usa uma fonte do sistema e a interface continua funcionando.

### 5. Executando os testes

Os testes (JUnit 5 e Mockito) ficam em `back/src/test`. Para rodá-los, a partir da pasta `back`:

```powershell
.\mvnw test
```

Os testes usam um banco H2 em memória configurado em `back/src/test/resources/application.properties`, então não é preciso ter o PostgreSQL instalado para executá-los. Eles cobrem as regras de agendamento (conflitos de horário, de paciente e de sala cirúrgica, compatibilidade de especialidade e habilitação de cirurgiões), as internações (vagas, capacidade, alta e internação simultânea), as transições de situação dos atendimentos, as exceções personalizadas, os filtros, os indicadores e as respostas de erro da API.

---

## 🔌 Principais endpoints da API

| Recurso | Endpoints |
|---|---|
| Pacientes | `GET /pacientes`, `GET /pacientes/{id}`, `POST /pacientes`, `PUT /pacientes/{id}`, `DELETE /pacientes/{id}` |
| Profissionais | `GET /profissionais`, `GET /profissionais/{id}`, `POST /profissionais`, `PUT /profissionais/{id}`, `DELETE /profissionais/{id}` |
| Quartos | `GET /quartos`, `GET /quartos/disponiveis`, `GET /quartos/{id}`, `POST /quartos`, `PUT /quartos/{id}`, `DELETE /quartos/{id}` |
| Atendimentos | `GET /consultas` (filtros opcionais `pacienteId`, `profissionalId` e `situacao`), `GET /consultas/{id}`, `GET /consultas/paciente/{id}`, `GET /consultas/profissional/{id}`, `GET /consultas/emergencias/prioridade`, `POST /consultas`, `PUT /consultas/{id}/status?status=`, `DELETE /consultas/{id}` |
| Internações | `GET /internacoes`, `GET /internacoes/ativas`, `GET /internacoes/{id}`, `POST /internacoes`, `PUT /internacoes/{id}/alta?dataAlta=` |
| Indicadores | `GET /indicadores/consultas-realizadas?inicio=&fim=`, `GET /indicadores/atendimentos-por-modalidade`, `GET /indicadores/atendimentos-por-profissional`, `GET /indicadores/quartos` |

Violações das regras de negócio retornam uma mensagem no campo `erro`: conflitos de agenda e quarto sem vagas retornam **409**, profissional incompatível e estados inválidos retornam **400**, e registros inexistentes retornam **404**.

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
- **Nova identidade visual** do frontend (azul e branco) e busca de pacientes na barra superior.
