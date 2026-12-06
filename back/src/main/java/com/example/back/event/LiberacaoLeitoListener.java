package com.example.back.event;

import com.example.back.service.QuartoService;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class LiberacaoLeitoListener {

    private final QuartoService quartoService;

    public LiberacaoLeitoListener(QuartoService quartoService) {
        this.quartoService = quartoService;
    }

    @EventListener
    public void aoRegistrarAlta(AltaRegistradaEvent evento) {
        quartoService.liberarLeito(evento.quartoId());
    }
}
