import { api } from "./api";

export const tiposProfissional = [
  { valor: "CLINICO_GERAL", rotulo: "Clínico geral" },
  { valor: "ESPECIALISTA", rotulo: "Médico especialista" },
  { valor: "CIRURGIAO", rotulo: "Cirurgião" },
];

function funcaoDe(p) {
  if (p.tipo === "ESPECIALISTA") return p.especialidade || "Especialista";
  if (p.tipo === "CIRURGIAO") return p.areaAtuacaoCirurgica ? `Cirurgia ${p.areaAtuacaoCirurgica}` : "Cirurgião";
  return "Clínica geral";
}

function paraFront(p) {
  return {
    id: p.id,
    nome: p.nome ?? "",
    registro: p.registroProfissional ?? "",
    telefone: p.telefone ?? "",
    email: p.email ?? "",
    tipo: p.tipo,
    especialidade: p.especialidade ?? "",
    areaCirurgica: p.areaAtuacaoCirurgica ?? "",
    funcao: funcaoDe(p),
  };
}

function paraApi(form) {
  const corpo = {
    tipo: form.tipo,
    nome: form.nome,
    registroProfissional: form.registro,
    telefone: form.telefone,
    email: form.email,
  };
  if (form.tipo === "ESPECIALISTA") corpo.especialidade = form.especialidade;
  if (form.tipo === "CIRURGIAO") corpo.areaAtuacaoCirurgica = form.areaCirurgica;
  return corpo;
}

export async function listarProfissionais() {
  return (await api.get("/profissionais")).map(paraFront);
}

export async function listarIdsProfissionaisDisponiveis(data, hora, duracao) {
  const parametros = new URLSearchParams({ data, horario: hora, duracao: String(duracao) });
  const livres = await api.get(`/profissionais?${parametros}`);
  return new Set(livres.map((p) => p.id));
}

export async function buscarProfissional(id) {
  return paraFront(await api.get(`/profissionais/${id}`));
}

export async function criarProfissional(form) {
  return paraFront(await api.post("/profissionais", paraApi(form)));
}

export async function atualizarProfissional(id, form) {
  return paraFront(await api.put(`/profissionais/${id}`, paraApi(form)));
}

export function excluirProfissional(id) {
  return api.delete(`/profissionais/${id}`);
}
