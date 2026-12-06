package com.example.back.model.profissional;

import com.example.back.util.Textos;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;

@Entity
public class Cirurgiao extends Profissional {

    @NotBlank(message = "Informe a área de atuação cirúrgica.")
    private String areaAtuacaoCirurgica;

    public Cirurgiao() {
    }

    public Cirurgiao(String nome, String registroProfissional,
                     String telefone, String email, String areaAtuacaoCirurgica) {
        super(nome, registroProfissional, telefone, email);
        this.areaAtuacaoCirurgica = areaAtuacaoCirurgica;
    }

    @Override
    public String areaAtuacao() {
        return areaAtuacaoCirurgica;
    }

    @Override
    protected void copiarDadosEspecificosDe(Profissional dados) {
        this.areaAtuacaoCirurgica = ((Cirurgiao) dados).getAreaAtuacaoCirurgica();
    }

    @Override
    public boolean realizaCirurgias() {
        return true;
    }

    @Override
    public boolean habilitadoParaCirurgia(String tipoCirurgia) {
        return Textos.equivalentes(areaAtuacaoCirurgica, tipoCirurgia);
    }

    public String getAreaAtuacaoCirurgica() {
        return areaAtuacaoCirurgica;
    }

    public void setAreaAtuacaoCirurgica(String areaAtuacaoCirurgica) {
        this.areaAtuacaoCirurgica = areaAtuacaoCirurgica;
    }
}
