import { api } from "./api";

export const tiposQuarto = ["Enfermaria", "Apartamento", "UTI"];

export const limiteLeitos = { Enfermaria: 6, Apartamento: 2, UTI: 1 };

const tipoParaApi = { Enfermaria: "ENFERMARIA", Apartamento: "APARTAMENTO", UTI: "UTI" };
const tipoParaFront = { ENFERMARIA: "Enfermaria", APARTAMENTO: "Apartamento", UTI: "UTI" };

function paraFront(q) {
  const capacidade = q.capacidadeMaxima;
  const ocupados = q.ocupacaoAtual ?? 0;
  return {
    id: q.id,
    numero: q.numero,
    andar: String(q.andar ?? ""),
    capacidade,
    tipo: tipoParaFront[q.tipo] ?? q.tipo,
    ocupados,
    livres: q.leitosLivres ?? Math.max(0, capacidade - ocupados),
    status: q.situacao === "OCUPADO" ? "Ocupado" : "Disponível",
  };
}

function paraApi(form) {
  return {
    numero: form.numero,
    andar: String(form.andar),
    capacidadeMaxima: Number(form.capacidade),
    tipo: tipoParaApi[form.tipo],
  };
}

export async function listarQuartos() {
  return (await api.get("/quartos")).map(paraFront);
}

export async function listarQuartosDisponiveis() {
  return (await api.get("/quartos/disponiveis")).map(paraFront);
}

export async function buscarQuarto(id) {
  return paraFront(await api.get(`/quartos/${id}`));
}

export async function criarQuarto(form) {
  return paraFront(await api.post("/quartos", paraApi(form)));
}

export async function atualizarQuarto(id, form) {
  return paraFront(await api.put(`/quartos/${id}`, paraApi(form)));
}

export function excluirQuarto(id) {
  return api.delete(`/quartos/${id}`);
}
