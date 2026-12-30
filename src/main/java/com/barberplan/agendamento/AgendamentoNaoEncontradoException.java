package com.barberplan.agendamento;

import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** Vira uma resposta HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class AgendamentoNaoEncontradoException extends RuntimeException {

    public AgendamentoNaoEncontradoException(UUID id) {
        super("Agendamento não encontrado: " + id);
    }
}
