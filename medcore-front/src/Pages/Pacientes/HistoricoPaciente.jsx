import { useCallback, useState } from 'react';
import { Link, useNavigate, useParams } from 'react-router-dom';
import Layout from '../../Components/Layout/Layout';
import { buscarPaciente } from '../../services/pacientes';
import { listarAtendimentosDoPaciente } from '../../services/atendimentos';
import { listarInternacoesDoPaciente } from '../../services/internacoes';
import { useCarregar } from '../../services/useCarregar';
import { formatData, hoje } from '../../services/datas';
import styles from './HistoricoPaciente.module.css';

function iniciais(nome) {
  const partes = nome.trim().split(/\s+/);
  if (!partes[0]) return '';
  return (partes[0][0] + (partes.length > 1 ? partes[partes.length - 1][0] : '')).toUpperCase();
}

function idade(dataNascimento) {
  if (!dataNascimento) return null;
  const nasc = new Date(dataNascimento);
  const agora = new Date();
  let anos = agora.getFullYear() - nasc.getFullYear();
  const aindaNaoFez =
    agora.getMonth() < nasc.getMonth() ||
    (agora.getMonth() === nasc.getMonth() && agora.getDate() < nasc.getDate());
  if (aindaNaoFez) anos -= 1;
  return anos;
}

export default function HistoricoPaciente() {
  const navigate = useNavigate();
  const { id } = useParams();
  const [aba, setAba] = useState('atendimentos');

  const carregarHistorico = useCallback(async () => {
    const [paciente, atendimentos, internacoes] = await Promise.all([
      buscarPaciente(id),
      listarAtendimentosDoPaciente(id),
      listarInternacoesDoPaciente(id),
    ]);
    return { paciente, atendimentos, internacoes };
  }, [id]);
  const { dados, carregando, erro } = useCarregar(carregarHistorico);

  if (carregando || erro) {
    return (
      <Layout>
        <div className={styles.page}>
          <p className={styles.sub}>
            {carregando ? 'Carregando histórico...' : `Não foi possível carregar o histórico: ${erro}`}
          </p>
          <Link to="/pacientes">‹ Voltar para pacientes</Link>
        </div>
      </Layout>
    );
  }

  const { paciente, atendimentos, internacoes } = dados;
  const anos = idade(paciente.dataNascimento);
  const dataHoje = hoje();

  const realizados = atendimentos.filter((a) => a.grupo === 'Concluído').length;
  const passados = atendimentos.filter((a) => a.data <= dataHoje).map((a) => a.data).sort();
  const ultimo = passados.length ? passados[passados.length - 1] : '';

  const itensAtendimentos = [...atendimentos]
    .sort((a, b) => (b.data + b.hora).localeCompare(a.data + a.hora))
    .map((a) => ({
      chave: `a${a.id}`,
      data: `${formatData(a.data)} • ${a.hora}`,
      titulo: `${a.modalidadeRotulo} — ${a.profissionalNome}`,
      texto: [a.detalhe, a.observacoes].filter(Boolean).join('. ') || 'Sem observações registradas.',
      status: a.situacaoRotulo,
    }));

  const itensInternacoes = [...internacoes]
    .sort((a, b) => b.dataEntrada.localeCompare(a.dataEntrada))
    .map((i) => ({
      chave: `i${i.id}`,
      data: i.comAlta
        ? `${formatData(i.dataEntrada)} a ${formatData(i.dataAlta)}`
        : `Desde ${formatData(i.dataEntrada)}`,
      titulo: `Quarto ${i.quartoNumero} — ${i.profissionalNome}`,
      texto: i.observacoes || 'Sem observações registradas.',
      status: i.status,
    }));

  const itens = aba === 'atendimentos' ? itensAtendimentos : itensInternacoes;

  const resumo = [
    ['Data de nascimento', formatData(paciente.dataNascimento)],
    ['Telefone', paciente.tel || '—'],
    ['E-mail', paciente.email || '—'],
    ['Endereço', paciente.endereco || '—'],
  ];

  return (
    <Layout>
      <div className={styles.page}>
        <div className={styles.crumb}>
          <Link to="/">Início</Link> / <Link to="/pacientes">Pacientes</Link> /{' '}
          <strong>Histórico médico</strong>
        </div>

        <div className={styles.head}>
          <div>
            <h1 className={styles.title}>Histórico médico</h1>
            <p className={styles.sub}>Registro consolidado de atendimentos e internações.</p>
          </div>
          <div className={styles.headAcoes}>
            <button type="button" className={styles.btnOutline} onClick={() => navigate(-1)}>
              ‹ Voltar
            </button>
            <button
              type="button"
              className={styles.btnPrimary}
              onClick={() => navigate(`/pacientes/editar/${id}`)}
            >
              Editar paciente
            </button>
          </div>
        </div>

        <div className={styles.perfil}>
          <div className={styles.avatar}>{iniciais(paciente.nome)}</div>
          <div className={styles.perfilInfo}>
            <div className={styles.nome}>{paciente.nome}</div>
            <div className={styles.meta}>
              CPF {paciente.cpf}
              {anos !== null && ` · ${anos} anos (${formatData(paciente.dataNascimento)})`}
              {paciente.tel && ` · ${paciente.tel}`}
              {paciente.email && ` · ${paciente.email}`}
            </div>
          </div>
          <span className={styles.prontuario}>Prontuário #{paciente.prontuario}</span>
        </div>

        <div className={styles.contentGrid}>
          <aside className={styles.card}>
            <div className={styles.cardHead}>Dados do paciente</div>
            <ul className={styles.resumo}>
              {resumo.map(([rotulo, valor]) => (
                <li key={rotulo}>
                  <span>{rotulo}</span>
                  <strong>{valor}</strong>
                </li>
              ))}
            </ul>
          </aside>

          <section>
            <div className={styles.stats}>
              <div className={styles.stat}>
                <span>Atendimentos concluídos</span>
                <strong>{realizados}</strong>
              </div>
              <div className={styles.stat}>
                <span>Internações</span>
                <strong>{internacoes.length}</strong>
              </div>
              <div className={styles.stat}>
                <span>Último atendimento</span>
                <strong>{ultimo ? formatData(ultimo) : '—'}</strong>
              </div>
            </div>

            <div className={styles.panel}>
              <div className={styles.tabs}>
                <button
                  className={aba === 'atendimentos' ? `${styles.tab} ${styles.tabAtiva}` : styles.tab}
                  onClick={() => setAba('atendimentos')}
                >
                  Atendimentos <span className={styles.count}>{atendimentos.length}</span>
                </button>
                <button
                  className={aba === 'internacoes' ? `${styles.tab} ${styles.tabAtiva}` : styles.tab}
                  onClick={() => setAba('internacoes')}
                >
                  Internações <span className={styles.count}>{internacoes.length}</span>
                </button>
              </div>

              <div className={styles.timeline}>
                {itens.map((item) => (
                  <div key={item.chave} className={styles.timelineItem}>
                    <div className={styles.timelineDot} />
                    <div className={styles.timelineConteudo}>
                      <div className={styles.meta}>{item.data}</div>
                      <div className={styles.nome}>{item.titulo}</div>
                      <p>{item.texto}</p>
                      <span className={styles.badge}>{item.status}</span>
                    </div>
                  </div>
                ))}
                {itens.length === 0 && <p className={styles.sub}>Nenhum registro encontrado.</p>}
              </div>
            </div>
          </section>
        </div>
      </div>
    </Layout>
  );
}
