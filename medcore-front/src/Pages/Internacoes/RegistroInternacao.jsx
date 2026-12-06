import { useCallback, useState } from "react";
import { Link, useNavigate, useParams, useSearchParams } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
  buscarInternacao,
  listarIdsPacientesInternados,
  registrarInternacao,
  registrarAlta,
} from "../../services/internacoes";
import { listarQuartosDisponiveis } from "../../services/quartos";
import { listarPacientesBasico } from "../../services/pacientes";
import { listarProfissionais } from "../../services/profissionais";
import { useCarregar } from "../../services/useCarregar";
import { formatData, hoje } from "../../services/datas";
import styles from "./RegistroInternacao.module.css";
import Campo from "../../Components/Campo/Campo";

function carregarOpcoes() {
  return Promise.all([
    listarPacientesBasico(),
    listarProfissionais(),
    listarQuartosDisponiveis(),
    listarIdsPacientesInternados(),
  ]).then(([pacientes, profissionais, quartos, internados]) => ({
    pacientes: pacientes.filter((p) => !internados.has(p.id)),
    profissionais,
    quartos,
  }));
}

function NovaInternacao({ pacientes, profissionais, quartos }) {
  const navigate = useNavigate();
  const [form, setForm] = useState({
    pacienteId: "",
    profissionalId: "",
    quartoId: "",
    dataEntrada: hoje(),
    previsaoAlta: "",
    observacoes: "",
  });
  const [erros, setErros] = useState({});
  const [erroApi, setErroApi] = useState("");
  const [salvando, setSalvando] = useState(false);

  const quartosOrdenados = [...quartos].sort((a, b) =>
    a.numero.localeCompare(b.numero, undefined, { numeric: true })
  );

  function alterar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }));
    setErros((e) => ({ ...e, [campo]: "" }));
  }

  function validar() {
    const e = {};
    if (!form.pacienteId) e.pacienteId = "Selecione o paciente";
    if (!form.profissionalId) e.profissionalId = "Selecione o profissional";
    if (!form.quartoId) e.quartoId = "Selecione um quarto disponível";
    if (!form.dataEntrada) e.dataEntrada = "Informe a data de entrada";
    else if (form.dataEntrada > hoje()) e.dataEntrada = "A data de entrada não pode ser futura";
    if (!form.previsaoAlta) e.previsaoAlta = "Informe a previsão de alta";
    else if (form.dataEntrada && form.previsaoAlta < form.dataEntrada)
      e.previsaoAlta = "A previsão deve ser após a entrada";
    setErros(e);
    return Object.keys(e).length === 0;
  }

  async function salvar(ev) {
    ev.preventDefault();
    if (!validar()) return;
    const profissional = profissionais.find((p) => String(p.id) === form.profissionalId);
    setSalvando(true);
    setErroApi("");
    try {
      await registrarInternacao(form, profissional);
      navigate("/internacoes");
    } catch (e) {
      setErroApi(e.message);
      setSalvando(false);
    }
  }

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <Link to="/internacoes">Internações</Link> /{" "}
          <strong>Registro</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>Registro de internação</h1>
            <p className={styles.sub}>
              Preencha os dados para internar um paciente em um quarto disponível.
            </p>
          </div>
          <button
            type="button"
            className={styles.btnOutline}
            onClick={() => navigate("/internacoes")}
          >
            ‹ Voltar
          </button>
        </div>

        <form className={styles.card} onSubmit={salvar} noValidate>
          <div className={styles.cardHead}>Dados da internação</div>
          <div className={styles.grid}>
            <Campo label="Paciente" erro={erros.pacienteId}>
              <select
                className={styles.input}
                value={form.pacienteId}
                onChange={(e) => alterar("pacienteId", e.target.value)}
              >
                <option value="">Selecione o paciente</option>
                {pacientes.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome}
                  </option>
                ))}
              </select>
              {pacientes.length === 0 && (
                <span className={styles.erro}>Todos os pacientes cadastrados já estão internados.</span>
              )}
            </Campo>
            <Campo label="Profissional responsável" erro={erros.profissionalId}>
              <select
                className={styles.input}
                value={form.profissionalId}
                onChange={(e) => alterar("profissionalId", e.target.value)}
              >
                <option value="">Selecione o profissional</option>
                {profissionais.map((p) => (
                  <option key={p.id} value={p.id}>
                    {p.nome} — {p.funcao}
                  </option>
                ))}
              </select>
            </Campo>
            <div className={styles.full}>
              <Campo label="Quarto disponível" erro={erros.quartoId}>
                <select
                  className={styles.input}
                  value={form.quartoId}
                  onChange={(e) => alterar("quartoId", e.target.value)}
                >
                  <option value="">Selecione o quarto</option>
                  {quartosOrdenados.map((q) => (
                    <option key={q.id} value={q.id}>
                      Quarto {q.numero} — {q.andar}º andar · {q.tipo} ({q.livres}{" "}
                      {q.livres === 1 ? "leito livre" : "leitos livres"})
                    </option>
                  ))}
                </select>
              </Campo>
              {quartos.length === 0 && (
                <span className={styles.erro}>Não há quartos com leitos livres no momento.</span>
              )}
            </div>
            <Campo label="Data de entrada" erro={erros.dataEntrada}>
              <input
                type="date"
                className={styles.input}
                value={form.dataEntrada}
                max={hoje()}
                onChange={(e) => alterar("dataEntrada", e.target.value)}
              />
            </Campo>
            <Campo label="Previsão de alta" erro={erros.previsaoAlta}>
              <input
                type="date"
                className={styles.input}
                value={form.previsaoAlta}
                min={form.dataEntrada}
                onChange={(e) => alterar("previsaoAlta", e.target.value)}
              />
            </Campo>
            <div className={styles.full}>
              <Campo label="Observações">
                <textarea
                  className={`${styles.input} ${styles.textarea}`}
                  value={form.observacoes}
                  onChange={(e) => alterar("observacoes", e.target.value)}
                  placeholder="Motivo da internação, condutas, cuidados especiais..."
                  rows={4}
                />
              </Campo>
            </div>
          </div>

          {erroApi && <div className={styles.erro}>{erroApi}</div>}

          <div className={styles.rodape}>
            <button
              type="button"
              className={styles.btnOutline}
              onClick={() => navigate("/internacoes")}
            >
              Cancelar
            </button>
            <button type="submit" className={styles.btnPrimary} disabled={salvando}>
              Registrar internação
            </button>
          </div>
        </form>
      </div>
    </Layout>
  );
}

function DetalheInternacao({ internacao }) {
  const navigate = useNavigate();
  const [params] = useSearchParams();
  const [daAlta, setDaAlta] = useState(params.get("alta") === "1");
  const [dataAlta, setDataAlta] = useState(hoje());
  const [erro, setErro] = useState("");
  const [salvando, setSalvando] = useState(false);

  async function confirmarAlta(ev) {
    ev.preventDefault();
    if (!dataAlta) {
      setErro("Informe a data da alta");
      return;
    }
    if (dataAlta < internacao.dataEntrada) {
      setErro("A alta deve ser após a entrada");
      return;
    }
    if (dataAlta > hoje()) {
      setErro("A data da alta não pode ser futura");
      return;
    }
    setSalvando(true);
    setErro("");
    try {
      await registrarAlta(internacao.id, dataAlta);
      navigate("/internacoes");
    } catch (e) {
      setErro(e.message);
      setSalvando(false);
    }
  }

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <Link to="/internacoes">Internações</Link> /{" "}
          <strong>Detalhes</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>Internação e alta</h1>
            <p className={styles.sub}>
              Dados da internação de {internacao.pacienteNome}
              {internacao.comAlta ? " (alta registrada)." : "."}
            </p>
          </div>
          <button
            type="button"
            className={styles.btnOutline}
            onClick={() => navigate("/internacoes")}
          >
            ‹ Voltar
          </button>
        </div>

        <form className={styles.card} onSubmit={confirmarAlta} noValidate>
          <div className={styles.cardHead}>Dados da internação</div>
          <div className={styles.grid}>
            <Campo label="Paciente">
              <input className={styles.input} value={internacao.pacienteNome} disabled readOnly />
            </Campo>
            <Campo label="Profissional responsável">
              <input
                className={styles.input}
                value={internacao.profissionalNome}
                disabled
                readOnly
              />
            </Campo>
            <Campo label="Quarto">
              <input
                className={styles.input}
                value={`Quarto ${internacao.quartoNumero} — ${internacao.quartoAndar}º andar`}
                disabled
                readOnly
              />
            </Campo>
            <Campo label="Data de entrada">
              <input
                className={styles.input}
                value={formatData(internacao.dataEntrada)}
                disabled
                readOnly
              />
            </Campo>
            <Campo label="Previsão de alta">
              <input
                className={styles.input}
                value={formatData(internacao.previsaoAlta)}
                disabled
                readOnly
              />
            </Campo>
            {internacao.comAlta && (
              <Campo label="Data da alta">
                <input
                  className={styles.input}
                  value={formatData(internacao.dataAlta)}
                  disabled
                  readOnly
                />
              </Campo>
            )}
            <div className={styles.full}>
              <Campo label="Observações">
                <textarea
                  className={`${styles.input} ${styles.textarea}`}
                  value={internacao.observacoes}
                  disabled
                  readOnly
                  rows={4}
                />
              </Campo>
            </div>
          </div>

          {!internacao.comAlta && (
            <>
              <div className={styles.cardHead}>Alta</div>
              <div className={styles.grid}>
                <label className={`${styles.full} ${styles.check}`}>
                  <input
                    type="checkbox"
                    checked={daAlta}
                    onChange={(e) => setDaAlta(e.target.checked)}
                  />
                  <span>
                    Registrar alta do paciente
                    <small>O leito será liberado e a internação ficará como “Alta registrada”.</small>
                  </span>
                </label>
                {daAlta && (
                  <Campo label="Data da alta">
                    <input
                      type="date"
                      className={styles.input}
                      value={dataAlta}
                      min={internacao.dataEntrada}
                      max={hoje()}
                      onChange={(e) => setDataAlta(e.target.value)}
                    />
                  </Campo>
                )}
              </div>
            </>
          )}

          {erro && <div className={styles.erro}>{erro}</div>}

          <div className={styles.rodape}>
            <button
              type="button"
              className={styles.btnOutline}
              onClick={() => navigate("/internacoes")}
            >
              Voltar
            </button>
            {!internacao.comAlta && daAlta && (
              <button type="submit" className={styles.btnPrimary} disabled={salvando}>
                Registrar alta
              </button>
            )}
          </div>
        </form>
      </div>
    </Layout>
  );
}

export default function RegistroInternacao() {
  const { id } = useParams();
  const carregarDados = useCallback(
    async () => (id ? { internacao: await buscarInternacao(id) } : await carregarOpcoes()),
    [id]
  );
  const { dados, carregando, erro } = useCarregar(carregarDados);

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando ? "Carregando..." : `Não foi possível carregar os dados: ${erro}`}
          </p>
          <Link to="/internacoes">‹ Voltar para internações</Link>
        </div>
      </Layout>
    );
  }

  if (id) return <DetalheInternacao internacao={dados.internacao} />;
  return (
    <NovaInternacao
      pacientes={dados.pacientes}
      profissionais={dados.profissionais}
      quartos={dados.quartos}
    />
  );
}
