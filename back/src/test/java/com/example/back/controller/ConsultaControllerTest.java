package com.example.back.controller;

import com.example.back.enums.AcaoAtendimento;
import com.example.back.exceptions.RecursoNaoEncontradoException;
import com.example.back.exceptions.TransicaoInvalidaException;
import com.example.back.model.atendimento.ConsultaRotina;
import com.example.back.service.AtendimentoConsultaService;
import com.example.back.service.AtendimentoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ConsultaController.class)
class ConsultaControllerTest {

    @Autowired
    private MockMvc mvc;

    @MockitoBean
    private AtendimentoService atendimentoService;

    @MockitoBean
    private AtendimentoConsultaService consultaService;

    @Test
    void deveResponder400ComOsCamposInvalidos() throws Exception {
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content("""
                        {"tipoAtendimento":"CONSULTA_ROTINA","data":"2026-12-20","horario":"09:00",
                         "paciente":{"id":1},"profissionalResponsavel":{"tipo":"CLINICO_GERAL","id":1}}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.motivo").value("Informe o motivo da consulta."));
        verify(atendimentoService, never()).salvar(any());
    }

    @Test
    void deveResponder400ParaCorpoIlegivel() throws Exception {
        mvc.perform(post("/consultas").contentType(MediaType.APPLICATION_JSON).content("{\"tipoAtendimento\":\"XYZ\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").exists());
    }

    @Test
    void deveResponder404QuandoOAtendimentoNaoExiste() throws Exception {
        when(atendimentoService.buscarPorId(99L)).thenThrow(new RecursoNaoEncontradoException("Atendimento não encontrado."));

        mvc.perform(get("/consultas/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Atendimento não encontrado."));
    }

    @Test
    void deveResponder409ParaTransicaoInvalida() throws Exception {
        when(atendimentoService.executarAcao(1L, AcaoAtendimento.INICIAR, null))
                .thenThrow(new TransicaoInvalidaException("Transição não permitida."));

        mvc.perform(put("/consultas/1/iniciar"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Transição não permitida."));
    }

    @Test
    void deveEncaminharObservacoesAoConcluir() throws Exception {
        ConsultaRotina consulta = new ConsultaRotina(LocalDate.of(2026, 12, 20), LocalTime.of(9, 0), null, null,
                null, "Check-up");
        when(atendimentoService.executarAcao(1L, AcaoAtendimento.CONCLUIR, "Retorno em 30 dias."))
                .thenReturn(consulta);

        mvc.perform(put("/consultas/1/concluir").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"observacoes\":\"Retorno em 30 dias.\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoAtendimento").value("CONSULTA_ROTINA"))
                .andExpect(jsonPath("$.acoesDisponiveis").isArray());
    }

    @Test
    void deveMapearRegistroDeAusencia() throws Exception {
        mvc.perform(put("/atendimentos/3/nao-compareceu")).andExpect(status().isOk());

        verify(atendimentoService).executarAcao(eq(3L), eq(AcaoAtendimento.REGISTRAR_AUSENCIA), isNull());
    }

    @Test
    void exclusaoDeveCancelarOAtendimento() throws Exception {
        mvc.perform(delete("/consultas/4")).andExpect(status().isNoContent());

        verify(atendimentoService).cancelar(4L);
        verify(atendimentoService, never()).excluir(any());
    }

    @Test
    void deveResponder400ParaParametroComValorInvalido() throws Exception {
        mvc.perform(put("/consultas/1/status").param("status", "REABERTA"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Valor inválido para o parâmetro 'status'."));
    }

    @Test
    void deveValidarPedidoDeEncaminhamento() throws Exception {
        mvc.perform(post("/consultas/1/encaminhamento").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"profissionalId\":2}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.especialidade").exists());
    }

    @Test
    void deveOcultarDetalhesDeErrosInesperados() throws Exception {
        when(atendimentoService.buscarPorId(5L)).thenThrow(new IllegalStateException("detalhe interno"));

        mvc.perform(get("/consultas/5"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.erro").value("Ocorreu um erro interno no servidor."));
    }
}
