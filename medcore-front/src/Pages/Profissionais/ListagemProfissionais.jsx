import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import { listarProfissionais, excluirProfissional, tiposProfissional } from "../../services/profissionais";
import { useCarregar } from "../../services/useCarregar";
import styles from "./ListagemProfissionais.module.css";
import { iniciais } from "../../utils/texto";

export default function ListagemProfissionais() {
  const navigate = useNavigate();
  const { dados, carregando, erro, recarregar } = useCarregar(listarProfissionais);
  const [busca, setBusca] = useState("");
  const [especialidade, setEspecialidade] = useState("");
  const [filtros, setFiltros] = useState({ busca: "", especialidade: "" });

  const lista = dados ?? [];

  async function excluir(id) {
    if (!window.confirm("Deseja excluir este profissional?")) return;
    try {
      await excluirProfissional(id);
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
              ? "Carregando profissionais..."
              : `Não foi possível carregar os profissionais: ${erro}`}
          </p>
        </div>
      </Layout>
    );
  }

  const especialidades = [...new Set(lista.map((p) => p.funcao))].sort();
  const termo = filtros.busca.trim().toLowerCase();
  const visiveis = lista.filter((p) => {
    const okBusca =
      !termo || p.nome.toLowerCase().includes(termo) || p.registro.toLowerCase().includes(termo);
    const okEsp = !filtros.especialidade || p.funcao === filtros.especialidade;
    return okBusca && okEsp;
  });

  const cirurgioes = lista.filter((p) => p.tipo === "CIRURGIAO").length;

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <strong>Profissionais</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>Profissionais da saúde</h1>
            <p className={styles.sub}>
              Gerencie os cadastros e as especialidades dos profissionais.
            </p>
          </div>
          <button
            className={styles.btnPrimary}
            onClick={() => navigate("/profissionais/novo")}
          >
            + Novo profissional
          </button>
        </div>

        <div className={styles.stats}>
          <div className={styles.stat}>
            <strong>{lista.length}</strong>
            <span>Total de profissionais</span>
          </div>
          <div className={styles.stat}>
            <strong>{cirurgioes}</strong>
            <span>Cirurgiões</span>
          </div>
          <div className={styles.stat}>
            <strong>{especialidades.length}</strong>
            <span>Especialidades</span>
          </div>
        </div>

        <div className={styles.panel}>
          <div className={styles.panelHead}>
            <h2>Lista de profissionais</h2>
            <div className={styles.filtros}>
              <input
                className={styles.input}
                placeholder="Buscar por nome ou registro"
                value={busca}
                onChange={(e) => setBusca(e.target.value)}
              />
              <select
                className={styles.select}
                value={especialidade}
                onChange={(e) => setEspecialidade(e.target.value)}
              >
                <option value="">Todas as especialidades</option>
                {especialidades.map((e) => (
                  <option key={e} value={e}>
                    {e}
                  </option>
                ))}
              </select>
              <button
                className={styles.btnOutline}
                onClick={() => setFiltros({ busca, especialidade })}
              >
                Filtrar
              </button>
            </div>
          </div>

          <div className={styles.tableWrap}>
            <table className={styles.table}>
              <thead>
                <tr>
                  <th>Profissional</th>
                  <th>Registro profissional</th>
                  <th>Especialidade</th>
                  <th>Telefone</th>
                  <th>E-mail</th>
                  <th>Ações</th>
                </tr>
              </thead>
              <tbody>
                {visiveis.map((p) => (
                  <tr key={p.id}>
                    <td>
                      <div className={styles.pessoa}>
                        <span className={styles.avatar}>{iniciais(p.nome)}</span>
                        <div>
                          <div className={styles.nome}>{p.nome}</div>
                          <div className={styles.meta}>
                            {tiposProfissional.find((t) => t.valor === p.tipo)?.rotulo}
                          </div>
                        </div>
                      </div>
                    </td>
                    <td>{p.registro}</td>
                    <td>
                      <span className={styles.badge}>{p.funcao}</span>
                    </td>
                    <td>{p.telefone}</td>
                    <td>{p.email}</td>
                    <td>
                      <div className={styles.acoes}>
                        <button
                          className={styles.btnMini}
                          onClick={() => navigate(`/profissionais/editar/${p.id}`)}
                        >
                          Editar
                        </button>
                        {p.tipo === "CIRURGIAO" && (
                          <button
                            className={styles.btnMini}
                            onClick={() => navigate(`/consultas?profissionalId=${p.id}&modalidade=CIRURGIA`)}
                          >
                            Procedimentos
                          </button>
                        )}
                        <button
                          className={`${styles.btnMini} ${styles.btnDanger}`}
                          onClick={() => excluir(p.id)}
                        >
                          Excluir
                        </button>
                      </div>
                    </td>
                  </tr>
                ))}
                {visiveis.length === 0 && (
                  <tr>
                    <td colSpan={6} className={styles.vazio}>
                      Nenhum profissional encontrado.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>

          <div className={styles.footer}>
            Mostrando {visiveis.length} de {lista.length} profissionais
          </div>
        </div>
      </div>
    </Layout>
  );
}