package dao;

import model.LocalEvento;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class LocalEventoDAO {
    public List<LocalEvento> listar() throws SQLException {
        List<LocalEvento> locais = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM LOCAL ORDER BY id_local");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                LocalEvento local = new LocalEvento();
                local.setIdLocal(resultSet.getInt("id_local"));
                local.setNomeLocal(resultSet.getString("nome_local"));
                local.setCapacidadeTotal(resultSet.getInt("capacidade_total"));
                local.setTipo(resultSet.getString("tipo"));
                local.setRua(resultSet.getString("rua"));
                local.setNumero(resultSet.getString("numero"));
                local.setBairro(resultSet.getString("bairro"));
                local.setCidade(resultSet.getString("cidade"));
                local.setEstado(resultSet.getString("estado"));
                local.setCep(resultSet.getString("cep"));
                locais.add(local);
            }
        }
        return locais;
    }

    public void inserir(LocalEvento local) throws SQLException {
        String sql = """
            INSERT INTO LOCAL (
                nome_local, capacidade_total, tipo, rua, numero, bairro, cidade, estado, cep
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(statement, local);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    local.setIdLocal(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(LocalEvento local) throws SQLException {
        String sql = """
            UPDATE LOCAL
            SET nome_local = ?, capacidade_total = ?, tipo = ?, rua = ?, numero = ?, bairro = ?, cidade = ?, estado = ?, cep = ?
            WHERE id_local = ?
            """;
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            preencher(statement, local);
            statement.setInt(10, local.getIdLocal());
            statement.executeUpdate();
        }
    }

    public void excluir(int idLocal) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM LOCAL WHERE id_local = ?")) {
            statement.setInt(1, idLocal);
            statement.executeUpdate();
        }
    }

    private void preencher(PreparedStatement statement, LocalEvento local) throws SQLException {
        statement.setString(1, local.getNomeLocal());
        statement.setInt(2, local.getCapacidadeTotal());
        statement.setString(3, local.getTipo());
        statement.setString(4, local.getRua());
        statement.setString(5, local.getNumero());
        statement.setString(6, local.getBairro());
        statement.setString(7, local.getCidade());
        statement.setString(8, local.getEstado());
        statement.setString(9, local.getCep());
    }
}
