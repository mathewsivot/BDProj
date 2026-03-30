package dao;

import model.Participante;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ParticipanteDAO {
    public List<Participante> listar() throws SQLException {
        String sql = """
            SELECT pt.*, CONCAT(p.primeiro_nome, ' ', p.sobrenome) AS nome_pessoa
            FROM PARTICIPANTE pt
            JOIN PESSOA p ON p.id_pessoa = pt.id_pessoa
            ORDER BY pt.id_participante
            """;
        List<Participante> participantes = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Participante participante = new Participante();
                participante.setIdPessoa(resultSet.getInt("id_pessoa"));
                participante.setIdParticipante(resultSet.getInt("id_participante"));
                participante.setDataCadastro(resultSet.getDate("data_cadastro").toLocalDate());
                participante.setNomePessoa(resultSet.getString("nome_pessoa"));
                participantes.add(participante);
            }
        }
        return participantes;
    }

    public void inserir(Participante participante) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO PARTICIPANTE (id_pessoa, id_participante, data_cadastro) VALUES (?, ?, ?)"
             )) {
            preencher(statement, participante);
            statement.executeUpdate();
        }
    }

    public void atualizar(Participante participante) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE PARTICIPANTE SET id_participante = ?, data_cadastro = ? WHERE id_pessoa = ?"
             )) {
            statement.setInt(1, participante.getIdParticipante());
            statement.setDate(2, Date.valueOf(participante.getDataCadastro()));
            statement.setInt(3, participante.getIdPessoa());
            statement.executeUpdate();
        }
    }

    public void excluir(int idPessoa) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM PARTICIPANTE WHERE id_pessoa = ?")) {
            statement.setInt(1, idPessoa);
            statement.executeUpdate();
        }
    }

    private void preencher(PreparedStatement statement, Participante participante) throws SQLException {
        statement.setInt(1, participante.getIdPessoa());
        statement.setInt(2, participante.getIdParticipante());
        statement.setDate(3, Date.valueOf(participante.getDataCadastro()));
    }
}
