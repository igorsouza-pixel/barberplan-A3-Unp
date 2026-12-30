package com.barberplan.disponibilidade;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import java.time.LocalDate;

/** Data em que a barbearia não atende, como feriado ou folga. */
@Entity
public class DataBloqueada {

    @Id
    private LocalDate data;
    private String motivo;

    /** Exigido pelo JPA. */
    protected DataBloqueada() {
    }

    public DataBloqueada(LocalDate data, String motivo) {
        this.data = data;
        this.motivo = motivo;
    }

    public LocalDate getData() {
        return data;
    }

    public String getMotivo() {
        return motivo;
    }
}
