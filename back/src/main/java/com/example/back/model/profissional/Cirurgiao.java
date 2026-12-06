package com.example.back.model.profissional;

import com.example.back.exceptions.ProfissionalIncompativelException;
import com.example.back.model.atendimento.Atendimento;
import com.example.back.model.atendimento.ProcedimentoCirurgico;
import jakarta.persistence.Entity;

@Entity
public class Cirurgiao extends Profissional {

    private String areaAtuacaoCirurgica;

    public Cirurgiao() {
    }

    public Cirurgiao(String nome, String registroProfissional,
                     String telefone, String email, String areaAtuacaoCirurgica) {
        super(nome, registroProfissional, telefone, email);
        this.areaAtuacaoCirurgica = areaAtuacaoCirurgica;
    }

    @Override
    public void validarAtendimento(Atendimento atendimento) {
        if (!(atendimento instanceof ProcedimentoCirurgico procedimento)) {
            throw new ProfissionalIncompativelException(
                "Cirurgião deve realizar procedimentos cirúrgicos."
            );
        }

        if (!isHabilitadoPara(procedimento.getTipoCirurgia())) {
            throw new ProfissionalIncompativelException(
                "Cirurgião não habilitado para o tipo de cirurgia informado."
            );
        }
    }

    public boolean isHabilitadoPara(String tipoCirurgia) {
        return areaAtuacaoCirurgica != null &&
               areaAtuacaoCirurgica.equalsIgnoreCase(tipoCirurgia);
    }

    public String getAreaAtuacaoCirurgica() {
        return areaAtuacaoCirurgica;
    }

    public void setAreaAtuacaoCirurgica(String areaAtuacaoCirurgica) {
        this.areaAtuacaoCirurgica = areaAtuacaoCirurgica;
    }
}
