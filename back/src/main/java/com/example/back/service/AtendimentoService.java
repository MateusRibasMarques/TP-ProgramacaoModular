package com.example.back.service;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.enums.StatusInternacao;
import com.example.back.exceptions.AtendimentoIndisponivelException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.Consulta;
import com.example.back.model.atendimento.ConsultaEspecializada;
import com.example.back.model.atendimento.ConsultaRotina;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.profissional.Profissional;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.util.Filtros;
import com.example.back.util.Operacoes;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Predicate;

@Service
public class AtendimentoService extends ServicoCrud<Atendimento, Long> {

    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoRepository internacaoRepository;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;
    private final Clock relogio;

    public AtendimentoService(AtendimentoRepository atendimentoRepository,
            InternacaoRepository internacaoRepository,
            PacienteService pacienteService,
            ProfissionalService profissionalService,
            Clock relogio) {
        super(atendimentoRepository, "Atendimento não encontrado.");
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoRepository = internacaoRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
        this.relogio = relogio;
    }

    @Transactional
    public Atendimento salvar(Atendimento atendimento) {
        if (atendimento.getPaciente() == null || atendimento.getPaciente().getId() == null) {
            throw new DadosInvalidosException("O atendimento deve estar associado a um paciente.");
        }
        if (atendimento.getProfissionalResponsavel() == null
                || atendimento.getProfissionalResponsavel().getId() == null) {
            throw new DadosInvalidosException("O atendimento deve estar associado a um profissional responsável.");
        }
        if (atendimento.getData() == null || atendimento.getHorario() == null) {
            throw new DadosInvalidosException("Informe a data e o horário do atendimento.");
        }

        atendimento.setPaciente(pacienteService.buscarPorId(atendimento.getPaciente().getId()));
        atendimento.setProfissionalResponsavel(
                profissionalService.buscarPorId(atendimento.getProfissionalResponsavel().getId()));

        atendimento.validarProfissional(atendimento.getProfissionalResponsavel());
        atendimento.validarDataAgendamento(LocalDateTime.now(relogio));

        if (atendimento instanceof ProcedimentoCirurgico procedimento
                && (procedimento.getSalaCirurgica() == null || procedimento.getSalaCirurgica().isBlank())) {
            throw new DadosInvalidosException("A sala cirúrgica deve ser informada.");
        }

        validarInternacaoDoPaciente(atendimento);
        validarConflitosDeAgenda(atendimento);

        return atendimentoRepository.save(atendimento);
    }

    private void validarInternacaoDoPaciente(Atendimento atendimento) {
        if (atendimento.permitidoDuranteInternacao()) {
            return;
        }
        if (internacaoRepository.existsByPaciente_IdAndStatus(atendimento.getPaciente().getId(), StatusInternacao.ATIVA)) {
            throw new AtendimentoIndisponivelException(
                    "O paciente está internado: consultas ambulatoriais só podem ser agendadas após a alta.");
        }
    }

    private void validarConflitosDeAgenda(Atendimento novo) {
        List<Atendimento> conflitantes = Operacoes.filtrar(
                atendimentoRepository.findByDataBetween(novo.getData().minusDays(1), novo.getData().plusDays(1)),
                Filtros.conflitantesCom(novo));

        exigirLivre(conflitantes, Filtros.porProfissional(novo.getProfissionalResponsavel().getId()),
                "O profissional já possui um atendimento");
        exigirLivre(conflitantes, Filtros.porPaciente(novo.getPaciente().getId()),
                "O paciente já possui um atendimento");
        if (novo instanceof ProcedimentoCirurgico procedimento) {
            exigirLivre(conflitantes, Filtros.naSalaCirurgica(procedimento.getSalaCirurgica()),
                    "A sala cirúrgica já está reservada");
        }
    }

    private void exigirLivre(List<Atendimento> conflitantes, Predicate<Atendimento> criterio, String mensagem) {
        conflitantes.stream().filter(criterio).findFirst().ifPresent(existente -> {
            throw new AtendimentoIndisponivelException(mensagem + " em " + existente.getData().format(DIA)
                    + " das " + existente.getInicio().format(HORA) + " às " + existente.getFim().format(HORA) + ".");
        });
    }

    @Transactional
    public ConsultaEspecializada encaminhar(Long consultaOrigemId, Long especialistaId, LocalDate data,
            LocalTime horario, String especialidade, String motivo) {
        if (!(buscarPorId(consultaOrigemId) instanceof ConsultaRotina origem)) {
            throw new DadosInvalidosException(
                    "Somente consultas de rotina com o clínico geral podem gerar encaminhamentos.");
        }
        Profissional especialista = profissionalService.buscarPorId(especialistaId);
        return (ConsultaEspecializada) salvar(origem.encaminhar(data, horario, especialista, especialidade, motivo));
    }

    @Transactional
    public Atendimento executarAcao(Long id, AcaoAtendimento acao, String observacoes) {
        Atendimento atendimento = buscarPorId(id);
        atendimento.executar(acao, observacoes);
        return atendimentoRepository.save(atendimento);
    }

    @Transactional
    public Atendimento registrarObservacoes(Long id, String observacoes) {
        Atendimento atendimento = buscarPorId(id);
        atendimento.registrarObservacoes(observacoes);
        return atendimentoRepository.save(atendimento);
    }

    @Transactional
    public Atendimento cancelar(Long id) {
        return executarAcao(id, AcaoAtendimento.CANCELAR, null);
    }

    @Transactional
    public Atendimento atualizarStatusConsulta(Long id, StatusConsulta novoStatus) {
        if (!(buscarPorId(id) instanceof Consulta)) {
            throw new DadosInvalidosException("O atendimento informado não é uma consulta.");
        }
        return executarAcao(id, acaoQueLevaA(novoStatus), null);
    }

    private static AcaoAtendimento acaoQueLevaA(StatusConsulta status) {
        return switch (status) {
            case CONFIRMADA -> AcaoAtendimento.CONFIRMAR;
            case EM_ATENDIMENTO -> AcaoAtendimento.INICIAR;
            case CONCLUIDA -> AcaoAtendimento.CONCLUIR;
            case CANCELADA -> AcaoAtendimento.CANCELAR;
            case NAO_COMPARECEU -> AcaoAtendimento.REGISTRAR_AUSENCIA;
            case AGENDADA -> throw new TransicaoInvalidaException(
                    "Uma consulta não pode retornar para a situação AGENDADA.");
        };
    }
}
