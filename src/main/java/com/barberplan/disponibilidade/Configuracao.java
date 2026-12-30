package com.barberplan.disponibilidade;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.ZoneId;

/** Configuração geral da barbearia. Existe uma única linha, com id 1. */
@Entity
public class Configuracao {

    static final int ID_UNICO = 1;

    @Id
    private Integer id;
    private String nomeBarbearia;
    private String fusoHorario;
    /** De quantos em quantos minutos um horário é oferecido (08:00, 08:30...). */
    private int intervaloMinutos;
    private int antecedenciaMaximaDias;
    /** Como o cliente fala com a barbearia. Vazio até o barbeiro preencher. */
    private String contato;
    private int mesesDeRetencao;

    /** Exigido pelo JPA. */
    protected Configuracao() {
    }

    void atualizar(
            String nomeBarbearia, String contato, int intervaloMinutos, int antecedenciaMaximaDias, int mesesDeRetencao) {
        this.nomeBarbearia = nomeBarbearia;
        this.intervaloMinutos = intervaloMinutos;
        this.antecedenciaMaximaDias = antecedenciaMaximaDias;
        this.contato = contato;
        this.mesesDeRetencao = mesesDeRetencao;
    }

    public String getNomeBarbearia() {
        return nomeBarbearia;
    }

    public String getContato() {
        return contato;
    }

    public int getMesesDeRetencao() {
        return mesesDeRetencao;
    }

    public ZoneId getFusoHorario() {
        return ZoneId.of(fusoHorario);
    }

    public int getIntervaloMinutos() {
        return intervaloMinutos;
    }

    public int getAntecedenciaMaximaDias() {
        return antecedenciaMaximaDias;
    }
}
