ALTER TABLE sla_negocio ADD COLUMN IF NOT EXISTS nivel_notificacao INTEGER DEFAULT 0;
ALTER TABLE sla_negocio ADD COLUMN IF NOT EXISTS data_ultima_notificacao TIMESTAMP;
ALTER TABLE sla_negocio ADD COLUMN IF NOT EXISTS etapa_atual TEXT;
ALTER TABLE sla_negocio ADD COLUMN IF NOT EXISTS ultima_atualizacao TIMESTAMP;