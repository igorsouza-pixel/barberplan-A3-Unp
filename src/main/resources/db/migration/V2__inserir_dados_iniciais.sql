-- Mesmos serviços e preços da versão original (legado/src/Barbearia.java), agora com duração.
INSERT INTO servico (nome, preco, duracao_minutos) VALUES
    ('Corte', 25.00, 30),
    ('Barba', 20.00, 30),
    ('Corte + Barba', 45.00, 60);

INSERT INTO periodo_atendimento (dia_semana, inicio, fim)
SELECT dia, inicio, fim
FROM (VALUES ('MONDAY'), ('TUESDAY'), ('WEDNESDAY'), ('THURSDAY'), ('FRIDAY'), ('SATURDAY')) AS dias (dia)
CROSS JOIN (VALUES (TIME '08:00', TIME '12:00'), (TIME '14:00', TIME '18:00')) AS periodos (inicio, fim);

INSERT INTO configuracao (id, nome_barbearia, fuso_horario, intervalo_minutos, antecedencia_maxima_dias)
VALUES (1, 'BarberPlan', 'America/Fortaleza', 30, 30);
