CREATE TABLE IF NOT EXISTS sla_negocio (
    id SERIAL PRIMARY KEY,
    codigo_negocio BIGINT UNIQUE NOT NULL,
    codigo_pipe INTEGER,
    nome_negocio TEXT,
    corretor TEXT,

    data_entrada_qualificado TIMESTAMP NOT NULL,
    prazo_limite TIMESTAMP NOT NULL,

    status_sla VARCHAR(20) NOT NULL,

    data_primeira_ligacao TIMESTAMP,

    notificado_corretor BOOLEAN DEFAULT FALSE,
    notificado_gestor BOOLEAN DEFAULT FALSE,

    ultima_verificacao TIMESTAMP NOT NULL,
    created_at TIMESTAMP DEFAULT now()
);
