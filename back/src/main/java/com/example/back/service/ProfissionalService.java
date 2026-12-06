package com.example.back.service;

import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.RecursoEmUsoException;
import com.example.back.exceptions.RegistroDuplicadoException;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import com.example.back.model.profissional.Profissional;
import com.example.back.repository.AtendimentoRepository;
import com.example.back.repository.InternacaoRepository;
import com.example.back.repository.ProcedimentoCirurgicoRepository;
import com.example.back.repository.ProfissionalRepository;
import com.example.back.util.Filtros;
import com.example.back.util.Operacoes;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collectors;

@Service
public class ProfissionalService extends ServicoCrud<Profissional, Long> {

    private final ProfissionalRepository profissionalRepository;
    private final AtendimentoRepository atendimentoRepository;
    private final InternacaoRepository internacaoRepository;
    private final ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository;

    public ProfissionalService(ProfissionalRepository profissionalRepository,
            AtendimentoRepository atendimentoRepository,
            InternacaoRepository internacaoRepository,
            ProcedimentoCirurgicoRepository procedimentoCirurgicoRepository) {
        super(profissionalRepository, "Profissional não encontrado.");
        this.profissionalRepository = profissionalRepository;
        this.atendimentoRepository = atendimentoRepository;
        this.internacaoRepository = internacaoRepository;
        this.procedimentoCirurgicoRepository = procedimentoCirurgicoRepository;
    }

    public List<Profissional> listarDisponiveis(String especialidade, LocalDate data, LocalTime horario,
            Integer duracaoMinutos) {
        Predicate<Profissional> criterio = p -> true;
        if (especialidade != null && !especialidade.isBlank()) {
            criterio = criterio.and(p -> p.atendeEspecialidade(especialidade));
        }
        if (data != null && horario != null) {
            LocalDateTime inicio = LocalDateTime.of(data, horario);
            LocalDateTime fim = inicio.plusMinutes(duracaoMinutos == null || duracaoMinutos < 1 ? 30 : duracaoMinutos);
            Set<Long> ocupados = atendimentoRepository.findByDataBetween(data.minusDays(1), data.plusDays(1))
                    .stream()
                    .filter(Filtros.ocupaIntervalo(inicio, fim))
                    .map(a -> a.getProfissionalResponsavel().getId())
                    .collect(Collectors.toSet());
            criterio = criterio.and(p -> !ocupados.contains(p.getId()));
        } else if (data != null || horario != null) {
            throw new DadosInvalidosException("Informe a data e o horário juntos para consultar a disponibilidade.");
        }
        return Operacoes.filtrar(listarTodos(), criterio);
    }

    public List<ProcedimentoCirurgico> listarProcedimentos(Long cirurgiaoId) {
        if (!buscarPorId(cirurgiaoId).realizaCirurgias()) {
            throw new DadosInvalidosException("O profissional informado não é um cirurgião.");
        }
        return procedimentoCirurgicoRepository.findByProfissionalResponsavelIdOrderByDataAscHorarioAsc(cirurgiaoId);
    }

    public Profissional salvar(Profissional profissional) {
        profissional.setId(null);
        if (profissionalRepository.existsByRegistroProfissionalIgnoreCase(profissional.getRegistroProfissional())) {
            throw new RegistroDuplicadoException("Já existe um profissional com este registro profissional.");
        }
        return repositorio.save(profissional);
    }

    public Profissional atualizar(Long id, Profissional dados) {
        Profissional existente = buscarPorId(id);

        if (!existente.getClass().equals(dados.getClass())) {
            throw new DadosInvalidosException("Não é possível alterar o tipo do profissional.");
        }

        if (profissionalRepository.existsByRegistroProfissionalIgnoreCaseAndIdNot(
                dados.getRegistroProfissional(), id)) {
            throw new RegistroDuplicadoException("Já existe um profissional com este registro profissional.");
        }

        existente.atualizarCom(dados);
        return repositorio.save(existente);
    }

    @Override
    protected void validarExclusao(Long id, Profissional profissional) {
        if (atendimentoRepository.existsByProfissionalResponsavelId(id)
                || internacaoRepository.existsByProfissionalResponsavel_Id(id)) {
            throw new RecursoEmUsoException(
                    "O profissional possui atendimentos ou internações registrados e não pode ser excluído.");
        }
    }
}
