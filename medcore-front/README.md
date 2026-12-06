# MedCore — Frontend

Interface web do MedCore, usada pela equipe da ClínicaVida para cadastrar pacientes, profissionais e quartos, agendar e conduzir atendimentos, registrar internações e altas e acompanhar os indicadores.

## Requisitos

- Node.js 20 ou superior
- API do MedCore em execução (pasta `back/`), por padrão em `http://localhost:8080`

## Como executar

```bash
npm install
npm run dev
```

A aplicação abre em `http://localhost:5173`. Para apontar para outra API, defina `VITE_API_URL` em um arquivo `.env.local`:

```
VITE_API_URL=http://localhost:8080
```

## Scripts

| Comando           | Descrição                                   |
| ----------------- | ------------------------------------------- |
| `npm run dev`     | Servidor de desenvolvimento com recarga     |
| `npm run build`   | Build de produção em `dist/`                |
| `npm run preview` | Serve o build de produção localmente        |
| `npm run lint`    | Verificação de código com ESLint            |

## Estrutura

```
src/
  Components/   Layout e componentes reutilizáveis (Campo)
  Pages/        Telas agrupadas por módulo (Pacientes, Profissionais, Consultas, Quartos, Internações, Indicadores)
  services/     Acesso à API e conversão entre o formato da API e o da tela
  utils/        Máscaras e funções de texto
```

## Telas

- **Pacientes:** listagem com busca por nome, CPF (com ou sem máscara) ou prontuário, cadastro, edição e histórico.
- **Profissionais:** clínicos gerais, especialistas e cirurgiões; atalho para os procedimentos de cada cirurgião.
- **Consultas e atendimentos:** agendamento das quatro modalidades, ações conforme a situação de cada atendimento (confirmar, iniciar, concluir com observações, cancelar, registrar ausência), encaminhamento ao especialista e indicação de profissionais ocupados no horário escolhido.
- **Quartos:** painel de leitos com ocupação e limite de leitos por tipo de quarto.
- **Internações:** registro de internação, acompanhamento e alta.
- **Indicadores:** atendimentos por modalidade e por profissional, consultas realizadas no período e situação dos quartos.
