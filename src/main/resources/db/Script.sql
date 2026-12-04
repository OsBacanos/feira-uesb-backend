-- ---------------------------------
-- FEIRA COMUNITÁRIA DA UESB
-- Banco de dados: feira_comunitaria_uesb
-- ---------------------------------

BEGIN;

CREATE SCHEMA IF NOT EXISTS feira_uesb;
SET LOCAL search_path TO feira_uesb;

-- ---------------------------------
-- TIPOS ENUMERADOS
-- ---------------------------------

CREATE TYPE status_categoria AS ENUM ('ATIVA',    'INATIVA');
CREATE TYPE status_barraca   AS ENUM ('PENDENTE', 'APROVADA', 'REJEITADA');
CREATE TYPE status_reserva   AS ENUM ('PENDENTE', 'PAGA',     'RETIRADA',  'CANCELADA',  'EXPIRADA');

-- ---------------------------------
-- feira_uesb.feirante
-- ---------------------------------

CREATE TABLE feirante (
	user_id 	UUID 			PRIMARY KEY 	DEFAULT gen_random_uuid(),
	nome		TEXT 			NOT NULL,
	email		TEXT 			NOT NULL 		UNIQUE,
	senha_hash	TEXT 			NOT NULL,
	telefone	TEXT 			NOT NULL,
	criado_em	TIMESTAMPTZ 	NOT NULL 		DEFAULT CURRENT_TIMESTAMP
);

-- ---------------------------------
-- feira_uesb.organizador
-- ---------------------------------

CREATE TABLE organizador (
	organizador_id  UUID  PRIMARY KEY 	DEFAULT gen_random_uuid(),
	nome            TEXT  NOT NULL,
	email           TEXT  NOT NULL 		UNIQUE,
	senha_hash      TEXT  NOT NULL
);

-- ---------------------------------
-- feira_uesb.edicao_feira
-- ---------------------------------

CREATE TABLE edicao_feira (
	edicao_feira_id 	UUID			PRIMARY KEY 	DEFAULT gen_random_uuid(),
	data_realizacao 	TIMESTAMPTZ 	NOT NULL
);

-- ---------------------------------
-- feira_uesb.categoria
-- ---------------------------------

CREATE TABLE categoria (
	categoria_id	UUID 				PRIMARY KEY 	DEFAULT gen_random_uuid(),
	nome			TEXT				NOT NULL,
	ativa			status_categoria 	NOT NULL 		DEFAULT 'ATIVA'
);

-- ---------------------------------
-- feira_uesb.barraca
-- ---------------------------------

CREATE TABLE barraca (
	barraca_id			UUID				PRIMARY KEY		DEFAULT gen_random_uuid(),
	feirante_id			UUID				NOT NULL,
	edicao_id			UUID				NOT NULL,
	categoria_id		UUID				NOT NULL,
	organizador_id		UUID,
	nome				TEXT				NOT NULL,
	descricao			TEXT				NOT NULL,
	foto_url			TEXT				NOT NULL,
	status				status_barraca		NOT NULL		DEFAULT 'PENDENTE',
	motivo_rejeicao		TEXT,

	CONSTRAINT fk_barraca_feirante     FOREIGN KEY (feirante_id)     REFERENCES feirante     (user_id),
	CONSTRAINT fk_barraca_edicao       FOREIGN KEY (edicao_id)       REFERENCES edicao_feira (edicao_feira_id),
	CONSTRAINT fk_barraca_categoria    FOREIGN KEY (categoria_id)    REFERENCES categoria    (categoria_id),
	CONSTRAINT fk_barraca_organizador  FOREIGN KEY (organizador_id)  REFERENCES organizador  (organizador_id),

	CONSTRAINT ck_barraca_avaliador CHECK (status = 'PENDENTE' OR organizador_id IS NOT NULL),
	CONSTRAINT ck_barraca_motivo    CHECK (status <> 'REJEITADA' OR motivo_rejeicao IS NOT NULL)
);

-- ---------------------------------
-- feira_uesb.produto
-- ---------------------------------

CREATE TABLE produto (
	produto_id		UUID			PRIMARY KEY		DEFAULT gen_random_uuid(),
	barraca_id		UUID			NOT NULL,
	categoria_id	UUID			NOT NULL,
	nome			TEXT			NOT NULL,
	descricao		TEXT			NOT NULL,
	preco			NUMERIC(10,2)	NOT NULL,
	foto_url		TEXT			NOT NULL,
	estoque			INTEGER			NOT NULL		DEFAULT 0,
	ativo			BOOLEAN			NOT NULL		DEFAULT TRUE,

	CONSTRAINT fk_produto_barraca    FOREIGN KEY (barraca_id)   REFERENCES barraca   (barraca_id),
	CONSTRAINT fk_produto_categoria  FOREIGN KEY (categoria_id) REFERENCES categoria (categoria_id),

	CONSTRAINT ck_produto_preco   CHECK (preco >= 0),
	CONSTRAINT ck_produto_estoque CHECK (estoque >= 0)
);

-- ---------------------------------
-- feira_uesb.reserva
-- ---------------------------------

CREATE TABLE reserva (
	reserva_id			UUID			PRIMARY KEY		DEFAULT gen_random_uuid(),
	produto_id			UUID			NOT NULL,
	nome_consumidor		TEXT			NOT NULL,
	email_consumidor	TEXT			NOT NULL,
	quantidade			INTEGER			NOT NULL,
	valor				NUMERIC(10,2)	NOT NULL,
	status				status_reserva	NOT NULL		DEFAULT 'PENDENTE',
	criada_em			TIMESTAMPTZ		NOT NULL		DEFAULT CURRENT_TIMESTAMP,
	expira_em			TIMESTAMPTZ		NOT NULL,
	codigo_retirada		TEXT			NOT NULL		UNIQUE,
	retirada_em			TIMESTAMPTZ,
	id_transacao_pix	TEXT			UNIQUE,

	CONSTRAINT fk_reserva_produto FOREIGN KEY (produto_id) REFERENCES produto (produto_id),

	CONSTRAINT ck_reserva_quantidade CHECK (quantidade > 0),
	CONSTRAINT ck_reserva_valor      CHECK (valor >= 0),
	CONSTRAINT ck_reserva_expiracao  CHECK (expira_em > criada_em),
	-- reserva retirada precisa ter a data/hora da retirada
	CONSTRAINT ck_reserva_retirada   CHECK (status <> 'RETIRADA' OR retirada_em IS NOT NULL)
);

-- ---------------------------------
-- feira_uesb.log_auditoria
-- ---------------------------------

CREATE TABLE log_auditoria (
	log_auditoria_id	UUID			PRIMARY KEY		DEFAULT gen_random_uuid(),
	entidade			TEXT			NOT NULL,
	entidade_id			UUID			NOT NULL,
	acao				TEXT			NOT NULL,
	autor				TEXT			NOT NULL,
	dados_anteriores	JSONB,
	dados_novos			JSONB,
	criado_em			TIMESTAMPTZ		NOT NULL		DEFAULT CURRENT_TIMESTAMP
);

COMMIT;
