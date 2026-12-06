import { useState } from "react";
import { Link } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
  consultasRealizadas,
  atendimentosPorModalidade,
  atendimentosPorProfissional,
  quartosDisponiveisEOcupados,
} from "../../services/indicadores";
import { modalidades } from "../../services/atendimentos";
import { useCarregar } from "../../services/useCarregar";
import { hoje } from "../../services/datas";
import styles from "./Indicadores.module.css";

function carregarIndicadores() {
  return Promise.all([
    atendimentosPorModalidade(),
    atendimentosPorProfissional(),
    quartosDisponiveisEOcupados(),
  ]).then(([porModalidade, porProfissional, quartos]) => ({
    porModalidade,
    porProfissional,
    quartos,
  }));
}

function Barras({ itens }) {
  const maior = Math.max(1, ...itens.map((i) => i.valor));
  if (itens.length === 0) return <p className={styles.vazio}>Nenhum atendimento registrado.</p>;
  return (
    <div>
      {itens.map((i) => (
        <div key={i.rotulo} className={styles.linha}>
          <span>{i.rotulo}</span>
          <div className={styles.barra}>
            <div className={styles.barraFill} style={{ width: `${(i.valor / maior) * 100}%` }} />
          </div>
          <span className={styles.valor}>{i.valor}</span>
        </div>
      ))}
    </div>
  );
}

function primeiroDiaDoMes() {
  return `${hoje().slice(0, 8)}01`;
}

export default function Indicadores() {
  const { dados, carregando, erro } = useCarregar(carregarIndicadores);
  const [inicio, setInicio] = useState(primeiroDiaDoMes);
  const [fim, setFim] = useState(hoje);
  const [periodo, setPeriodo] = useState({ carregando: false, quantidade: null, erro: "" });

  async function consultar(ev) {
    ev.preventDefault();
    setPeriodo({ carregando: true, quantidade: null, erro: "" });
    try {
      const resposta = await consultasRealizadas(inicio, fim);
      setPeriodo({ carregando: false, quantidade: resposta.quantidade, erro: "" });
    } catch (e) {
      setPeriodo({ carregando: false, quantidade: null, erro: e.message });
    }
  }

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando ? "Carregando indicadores..." : `Não foi possível carregar os indicadores: ${erro}`}
          </p>
        </div>
      </Layout>
    );
  }

  const { porModalidade, porProfissional, quartos } = dados;
  const rotuloModalidade = Object.fromEntries(modalidades.map((m) => [m.valor, m.rotulo]));

  const itensModalidade = Object.entries(porModalidade).map(([chave, valor]) => ({
    rotulo: rotuloModalidade[chave] ?? chave,
    valor,
  }));
  const itensProfissional = Object.entries(porProfissional)
    .map(([rotulo, valor]) => ({ rotulo, valor }))
    .sort((a, b) => b.valor - a.valor);
  const totalAtendimentos = itensModalidade.reduce((soma, i) => soma + i.valor, 0);

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <strong>Indicadores</strong>
        </div>

        <div className={styles.head}>
          <h1 className={styles.title}>Indicadores gerenciais</h1>
          <p className={styles.sub}>Acompanhe as atividades realizadas na clínica.</p>
        </div>

        <div className={styles.stats}>
          <div className={styles.stat}>
            <span>Total de atendimentos</span>
            <strong>{totalAtendimentos}</strong>
          </div>
          <div className={styles.stat}>
            <span>Quartos disponíveis</span>
            <strong>{quartos.DISPONIVEL}</strong>
          </div>
          <div className={styles.stat}>
            <span>Quartos ocupados</span>
            <strong>{quartos.OCUPADO}</strong>
          </div>
        </div>

        <div className={styles.grid}>
          <section className={styles.panel}>
            <div className={styles.panelHead}>Consultas realizadas no período</div>
            <div className={styles.panelBody}>
              <form className={styles.periodo} onSubmit={consultar}>
                <label className={styles.campo}>
                  Início
                  <input
                    type="date"
                    className={styles.input}
                    value={inicio}
                    onChange={(e) => setInicio(e.target.value)}
                  />
                </label>
                <label className={styles.campo}>
                  Fim
                  <input
                    type="date"
                    className={styles.input}
                    value={fim}
                    min={inicio}
                    onChange={(e) => setFim(e.target.value)}
                  />
                </label>
                <button type="submit" className={styles.btnPrimary} disabled={periodo.carregando}>
                  Consultar
                </button>
              </form>
              {periodo.erro && <p className={styles.erro}>{periodo.erro}</p>}
              {periodo.quantidade !== null && (
                <p className={styles.resultado}>
                  <strong>{periodo.quantidade}</strong>
                  consulta(s) concluída(s) no período selecionado
                </p>
              )}
            </div>
          </section>

          <section className={styles.panel}>
            <div className={styles.panelHead}>Atendimentos por modalidade</div>
            <div className={styles.panelBody}>
              <Barras itens={itensModalidade} />
            </div>
          </section>

          <section className={styles.panel}>
            <div className={styles.panelHead}>Atendimentos por profissional</div>
            <div className={styles.panelBody}>
              <Barras itens={itensProfissional} />
            </div>
          </section>

          <section className={styles.panel}>
            <div className={styles.panelHead}>Quartos disponíveis e ocupados</div>
            <div className={styles.panelBody}>
              <Barras
                itens={[
                  { rotulo: "Disponíveis", valor: quartos.DISPONIVEL },
                  { rotulo: "Ocupados", valor: quartos.OCUPADO },
                ]}
              />
            </div>
          </section>
        </div>
      </div>
    </Layout>
  );
}
