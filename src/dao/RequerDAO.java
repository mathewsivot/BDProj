package dao;

import model.Requer;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RequerDAO {
    public List<Requer> listar() throws SQLException {
        String sql = """
            SELECT r.*,
                   CONCAT('Evento #', ao.id_evento, ' / Atv ', ao.num_atividade, ' - ', ao.titulo) AS origem_label,
                   CONCAT('Evento #', ar.id_evento, ' / Atv ', ar.num_atividade, ' - ', ar.titulo) AS requisito_label
            FROM REQUER r
            JOIN ATIVIDADE ao ON ao.id_evento = r.id_evento_origem AND ao.num_atividade = r.num_atividade_origem
            JOIN ATIVIDADE ar ON ar.id_evento = r.id_evento_requisito AND ar.num_atividade = r.num_atividade_requisito
            ORDER BY r.id_evento_origem, r.num_atividade_origem, r.id_evento_requisito, r.num_atividade_requisito
            """;
        List<Requer> itens = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Requer item = new Requer();
                item.setIdEventoOrigem(resultSet.getInt("id_evento_origem"));
                item.setNumAtividadeOrigem(resultSet.getInt("num_atividade_origem"));
                item.setIdEventoRequisito(resultSet.getInt("id_evento_requisito"));
                item.setNumAtividadeRequisito(resultSet.getInt("num_atividade_requisito"));
                item.setOrigemLabel(resultSet.getString("origem_label"));
                item.setRequisitoLabel(resultSet.getString("requisito_label"));
                itens.add(item);
            }
        }
        return itens;
    }

    public void inserir(Requer item) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO REQUER (id_evento_origem, num_atividade_origem, id_evento_requisito, num_atividade_requisito) VALUES (?, ?, ?, ?)"
             )) {
            preencher(statement, item);
            statement.executeUpdate();
        }
    }

    public void atualizar(
        int oldIdEventoOrigem,
        int oldNumAtividadeOrigem,
        int oldIdEventoRequisito,
        int oldNumAtividadeRequisito,
        Requer item
    ) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE REQUER SET id_evento_origem = ?, num_atividade_origem = ?, id_evento_requisito = ?, num_atividade_requisito = ? WHERE id_evento_origem = ? AND num_atividade_origem = ? AND id_evento_requisito = ? AND num_atividade_requisito = ?"
             )) {
            preencher(statement, item);
            statement.setInt(5, oldIdEventoOrigem);
            statement.setInt(6, oldNumAtividadeOrigem);
            statement.setInt(7, oldIdEventoRequisito);
            statement.setInt(8, oldNumAtividadeRequisito);
            statement.executeUpdate();
        }
    }

    public void excluir(int idEventoOrigem, int numAtividadeOrigem, int idEventoRequisito, int numAtividadeRequisito) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM REQUER WHERE id_evento_origem = ? AND num_atividade_origem = ? AND id_evento_requisito = ? AND num_atividade_requisito = ?"
             )) {
            statement.setInt(1, idEventoOrigem);
            statement.setInt(2, numAtividadeOrigem);
            statement.setInt(3, idEventoRequisito);
            statement.setInt(4, numAtividadeRequisito);
            statement.executeUpdate();
        }
    }

    private void preencher(PreparedStatement statement, Requer item) throws SQLException {
        statement.setInt(1, item.getIdEventoOrigem());
        statement.setInt(2, item.getNumAtividadeOrigem());
        statement.setInt(3, item.getIdEventoRequisito());
        statement.setInt(4, item.getNumAtividadeRequisito());
    }
}
