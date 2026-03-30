package dao;

import model.Organiza;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class OrganizaDAO {
    public List<Organiza> listar() throws SQLException {
        String sql = """
            SELECT og.id_pessoa_organizador, og.id_evento,
                   CONCAT(p.primeiro_nome, ' ', p.sobrenome) AS nome_organizador,
                   CONCAT('Evento #', e.id_evento, ' - ', c.nome_categoria) AS nome_evento
            FROM ORGANIZA og
            JOIN ORGANIZADOR o ON o.id_pessoa = og.id_pessoa_organizador
            JOIN PESSOA p ON p.id_pessoa = o.id_pessoa
            JOIN EVENTO e ON e.id_evento = og.id_evento
            JOIN CATEGORIA c ON c.id_categoria = e.id_categoria
            ORDER BY og.id_pessoa_organizador, og.id_evento
            """;
        List<Organiza> itens = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Organiza item = new Organiza();
                item.setIdPessoaOrganizador(resultSet.getInt("id_pessoa_organizador"));
                item.setIdEvento(resultSet.getInt("id_evento"));
                item.setNomeOrganizador(resultSet.getString("nome_organizador"));
                item.setNomeEvento(resultSet.getString("nome_evento"));
                itens.add(item);
            }
        }
        return itens;
    }

    public void inserir(Organiza item) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO ORGANIZA (id_pessoa_organizador, id_evento) VALUES (?, ?)"
             )) {
            statement.setInt(1, item.getIdPessoaOrganizador());
            statement.setInt(2, item.getIdEvento());
            statement.executeUpdate();
        }
    }

    public void atualizar(int oldIdPessoaOrganizador, int oldIdEvento, Organiza item) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE ORGANIZA SET id_pessoa_organizador = ?, id_evento = ? WHERE id_pessoa_organizador = ? AND id_evento = ?"
             )) {
            statement.setInt(1, item.getIdPessoaOrganizador());
            statement.setInt(2, item.getIdEvento());
            statement.setInt(3, oldIdPessoaOrganizador);
            statement.setInt(4, oldIdEvento);
            statement.executeUpdate();
        }
    }

    public void excluir(int idPessoaOrganizador, int idEvento) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "DELETE FROM ORGANIZA WHERE id_pessoa_organizador = ? AND id_evento = ?"
             )) {
            statement.setInt(1, idPessoaOrganizador);
            statement.setInt(2, idEvento);
            statement.executeUpdate();
        }
    }
}
