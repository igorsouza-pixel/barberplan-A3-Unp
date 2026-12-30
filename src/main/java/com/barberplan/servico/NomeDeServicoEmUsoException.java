package com.barberplan.servico;

/** Já existe outro serviço com o mesmo nome. */
public class NomeDeServicoEmUsoException extends RuntimeException {

    public NomeDeServicoEmUsoException(String nome) {
        super("Já existe um serviço chamado " + nome);
    }
}
