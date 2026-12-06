import { useCallback, useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
  listarAtendimentos,
  atualizarStatusConsulta,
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
  const [aba, setAba] = useState("Todas");
  const [busca, setBusca] = useState("");
  const [profissionalId, setProfissionalId] = useState("");
  const [modalidade, setModalidade] = useState("");

  const carregarAtendimentos = useCallback(
    () => listarAtendimentos({ profissionalId, modalidade }),
    [profissionalId, modalidade]
  );
  const { dados, carregando, erro, recarregar } = useCarregar(carregarAtendimentos);
  const { dados: profissionais } = useCarregar(listarProfissionais);

  const lista = dados ?? [];

  async function mudarStatus(id, status) {
    try {
      await atualizarStatusConsulta(id, status);
      recarregar();
    } catch (e) {
      alert(e.message);
    }
  }

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando
              ? "Carregando atendimentos..."
              : `Não foi possível carregar os atendimentos: ${erro}`}
          </p>
        </div>
      </Layout>
    );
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
                {visiveis.map((c) => (
                  <tr key={c.id}>
                    <td>
                      <div className={styles.nome}>{formatData(c.data)}</div>
                      <div className={styles.meta}>{c.hora}</div>
                    </td>
                    <td>{c.pacienteNome}</td>
                    <td>{c.profissionalNome}</td>
                    <td>{c.modalidadeRotulo}</td>
                    <td className={styles.motivo}>{c.detalhe}</td>
                    <td>
                      <span className={`${styles.badge} ${classeGrupo[c.grupo]}`}>
                        {c.situacaoRotulo}
                      </span>
                    </td>
                    <td>
                      <div className={styles.acoes}>
                        {c.ehConsulta && (c.situacao === "AGENDADA" || c.situacao === "CONFIRMADA") && (
                          <>
                            <button
                              className={styles.btnMini}
                              onClick={() => mudarStatus(c.id, "EM_ATENDIMENTO")}
                            >
                              Iniciar
                            </button>
                            <button
                              className={`${styles.btnMini} ${styles.btnDanger}`}
                              onClick={() => mudarStatus(c.id, "CANCELADA")}
                            >
                              Cancelar
                            </button>
                          </>
                        )}
                        {c.ehConsulta && c.situacao === "EM_ATENDIMENTO" && (
                          <button
                            className={styles.btnMini}
                            onClick={() => mudarStatus(c.id, "CONCLUIDA")}
                          >
                            Concluir
                          </button>
                        )}
                      </div>
                    </td>
                  </tr>
                ))}
                {visiveis.length === 0 && (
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
      </div>
    </Layout>
  );
}
