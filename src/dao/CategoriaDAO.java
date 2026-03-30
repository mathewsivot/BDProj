package dao;

import model.Categoria;
import util.ConnectionFactory;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {
    public List<Categoria> listar() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("SELECT * FROM CATEGORIA ORDER BY id_categoria");
             ResultSet resultSet = statement.executeQuery()) {
            while (resultSet.next()) {
                Categoria categoria = new Categoria();
                categoria.setIdCategoria(resultSet.getInt("id_categoria"));
                categoria.setNomeCategoria(resultSet.getString("nome_categoria"));
                categoria.setDescricao(resultSet.getString("descricao"));
                categorias.add(categoria);
            }
        }
        return categorias;
    }

    public void inserir(Categoria categoria) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "INSERT INTO CATEGORIA (nome_categoria, descricao) VALUES (?, ?)",
                 Statement.RETURN_GENERATED_KEYS
             )) {
            statement.setString(1, categoria.getNomeCategoria());
            statement.setString(2, categoria.getDescricao());
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    categoria.setIdCategoria(keys.getInt(1));
                }
            }
        }
    }

    public void atualizar(Categoria categoria) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                 "UPDATE CATEGORIA SET nome_categoria = ?, descricao = ? WHERE id_categoria = ?"
             )) {
            statement.setString(1, categoria.getNomeCategoria());
            statement.setString(2, categoria.getDescricao());
            statement.setInt(3, categoria.getIdCategoria());
            statement.executeUpdate();
        }
    }

    public void excluir(int idCategoria) throws SQLException {
        try (Connection connection = ConnectionFactory.getConnection();
             PreparedStatement statement = connection.prepareStatement("DELETE FROM CATEGORIA WHERE id_categoria = ?")) {
            statement.setInt(1, idCategoria);
            statement.executeUpdate();
        }
    }
}
