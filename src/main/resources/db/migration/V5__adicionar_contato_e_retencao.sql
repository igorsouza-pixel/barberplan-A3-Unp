ALTER TABLE configuracao
    ADD COLUMN contato           VARCHAR(100),
    ADD COLUMN meses_de_retencao INTEGER NOT NULL DEFAULT 12 CHECK (meses_de_retencao BETWEEN 1 AND 60);
