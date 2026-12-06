package com.example.back.model.profissional;

import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.atendimento.AtendimentoEmergencia;
import com.example.back.model.atendimento.ConsultaEspecializada;
import com.example.back.model.atendimento.ConsultaRotina;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ProfissionalTest {

    private ConsultaEspecializada consultaDe(String especialidade) {
        ConsultaEspecializada consulta = new ConsultaEspecializada();
        consulta.setEspecialidade(especialidade);
        return consulta;
    }

    private ProcedimentoCirurgico procedimentoDe(String tipoCirurgia) {
        ProcedimentoCirurgico procedimento = new ProcedimentoCirurgico();
        procedimento.setTipoCirurgia(tipoCirurgia);
        return procedimento;
    }

    @Test
    void clinicoGeralDeveAtenderConsultaDeRotinaEEmergencia() {
        MedicoClinicoGeral clinico = new MedicoClinicoGeral();

        assertDoesNotThrow(() -> clinico.validarAtendimento(new ConsultaRotina()));
        assertDoesNotThrow(() -> clinico.validarAtendimento(new AtendimentoEmergencia()));
    }

    @Test
    void clinicoGeralNaoDeveRealizarConsultaEspecializada() {
        MedicoClinicoGeral clinico = new MedicoClinicoGeral();

        assertThrows(ProfissionalIncompativelException.class,
                () -> clinico.validarAtendimento(consultaDe("Cardiologia")));
    }

    @Test
    void especialistaDeveAtenderConsultaDaPropriaEspecialidade() {
        MedicoEspecialista especialista = new MedicoEspecialista();
        especialista.setEspecialidade("Cardiologia");

        assertDoesNotThrow(() -> especialista.validarAtendimento(consultaDe("CARDIOLOGIA")));
    }

    @Test
    void especialistaNaoDeveAtenderOutraEspecialidade() {
        MedicoEspecialista especialista = new MedicoEspecialista();
        especialista.setEspecialidade("Cardiologia");

        assertThrows(ProfissionalIncompativelException.class,
                () -> especialista.validarAtendimento(consultaDe("Dermatologia")));
    }

    @Test
    void especialistaSemEspecialidadeNaoDeveAtenderConsulta() {
        MedicoEspecialista especialista = new MedicoEspecialista();

        assertThrows(ProfissionalIncompativelException.class,
                () -> especialista.validarAtendimento(consultaDe("Cardiologia")));
    }

    @Test
    void cirurgiaoHabilitadoDeveRealizarProcedimento() {
        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setAreaAtuacaoCirurgica("Ortopédica");

        assertTrue(cirurgiao.habilitadoParaCirurgia("ortopédica"));
        assertDoesNotThrow(() -> cirurgiao.validarAtendimento(procedimentoDe("Ortopédica")));
    }

    @Test
    void cirurgiaoNaoHabilitadoNaoDeveRealizarProcedimento() {
        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setAreaAtuacaoCirurgica("Ortopédica");

        assertFalse(cirurgiao.habilitadoParaCirurgia("Cardíaca"));
        assertThrows(ProfissionalIncompativelException.class,
                () -> cirurgiao.validarAtendimento(procedimentoDe("Cardíaca")));
    }

    @Test
    void cirurgiaoSemAreaDeAtuacaoNaoEstaHabilitado() {
        Cirurgiao cirurgiao = new Cirurgiao();

        assertThrows(ProfissionalIncompativelException.class,
                () -> cirurgiao.validarAtendimento(procedimentoDe("Cardíaca")));
    }

    @Test
    void cirurgiaoNaoDeveRealizarConsulta() {
        Cirurgiao cirurgiao = new Cirurgiao();
        cirurgiao.setAreaAtuacaoCirurgica("Cardíaca");

        assertThrows(ProfissionalIncompativelException.class,
                () -> cirurgiao.validarAtendimento(new ConsultaRotina()));
    }
}
