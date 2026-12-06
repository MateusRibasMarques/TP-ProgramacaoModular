import { api } from "./api";
import { hoje } from "./datas";

function prontuario(id) {
  return String(id).padStart(5, "0");
}

function paraFront(p) {
  return {
    id: p.id,
    prontuario: prontuario(p.id),
    nome: p.nome ?? "",
    cpf: p.cpf ?? "",
    dataNascimento: p.dataNascimento ?? "",
    tel: p.telefone ?? "",
    email: p.email ?? "",
    endereco: p.endereco ?? "",
  };
}

function paraApi(form) {
  return {
    nome: form.nome,
    cpf: form.cpf,
    dataNascimento: form.dataNascimento,
    telefone: form.tel,
    email: form.email,
    endereco: form.endereco,
  };
}

function situacaoDe(paciente, internacoes, atendimentos) {
  const internado = internacoes.some(
    (i) => i.paciente?.id === paciente.id && i.status === "ATIVA"
  );
  if (internado) return "Internado";
  const emAtendimento = atendimentos.some(
    (a) => a.paciente?.id === paciente.id && a.situacao === "EM_ATENDIMENTO"
  );
  return emAtendimento ? "Em atendimento" : "Ativo";
}

export async function listarPacientesBasico() {
  return (await api.get("/pacientes")).map(paraFront);
}

export async function listarPacientes() {
  const [pacientes, internacoes, atendimentos] = await Promise.all([
    api.get("/pacientes"),
    api.get("/internacoes"),
    api.get("/consultas"),
  ]);
  const dataHoje = hoje();
  return {
    pacientes: pacientes.map((p) => ({
      ...paraFront(p),
      status: situacaoDe(p, internacoes, atendimentos),
    })),
    consultasHoje: atendimentos.filter((a) => a.data === dataHoje).length,
  };
}

export async function buscarPaciente(id) {
  return paraFront(await api.get(`/pacientes/${id}`));
}

export async function criarPaciente(form) {
  return paraFront(await api.post("/pacientes", paraApi(form)));
}

export async function atualizarPaciente(id, form) {
  return paraFront(await api.put(`/pacientes/${id}`, paraApi(form)));
}

export function excluirPaciente(id) {
  return api.delete(`/pacientes/${id}`);
}
