package com.example.back.model.profissional;

import com.example.back.model.atendimento.Atendimento;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

@Entity
@Inheritance(strategy = InheritanceType.JOINED)
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "tipo")
@JsonSubTypes({
        @JsonSubTypes.Type(value = MedicoClinicoGeral.class, name = "CLINICO_GERAL"),
        @JsonSubTypes.Type(value = MedicoEspecialista.class, name = "ESPECIALISTA"),
        @JsonSubTypes.Type(value = Cirurgiao.class, name = "CIRURGIAO")
})
public abstract class Profissional {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o nome do profissional.")
    private String nome;

    @NotBlank(message = "Informe o registro profissional.")
    @Column(unique = true)
    private String registroProfissional;

    private String telefone;

    @Email(message = "Informe um e-mail válido.")
    private String email;

    public Profissional() {
    }

    public Profissional(String nome, String registroProfissional, String telefone, String email) {
        this.nome = nome;
        this.registroProfissional = registroProfissional;
        this.telefone = telefone;
        this.email = email;
    }

    public final void validarAtendimento(Atendimento atendimento) {
        atendimento.validarProfissional(this);
    }

    public abstract String areaAtuacao();

    public void atualizarCom(Profissional dados) {
        this.nome = dados.getNome();
        this.registroProfissional = dados.getRegistroProfissional();
        this.telefone = dados.getTelefone();
        this.email = dados.getEmail();
        copiarDadosEspecificosDe(dados);
    }

    protected void copiarDadosEspecificosDe(Profissional dados) {
    }

    public boolean realizaAtendimentoClinico() {
        return false;
    }

    public boolean atendeEspecialidade(String especialidade) {
        return false;
    }

    public boolean realizaCirurgias() {
        return false;
    }

    public boolean habilitadoParaCirurgia(String tipoCirurgia) {
        return false;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getRegistroProfissional() {
        return registroProfissional;
    }

    public void setRegistroProfissional(String registroProfissional) {
        this.registroProfissional = registroProfissional;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}