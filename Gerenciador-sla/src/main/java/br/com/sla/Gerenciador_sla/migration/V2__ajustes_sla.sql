-- tornar ultima_verificacao nullable (igual à entity)
ALTER TABLE sla_negocio
ALTER COLUMN ultima_verificacao DROP NOT NULL;

-- adicionar total_verificacoes
ALTER TABLE sla_negocio
ADD COLUMN IF NOT EXISTS total_verificacoes INTEGER DEFAULT 0;

-- adicionar ultima_notificacao
ALTER TABLE sla_negocio
ADD COLUMN IF NOT EXISTS ultima_notificacao TIMESTAMP;
