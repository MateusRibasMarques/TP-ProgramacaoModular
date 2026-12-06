import { api } from "./api";

function paraFront(i) {
  const comAlta = i.status === "ALTA_REGISTRADA";
  return {
    id: i.id,
    pacienteId: i.paciente?.id,
    pacienteNome: i.paciente?.nome ?? "",
    profissionalId: i.profissionalResponsavel?.id,
    profissionalNome: i.profissionalResponsavel?.nome ?? "",
    quartoId: i.quarto?.id,
    quartoNumero: i.quarto?.numero ?? "",
    quartoAndar: i.quarto?.andar ?? "",
    dataEntrada: i.dataEntrada ?? "",
    previsaoAlta: i.dataPrevistaAlta ?? "",
    dataAlta: i.dataEfetivaAlta ?? "",
    observacoes: i.observacoes ?? "",
    comAlta,
    status: comAlta ? "Alta registrada" : "Ativa",
  };
}

export async function listarInternacoes() {
  return (await api.get("/internacoes")).map(paraFront);
}

export async function listarInternacoesDoPaciente(pacienteId) {
  const todas = await listarInternacoes();
  return todas.filter((i) => String(i.pacienteId) === String(pacienteId));
}

export async function listarIdsPacientesInternados() {
  const ativas = await api.get("/internacoes/ativas");
  return new Set(ativas.map((i) => i.paciente?.id));
}

export async function buscarInternacao(id) {
  return paraFront(await api.get(`/internacoes/${id}`));
}

export async function registrarInternacao(form, profissional) {
  const corpo = {
    paciente: { id: Number(form.pacienteId) },
    profissionalResponsavel: { tipo: profissional.tipo, id: profissional.id },
    quarto: { id: Number(form.quartoId) },
    dataEntrada: form.dataEntrada,
    dataPrevistaAlta: form.previsaoAlta,
    observacoes: form.observacoes,
  };
  return paraFront(await api.post("/internacoes", corpo));
}

export async function registrarAlta(id, dataAlta) {
  return paraFront(await api.put(`/internacoes/${id}/alta?dataAlta=${dataAlta}`));
}
