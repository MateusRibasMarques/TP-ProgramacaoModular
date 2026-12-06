import React, { useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Layout from '../../Components/Layout/Layout';
import {
  listarPacientesBasico,
  buscarPaciente,
  criarPaciente,
  atualizarPaciente,
} from '../../services/pacientes';
import { useCarregar } from '../../services/useCarregar';
import styles from './CadastroPaciente.module.css';

const vazio = {
  nome: '',
  cpf: '',
  dataNascimento: '',
  tel: '',
  email: '',
  endereco: '',
};

function maskCpf(v) {
  const n = v.replace(/\D/g, '').slice(0, 11);
  return n
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d)/, '$1.$2')
    .replace(/(\d{3})(\d{1,2})$/, '$1-$2');
}

function maskTelefone(v) {
  const n = v.replace(/\D/g, '').slice(0, 11);
  if (n.length <= 2) return n;
  if (n.length <= 6) return `(${n.slice(0, 2)}) ${n.slice(2)}`;
  if (n.length <= 10) return `(${n.slice(0, 2)}) ${n.slice(2, 6)}-${n.slice(6)}`;
  return `(${n.slice(0, 2)}) ${n.slice(2, 7)}-${n.slice(7)}`;
}

function iniciais(nome) {
  const partes = nome.trim().split(/\s+/);
  if (!partes[0]) return '';
  return (partes[0][0] + (partes.length > 1 ? partes[partes.length - 1][0] : '')).toUpperCase();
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

function FormularioPaciente({ id, original, pacientes }) {
  const navigate = useNavigate();
  const editando = Boolean(id);

  const [form, setForm] = useState(() => (original ? { ...vazio, ...original } : vazio));
  const [erros, setErros] = useState({});
  const [erroApi, setErroApi] = useState('');
  const [salvando, setSalvando] = useState(false);

  function alterar(campo, valor) {
    setForm((f) => ({ ...f, [campo]: valor }));
    setErros((e) => ({ ...e, [campo]: '' }));
  }

  function validar() {
    const e = {};
    if (form.nome.trim().length < 5) e.nome = 'Informe o nome completo';
    if (form.cpf.length !== 14) e.cpf = 'CPF inválido';
    else if (pacientes.some((p) => p.cpf === form.cpf && String(p.id) !== String(id)))
      e.cpf = 'Já existe um paciente com este CPF';
    if (!form.dataNascimento) e.dataNascimento = 'Informe a data';
    if (form.tel.length < 14) e.tel = 'Telefone inválido';
    if (form.email && !/^\S+@\S+\.\S+$/.test(form.email)) e.email = 'E-mail inválido';
    setErros(e);
    return Object.keys(e).length === 0;
  }

  async function salvar(ev) {
    ev.preventDefault();
    if (!validar()) return;
    setSalvando(true);
    setErroApi('');
    const dados = { ...form, nome: form.nome.trim() };
    try {
      if (editando) await atualizarPaciente(id, dados);
      else await criarPaciente(dados);
      navigate('/pacientes');
    } catch (e) {
      setErroApi(e.message);
      setSalvando(false);
    }
  }

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <Link to="/pacientes">Pacientes</Link> /{' '}
          <strong>{editando ? 'Editar' : 'Cadastro'}</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>{editando ? 'Editar paciente' : 'Cadastro de paciente'}</h1>
            <p className={styles.sub}>
              {editando
                ? `Atualize os dados de ${original.nome}. Campos marcados com * são obrigatórios.`
                : 'Campos marcados com * são obrigatórios.'}
            </p>
          </div>
          <button type="button" className={styles.btnOutline} onClick={() => navigate(-1)}>
            ‹ Voltar
          </button>
        </div>

        <div className={styles.contentGrid}>
          <aside className={styles.card}>
            <div className={styles.cardHead}>Foto</div>
            <div className={styles.foto}>
              <div className={styles.fotoBox}>
                {editando ? (
                  <span className={styles.fotoIniciais}>{iniciais(form.nome)}</span>
                ) : (
                  <>
                    <span className={styles.fotoIcone}>📷</span>
                    <span>Adicionar foto</span>
                  </>
                )}
              </div>
              <p>Formatos JPG ou PNG, até 2 MB.</p>
              <button type="button" className={styles.btnOutline}>
                {editando ? 'Alterar imagem' : 'Enviar imagem'}
              </button>
              {editando && <div className={styles.prontuario}>Prontuário #{original.prontuario}</div>}
              <div className={styles.dica}>
                <strong>Dica:</strong> Confira o CPF e o e-mail antes de salvar. Eles são usados
                para localizar o paciente.
              </div>
            </div>
          </aside>

          <form className={styles.card} onSubmit={salvar} noValidate>
            <div className={`${styles.cardHead} ${styles.cardHeadFlex}`}>
              Dados pessoais
              <span className={editando ? `${styles.badgeNovo} ${styles.badgeEdicao}` : styles.badgeNovo}>
                {editando ? 'Editando cadastro' : 'Novo cadastro'}
              </span>
            </div>
            <div className={styles.grid}>
              <div className={styles.full}>
                <Campo label="Nome completo *" erro={erros.nome}>
                  <input
                    className={styles.input}
                    value={form.nome}
                    onChange={(e) => alterar('nome', e.target.value)}
                    placeholder="Ex.: Ana Beatriz Souza"
                  />
                </Campo>
              </div>
              <Campo label="CPF *" erro={erros.cpf}>
                <input
                  className={styles.input}
                  value={form.cpf}
                  onChange={(e) => alterar('cpf', maskCpf(e.target.value))}
                  placeholder="000.000.000-00"
                />
              </Campo>
              <Campo label="Data de nascimento *" erro={erros.dataNascimento}>
                <input
                  type="date"
                  className={styles.input}
                  value={form.dataNascimento}
                  onChange={(e) => alterar('dataNascimento', e.target.value)}
                />
              </Campo>
            </div>

            <div className={styles.cardHead}>Contato</div>
            <div className={styles.grid}>
              <Campo label="Telefone *" erro={erros.tel}>
                <input
                  className={styles.input}
                  value={form.tel}
                  onChange={(e) => alterar('tel', maskTelefone(e.target.value))}
                  placeholder="(00) 00000-0000"
                />
              </Campo>
              <Campo label="E-mail" erro={erros.email}>
                <input
                  type="email"
                  className={styles.input}
                  value={form.email}
                  onChange={(e) => alterar('email', e.target.value)}
                  placeholder="nome@email.com"
                />
              </Campo>
            </div>

            <div className={styles.cardHead}>Endereço</div>
            <div className={styles.grid}>
              <div className={styles.full}>
                <Campo label="Endereço completo">
                  <input
                    className={styles.input}
                    value={form.endereco}
                    onChange={(e) => alterar('endereco', e.target.value)}
                    placeholder="Rua das Acácias, 120 - Funcionários, Belo Horizonte - MG"
                  />
                </Campo>
              </div>
            </div>

            {erroApi && <div className={styles.erro}>{erroApi}</div>}

            <div className={styles.rodape}>
              <button type="button" className={styles.btnOutline} onClick={() => navigate(-1)}>
                Cancelar
              </button>
              <button type="submit" className={styles.btnPrimary} disabled={salvando}>
                {editando ? 'Salvar alterações' : 'Salvar paciente'}
              </button>
            </div>
          </form>
        </div>
      </div>
    </Layout>
  );
}

export default function CadastroPaciente() {
  const { id } = useParams();
  const carregarDados = React.useCallback(
    async () => ({
      pacientes: await listarPacientesBasico(),
      original: id ? await buscarPaciente(id) : null,
    }),
    [id]
  );
  const { dados, carregando, erro } = useCarregar(carregarDados);

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando ? 'Carregando...' : `Não foi possível carregar o paciente: ${erro}`}
          </p>
          <Link to="/pacientes">‹ Voltar para pacientes</Link>
        </div>
      </Layout>
    );
  }

  return <FormularioPaciente id={id} original={dados.original} pacientes={dados.pacientes} />;
}
