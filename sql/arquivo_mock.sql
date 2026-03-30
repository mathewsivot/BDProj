USE bd_eventos;

DELETE FROM REQUER;
DELETE FROM PRESTIGIA;
DELETE FROM ORGANIZA;
DELETE FROM ATIVIDADE;
DELETE FROM INSCRICAO;
DELETE FROM EVENTO;
DELETE FROM CATEGORIA;
DELETE FROM LOCAL;
DELETE FROM PARTICIPANTE;
DELETE FROM ORGANIZADOR;
DELETE FROM TELEFONE;
DELETE FROM PESSOA;

ALTER TABLE PESSOA AUTO_INCREMENT = 1;
ALTER TABLE LOCAL AUTO_INCREMENT = 1;
ALTER TABLE CATEGORIA AUTO_INCREMENT = 1;
ALTER TABLE EVENTO AUTO_INCREMENT = 1;
ALTER TABLE INSCRICAO AUTO_INCREMENT = 1;

INSERT INTO PESSOA (
    primeiro_nome, sobrenome, cpf, data_nasc, email, rua, numero, bairro, cidade, estado, cep
) VALUES
('Ana', 'Costa', '11111111111', '1992-03-15', 'ana.costa@evently.com', 'Rua das Flores', '120', 'Centro', 'Sao Paulo', 'SP', '01001000'),
('Bruno', 'Silva', '22222222222', '1988-07-21', 'bruno.silva@evently.com', 'Avenida Brasil', '450', 'Jardins', 'Sao Paulo', 'SP', '01415000'),
('Carla', 'Mendes', '33333333333', '1995-11-02', 'carla.mendes@evently.com', 'Rua da Aurora', '89', 'Boa Vista', 'Recife', 'PE', '50050000'),
('Diego', 'Souza', '44444444444', '1990-01-09', 'diego.souza@evently.com', 'Rua do Porto', '300', 'Moinhos', 'Porto Alegre', 'RS', '90560000'),
('Elisa', 'Ferreira', '55555555555', '1998-05-18', 'elisa.ferreira@evently.com', 'Rua do Comercio', '55', 'Centro', 'Curitiba', 'PR', '80010000');

INSERT INTO TELEFONE (id_pessoa, telefone) VALUES
(1, '11987654321'),
(1, '1133345566'),
(2, '11991234567'),
(3, '81999887766'),
(4, '51988776655'),
(5, '41994443322');

INSERT INTO ORGANIZADOR (id_pessoa, id_organizador, nome_empresa, avaliacao_media) VALUES
(1, 1001, 'Evently Corp', 4.80),
(2, 1002, 'Summit Makers', 4.50);

INSERT INTO PARTICIPANTE (id_pessoa, id_participante, data_cadastro) VALUES
(3, 2001, '2026-03-01'),
(4, 2002, '2026-03-05'),
(5, 2003, '2026-03-08');

INSERT INTO LOCAL (
    nome_local, capacidade_total, tipo, rua, numero, bairro, cidade, estado, cep
) VALUES
('Centro de Convencoes Paulista', 1200, 'Centro de Convencoes', 'Av. Paulista', '1000', 'Bela Vista', 'Sao Paulo', 'SP', '01310000'),
('Recife Tech Hall', 700, 'Auditorio', 'Rua do Bom Jesus', '210', 'Recife Antigo', 'Recife', 'PE', '50030170'),
('Arena Inovacao Sul', 950, 'Arena', 'Av. Ipiranga', '6681', 'Partenon', 'Porto Alegre', 'RS', '90619900');

INSERT INTO CATEGORIA (nome_categoria, descricao) VALUES
('Tecnologia', 'Eventos de tecnologia, software e inovacao'),
('Negocios', 'Networking, gestao e empreendedorismo'),
('Educacao', 'Workshops, trilhas e capacitacao');

INSERT INTO EVENTO (id_local, id_categoria) VALUES
(1, 1),
(2, 2),
(3, 3);

INSERT INTO ORGANIZA (id_pessoa_organizador, id_evento) VALUES
(1, 1),
(1, 2),
(2, 3);

INSERT INTO INSCRICAO (
    id_pessoa_participante, id_evento, data_inscricao, status_pagamento, valor_pago, forma_pagamento
) VALUES
(3, 1, '2026-03-10', 'PAGO', 350.00, 'Cartao'),
(4, 1, '2026-03-11', 'PAGO', 350.00, 'Pix'),
(5, 2, '2026-03-12', 'PENDENTE', 0.00, 'Boleto'),
(3, 3, '2026-03-12', 'PAGO', 180.00, 'Pix');

INSERT INTO ATIVIDADE (
    id_evento, num_atividade, titulo, descricao, horario_inicio, horario_fim, tipo
) VALUES
(1, 1, 'Opening Keynote', 'Panorama de IA aplicada ao mercado', '09:00:00', '10:00:00', 'Palestra'),
(1, 2, 'Hands-on React', 'Laboratorio de interfaces web modernas', '10:30:00', '12:00:00', 'Workshop'),
(2, 1, 'Leadership Roundtable', 'Mesa sobre lideranca e crescimento', '14:00:00', '15:30:00', 'Mesa Redonda'),
(3, 1, 'Design Sprint', 'Sprint guiada para validacao de ideias', '08:30:00', '10:00:00', 'Oficina'),
(3, 2, 'Product Metrics', 'Metricas de produto para squads', '10:15:00', '11:30:00', 'Palestra');

INSERT INTO PRESTIGIA (id_inscricao, id_evento, num_atividade) VALUES
(1, 1, 1),
(1, 1, 2),
(2, 1, 1),
(3, 2, 1),
(4, 3, 1),
(4, 3, 2);

INSERT INTO REQUER (
    id_evento_origem, num_atividade_origem, id_evento_requisito, num_atividade_requisito
) VALUES
(1, 2, 1, 1),
(3, 2, 3, 1);
