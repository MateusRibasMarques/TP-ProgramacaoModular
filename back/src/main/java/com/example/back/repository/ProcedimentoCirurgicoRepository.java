package com.example.back.repository;

import com.example.back.model.atendimento.ProcedimentoCirurgico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProcedimentoCirurgicoRepository extends JpaRepository<ProcedimentoCirurgico, Long> {

    List<ProcedimentoCirurgico> findByProfissionalResponsavelIdOrderByDataAscHorarioAsc(Long profissionalId);
}
