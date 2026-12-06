package com.example.back.model.atendimento;

import com.example.back.enums.ModalidadeAtendimento;
import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.paciente.Paciente;
import com.example.back.model.profissional.Profissional;
import jakarta.persistence.Entity;

import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;

@Entity
public class ConsultaRotina extends Consulta {

    @Override
    public ModalidadeAtendimento modalidade() {
        return ModalidadeAtendimento.CONSULTA_ROTINA;
    }

    @Override
    public Duration duracaoPrevista() {
        return Duration.ofMinutes(30);
    }

    @Override
    public void validarProfissional(Profissional profissional) {
        if (!profissional.realizaAtendimentoClinico()) {
            throw new ProfissionalIncompativelException(
                    "A consulta de rotina deve ser realizada por um médico clínico geral.");
        }
    }

    public ConsultaRotina() {
    }

    public ConsultaRotina(LocalDate data, LocalTime horario, Paciente paciente,
                          Profissional profissionalResponsavel, String observacoes,
                          String motivo) {
        super(data, horario, paciente, profissionalResponsavel, observacoes, motivo);
    }
}