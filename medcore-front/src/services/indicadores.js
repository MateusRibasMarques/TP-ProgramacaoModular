import { api } from "./api";

export function consultasRealizadas(inicio, fim) {
  return api.get(`/indicadores/consultas-realizadas?inicio=${inicio}&fim=${fim}`);
}

export function atendimentosPorModalidade() {
  return api.get("/indicadores/atendimentos-por-modalidade");
}

export function atendimentosPorProfissional() {
  return api.get("/indicadores/atendimentos-por-profissional");
}

export function quartosDisponiveisEOcupados() {
  return api.get("/indicadores/quartos");
}
