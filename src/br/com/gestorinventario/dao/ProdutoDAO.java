package br.com.gestorinventario.dao;

import br.com.gestorinventario.model.Fornecedor;
import br.com.gestorinventario.model.Produto;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso a dados da tabela produtos com suporte a buscas, alertas e exclusão auditada (MySQL).
 */
public class ProdutoDAO {
    private static final String SELECT_BASE =
            "SELECT p.id_produto, p.nome, p.categoria, p.preco, p.quantidade, "
                    + "f.id_fornecedor, f.nome AS nome_fornecedor, f.telefone AS telefone_fornecedor "
                    + "FROM produtos p "
                    + "LEFT JOIN fornecedores f ON p.id_fornecedor = f.id_fornecedor ";

    public List<Produto> listarTodos() throws SQLException {
        String sql = SELECT_BASE + "ORDER BY p.id_produto";
        List<Produto> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Produto> buscarPorTermo(String termo) throws SQLException {
        String sql = SELECT_BASE + "WHERE LOWER(p.nome) LIKE LOWER(?) OR LOWER(p.categoria) LIKE LOWER(?) ORDER BY p.id_produto";
        String like = "%" + termo.trim() + "%";
        List<Produto> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public List<Produto> listarEstoqueBaixo(int limite) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.quantidade < ? ORDER BY p.quantidade ASC, p.nome ASC";
        List<Produto> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }
        return lista;
    }

    public Produto buscarPorId(int idProduto) throws SQLException {
        String sql = SELECT_BASE + "WHERE p.id_produto = ?";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idProduto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    public Produto inserir(Produto produto) throws SQLException {
        String sql = "INSERT INTO produtos (nome, categoria, preco, quantidade, id_fornecedor) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, produto.getNome());
            ps.setString(2, produto.getCategoria());
            ps.setDouble(3, produto.getPreco());
            ps.setInt(4, produto.getQuantidade());
            if (produto.getFornecedor() != null) {
                ps.setInt(5, produto.getFornecedor().getId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    produto.setId(keys.getInt(1));
                }
            }
        }
        return produto;
    }

    public void atualizar(Produto produto) throws SQLException {
        String sql = "UPDATE produtos SET nome = ?, categoria = ?, preco = ?, quantidade = ?, id_fornecedor = ? WHERE id_produto = ?";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, produto.getNome());
            ps.setString(2, produto.getCategoria());
            ps.setDouble(3, produto.getPreco());
            ps.setInt(4, produto.getQuantidade());
            if (produto.getFornecedor() != null) {
                ps.setInt(5, produto.getFornecedor().getId());
            } else {
                ps.setNull(5, Types.INTEGER);
            }
            ps.setInt(6, produto.getId());
            int afetados = ps.executeUpdate();
            if (afetados == 0) {
                throw new IllegalArgumentException("Produto não encontrado (ID: " + produto.getId() + ").");
            }
        }
    }

    /**
     * Exclui o produto e registra a auditoria em log_remocoes na mesma transação SQL (RF005 / RN05).
     */
    public boolean excluirComAuditoria(int idProduto, String nomeProduto, String usuarioResponsavel) throws SQLException {
        String sqlLog = "INSERT INTO log_remocoes (id_produto_removido, nome_produto, usuario_responsavel) VALUES (?, ?, ?)";
        String sqlDelete = "DELETE FROM produtos WHERE id_produto = ?";

        try (Connection conn = ConexaoMySQL.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psLog = conn.prepareStatement(sqlLog);
                 PreparedStatement psDel = conn.prepareStatement(sqlDelete)) {
                psLog.setInt(1, idProduto);
                psLog.setString(2, nomeProduto);
                psLog.setString(3, usuarioResponsavel);
                psLog.executeUpdate();

                psDel.setInt(1, idProduto);
                int removidos = psDel.executeUpdate();
                if (removidos == 0) {
                    conn.rollback();
                    return false;
                }
                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public double calcularValorTotalEstoque() throws SQLException {
        String sql = "SELECT COALESCE(SUM(preco * quantidade), 0) AS total FROM produtos";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble("total") : 0.0;
        }
    }

    private Produto mapear(ResultSet rs) throws SQLException {
        Fornecedor fornecedor = null;
        int idForn = rs.getInt("id_fornecedor");
        if (!rs.wasNull()) {
            fornecedor = new Fornecedor(
                    idForn,
                    rs.getString("nome_fornecedor"),
                    rs.getString("telefone_fornecedor")
            );
        }
        return new Produto(
                rs.getInt("id_produto"),
                rs.getString("nome"),
                rs.getString("categoria"),
                rs.getDouble("preco"),
                rs.getInt("quantidade"),
                fornecedor
        );
    }
}
