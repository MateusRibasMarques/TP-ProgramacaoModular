package com.example.back.service;

import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.enums.StatusConsulta;
import com.example.back.exceptions.AtendimentoIndisponivelException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.Consulta;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.ProcedimentoCirurgicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AtendimentoService {

    private final AtendimentoRepository atendimentoRepository;
    private final ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository;
    private final PacienteService pacienteService;
    private final ProfissionalService profissionalService;

    public AtendimentoService(AtendimentoRepository atendimentoRepository,
            ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository,
            PacienteService pacienteService,
            ProfissionalService profissionalService) {
        this.atendimentoRepository = atendimentoRepository;
        this.procedimentoCirurgicoRepository = procedimentoCirurgicoRepository;
        this.pacienteService = pacienteService;
        this.profissionalService = profissionalService;
    }

    public List<Atendimento> listarTodos() {
        return atendimentoRepository.findAll();
    }

    public Atendimento buscarPorId(Long id) {
        return atendimentoRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Atendimento não encontrado."));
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

        atendimento.getProfissionalResponsavel().validarAtendimento(atendimento);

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

    public Consulta atualizarStatusConsulta(Long id, StatusConsulta novoStatus) {
        Atendimento atendimento = buscarPorId(id);
        
        if (!(atendimento instanceof Consulta consulta)) {
            throw new DadosInvalidosException("O atendimento informado não é uma consulta.");
        }

        StatusConsulta statusAtual = consulta.getSituacao();

        if (statusAtual == StatusConsulta.CONCLUIDA || statusAtual == StatusConsulta.CANCELADA) {
            throw new TransicaoInvalidaException("Não é possível alterar o status de uma consulta já concluída ou cancelada.");
        }

        if (statusAtual == StatusConsulta.AGENDADA && novoStatus == StatusConsulta.CONCLUIDA) {
            throw new TransicaoInvalidaException("Uma consulta cancelada ou agendada não pode ser registrada como concluída sem atendimento prévio.");
        }

        consulta.setSituacao(novoStatus);
        return atendimentoRepository.save(consulta);
    }

    public void excluir(Long id) {
        if (!atendimentoRepository.existsById(id)) {
            throw new RecursoNaoEncontradoException("Atendimento não encontrado.");
        }
        atendimentoRepository.deleteById(id);
    }
}
