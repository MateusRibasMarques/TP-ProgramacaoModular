import { useCallback, useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
  listarAtendimentos,
  executarAcao,
  registrarObservacoes,
  modalidades,
  grupos,
} from "../../services/atendimentos";
import { listarProfissionais } from "../../services/profissionais";
import { useCarregar } from "../../services/useCarregar";
import { formatData } from "../../services/datas";
import styles from "./ListagemConsultas.module.css";

const abas = ["Todas", ...grupos];

const rotuloAba = {
  Todas: "Todos",
  Agendado: "Agendados",
  Aguardando: "Aguardando",
  "Em andamento": "Em andamento",
  Concluído: "Concluídos",
  Cancelado: "Cancelados",
};

export default function ListagemConsultas() {
  const navigate = useNavigate();
  const [parametros] = useSearchParams();
  const [aba, setAba] = useState("Todas");
  const [busca, setBusca] = useState("");
  const [profissionalId, setProfissionalId] = useState(parametros.get("profissionalId") ?? "");
  const [modalidade, setModalidade] = useState(parametros.get("modalidade") ?? "");

  const carregarAtendimentos = useCallback(
    () => listarAtendimentos({ profissionalId, modalidade }),
    [profissionalId, modalidade]
  );
  const { dados, carregando, erro, recarregar } = useCarregar(carregarAtendimentos);
  const { dados: profissionais } = useCarregar(listarProfissionais);

  const [dialogo, setDialogo] = useState(null);
  const [enviando, setEnviando] = useState(false);

  const lista = dados ?? [];

  async function acionar(atendimento, acao) {
    if (acao.valor === "CONCLUIR") {
      setDialogo({ atendimento, acao, texto: "", erro: "" });
      return;
    }
    if (acao.perigo && !window.confirm(`${acao.rotulo}: ${atendimento.pacienteNome} em ${formatData(atendimento.data)} às ${atendimento.hora}?`)) {
      return;
    }
    try {
      await executarAcao(atendimento.id, acao);
      recarregar();
    } catch (e) {
      alert(e.message);
    }
  }

  function abrirObservacoes(atendimento) {
    setDialogo({ atendimento, acao: null, texto: atendimento.observacoes, erro: "" });
  }

  async function confirmarDialogo() {
    const { atendimento, acao, texto } = dialogo;
    if (!acao && !texto.trim()) {
      setDialogo({ ...dialogo, erro: "Escreva as observações antes de salvar." });
      return;
    }
    setEnviando(true);
    try {
      if (acao) await executarAcao(atendimento.id, acao, texto);
      else await registrarObservacoes(atendimento.id, texto.trim());
      setDialogo(null);
      recarregar();
    } catch (e) {
      setDialogo({ ...dialogo, erro: e.message });
    } finally {
      setEnviando(false);
    }
  }

  function contar(grupo) {
    return grupo === "Todas" ? lista.length : lista.filter((c) => c.grupo === grupo).length;
  }

  const termo = busca.trim().toLowerCase();
  const visiveis = lista
    .filter((c) => aba === "Todas" || c.grupo === aba)
    .filter(
      (c) =>
        !termo ||
        c.pacienteNome.toLowerCase().includes(termo) ||
        c.profissionalNome.toLowerCase().includes(termo) ||
        c.detalhe.toLowerCase().includes(termo)
    );

  if (modalidade !== "EMERGENCIA") {
    visiveis.sort((a, b) => (b.data + b.hora).localeCompare(a.data + a.hora));
  }

  const classeGrupo = {
    Agendado: styles.agendada,
    Aguardando: styles.aguardando,
    "Em andamento": styles.andamento,
    Concluído: styles.realizada,
    Cancelado: styles.cancelada,
  };

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <strong>Consultas</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>Consultas e atendimentos</h1>
            <p className={styles.sub}>
              Visão geral e gerenciamento dos atendimentos da clínica.
            </p>
          </div>
          <button
            className={styles.btnPrimary}
            onClick={() => navigate("/consultas/agendar")}
          >
            + Agendar atendimento
          </button>
        </div>

        <div className={styles.stats}>
          {grupos.map((g) => (
            <div key={g} className={styles.stat}>
              <span>{rotuloAba[g]}</span>
              <strong>{contar(g)}</strong>
            </div>
          ))}
        </div>

        <div className={styles.panel}>
          <div className={styles.tabsBar}>
            <div className={styles.tabs}>
              {abas.map((a) => (
                <button
                  key={a}
                  className={aba === a ? `${styles.tab} ${styles.tabAtiva}` : styles.tab}
                  onClick={() => setAba(a)}
                >
                  {rotuloAba[a]}
                  <span className={styles.count}>{contar(a)}</span>
                </button>
              ))}
            </div>
            <input
              className={styles.input}
              placeholder="Buscar paciente, profissional ou motivo"
              value={busca}
              onChange={(e) => setBusca(e.target.value)}
            />
          </div>

          <div className={styles.filtros}>
            <select
              className={styles.input}
              value={modalidade}
              onChange={(e) => setModalidade(e.target.value)}
            >
              <option value="">Todas as modalidades</option>
              {modalidades.map((m) => (
                <option key={m.valor} value={m.valor}>
                  {m.rotulo}
                  {m.valor === "EMERGENCIA" ? " (por prioridade)" : ""}
                </option>
              ))}
            </select>
            <select
              className={styles.input}
              value={profissionalId}
              onChange={(e) => setProfissionalId(e.target.value)}
            >
              <option value="">Todos os profissionais</option>
              {(profissionais ?? []).map((p) => (
                <option key={p.id} value={p.id}>
                  {p.nome}
                </option>
              ))}
            </select>
          </div>

          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Data e horário</th>
                  <th>Paciente</th>
                  <th>Profissional</th>
                  <th>Modalidade</th>
                  <th>Motivo</th>
                  <th>Status</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {carregando && (
                  <tr>
                    <td colSpan={7} className={styles.vazio}>
                      Carregando atendimentos...
                    </td>
                  </tr>
                )}
                {!carregando && erro && (
                  <tr>
                    <td colSpan={7} className={`${styles.vazio} ${styles.erro}`}>
                      Não foi possível carregar os atendimentos: {erro}{" "}
                      <button className={styles.btnMini} onClick={recarregar}>
                        Tentar novamente
                      </button>
                    </td>
                  </tr>
                )}
                {!carregando && !erro && visiveis.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <div className={styles.nome}>{formatData(c.data)}</div>
                      <div className={styles.meta}>
                        {c.hora}
                        {c.horaFim && ` – ${c.horaFim}`}
                      </div>
                    </td>
                    <td>{c.pacienteNome}</td>
                    <td>{c.profissionalNome}</td>
                    <td>
                      {c.modalidadeRotulo}
                      {c.consultaOrigemId && <div className={styles.meta}>Encaminhamento</div>}
                    </td>
                    <td className={styles.motivo} title={[c.detalhe, c.observacoes].filter(Boolean).join(" — ")}>
                      {c.detalhe}
                      {(c.observacoes || c.observacoesPosOperatorias) && (
                        <div className={styles.meta}>
                          {c.observacoesPosOperatorias || c.observacoes}
                        </div>
                      )}
                    </td>
                    <td>
                      <span className={`${styles.badge} ${classeGrupo[c.grupo]}`}>
                        {c.situacaoRotulo}
                      </span>
                    </td>
                    <td>
                      <div className={styles.acoes}>
                        {c.acoes.map((acao) => (
                          <button
                            key={acao.valor}
                            className={acao.perigo ? `${styles.btnMini} ${styles.btnDanger}` : styles.btnMini}
                            onClick={() => acionar(c, acao)}
                          >
                            {acao.rotulo}
                          </button>
                        ))}
                        {c.modalidade === "CONSULTA_ROTINA" &&
                          (c.situacao === "EM_ATENDIMENTO" || c.situacao === "CONCLUIDA") && (
                            <button
                              className={styles.btnMini}
                              onClick={() => navigate(`/consultas/agendar?encaminhar=${c.id}`)}
                            >
                              Encaminhar
                            </button>
                          )}
                        <button className={styles.btnMini} onClick={() => abrirObservacoes(c)}>
                          Observações
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
                {!carregando && !erro && visiveis.length === 0 && (
                  <tr>
                    <td colSpan={7} className={styles.vazio}>
                      Nenhum atendimento encontrado.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <div className={styles.footer}>
            Mostrando {visiveis.length} de {lista.length} atendimentos
          </div>
        </div>

        {dialogo && (
          <div className={styles.fundo} role="dialog" aria-modal="true">
            <div className={styles.dialogo}>
              <h2 className={styles.dialogoTitulo}>
                {dialogo.acao ? "Concluir atendimento" : "Observações do atendimento"}
              </h2>
              <p className={styles.sub}>
                {dialogo.atendimento.pacienteNome} · {dialogo.atendimento.modalidadeRotulo} ·{" "}
                {formatData(dialogo.atendimento.data)} às {dialogo.atendimento.hora}
              </p>
              <label className={styles.dialogoLabel} htmlFor="texto-dialogo">
                {dialogo.acao
                  ? dialogo.atendimento.modalidade === "CIRURGIA"
                    ? "Observações pós-operatórias (opcional)"
                    : "Observações da consulta (opcional)"
                  : "Observações"}
              </label>
              <textarea
                id="texto-dialogo"
                className={styles.textarea}
                rows={5}
                value={dialogo.texto}
                onChange={(e) => setDialogo({ ...dialogo, texto: e.target.value, erro: "" })}
              />
              {dialogo.erro && <p className={styles.erro}>{dialogo.erro}</p>}
              <div className={styles.dialogoAcoes}>
                <button className={styles.btnMini} onClick={() => setDialogo(null)} disabled={enviando}>
                  Voltar
                </button>
                <button className={styles.btnPrimary} onClick={confirmarDialogo} disabled={enviando}>
                  {enviando ? "Salvando..." : dialogo.acao ? "Concluir" : "Salvar observações"}
                </button>
              </div>
            </div>
          </div>
        )}
      </div>
    </Layout>
  );
}
