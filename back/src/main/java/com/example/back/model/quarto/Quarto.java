package com.example.back.model.quarto;

import com.example.back.enums.StatusQuarto;
import com.example.back.enums.TipoQuarto;
import com.example.back.exceptions.CapacidadeInsuficienteException;
import com.example.back.exceptions.DadosInvalidosException;
import com.example.back.exceptions.QuartoSemVagasException;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
public class Quarto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Informe o número do quarto.")
    @Column(unique = true)
    private String numero;

    @NotBlank(message = "Informe o andar do quarto.")
    private String andar;

    @NotNull(message = "Informe a capacidade do quarto.")
    @Min(value = 1, message = "A capacidade do quarto deve ser de pelo menos 1 leito.")
    private Integer capacidadeMaxima;

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    private Integer ocupacaoAtual = 0;

    @NotNull(message = "Informe o tipo do quarto.")
    @Enumerated(EnumType.STRING)
    private TipoQuarto tipo;

    public Quarto() {
    }

    public Quarto(String numero, String andar, Integer capacidadeMaxima, TipoQuarto tipo) {
        this.numero = numero;
        this.andar = andar;
        this.capacidadeMaxima = capacidadeMaxima;
        this.tipo = tipo;
    }

    public boolean isDisponivel() {
        return ocupacaoAtual < capacidadeMaxima;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public StatusQuarto getSituacao() {
        return isDisponivel() ? StatusQuarto.DISPONIVEL : StatusQuarto.OCUPADO;
    }

    @JsonProperty(access = JsonProperty.Access.READ_ONLY)
    public int getLeitosLivres() {
        return Math.max(0, capacidadeMaxima - ocupacaoAtual);
    }

    public void validarCapacidade() {
        if (capacidadeMaxima == null || capacidadeMaxima < 1) {
            throw new DadosInvalidosException("A capacidade do quarto deve ser de pelo menos 1 leito.");
        }
        if (tipo != null) {
            tipo.validarCapacidade(capacidadeMaxima);
        }
        if (capacidadeMaxima < ocupacaoAtual) {
            throw new CapacidadeInsuficienteException("O quarto possui " + ocupacaoAtual
                    + " paciente(s) internado(s); a capacidade não pode ser menor que a ocupação atual.");
        }
    }

    public void atualizarCom(Quarto dados) {
        this.numero = dados.numero;
        this.andar = dados.andar;
        this.tipo = dados.tipo;
        this.capacidadeMaxima = dados.capacidadeMaxima;
        validarCapacidade();
    }

    public void adicionarPaciente() {
        if (!isDisponivel()) {
            throw new QuartoSemVagasException("O quarto " + numero + " já atingiu sua capacidade máxima.");
        }
        ocupacaoAtual++;
    }

    public void removerPaciente() {
        if (ocupacaoAtual > 0) {
            ocupacaoAtual--;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
    }

    public String getAndar() {
        return andar;
    }

    public void setAndar(String andar) {
        this.andar = andar;
    }

    public Integer getCapacidadeMaxima() {
        return capacidadeMaxima;
    }

    public void setCapacidadeMaxima(Integer capacidadeMaxima) {
        this.capacidadeMaxima = capacidadeMaxima;
    }

    public Integer getOcupacaoAtual() {
        return ocupacaoAtual;
    }

    public TipoQuarto getTipo() {
        return tipo;
    }

    public void setTipo(TipoQuarto tipo) {
        this.tipo = tipo;
    }
}
