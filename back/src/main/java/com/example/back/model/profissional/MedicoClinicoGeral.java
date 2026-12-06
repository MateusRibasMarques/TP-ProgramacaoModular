package com.example.back.model.profissional;

import jakarta.persistence.Entity;

@Entity
public class MedicoClinicoGeral extends Profissional {

    public MedicoClinicoGeral() {
    }

    public MedicoClinicoGeral(String nome, String registroProfissional,
                              String telefone, String email) {
        super(nome, registroProfissional, telefone, email);
    }

    @Override
    public String areaAtuacao() {
        return "Clínica geral";
    }

    @Override
    public boolean realizaAtendimentoClinico() {
        return true;
    }
}
