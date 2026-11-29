-- Executado a cada inicialização. O "IF NOT EXISTS" preserva os dados já gravados.

CREATE TABLE IF NOT EXISTS organismo (
    id              BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    nome_cientifico VARCHAR(150) NOT NULL UNIQUE,
    nome_comum      VARCHAR(150),
    grupo           VARCHAR(20)  NOT NULL
);

-- Relacionamento 1..N: um organismo possui várias sequências.
-- Herança: DNA, RNA e proteína compartilham a tabela e são diferenciados pela coluna "tipo".
CREATE TABLE IF NOT EXISTS sequencia (
    id            BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    tipo          VARCHAR(10)     NOT NULL CHECK (tipo IN ('DNA', 'RNA', 'PROTEINA')),
    codigo_acesso VARCHAR(50)     NOT NULL UNIQUE,
    descricao     VARCHAR(500),
    residuos      VARCHAR(100000) NOT NULL,
    organismo_id  BIGINT          NOT NULL,
    CONSTRAINT fk_sequencia_organismo FOREIGN KEY (organismo_id) REFERENCES organismo (id)
);

CREATE TABLE IF NOT EXISTS estudo (
    id                      BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    titulo                  VARCHAR(200)  NOT NULL,
    descricao               VARCHAR(1000),
    pesquisador_responsavel VARCHAR(150)  NOT NULL,
    data_inicio             DATE          NOT NULL
);

-- Relacionamento N..N: um estudo analisa várias sequências e uma sequência participa de vários estudos.
CREATE TABLE IF NOT EXISTS estudo_sequencia (
    estudo_id    BIGINT NOT NULL,
    sequencia_id BIGINT NOT NULL,
    PRIMARY KEY (estudo_id, sequencia_id),
    CONSTRAINT fk_vinculo_estudo FOREIGN KEY (estudo_id) REFERENCES estudo (id) ON DELETE CASCADE,
    CONSTRAINT fk_vinculo_sequencia FOREIGN KEY (sequencia_id) REFERENCES sequencia (id) ON DELETE CASCADE
);
