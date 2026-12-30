package com.barberplan.servico;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/** O serviço não existe ou está inativo. Vira uma resposta HTTP 404. */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class ServicoNaoEncontradoException extends RuntimeException {

    public ServicoNaoEncontradoException(Long id) {
        super("Serviço não encontrado: " + id);
    }
}
