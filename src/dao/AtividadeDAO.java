package dao;

import model.Atividade;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class AtividadeDAO {
    public List<Atividade> listar() throws SQLException {
        String sql = """
            SELECT a.*, CONCAT('Evento #', a.id_evento, ' - ', c.nome_categoria) AS nome_evento
            FROM ATIVIDADE a
            JOIN EVENTO e ON e.id_evento = a.id_evento
            JOIN CATEGORIA c ON c.id_categoria = e.id_categoria
            ORDER BY a.id_evento, a.num_atividade
            """;
        List<Atividade> atividades = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Atividade atividade = new Atividade();
                atividade.setIdEvento(resultSet.getInt("id_evento"));
                atividade.setNumAtividade(resultSet.getInt("num_atividade"));
                atividade.setTitulo(resultSet.getString("titulo"));
                atividade.setDescricao(resultSet.getString("descricao"));
                atividade.setHorarioInicio(resultSet.getTime("horario_inicio").toLocalTime());
                atividade.setHorarioFim(resultSet.getTime("horario_fim").toLocalTime());
                atividade.setTipo(resultSet.getString("tipo"));
                atividade.setNomeEvento(resultSet.getString("nome_evento"));
                atividades.add(atividade);
            }
        }
        return atividades;
    }

    public void inserir(Atividade atividade) throws SQLException {
        String sql = """
            INSERT INTO ATIVIDADE (
                id_evento, num_atividade, titulo, descricao, horario_inicio, horario_fim, tipo
            ) VALUES (?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            preencher(statement, atividade);
            statement.executeUpdate();
        }
    }

    public void atualizar(Atividade atividade) throws SQLException {
        String sql = """
            UPDATE ATIVIDADE
            SET titulo = ?, descricao = ?, horario_inicio = ?, horario_fim = ?, tipo = ?
            WHERE id_evento = ? AND num_atividade = ?
            """;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, atividade.getTitulo());
            statement.setString(2, atividade.getDescricao());
            statement.setTime(3, Time.valueOf(atividade.getHorarioInicio()));
            statement.setTime(4, Time.valueOf(atividade.getHorarioFim()));
            statement.setString(5, atividade.getTipo());
            statement.setInt(6, atividade.getIdEvento());
            statement.setInt(7, atividade.getNumAtividade());
            statement.executeUpdate();
        }
    }

    public void excluir(int idEvento, int numAtividade) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM ATIVIDADE WHERE id_evento = ? AND num_atividade = ?"
             )) {
            statement.setInt(1, idEvento);
            statement.setInt(2, numAtividade);
            statement.executeUpdate();
        }
    }

    private void preencher(PreparedStatement statement, Atividade atividade) throws SQLException {
        statement.setInt(1, atividade.getIdEvento());
        statement.setInt(2, atividade.getNumAtividade());
        statement.setString(3, atividade.getTitulo());
        statement.setString(4, atividade.getDescricao());
        statement.setTime(5, Time.valueOf(atividade.getHorarioInicio()));
        statement.setTime(6, Time.valueOf(atividade.getHorarioFim()));
        statement.setString(7, atividade.getTipo());
    }
}
