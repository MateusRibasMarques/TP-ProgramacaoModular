import { useCallback, useEffect, useState } from "react";
import { Link, useNavigate, useSearchParams } from "react-router-dom";
import Layout from "../../Components/Layout/Layout";
import {
    agendarAtendimento,
    buscarAtendimento,
    encaminharConsulta,
    modalidades,
    prioridades,
} from "../../services/atendimentos";
import { listarPacientesBasico } from "../../services/pacientes";
import { listarIdsProfissionaisDisponiveis, listarProfissionais } from "../../services/profissionais";
import { useCarregar } from "../../services/useCarregar";
import { agoraHora, formatData, hoje } from "../../services/datas";
import styles from "./AgendamentoConsulta.module.css";
import Campo from "../../Components/Campo/Campo";

const vazio = {
    modalidade: "CONSULTA_ROTINA",
    pacienteId: "",
    profissionalId: "",
    data: "",
    hora: "",
    motivo: "",
    especialidade: "",
    prioridade: "MODERADA",
    descricao: "",
    tipoCirurgia: "",
    salaCirurgica: "",
    duracaoEstimadaMinutos: "120",
    observacoesPreOperatorias: "",
    observacoes: ""
};

function carregarOpcoes() {
    return Promise.all([listarPacientesBasico(), listarProfissionais()]).then(
        ([pacientes, profissionais]) => ({ pacientes, profissionais })
    );
}

const duracaoPorModalidade = { CONSULTA_ROTINA: 30, CONSULTA_ESPECIALIZADA: 45 };

function FormularioAgendamento({ pacientes, profissionais, origem }) {
    const navigate = useNavigate();
    const [formulario, setFormulario] = useState(
        origem
            ? { ...vazio, modalidade: "CONSULTA_ESPECIALIZADA", pacienteId: String(origem.pacienteId) }
            : vazio
    );
    const [agenda, setAgenda] = useState({ chave: "", livres: null });
    const [erros, setErros] = useState({});
    const [erroApi, setErroApi] = useState("");
    const [salvando, setSalvando] = useState(false);

    const modalidade = modalidades.find((m) => m.valor === formulario.modalidade);
    const profissionaisCompativeis = profissionais.filter(
        (p) => p.tipo === modalidade.tipoProfissional
    );

    const duracao =
        formulario.modalidade === "CIRURGIA"
            ? Number(formulario.duracaoEstimadaMinutos) || 120
            : duracaoPorModalidade[formulario.modalidade];
    const chaveAgenda =
        formulario.data && formulario.hora && duracao
            ? `${formulario.data}|${formulario.hora}|${duracao}`
            : "";
    const livres = chaveAgenda && agenda.chave === chaveAgenda ? agenda.livres : null;

    useEffect(() => {
        if (!chaveAgenda) return undefined;
        let ativo = true;
        const [data, hora, minutos] = chaveAgenda.split("|");
        listarIdsProfissionaisDisponiveis(data, hora, minutos)
            .then((ids) => ativo && setAgenda({ chave: chaveAgenda, livres: ids }))
            .catch(() => ativo && setAgenda({ chave: chaveAgenda, livres: null }));
        return () => {
            ativo = false;
        };
    }, [chaveAgenda]);

    const estaLivre = (p) => !livres || livres.has(p.id);

    const alterarCampo = (e) => {
        const { name, value } = e.target;
        setFormulario({ ...formulario, [name]: value });
        setErros({ ...erros, [name]: "" });
    };

    const alterarModalidade = (e) => {
        setFormulario({ ...formulario, modalidade: e.target.value, profissionalId: "" });
        setErros({});
    };

    const alterarProfissional = (e) => {
        const profissional = profissionais.find((p) => String(p.id) === e.target.value);
        setFormulario({
            ...formulario,
            profissionalId: e.target.value,
            especialidade: profissional?.especialidade ?? formulario.especialidade,
            tipoCirurgia: profissional?.areaCirurgica ?? formulario.tipoCirurgia
        });
        setErros({ ...erros, profissionalId: "" });
    };

    const validar = () => {
        const e = {};
        if (!formulario.pacienteId) e.pacienteId = "Selecione o paciente";
        if (!formulario.profissionalId) e.profissionalId = "Selecione o profissional";
        else if (livres && !livres.has(Number(formulario.profissionalId)))
            e.profissionalId = "O profissional já possui atendimento neste horário";
        if (!formulario.data) e.data = "Informe a data";
        else if (formulario.modalidade === "EMERGENCIA" && formulario.data !== hoje())
            e.data = "A emergência deve ser registrada com a data de hoje";
        else if (formulario.data < hoje()) e.data = "A data não pode estar no passado";
        if (!formulario.hora) e.hora = "Informe o horário";
        else if (formulario.modalidade !== "EMERGENCIA" && formulario.data === hoje() && formulario.hora < agoraHora())
            e.hora = "O horário não pode estar no passado";
        if (formulario.modalidade === "CONSULTA_ROTINA" && !formulario.motivo.trim())
            e.motivo = "Informe o motivo da consulta";
        if (formulario.modalidade === "CONSULTA_ESPECIALIZADA") {
            if (!formulario.motivo.trim()) e.motivo = "Informe o motivo da consulta";
            if (!formulario.especialidade.trim()) e.especialidade = "Informe a especialidade";
        }
        if (formulario.modalidade === "CIRURGIA") {
            if (!formulario.descricao.trim()) e.descricao = "Informe a descrição do procedimento";
            if (!formulario.tipoCirurgia.trim()) e.tipoCirurgia = "Informe o tipo de cirurgia";
            if (!formulario.salaCirurgica.trim()) e.salaCirurgica = "Informe a sala cirúrgica";
            const duracao = Number(formulario.duracaoEstimadaMinutos);
            if (!Number.isInteger(duracao) || duracao < 15 || duracao > 1440)
                e.duracaoEstimadaMinutos = "Informe uma duração entre 15 e 1440 minutos";
        }
        setErros(e);
        return Object.keys(e).length === 0;
    };

    const agendar = async (e) => {
        e.preventDefault();
        if (!validar()) return;

        const paciente = pacientes.find((p) => String(p.id) === formulario.pacienteId);
        const profissional = profissionais.find((p) => String(p.id) === formulario.profissionalId);

        setSalvando(true);
        setErroApi("");
        try {
            const dados = {
                ...formulario,
                motivo: formulario.motivo.trim(),
                especialidade: formulario.especialidade.trim(),
                descricao: formulario.descricao.trim(),
                tipoCirurgia: formulario.tipoCirurgia.trim(),
                salaCirurgica: formulario.salaCirurgica.trim()
            };
            if (origem) await encaminharConsulta(origem.id, dados);
            else await agendarAtendimento(dados, paciente, profissional);
            navigate("/consultas");
        } catch (err) {
            setErroApi(err.message);
            setSalvando(false);
        }
    };

    return (
        <Layout>
            <div className={styles.page}>
                <div className={styles.crumb}>
                    <Link to="/">Início</Link> / <Link to="/consultas">Consultas</Link> /{" "}
                    <strong>Agendamento</strong>
                </div>

                <div className={styles.head}>
                    <div>
                        <h1 className={styles.title}>
                            {origem ? "Encaminhamento para especialista" : "Agendamento de atendimento"}
                        </h1>
                        <p className={styles.sub}>
                            {origem
                                ? `Encaminhamento de ${origem.pacienteNome} a partir da consulta de rotina de ${formatData(origem.data)} com ${origem.profissionalNome}.`
                                : "Preencha os dados abaixo para agendar um novo atendimento."}
                        </p>
                    </div>
                    <button
                        type="button"
                        className={styles.btnOutline}
                        onClick={() => navigate("/consultas")}
                    >
                        ‹ Voltar
                    </button>
                </div>

                <form className={styles.card} onSubmit={agendar} noValidate>
                    <div className={styles.cardHead}>Dados do atendimento</div>
                    <div className={styles.grid}>
                        <Campo label="Modalidade">
                            <select
                                name="modalidade"
                                className={styles.input}
                                value={formulario.modalidade}
                                onChange={alterarModalidade}
                                disabled={Boolean(origem)}
                            >
                                {modalidades.map((m) => (
                                    <option key={m.valor} value={m.valor}>
                                        {m.rotulo}
                                    </option>
                                ))}
                            </select>
                        </Campo>

                        <Campo label="Paciente" erro={erros.pacienteId}>
                            <select
                                name="pacienteId"
                                className={styles.input}
                                value={formulario.pacienteId}
                                onChange={alterarCampo}
                                disabled={Boolean(origem)}
                            >
                                <option value="">Selecione o paciente</option>
                                {pacientes.map((p) => (
                                    <option key={p.id} value={p.id}>
                                        {p.nome}
                                    </option>
                                ))}
                            </select>
                        </Campo>

                        <Campo label="Profissional responsável" erro={erros.profissionalId}>
                            <select
                                name="profissionalId"
                                className={styles.input}
                                value={formulario.profissionalId}
                                onChange={alterarProfissional}
                            >
                                <option value="">Selecione o profissional</option>
                                {profissionaisCompativeis.map((p) => (
                                    <option key={p.id} value={p.id} disabled={!estaLivre(p)}>
                                        {p.nome} — {p.funcao}
                                        {estaLivre(p) ? "" : " (ocupado neste horário)"}
                                    </option>
                                ))}
                            </select>
                        </Campo>

                        <Campo label="Data" erro={erros.data}>
                            <input
                                type="date"
                                name="data"
                                className={styles.input}
                                value={formulario.data}
                                min={hoje()}
                                onChange={alterarCampo}
                            />
                        </Campo>

                        <Campo label="Horário" erro={erros.hora}>
                            <input
                                type="time"
                                name="hora"
                                className={styles.input}
                                value={formulario.hora}
                                onChange={alterarCampo}
                            />
                        </Campo>

                        {formulario.modalidade === "CONSULTA_ESPECIALIZADA" && (
                            <Campo label="Especialidade" erro={erros.especialidade}>
                                <input
                                    name="especialidade"
                                    className={styles.input}
                                    value={formulario.especialidade}
                                    onChange={alterarCampo}
                                    placeholder="Ex.: Cardiologia"
                                />
                            </Campo>
                        )}

                        {formulario.modalidade === "EMERGENCIA" && (
                            <Campo label="Prioridade">
                                <select
                                    name="prioridade"
                                    className={styles.input}
                                    value={formulario.prioridade}
                                    onChange={alterarCampo}
                                >
                                    {prioridades.map((p) => (
                                        <option key={p.valor} value={p.valor}>
                                            {p.rotulo}
                                        </option>
                                    ))}
                                </select>
                            </Campo>
                        )}

                        {formulario.modalidade === "CIRURGIA" && (
                            <>
                                <Campo label="Tipo de cirurgia" erro={erros.tipoCirurgia}>
                                    <input
                                        name="tipoCirurgia"
                                        className={styles.input}
                                        value={formulario.tipoCirurgia}
                                        onChange={alterarCampo}
                                        placeholder="Ex.: Cardíaca"
                                    />
                                </Campo>
                                <Campo label="Sala cirúrgica" erro={erros.salaCirurgica}>
                                    <input
                                        name="salaCirurgica"
                                        className={styles.input}
                                        value={formulario.salaCirurgica}
                                        onChange={alterarCampo}
                                        placeholder="Ex.: Sala 1"
                                    />
                                </Campo>
                                <Campo label="Duração estimada (minutos)" erro={erros.duracaoEstimadaMinutos}>
                                    <input
                                        name="duracaoEstimadaMinutos"
                                        type="number"
                                        min={15}
                                        max={1440}
                                        step={15}
                                        className={styles.input}
                                        value={formulario.duracaoEstimadaMinutos}
                                        onChange={alterarCampo}
                                    />
                                </Campo>
                                <div className={styles.full}>
                                    <Campo label="Descrição do procedimento" erro={erros.descricao}>
                                        <input
                                            name="descricao"
                                            className={styles.input}
                                            value={formulario.descricao}
                                            onChange={alterarCampo}
                                            placeholder="Ex.: Ponte de safena"
                                        />
                                    </Campo>
                                </div>
                                <div className={styles.full}>
                                    <Campo label="Observações pré-operatórias">
                                        <input
                                            name="observacoesPreOperatorias"
                                            className={styles.input}
                                            value={formulario.observacoesPreOperatorias}
                                            onChange={alterarCampo}
                                            placeholder="Ex.: Jejum de 8 horas"
                                        />
                                    </Campo>
                                </div>
                            </>
                        )}

                        {(formulario.modalidade === "CONSULTA_ROTINA" ||
                            formulario.modalidade === "CONSULTA_ESPECIALIZADA") && (
                            <div className={styles.full}>
                                <Campo label="Motivo da consulta" erro={erros.motivo}>
                                    <input
                                        name="motivo"
                                        className={styles.input}
                                        value={formulario.motivo}
                                        onChange={alterarCampo}
                                        placeholder="Informe o motivo da consulta"
                                    />
                                </Campo>
                            </div>
                        )}

                        <div className={styles.full}>
                            <Campo label="Observações médicas">
                                <textarea
                                    name="observacoes"
                                    className={`${styles.input} ${styles.textarea}`}
                                    value={formulario.observacoes}
                                    onChange={alterarCampo}
                                    placeholder="Digite alguma observação, se necessário..."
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
                            onClick={() => navigate("/consultas")}
                        >
                            Cancelar
                        </button>
                        <button type="submit" className={styles.btnPrimary} disabled={salvando}>
                            {origem ? "Encaminhar" : "Agendar"}
                        </button>
                    </div>
                </form>
            </div>
        </Layout>
    );
}

function AgendamentoConsulta() {
    const [parametros] = useSearchParams();
    const origemId = parametros.get("encaminhar");
    const carregar = useCallback(
        () =>
            Promise.all([carregarOpcoes(), origemId ? buscarAtendimento(origemId) : null]).then(
                ([opcoes, origem]) => ({ ...opcoes, origem })
            ),
        [origemId]
    );
    const { dados, carregando, erro } = useCarregar(carregar);

    if (carregando || erro) {
        return (
            <Layout>
                <div className={styles.page}>
                    <p className={styles.sub}>
                        {carregando ? "Carregando..." : `Não foi possível carregar os dados: ${erro}`}
                    </p>
                    <Link to="/consultas">‹ Voltar para consultas</Link>
                </div>
            </Layout>
        );
    }

    return (
        <FormularioAgendamento
            pacientes={dados.pacientes}
            profissionais={dados.profissionais}
            origem={dados.origem}
        />
    );
}

export default AgendamentoConsulta;
