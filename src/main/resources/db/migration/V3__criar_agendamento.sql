-- inicio e fim ficam no horário local da barbearia (configuracao.fuso_horario).
CREATE TABLE agendamento (
    id           UUID        PRIMARY KEY,
    servico_id   BIGINT      NOT NULL REFERENCES servico (id),
    nome_cliente VARCHAR(80) NOT NULL,
    telefone     VARCHAR(11) NOT NULL CHECK (telefone ~ '^[0-9]{10,11}$'),
    inicio       TIMESTAMP   NOT NULL,
    fim          TIMESTAMP   NOT NULL,
    status       VARCHAR(10) NOT NULL CHECK (status IN ('AGENDADO', 'CANCELADO')),
    criado_em    TIMESTAMPTZ NOT NULL,
    CHECK (inicio < fim),

    -- O banco recusa períodos sobrepostos. Encostar (um termina às 9h, outro começa às 9h) é permitido,
    -- e agendamentos cancelados liberam o horário.
    CONSTRAINT agendamento_sem_conflito
        EXCLUDE USING gist (tsrange(inicio, fim) WITH &&) WHERE (status = 'AGENDADO')
);
