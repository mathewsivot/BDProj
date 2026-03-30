package dao;

import model.Inscricao;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class InscricaoDAO {
    public List<Inscricao> listar() throws SQLException {
        String sql = """
            SELECT i.*, CONCAT(p.primeiro_nome, ' ', p.sobrenome) AS nome_participante,
                   CONCAT('Evento #', e.id_evento, ' - ', c.nome_categoria) AS nome_evento
            FROM INSCRICAO i
            JOIN PARTICIPANTE pt ON pt.id_pessoa = i.id_pessoa_participante
            JOIN PESSOA p ON p.id_pessoa = pt.id_pessoa
            JOIN EVENTO e ON e.id_evento = i.id_evento
            JOIN CATEGORIA c ON c.id_categoria = e.id_categoria
            ORDER BY i.id_inscricao
            """;
        List<Inscricao> inscricoes = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Inscricao inscricao = new Inscricao();
                inscricao.setIdInscricao(resultSet.getInt("id_inscricao"));
                inscricao.setIdPessoaParticipante(resultSet.getInt("id_pessoa_participante"));
                inscricao.setIdEvento(resultSet.getInt("id_evento"));
                inscricao.setDataInscricao(resultSet.getDate("data_inscricao").toLocalDate());
                inscricao.setStatusPagamento(resultSet.getString("status_pagamento"));
                inscricao.setValorPago(resultSet.getBigDecimal("valor_pago"));
                inscricao.setFormaPagamento(resultSet.getString("forma_pagamento"));
                inscricao.setNomeParticipante(resultSet.getString("nome_participante"));
                inscricao.setNomeEvento(resultSet.getString("nome_evento"));
                inscricoes.add(inscricao);
            }
        }
        return inscricoes;
    }

    public void inserir(Inscricao inscricao) throws SQLException {
        String sql = """
            INSERT INTO INSCRICAO (
                id_pessoa_participante, id_evento, data_inscricao, status_pagamento, valor_pago, forma_pagamento
            ) VALUES (?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(statement, inscricao);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    inscricao.setIdInscricao(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(Inscricao inscricao) throws SQLException {
        String sql = """
            UPDATE INSCRICAO
            SET id_pessoa_participante = ?, id_evento = ?, data_inscricao = ?, status_pagamento = ?, valor_pago = ?, forma_pagamento = ?
            WHERE id_inscricao = ?
            """;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            preencher(statement, inscricao);
            statement.setInt(7, inscricao.getIdInscricao());
            statement.executeUpdate();
        }
    }

    public void excluir(int idInscricao) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM INSCRICAO WHERE id_inscricao = ?")) {
            statement.setInt(1, idInscricao);
            statement.executeUpdate();
        }
    }

    private void preencher(PreparedStatement statement, Inscricao inscricao) throws SQLException {
        statement.setInt(1, inscricao.getIdPessoaParticipante());
        statement.setInt(2, inscricao.getIdEvento());
        statement.setDate(3, Date.valueOf(inscricao.getDataInscricao()));
        statement.setString(4, inscricao.getStatusPagamento());
        statement.setBigDecimal(5, inscricao.getValorPago());
        statement.setString(6, inscricao.getFormaPagamento());
    }
}
