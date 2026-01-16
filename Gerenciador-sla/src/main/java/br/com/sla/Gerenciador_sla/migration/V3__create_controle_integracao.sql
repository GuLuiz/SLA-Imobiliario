CREATE TABLE IF NOT EXISTS integracao_controle (
    id SERIAL PRIMARY KEY,
    ultima_execucao TIMESTAMP NOT NULL
);

-- garante um registro inicial
INSERT INTO integracao_controle (id, ultima_execucao)
VALUES (1, '2026-01-01 00:00:00')
ON CONFLICT (id) DO NOTHING;