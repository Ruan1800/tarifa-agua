CREATE TABLE tabela_tarifaria (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome          VARCHAR(120) NOT NULL,
    data_vigencia DATE         NOT NULL,
    ativo         BOOLEAN      NOT NULL DEFAULT TRUE,
    criado_em     TIMESTAMP    NOT NULL DEFAULT now()
);

CREATE TABLE categoria_tarifaria (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tabela_id  BIGINT      NOT NULL REFERENCES tabela_tarifaria (id) ON DELETE CASCADE,
    categoria  VARCHAR(20) NOT NULL
        CHECK (categoria IN ('COMERCIAL', 'INDUSTRIAL', 'PARTICULAR', 'PUBLICO')),
    CONSTRAINT uk_categoria_por_tabela UNIQUE (tabela_id, categoria)
);

CREATE TABLE faixa_consumo (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    categoria_id   BIGINT         NOT NULL REFERENCES categoria_tarifaria (id) ON DELETE CASCADE,
    inicio         INTEGER        NOT NULL,
    fim            INTEGER        NOT NULL,
    valor_unitario NUMERIC(12, 4) NOT NULL,
    CONSTRAINT ck_faixa_ordem_valida CHECK (inicio < fim),
    CONSTRAINT ck_faixa_inicio_nao_negativo CHECK (inicio >= 0),
    CONSTRAINT ck_faixa_valor_positivo CHECK (valor_unitario >= 0)
);

CREATE INDEX idx_categoria_tabela ON categoria_tarifaria (tabela_id);
CREATE INDEX idx_faixa_categoria  ON faixa_consumo (categoria_id);
