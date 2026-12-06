import { api } from "./api";

export const modalidades = [
  { valor: "CONSULTA_ROTINA", rotulo: "Consulta de rotina", tipoProfissional: "CLINICO_GERAL" },
  { valor: "CONSULTA_ESPECIALIZADA", rotulo: "Consulta especializada", tipoProfissional: "ESPECIALISTA" },
  { valor: "EMERGENCIA", rotulo: "Emergência", tipoProfissional: "CLINICO_GERAL" },
  { valor: "CIRURGIA", rotulo: "Cirurgia", tipoProfissional: "CIRURGIAO" },
];

export const prioridades = [
  { valor: "BAIXA", rotulo: "Baixa" },
  { valor: "MODERADA", rotulo: "Moderada" },
  { valor: "ALTA", rotulo: "Alta" },
  { valor: "CRITICA", rotulo: "Crítica" },
];

export const acoes = [
  { valor: "CONFIRMAR", caminho: "confirmar", rotulo: "Confirmar" },
  { valor: "INICIAR", caminho: "iniciar", rotulo: "Iniciar" },
  { valor: "CONCLUIR", caminho: "concluir", rotulo: "Concluir" },
  { valor: "REGISTRAR_AUSENCIA", caminho: "nao-compareceu", rotulo: "Não compareceu", perigo: true },
  { valor: "CANCELAR", caminho: "cancelar", rotulo: "Cancelar", perigo: true },
];

export const grupos = ["Agendado", "Aguardando", "Em andamento", "Concluído", "Cancelado"];

const situacoes = {
  AGENDADA: ["Agendada", "Agendado"],
  CONFIRMADA: ["Confirmada", "Agendado"],
  AGENDADO: ["Agendado", "Agendado"],
  AGUARDANDO_AVALIACAO: ["Aguardando avaliação", "Aguardando"],
  EM_ATENDIMENTO: ["Em atendimento", "Em andamento"],
  EM_ANDAMENTO: ["Em andamento", "Em andamento"],
  CONCLUIDA: ["Concluída", "Concluído"],
  CONCLUIDO: ["Concluído", "Concluído"],
  CANCELADA: ["Cancelada", "Cancelado"],
  CANCELADO: ["Cancelado", "Cancelado"],
  NAO_COMPARECEU: ["Não compareceu", "Cancelado"],
};

function detalheDe(a) {
  if (a.tipoAtendimento === "CIRURGIA") return a.descricao ?? "";
  if (a.tipoAtendimento === "EMERGENCIA") {
    const p = prioridades.find((x) => x.valor === a.prioridade);
    return `Prioridade ${p?.rotulo ?? a.prioridade}`;
  }
  return a.motivo ?? "";
}

function paraFront(a) {
  const modalidade = modalidades.find((m) => m.valor === a.tipoAtendimento);
  const [situacaoRotulo, grupo] = situacoes[a.situacao] ?? [a.situacao, "Agendado"];
  return {
    id: a.id,
    modalidade: a.tipoAtendimento,
    modalidadeRotulo:
      a.tipoAtendimento === "CONSULTA_ESPECIALIZADA" && a.especialidade
        ? `${modalidade.rotulo} — ${a.especialidade}`
        : modalidade?.rotulo ?? a.tipoAtendimento,
    data: a.data,
    hora: a.horario ? a.horario.slice(0, 5) : "",
    horaFim: a.tipoAtendimento !== "EMERGENCIA" && a.fim ? a.fim.slice(11, 16) : "",
    pacienteId: a.paciente?.id,
    pacienteNome: a.paciente?.nome ?? "",
    profissionalId: a.profissionalResponsavel?.id,
    profissionalNome: a.profissionalResponsavel?.nome ?? "",
    detalhe: detalheDe(a),
    observacoes: a.observacoes ?? "",
    observacoesPosOperatorias: a.observacoesPosOperatorias ?? "",
    consultaOrigemId: a.consultaOrigemId ?? null,
    acoes: acoes.filter((x) => (a.acoesDisponiveis ?? []).includes(x.valor)),
    situacao: a.situacao,
    situacaoRotulo,
    grupo,
  };
}

export async function listarAtendimentos({ profissionalId, modalidade } = {}) {
  let lista;
  if (modalidade === "EMERGENCIA") {
    lista = await api.get("/consultas/emergencias/prioridade");
    if (profissionalId) {
      lista = lista.filter((a) => String(a.profissionalResponsavel?.id) === String(profissionalId));
    }
  } else {
    const filtro = profissionalId ? `?profissionalId=${profissionalId}` : "";
    lista = await api.get(`/consultas${filtro}`);
    if (modalidade) lista = lista.filter((a) => a.tipoAtendimento === modalidade);
  }
  return lista.map(paraFront);
}

export async function listarAtendimentosDoPaciente(pacienteId) {
  return (await api.get(`/consultas/paciente/${pacienteId}`)).map(paraFront);
}

export async function buscarAtendimento(id) {
  return paraFront(await api.get(`/consultas/${id}`));
}

export function encaminharConsulta(origemId, form) {
  return api.post(`/consultas/${origemId}/encaminhamento`, {
    profissionalId: Number(form.profissionalId),
    data: form.data,
    horario: form.hora,
    especialidade: form.especialidade,
    motivo: form.motivo,
  });
}

export function executarAcao(id, acao, observacoes) {
  const corpo = observacoes?.trim() ? { observacoes: observacoes.trim() } : undefined;
  return api.put(`/consultas/${id}/${acao.caminho}`, corpo);
}

export function registrarObservacoes(id, observacoes) {
  return api.put(`/consultas/${id}/observacoes`, { observacoes });
}

export function agendarAtendimento(form, paciente, profissional) {
  const corpo = {
    tipoAtendimento: form.modalidade,
    data: form.data,
    horario: form.hora,
    observacoes: form.observacoes,
    paciente: { id: paciente.id },
    profissionalResponsavel: { tipo: profissional.tipo, id: profissional.id },
  };

  if (form.modalidade === "CONSULTA_ROTINA") corpo.motivo = form.motivo;
  if (form.modalidade === "CONSULTA_ESPECIALIZADA") {
    corpo.motivo = form.motivo;
    corpo.especialidade = form.especialidade;
  }
  if (form.modalidade === "EMERGENCIA") corpo.prioridade = form.prioridade;
  if (form.modalidade === "CIRURGIA") {
    corpo.descricao = form.descricao;
    corpo.tipoCirurgia = form.tipoCirurgia;
    corpo.salaCirurgica = form.salaCirurgica;
    corpo.duracaoEstimadaMinutos = Number(form.duracaoEstimadaMinutos);
    corpo.observacoesPreOperatorias = form.observacoesPreOperatorias;
  }

  return api.post("/consultas", corpo);
}
