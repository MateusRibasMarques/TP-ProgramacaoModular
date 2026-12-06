package com.example.back.event;

import java.time.LocalDate;

public record AltaRegistradaEvent(Long internacaoId, Long pacienteId, Long quartoId, LocalDate dataAlta) {
}
