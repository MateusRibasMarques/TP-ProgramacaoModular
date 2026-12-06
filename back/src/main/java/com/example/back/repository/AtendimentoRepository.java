package com.example.back.repository;

import com.example.back.model.atendimento.Atendimento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AtendimentoRepository extends JpaRepository<Atendimento, Long> {

    List<Atendimento> findByDataBetween(LocalDate inicio, LocalDate fim);

    boolean existsByPacienteId(Long pacienteId);

    boolean existsByProfissionalResponsavelId(Long profissionalId);
}
