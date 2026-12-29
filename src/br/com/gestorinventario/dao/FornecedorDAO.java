package br.com.gestorinventario.dao;

import br.com.gestorinventario.model.Fornecedor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso a dados da tabela fornecedores (MySQL).
 */
public class FornecedorDAO {

    public List<Fornecedor> listarTodos() throws SQLException {
        String sql = "SELECT id_fornecedor, nome, telefone FROM fornecedores ORDER BY id_fornecedor";
        List<Fornecedor> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Fornecedor(
                        rs.getInt("id_fornecedor"),
                        rs.getString("nome"),
                        rs.getString("telefone")
                ));
            }
        }
        return lista;
    }

    public Fornecedor inserir(Fornecedor fornecedor) throws SQLException {
        String sql = "INSERT INTO fornecedores (nome, telefone) VALUES (?, ?)";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, fornecedor.getNome());
            ps.setString(2, fornecedor.getTelefone());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    fornecedor.setId(keys.getInt(1));
                }
            }
        }
        return fornecedor;
    }

    public void atualizar(Fornecedor fornecedor) throws SQLException {
        String sql = "UPDATE fornecedores SET nome = ?, telefone = ? WHERE id_fornecedor = ?";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, fornecedor.getNome());
            ps.setString(2, fornecedor.getTelefone());
            ps.setInt(3, fornecedor.getId());
            int afetados = ps.executeUpdate();
            if (afetados == 0) {
                throw new IllegalArgumentException("Fornecedor não encontrado (ID: " + fornecedor.getId() + ").");
            }
        }
    }

    public boolean possuiProdutosVinculados(int idFornecedor) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produtos WHERE id_fornecedor = ?";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFornecedor);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public boolean excluir(int idFornecedor) throws SQLException {
        String sql = "DELETE FROM fornecedores WHERE id_fornecedor = ?";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idFornecedor);
            return ps.executeUpdate() > 0;
        }
    }
}
