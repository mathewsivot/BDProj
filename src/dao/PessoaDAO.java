package dao;

import model.Pessoa;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class PessoaDAO {
    public List<Pessoa> listar() throws SQLException {
        String sql = """
            SELECT p.*, t.telefone
            FROM PESSOA p
            LEFT JOIN TELEFONE t ON t.id_pessoa = p.id_pessoa
            ORDER BY p.id_pessoa
            """;

        Map<Integer, Pessoa> pessoas = new LinkedHashMap<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                int idPessoa = resultSet.getInt("id_pessoa");
                Pessoa pessoa = pessoas.computeIfAbsent(idPessoa, ignored -> mapPessoa(resultSet));
                String telefone = resultSet.getString("telefone");
                if (telefone != null && !telefone.isBlank()) {
                    pessoa.getTelefones().add(telefone);
                }
            }
        }
        return new ArrayList<>(pessoas.values());
    }

    public void inserir(Pessoa pessoa) throws SQLException {
        String sql = """
            INSERT INTO PESSOA (
                primeiro_nome, sobrenome, cpf, data_nasc, email,
                rua, numero, bairro, cidade, estado, cep
            ) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            connection.setAutoCommit(false);
            try {
                preencherPessoa(statement, pessoa);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        pessoa.setIdPessoa(keys.getInt(1));
                    }
                }
                salvarTelefones(connection, pessoa);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void atualizar(Pessoa pessoa) throws SQLException {
        String sql = """
            UPDATE PESSOA
            SET primeiro_nome = ?, sobrenome = ?, cpf = ?, data_nasc = ?, email = ?,
                rua = ?, numero = ?, bairro = ?, cidade = ?, estado = ?, cep = ?
            WHERE id_pessoa = ?
            """;

        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            connection.setAutoCommit(false);
            try {
                preencherPessoa(statement, pessoa);
                statement.setInt(12, pessoa.getIdPessoa());
                statement.executeUpdate();
                limparTelefones(connection, pessoa.getIdPessoa());
                salvarTelefones(connection, pessoa);
                connection.commit();
            } catch (SQLException exception) {
                connection.rollback();
                throw exception;
            } finally {
                connection.setAutoCommit(true);
            }
        }
    }

    public void excluir(int idPessoa) throws SQLException {
        String sql = "DELETE FROM PESSOA WHERE id_pessoa = ?";
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, idPessoa);
            statement.executeUpdate();
        }
    }

    private void preencherPessoa(PreparedStatement statement, Pessoa pessoa) throws SQLException {
        statement.setString(1, pessoa.getPrimeiroNome());
        statement.setString(2, pessoa.getSobrenome());
        statement.setString(3, pessoa.getCpf());
        statement.setDate(4, Date.valueOf(pessoa.getDataNascimento()));
        statement.setString(5, pessoa.getEmail());
        statement.setString(6, pessoa.getRua());
        statement.setString(7, pessoa.getNumero());
        statement.setString(8, pessoa.getBairro());
        statement.setString(9, pessoa.getCidade());
        statement.setString(10, pessoa.getEstado());
        statement.setString(11, pessoa.getCep());
    }

    private void salvarTelefones(Connection connection, Pessoa pessoa) throws SQLException {
        String sql = "INSERT INTO TELEFONE (id_pessoa, telefone) VALUES (?, ?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (String telefone : pessoa.getTelefones()) {
                if (!telefone.isBlank()) {
                    statement.setInt(1, pessoa.getIdPessoa());
                    statement.setString(2, telefone.trim());
                    statement.addBatch();
                }
            }
            statement.executeBatch();
        }
    }

    private void limparTelefones(Connection connection, int idPessoa) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM TELEFONE WHERE id_pessoa = ?")) {
            statement.setInt(1, idPessoa);
            statement.executeUpdate();
        }
    }

    private Pessoa mapPessoa(ResultSet resultSet) {
        try {
            Pessoa pessoa = new Pessoa();
            pessoa.setIdPessoa(resultSet.getInt("id_pessoa"));
            pessoa.setPrimeiroNome(resultSet.getString("primeiro_nome"));
            pessoa.setSobrenome(resultSet.getString("sobrenome"));
            pessoa.setCpf(resultSet.getString("cpf"));
            pessoa.setDataNascimento(resultSet.getDate("data_nasc").toLocalDate());
            pessoa.setEmail(resultSet.getString("email"));
            pessoa.setRua(resultSet.getString("rua"));
            pessoa.setNumero(resultSet.getString("numero"));
            pessoa.setBairro(resultSet.getString("bairro"));
            pessoa.setCidade(resultSet.getString("cidade"));
            pessoa.setEstado(resultSet.getString("estado"));
            pessoa.setCep(resultSet.getString("cep"));
            return pessoa;
        } catch (SQLException exception) {
            throw new IllegalStateException("Falha ao mapear pessoa.", exception);
        }
    }
}
