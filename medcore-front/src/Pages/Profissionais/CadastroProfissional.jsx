import React, { useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
  buscarProfissional,
  criarProfissional,
  atualizarProfissional,
  tiposProfissional,
} from "../../services/profissionais";
import { useCarregar } from "../../services/useCarregar";
import styles from "./CadastroProfissional.module.css";

const sugestoesEspecialidade = [
  "Cardiologia",
  "Dermatologia",
  "Pediatria",
  "Ortopedia",
  "Ginecologia",
  "Neurologia",
];

const sugestoesAreaCirurgica = ["Cardíaca", "Ortopédica", "Neurológica", "Geral", "Plástica"];

const vazio = {
  nome: "",
  telefone: "",
  email: "",
  registro: "",
  tipo: "CLINICO_GERAL",
  especialidade: "",
  areaCirurgica: "",
};

function maskTelefone(v) {
  const n = v.replace(/\D/g, "").slice(0, 11);
  if (n.length <= 2) return n;
  if (n.length <= 6) return `(${n.slice(0, 2)}) ${n.slice(2)}`;
  if (n.length <= 10) return `(${n.slice(0, 2)}) ${n.slice(2, 6)}-${n.slice(6)}`;
  return `(${n.slice(0, 2)}) ${n.slice(2, 7)}-${n.slice(7)}`;
}

function Campo({ label, erro, children }) {
  return (
    <label className={styles.campo}>
      <span className={styles.label}>{label}</span>
      {children}
      {erro && <span className={styles.erro}>{erro}</span>}
    </label>
  );
}

function FormularioProfissional({ id, inicial }) {
  const navigate = useNavigate();
  const editando = Boolean(id);

  const [form, setForm] = useState(() => (inicial ? { ...vazio, ...inicial } : vazio));
  const [erros, setErros] = useState({});
  const [erroApi, setErroApi] = useState("");
  const [salvando, setSalvando] = useState(false);

  function alterar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }));
    setErros((e) => ({ ...e, [campo]: "" }));
  }

  function validar() {
    const e = {};
    if (form.nome.trim().length < 5) e.nome = "Informe o nome completo";
    if (form.telefone.length < 14) e.telefone = "Telefone inválido";
    if (!/^\S+@\S+\.\S+$/.test(form.email)) e.email = "E-mail inválido";
    if (!form.registro.trim()) e.registro = "Informe o registro profissional";
    if (form.tipo === "ESPECIALISTA" && !form.especialidade.trim())
      e.especialidade = "Informe a especialidade";
    if (form.tipo === "CIRURGIAO" && !form.areaCirurgica.trim())
      e.areaCirurgica = "Informe a área de atuação cirúrgica";
    setErros(e);
    return Object.keys(e).length === 0;
  }

  async function salvar(ev) {
    ev.preventDefault();
    if (!validar()) return;
    setSalvando(true);
    setErroApi("");
    const dados = {
      ...form,
      nome: form.nome.trim(),
      registro: form.registro.trim(),
      especialidade: form.especialidade.trim(),
      areaCirurgica: form.areaCirurgica.trim(),
    };
    try {
      if (editando) await atualizarProfissional(id, dados);
      else await criarProfissional(dados);
      navigate("/profissionais");
    } catch (e) {
      setErroApi(e.message);
      setSalvando(false);
    }
  }

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <Link to="/profissionais">Profissionais</Link> /{" "}
          <strong>{editando ? "Editar" : "Cadastro"}</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>
              {editando ? "Editar profissional" : "Cadastro de profissional"}
            </h1>
            <p className={styles.sub}>
              Preencha os dados do profissional da saúde.
            </p>
          </div>
          <button
            type="button"
            className={styles.btnOutline}
            onClick={() => navigate("/profissionais")}
          >
            ‹ Voltar
          </button>
        </div>

        <form className={styles.card} onSubmit={salvar} noValidate>
          <div className={styles.cardHead}>Dados pessoais</div>
          <div className={styles.grid}>
            <div className={styles.full}>
              <Campo label="Nome completo" erro={erros.nome}>
                <input
                  className={styles.input}
                  value={form.nome}
                  onChange={(e) => alterar("nome", e.target.value)}
                  placeholder="Ex.: Dra. Maria Souza"
                />
              </Campo>
            </div>
            <Campo label="Telefone" erro={erros.telefone}>
              <input
                className={styles.input}
                value={form.telefone}
                onChange={(e) => alterar("telefone", maskTelefone(e.target.value))}
                placeholder="(00) 00000-0000"
              />
            </Campo>
            <Campo label="E-mail" erro={erros.email}>
              <input
                className={styles.input}
                value={form.email}
                onChange={(e) => alterar("email", e.target.value)}
                placeholder="nome@clinicavida.com"
              />
            </Campo>
          </div>

          <div className={styles.cardHead}>Dados profissionais</div>
          <div className={styles.grid}>
            <Campo label="Registro profissional" erro={erros.registro}>
              <input
                className={styles.input}
                value={form.registro}
                onChange={(e) => alterar("registro", e.target.value)}
                placeholder="Ex.: CRM-MG 48213"
              />
            </Campo>
            <Campo label="Tipo de profissional">
              <select
                className={styles.input}
                value={form.tipo}
                disabled={editando}
                onChange={(e) => alterar("tipo", e.target.value)}
              >
                {tiposProfissional.map((t) => (
                  <option key={t.valor} value={t.valor}>
                    {t.rotulo}
                  </option>
                ))}
              </select>
            </Campo>
            {form.tipo === "ESPECIALISTA" && (
              <Campo label="Especialidade" erro={erros.especialidade}>
                <input
                  className={styles.input}
                  list="lista-especialidades"
                  value={form.especialidade}
                  onChange={(e) => alterar("especialidade", e.target.value)}
                  placeholder="Ex.: Cardiologia"
                />
                <datalist id="lista-especialidades">
                  {sugestoesEspecialidade.map((s) => (
                    <option key={s} value={s} />
                  ))}
                </datalist>
              </Campo>
            )}
            {form.tipo === "CIRURGIAO" && (
              <Campo label="Área de atuação cirúrgica" erro={erros.areaCirurgica}>
                <input
                  className={styles.input}
                  list="lista-areas-cirurgicas"
                  value={form.areaCirurgica}
                  onChange={(e) => alterar("areaCirurgica", e.target.value)}
                  placeholder="Ex.: Cardíaca"
                />
                <datalist id="lista-areas-cirurgicas">
                  {sugestoesAreaCirurgica.map((s) => (
                    <option key={s} value={s} />
                  ))}
                </datalist>
              </Campo>
            )}
          </div>

          {erroApi && <div className={styles.erro}>{erroApi}</div>}

          <div className={styles.rodape}>
            <button
              type="button"
              className={styles.btnOutline}
              onClick={() => navigate("/profissionais")}
            >
              Cancelar
            </button>
            <button type="submit" className={styles.btnPrimary} disabled={salvando}>
              {editando ? "Salvar alterações" : "Cadastrar profissional"}
            </button>
          </div>
        </form>
      </div>
    </Layout>
  );
}

export default function CadastroProfissional() {
  const { id } = useParams();
  const carregarDados = React.useCallback(
    async () => (id ? await buscarProfissional(id) : null),
    [id]
  );
  const { dados, carregando, erro } = useCarregar(carregarDados);

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando ? "Carregando..." : `Não foi possível carregar o profissional: ${erro}`}
          </p>
          <Link to="/profissionais">‹ Voltar para profissionais</Link>
        </div>
      </Layout>
    );
  }

  return <FormularioProfissional id={id} inicial={dados} />;
}
