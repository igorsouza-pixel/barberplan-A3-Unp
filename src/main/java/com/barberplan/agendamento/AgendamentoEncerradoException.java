package com.barberplan.agendamento;

/** O atendimento já terminou e não pode mais ser cancelado. */
public class AgendamentoEncerradoException extends RuntimeException {

    public AgendamentoEncerradoException() {
        super("O atendimento já terminou");
    }
}
