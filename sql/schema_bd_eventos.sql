CREATE DATABASE IF NOT EXISTS bd_eventos;
USE bd_eventos;

CREATE TABLE IF NOT EXISTS PESSOA (
    id_pessoa      INT AUTO_INCREMENT,
    primeiro_nome  VARCHAR(50)  NOT NULL,
    sobrenome      VARCHAR(80)  NOT NULL,
    cpf            CHAR(11)     NOT NULL,
    data_nasc      DATE         NOT NULL,
    email          VARCHAR(100) NOT NULL,
    rua            VARCHAR(100) NOT NULL,
    numero         VARCHAR(10)  NOT NULL,
    bairro         VARCHAR(60)  NOT NULL,
    cidade         VARCHAR(60)  NOT NULL,
    estado         CHAR(2)      NOT NULL,
    cep            CHAR(8)      NOT NULL,
    CONSTRAINT pk_pessoa PRIMARY KEY (id_pessoa),
    CONSTRAINT uq_pessoa_cpf UNIQUE (cpf),
    CONSTRAINT uq_pessoa_email UNIQUE (email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS TELEFONE (
    id_pessoa INT         NOT NULL,
    telefone  VARCHAR(15) NOT NULL,
    CONSTRAINT pk_telefone PRIMARY KEY (id_pessoa, telefone),
    CONSTRAINT fk_telefone_pessoa
        FOREIGN KEY (id_pessoa)
        REFERENCES PESSOA(id_pessoa)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ORGANIZADOR (
    id_pessoa        INT           NOT NULL,
    id_organizador   INT           NOT NULL,
    nome_empresa     VARCHAR(100),
    avaliacao_media  DECIMAL(3,2),
    CONSTRAINT pk_organizador PRIMARY KEY (id_pessoa),
    CONSTRAINT uq_organizador_id UNIQUE (id_organizador),
    CONSTRAINT fk_organizador_pessoa
        FOREIGN KEY (id_pessoa)
        REFERENCES PESSOA(id_pessoa)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT ck_organizador_avaliacao
        CHECK (avaliacao_media IS NULL OR (avaliacao_media >= 0 AND avaliacao_media <= 5))
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS PARTICIPANTE (
    id_pessoa         INT  NOT NULL,
    id_participante   INT  NOT NULL,
    data_cadastro     DATE NOT NULL,
    CONSTRAINT pk_participante PRIMARY KEY (id_pessoa),
    CONSTRAINT uq_participante_id UNIQUE (id_participante),
    CONSTRAINT fk_participante_pessoa
        FOREIGN KEY (id_pessoa)
        REFERENCES PESSOA(id_pessoa)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS LOCAL (
    id_local           INT AUTO_INCREMENT,
    nome_local         VARCHAR(100) NOT NULL,
    capacidade_total   INT          NOT NULL,
    tipo               VARCHAR(40)  NOT NULL,
    rua                VARCHAR(100) NOT NULL,
    numero             VARCHAR(10)  NOT NULL,
    bairro             VARCHAR(60)  NOT NULL,
    cidade             VARCHAR(60)  NOT NULL,
    estado             CHAR(2)      NOT NULL,
    cep                CHAR(8)      NOT NULL,
    CONSTRAINT pk_local PRIMARY KEY (id_local),
    CONSTRAINT ck_local_capacidade CHECK (capacidade_total > 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS CATEGORIA (
    id_categoria    INT AUTO_INCREMENT,
    nome_categoria  VARCHAR(60)  NOT NULL,
    descricao       VARCHAR(255),
    CONSTRAINT pk_categoria PRIMARY KEY (id_categoria)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS EVENTO (
    id_evento     INT AUTO_INCREMENT,
    id_local      INT NOT NULL,
    id_categoria  INT NOT NULL,
    CONSTRAINT pk_evento PRIMARY KEY (id_evento),
    CONSTRAINT fk_evento_local
        FOREIGN KEY (id_local)
        REFERENCES LOCAL(id_local)
        ON DELETE RESTRICT
        ON UPDATE CASCADE,
    CONSTRAINT fk_evento_categoria
        FOREIGN KEY (id_categoria)
        REFERENCES CATEGORIA(id_categoria)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ORGANIZA (
    id_pessoa_organizador  INT NOT NULL,
    id_evento              INT NOT NULL,
    CONSTRAINT pk_organiza PRIMARY KEY (id_pessoa_organizador, id_evento),
    CONSTRAINT fk_organiza_organizador
        FOREIGN KEY (id_pessoa_organizador)
        REFERENCES ORGANIZADOR(id_pessoa)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_organiza_evento
        FOREIGN KEY (id_evento)
        REFERENCES EVENTO(id_evento)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS INSCRICAO (
    id_inscricao             INT AUTO_INCREMENT,
    id_pessoa_participante   INT           NOT NULL,
    id_evento                INT           NOT NULL,
    data_inscricao           DATE          NOT NULL,
    status_pagamento         VARCHAR(20)   NOT NULL,
    valor_pago               DECIMAL(10,2) NOT NULL,
    forma_pagamento          VARCHAR(30)   NOT NULL,
    CONSTRAINT pk_inscricao PRIMARY KEY (id_inscricao),
    CONSTRAINT uq_inscricao_participante_evento UNIQUE (id_pessoa_participante, id_evento),
    CONSTRAINT uq_inscricao_id_evento UNIQUE (id_inscricao, id_evento),
    CONSTRAINT fk_inscricao_participante
        FOREIGN KEY (id_pessoa_participante)
        REFERENCES PARTICIPANTE(id_pessoa)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_inscricao_evento
        FOREIGN KEY (id_evento)
        REFERENCES EVENTO(id_evento)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT ck_inscricao_valor CHECK (valor_pago >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS ATIVIDADE (
    id_evento       INT          NOT NULL,
    num_atividade   INT          NOT NULL,
    titulo          VARCHAR(100) NOT NULL,
    descricao       VARCHAR(255),
    horario_inicio  TIME         NOT NULL,
    horario_fim     TIME         NOT NULL,
    tipo            VARCHAR(40)  NOT NULL,
    CONSTRAINT pk_atividade PRIMARY KEY (id_evento, num_atividade),
    CONSTRAINT fk_atividade_evento
        FOREIGN KEY (id_evento)
        REFERENCES EVENTO(id_evento)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT ck_atividade_horario CHECK (horario_fim > horario_inicio)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS PRESTIGIA (
    id_inscricao    INT NOT NULL,
    id_evento       INT NOT NULL,
    num_atividade   INT NOT NULL,
    CONSTRAINT pk_prestigia PRIMARY KEY (id_inscricao, id_evento, num_atividade),
    CONSTRAINT fk_prestigia_inscricao
        FOREIGN KEY (id_inscricao, id_evento)
        REFERENCES INSCRICAO(id_inscricao, id_evento)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_prestigia_atividade
        FOREIGN KEY (id_evento, num_atividade)
        REFERENCES ATIVIDADE(id_evento, num_atividade)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

CREATE TABLE IF NOT EXISTS REQUER (
    id_evento_origem         INT NOT NULL,
    num_atividade_origem     INT NOT NULL,
    id_evento_requisito      INT NOT NULL,
    num_atividade_requisito  INT NOT NULL,
    CONSTRAINT pk_requer PRIMARY KEY (
        id_evento_origem,
        num_atividade_origem,
        id_evento_requisito,
        num_atividade_requisito
    ),
    CONSTRAINT fk_requer_atividade_origem
        FOREIGN KEY (id_evento_origem, num_atividade_origem)
        REFERENCES ATIVIDADE(id_evento, num_atividade)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_requer_atividade_requisito
        FOREIGN KEY (id_evento_requisito, num_atividade_requisito)
        REFERENCES ATIVIDADE(id_evento, num_atividade)
        ON DELETE CASCADE
        ON UPDATE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
