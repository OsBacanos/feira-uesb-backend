BEGIN;

ALTER TABLE feira_uesb.produto ALTER COLUMN categoria_id DROP NOT NULL;
ALTER TABLE feira_uesb.barraca ADD COLUMN IF NOT EXISTS removida_em TIMESTAMPTZ;

CREATE INDEX IF NOT EXISTS ix_barraca_feirante_edicao ON feira_uesb.barraca (feirante_id, edicao_id) WHERE removida_em IS NULL;
CREATE INDEX IF NOT EXISTS ix_produto_barraca ON feira_uesb.produto (barraca_id);
CREATE INDEX IF NOT EXISTS ix_reserva_produto_status ON feira_uesb.reserva (produto_id, status);

COMMIT;
