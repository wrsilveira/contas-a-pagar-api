CREATE TABLE fornecedor (
    id   BIGSERIAL PRIMARY KEY,
    nome VARCHAR(255) NOT NULL
);

CREATE TABLE conta (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    data_vencimento DATE NOT NULL,
    data_pagamento  DATE,
    valor           NUMERIC(19, 2) NOT NULL,
    descricao       VARCHAR(500) NOT NULL,
    situacao        VARCHAR(20) NOT NULL,
    fornecedor_id   BIGINT NOT NULL REFERENCES fornecedor (id),
    CONSTRAINT chk_conta_situacao CHECK (situacao IN ('PENDENTE', 'PAGO', 'CANCELADO'))
);

CREATE INDEX idx_conta_vencimento ON conta (data_vencimento);
CREATE INDEX idx_conta_situacao ON conta (situacao);
CREATE INDEX idx_conta_fornecedor ON conta (fornecedor_id);

CREATE TABLE importacao_csv (
    protocolo     UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome_arquivo  VARCHAR(255) NOT NULL,
    status        VARCHAR(30) NOT NULL,
    total_linhas  INT NOT NULL DEFAULT 0,
    linhas_ok     INT NOT NULL DEFAULT 0,
    linhas_erro   INT NOT NULL DEFAULT 0,
    criado_em     TIMESTAMP NOT NULL DEFAULT NOW(),
    finalizado_em TIMESTAMP,
    CONSTRAINT chk_importacao_status CHECK (status IN ('PENDENTE', 'PROCESSANDO', 'CONCLUIDO', 'CONCLUIDO_COM_ERROS', 'FALHA'))
);

CREATE TABLE importacao_csv_erro (
    id          BIGSERIAL PRIMARY KEY,
    protocolo   UUID NOT NULL REFERENCES importacao_csv (protocolo) ON DELETE CASCADE,
    numero_linha INT NOT NULL,
    mensagem    VARCHAR(1000) NOT NULL
);
