package dao;

import model.Organizador;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class OrganizadorDAO {
    public List<Organizador> listar() throws SQLException {
        String sql = """
            SELECT o.*, CONCAT(p.primeiro_nome, ' ', p.sobrenome) AS nome_pessoa
            FROM ORGANIZADOR o
            JOIN PESSOA p ON p.id_pessoa = o.id_pessoa
            ORDER BY o.id_organizador
            """;
        List<Organizador> organizadores = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Organizador organizador = new Organizador();
                organizador.setIdPessoa(resultSet.getInt("id_pessoa"));
                organizador.setIdOrganizador(resultSet.getInt("id_organizador"));
                organizador.setNomeEmpresa(resultSet.getString("nome_empresa"));
                organizador.setAvaliacaoMedia(resultSet.getBigDecimal("avaliacao_media"));
                organizador.setNomePessoa(resultSet.getString("nome_pessoa"));
                organizadores.add(organizador);
            }
        }
        return organizadores;
    }

    public void inserir(Organizador organizador) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO ORGANIZADOR (id_pessoa, id_organizador, nome_empresa, avaliacao_media) VALUES (?, ?, ?, ?)"
             )) {
            preencher(statement, organizador);
            statement.executeUpdate();
        }
    }

    public void atualizar(Organizador organizador) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE ORGANIZADOR SET id_organizador = ?, nome_empresa = ?, avaliacao_media = ? WHERE id_pessoa = ?"
             )) {
            statement.setInt(1, organizador.getIdOrganizador());
            statement.setString(2, organizador.getNomeEmpresa());
            if (organizador.getAvaliacaoMedia() == null) {
                statement.setNull(3, Types.DECIMAL);
            } else {
                statement.setBigDecimal(3, organizador.getAvaliacaoMedia());
            }
            statement.setInt(4, organizador.getIdPessoa());
            statement.executeUpdate();
        }
    }

    public void excluir(int idPessoa) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM ORGANIZADOR WHERE id_pessoa = ?")) {
            statement.setInt(1, idPessoa);
            statement.executeUpdate();
        }
    }

    private void preencher(PreparedStatement statement, Organizador organizador) throws SQLException {
        statement.setInt(1, organizador.getIdPessoa());
        statement.setInt(2, organizador.getIdOrganizador());
        statement.setString(3, organizador.getNomeEmpresa());
        if (organizador.getAvaliacaoMedia() == null) {
            statement.setNull(4, Types.DECIMAL);
        } else {
            statement.setBigDecimal(4, organizador.getAvaliacaoMedia());
        }
    }
}
