package com.example.back.repository;

import com.example.back.model.atendimento.ProcedimentoCirurgico;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.LocalTime;

@Repository
public interface ProcedimentoCirurgicoRepository extends JpaRepository<ProcedimentoCirurgico, Long> {

    boolean existsBySalaCirurgicaAndDataAndHorario(String salaCirurgica, LocalDate data, LocalTime horario);
}
