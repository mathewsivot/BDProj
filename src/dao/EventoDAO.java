package dao;

import model.Evento;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class EventoDAO {
    public List<Evento> listar() throws SQLException {
        String sql = """
            SELECT e.id_evento, e.id_local, e.id_categoria, l.nome_local, c.nome_categoria
            FROM EVENTO e
            JOIN LOCAL l ON l.id_local = e.id_local
            JOIN CATEGORIA c ON c.id_categoria = e.id_categoria
            ORDER BY e.id_evento
            """;
        List<Evento> eventos = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Evento evento = new Evento();
                evento.setIdEvento(resultSet.getInt("id_evento"));
                evento.setIdLocal(resultSet.getInt("id_local"));
                evento.setIdCategoria(resultSet.getInt("id_categoria"));
                evento.setNomeLocal(resultSet.getString("nome_local"));
                evento.setNomeCategoria(resultSet.getString("nome_categoria"));
                eventos.add(evento);
            }
        }
        return eventos;
    }

    public void inserir(Evento evento) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO EVENTO (id_local, id_categoria) VALUES (?, ?)",
                 Statement.RETURN_GENERATED_KEYS
             )) {
            statement.setInt(1, evento.getIdLocal());
            statement.setInt(2, evento.getIdCategoria());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    evento.setIdEvento(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(Evento evento) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE EVENTO SET id_local = ?, id_categoria = ? WHERE id_evento = ?"
             )) {
            statement.setInt(1, evento.getIdLocal());
            statement.setInt(2, evento.getIdCategoria());
            statement.setInt(3, evento.getIdEvento());
            statement.executeUpdate();
        }
    }

    public void excluir(int idEvento) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM EVENTO WHERE id_evento = ?")) {
            statement.setInt(1, idEvento);
            statement.executeUpdate();
        }
    }
}
