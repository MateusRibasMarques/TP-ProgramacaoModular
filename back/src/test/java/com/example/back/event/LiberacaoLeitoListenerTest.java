package com.example.back.event;

import com.example.back.service.QuartoService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class LiberacaoLeitoListenerTest {

    @Mock
    private QuartoService quartoService;

    @InjectMocks
    private LiberacaoLeitoListener listener;

    @Test
    void deveLiberarOLeitoDoQuartoAoRegistrarAlta() {
        listener.aoRegistrarAlta(new AltaRegistradaEvent(5L, 2L, 7L, LocalDate.of(2026, 12, 6)));

        verify(quartoService).liberarLeito(7L);
    }
}
