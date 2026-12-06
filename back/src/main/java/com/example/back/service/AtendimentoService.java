package com.example.back.service;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.enums.StatusConsulta;
import com.example.back.exceptions.AtendimentoIndisponivelException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.Consulta;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.ProcedimentoCirurgicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AtendimentoService extends ServicoCrud<Atendimento, Long> {

    private final AtendimentoRepository atendimentoRepository;
    private final ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;

    public AtendimentoService(AtendimentoRepository atendimentoRepository,
            ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository,
            PacienteService pacienteService,
            ProfissionalService profissionalService) {
        super(atendimentoRepository, "Atendimento não encontrado.");
        this.atendimentoRepository = atendimentoRepository;
        this.procedimentoCirurgicoRepository = procedimentoCirurgicoRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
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

        atendimento.setPaciente(pacienteService.buscarPorId(atendimento.getPaciente().getId()));
        atendimento.setProfissionalResponsavel(
                profissionalService.buscarPorId(atendimento.getProfissionalResponsavel().getId()));

        atendimento.validarProfissional(atendimento.getProfissionalResponsavel());

        validarDisponibilidadeProfissional(atendimento);
        validarDisponibilidadePaciente(atendimento);

        if (atendimento instanceof ProcedimentoCirurgico procedimento) {
            validarDisponibilidadeSalaCirurgica(procedimento);
        }

        return atendimentoRepository.save(atendimento);
    }

    private void validarDisponibilidadeProfissional(Atendimento atendimento) {
        boolean profissionalOcupado = atendimentoRepository.existsByProfissionalResponsavelIdAndDataAndHorario(
                atendimento.getProfissionalResponsavel().getId(),
                atendimento.getData(),
                atendimento.getHorario());

        if (profissionalOcupado) {
            throw new AtendimentoIndisponivelException(
                    "O profissional já possui um atendimento agendado para este horário.");
        }
    }

    private void validarDisponibilidadePaciente(Atendimento atendimento) {
        boolean pacienteOcupado = atendimentoRepository.existsByPacienteIdAndDataAndHorario(
                atendimento.getPaciente().getId(),
                atendimento.getData(),
                atendimento.getHorario());

        if (pacienteOcupado) {
            throw new AtendimentoIndisponivelException(
                    "O paciente já possui um atendimento agendado para este horário.");
        }
    }

    private void validarDisponibilidadeSalaCirurgica(ProcedimentoCirurgico procedimento) {
        String sala = procedimento.getSalaCirurgica();

        if (sala == null || sala.isBlank()) {
            throw new DadosInvalidosException("A sala cirúrgica deve ser informada.");
        }

        boolean salaReservada = procedimentoCirurgicoRepository.existsBySalaCirurgicaAndDataAndHorario(
                sala,
                procedimento.getData(),
                procedimento.getHorario());

        if (salaReservada) {
            throw new AtendimentoIndisponivelException(
                    "A sala cirúrgica já está reservada para este horário.");
        }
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
