package com.barberplan.agendamento;

/** O horário pedido não pode mais ser reservado. */
public class HorarioIndisponivelException extends RuntimeException {

    public HorarioIndisponivelException() {
        super("Horário indisponível");
    }
}
