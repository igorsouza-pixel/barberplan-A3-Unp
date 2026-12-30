package com.barberplan.servico;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

/** Serviço oferecido pela barbearia. A duração define quanto tempo ele ocupa na agenda. */
@Entity
public class Servico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private BigDecimal preco;
    private int duracaoMinutos;
    private boolean ativo;

    /** Exigido pelo JPA. */
    protected Servico() {
    }

    public Servico(String nome, BigDecimal preco, int duracaoMinutos, boolean ativo) {
        this.nome = nome;
        this.preco = preco;
        this.duracaoMinutos = duracaoMinutos;
        this.ativo = ativo;
    }

    /** Agendamentos já feitos guardam o próprio horário final, então não mudam com a duração. */
    public void atualizar(String nome, BigDecimal preco, int duracaoMinutos, boolean ativo) {
        this.nome = nome;
        this.preco = preco;
        this.duracaoMinutos = duracaoMinutos;
        this.ativo = ativo;
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public int getDuracaoMinutos() {
        return duracaoMinutos;
    }

    public boolean isAtivo() {
        return ativo;
    }
}
