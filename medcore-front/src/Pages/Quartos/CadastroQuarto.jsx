import React, { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
  listarQuartos,
  buscarQuarto,
  criarQuarto,
  atualizarQuarto,
  tiposQuarto,
  limiteLeitos,
} from "../../services/quartos";
import { useCarregar } from "../../services/useCarregar";
import styles from "./CadastroQuarto.module.css";
import Campo from "../../Components/Campo/Campo";

const vazio = {
  numero: "",
  andar: "",
  capacidade: "",
  tipo: "Enfermaria",
};

function FormularioQuarto({ id, inicial, quartos }) {
  const navigate = useNavigate();
  const editando = Boolean(id);

  const [form, setForm] = useState(() =>
    inicial ? { ...inicial, capacidade: String(inicial.capacidade) } : vazio
  );
  const [erros, setErros] = useState({});
  const [erroApi, setErroApi] = useState("");
  const [salvando, setSalvando] = useState(false);

  const ocupados = inicial?.ocupados ?? 0;

  function alterar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }));
    setErros((e) => ({ ...e, [campo]: "" }));
  }

  function validar() {
    const e = {};
    const numero = form.numero.trim();
    const capacidade = Number(form.capacidade);
    if (!numero) e.numero = "Informe o número do quarto";
    else if (quartos.some((q) => q.numero === numero && String(q.id) !== String(id)))
      e.numero = "Já existe um quarto com este número";
    if (form.andar === "") e.andar = "Informe o andar";
    if (!Number.isInteger(capacidade) || capacidade < 1)
      e.capacidade = "Informe ao menos 1 leito";
    else if (capacidade > limiteLeitos[form.tipo])
      e.capacidade = `Quartos do tipo ${form.tipo} comportam no máximo ${limiteLeitos[form.tipo]} ${limiteLeitos[form.tipo] === 1 ? "leito" : "leitos"}`;
    else if (capacidade < ocupados)
      e.capacidade = `Há ${ocupados} paciente(s) internado(s) neste quarto`;
    setErros(e);
    return Object.keys(e).length === 0;
  }

  async function salvar(ev) {
    ev.preventDefault();
    if (!validar()) return;
    setSalvando(true);
    setErroApi("");
    const dados = { ...form, numero: form.numero.trim() };
    try {
      if (editando) await atualizarQuarto(id, dados);
      else await criarQuarto(dados);
      navigate("/quartos");
    } catch (e) {
      setErroApi(e.message);
      setSalvando(false);
    }
  }

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <Link to="/quartos">Quartos</Link> /{" "}
          <strong>{editando ? "Editar" : "Cadastro"}</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>
              {editando ? `Editar quarto ${form.numero}` : "Cadastro de quarto"}
            </h1>
            <p className={styles.sub}>Gerencie os dados do quarto e sua capacidade de leitos.</p>
          </div>
          <button
            type="button"
            className={styles.btnOutline}
            onClick={() => navigate("/quartos")}
          >
            ‹ Voltar
          </button>
        </div>

        <form className={styles.card} onSubmit={salvar} noValidate>
          <div className={styles.cardHead}>Dados do quarto</div>
          <div className={styles.grid}>
            <Campo label="Número do quarto" erro={erros.numero}>
              <input
                className={styles.input}
                value={form.numero}
                onChange={(e) => alterar("numero", e.target.value)}
                placeholder="Ex.: 104"
              />
            </Campo>
            <Campo label="Andar" erro={erros.andar}>
              <input
                type="number"
                min="0"
                className={styles.input}
                value={form.andar}
                onChange={(e) => alterar("andar", e.target.value)}
                placeholder="Ex.: 1"
              />
            </Campo>
            <Campo label="Capacidade (leitos)" erro={erros.capacidade}>
              <input
                type="number"
                min="1"
                max={limiteLeitos[form.tipo]}
                className={styles.input}
                value={form.capacidade}
                onChange={(e) => alterar("capacidade", e.target.value)}
                placeholder="Ex.: 2"
              />
            </Campo>
            <Campo label="Tipo">
              <select
                className={styles.input}
                value={form.tipo}
                onChange={(e) => alterar("tipo", e.target.value)}
              >
                {tiposQuarto.map((t) => (
                  <option key={t} value={t}>
                    {t}
                  </option>
                ))}
              </select>
            </Campo>
          </div>

          {editando && (
            <div className={styles.aviso}>
              Situação atual: {ocupados} {ocupados === 1 ? "leito ocupado" : "leitos ocupados"}.
            </div>
          )}

          {erroApi && <div className={styles.erro}>{erroApi}</div>}

          <div className={styles.rodape}>
            <button
              type="button"
              className={styles.btnOutline}
              onClick={() => navigate("/quartos")}
            >
              Cancelar
            </button>
            <button type="submit" className={styles.btnPrimary} disabled={salvando}>
              {editando ? "Salvar alterações" : "Cadastrar quarto"}
            </button>
          </div>
        </form>
      </div>
    </Layout>
  );
}

export default function CadastroQuarto() {
  const { id } = useParams();
  const carregarDados = React.useCallback(
    async () => ({
      quartos: await listarQuartos(),
      inicial: id ? await buscarQuarto(id) : null,
    }),
    [id]
  );
  const { dados, carregando, erro } = useCarregar(carregarDados);

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando ? "Carregando..." : `Não foi possível carregar o quarto: ${erro}`}
          </p>
          <Link to="/quartos">‹ Voltar para quartos</Link>
        </div>
      </Layout>
    );
  }

  return <FormularioQuarto id={id} inicial={dados.inicial} quartos={dados.quartos} />;
}
