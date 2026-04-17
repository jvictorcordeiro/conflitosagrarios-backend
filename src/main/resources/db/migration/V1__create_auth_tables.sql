CREATE TABLE tipo_usuario (
    id BIGSERIAL PRIMARY KEY,
    descricao VARCHAR(100) NOT NULL
);

CREATE TABLE usuario (
    id         BIGSERIAL PRIMARY KEY,
    nome       VARCHAR(255) NOT NULL,
    email      VARCHAR(255) UNIQUE,
    cpf        VARCHAR(11)  NOT NULL UNIQUE,
    password   VARCHAR(255) NOT NULL,
    ativo      BOOLEAN      NOT NULL DEFAULT TRUE,
    tipo_usuario_id BIGINT REFERENCES tipo_usuario (id)
);

CREATE TABLE refresh_token (
    id         BIGSERIAL PRIMARY KEY,
    token      VARCHAR(512) NOT NULL UNIQUE,
    usuario_id BIGINT       NOT NULL REFERENCES usuario (id),
    expires_at TIMESTAMP    NOT NULL,
    revoked    BOOLEAN      NOT NULL DEFAULT FALSE
);
