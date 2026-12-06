package com.example.back.model.profissional;

import com.example.back.util.Textos;
import jakarta.persistence.Entity;
import jakarta.validation.constraints.NotBlank;

@Entity
public class MedicoEspecialista extends Profissional {

    @NotBlank(message = "Informe a especialidade do médico especialista.")
    private String especialidade;

    public MedicoEspecialista() {
    }

    public MedicoEspecialista(String nome, String registroProfissional,
                              String telefone, String email, String especialidade) {
        super(nome, registroProfissional, telefone, email);
        this.especialidade = especialidade;
    }

    @Override
    public String areaAtuacao() {
        return especialidade;
    }

    @Override
    protected void copiarDadosEspecificosDe(Profissional dados) {
        this.especialidade = ((MedicoEspecialista) dados).getEspecialidade();
    }

    @Override
    public boolean atendeEspecialidade(String especialidadeConsulta) {
        return Textos.equivalentes(especialidade, especialidadeConsulta);
    }

    public String getEspecialidade() {
        return especialidade;
    }

    public void setEspecialidade(String especialidade) {
        this.especialidade = especialidade;
    }
}
