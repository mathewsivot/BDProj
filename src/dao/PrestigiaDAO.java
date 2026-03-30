package dao;

import model.Prestigia;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PrestigiaDAO {
    public List<Prestigia> listar() throws SQLException {
        String sql = """
            SELECT pr.id_inscricao, pr.id_evento, pr.num_atividade,
                   CONCAT('Evento #', a.id_evento, ' - ', c.nome_categoria) AS nome_evento,
                   a.titulo AS titulo_atividade
            FROM PRESTIGIA pr
            JOIN ATIVIDADE a ON a.id_evento = pr.id_evento AND a.num_atividade = pr.num_atividade
            JOIN EVENTO e ON e.id_evento = a.id_evento
            JOIN CATEGORIA c ON c.id_categoria = e.id_categoria
            ORDER BY pr.id_inscricao, pr.id_evento, pr.num_atividade
            """;
        List<Prestigia> itens = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Prestigia item = new Prestigia();
                item.setIdInscricao(resultSet.getInt("id_inscricao"));
                item.setIdEvento(resultSet.getInt("id_evento"));
                item.setNumAtividade(resultSet.getInt("num_atividade"));
                item.setNomeEvento(resultSet.getString("nome_evento"));
                item.setTituloAtividade(resultSet.getString("titulo_atividade"));
                itens.add(item);
            }
        }
        return itens;
    }

    public void inserir(Prestigia item) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO PRESTIGIA (id_inscricao, id_evento, num_atividade) VALUES (?, ?, ?)"
             )) {
            statement.setInt(1, item.getIdInscricao());
            statement.setInt(2, item.getIdEvento());
            statement.setInt(3, item.getNumAtividade());
            statement.executeUpdate();
        }
    }

    public void atualizar(int oldIdInscricao, int oldIdEvento, int oldNumAtividade, Prestigia item) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE PRESTIGIA SET id_inscricao = ?, id_evento = ?, num_atividade = ? WHERE id_inscricao = ? AND id_evento = ? AND num_atividade = ?"
             )) {
            statement.setInt(1, item.getIdInscricao());
            statement.setInt(2, item.getIdEvento());
            statement.setInt(3, item.getNumAtividade());
            statement.setInt(4, oldIdInscricao);
            statement.setInt(5, oldIdEvento);
            statement.setInt(6, oldNumAtividade);
            statement.executeUpdate();
        }
    }

    public void excluir(int idInscricao, int idEvento, int numAtividade) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM PRESTIGIA WHERE id_inscricao = ? AND id_evento = ? AND num_atividade = ?"
             )) {
            statement.setInt(1, idInscricao);
            statement.setInt(2, idEvento);
            statement.setInt(3, numAtividade);
            statement.executeUpdate();
        }
    }
}
