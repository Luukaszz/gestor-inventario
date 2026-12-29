package br.com.gestorinventario.dao;

import br.com.gestorinventario.model.Cliente;
import br.com.gestorinventario.model.Movimentacao;
import br.com.gestorinventario.model.PerfilUsuario;
import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.model.TipoMovimentacao;
import br.com.gestorinventario.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso a dados da tabela movimentacoes com atualização atômica de saldo em produtos (MySQL).
 */
public class MovimentacaoDAO {

    public List<Movimentacao> listarTodas() throws SQLException {
        String sql = "SELECT m.id_movimentacao, m.tipo, m.quantidade, m.data_mov, "
                + "p.id_produto, p.nome AS nome_produto, p.categoria, p.preco, p.quantidade AS qtd_produto, "
                + "c.id_cliente, c.nome AS nome_cliente, c.telefone AS telefone_cliente, "
                + "u.id_usuario, u.nome AS nome_usuario, u.login, u.perfil "
                + "FROM movimentacoes m "
                + "INNER JOIN produtos p ON m.id_produto = p.id_produto "
                + "LEFT JOIN clientes c ON m.id_cliente = c.id_cliente "
                + "LEFT JOIN usuarios u ON m.id_usuario = u.id_usuario "
                + "ORDER BY m.data_mov ASC, m.id_movimentacao ASC";

        List<Movimentacao> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Persiste a movimentação e atualiza a quantidade do produto na mesma transação SQL (RF004 / RN02).
     */
    public Movimentacao registrarComAtualizacaoEstoque(Movimentacao mov, int novaQuantidade) throws SQLException {
        String sqlUpdate = "UPDATE produtos SET quantidade = ? WHERE id_produto = ?";
        String sqlInsert = "INSERT INTO movimentacoes (tipo, quantidade, data_mov, id_produto, id_cliente, id_usuario) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexaoMySQL.conectar()) {
            conn.setAutoCommit(false);
            try (PreparedStatement psUpd = conn.prepareStatement(sqlUpdate);
                 PreparedStatement psIns = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS)) {

                psUpd.setInt(1, novaQuantidade);
                psUpd.setInt(2, mov.getProduto().getId());
                psUpd.executeUpdate();

                psIns.setString(1, mov.getTipo().name());
                psIns.setInt(2, mov.getQuantidade());
                psIns.setTimestamp(3, Timestamp.valueOf(mov.getDataMovimentacao()));
                psIns.setInt(4, mov.getProduto().getId());
                if (mov.getCliente() != null) {
                    psIns.setInt(5, mov.getCliente().getId());
                } else {
                    psIns.setNull(5, Types.INTEGER);
                }
                if (mov.getUsuario() != null) {
                    psIns.setInt(6, mov.getUsuario().getId());
                } else {
                    psIns.setNull(6, Types.INTEGER);
                }
                psIns.executeUpdate();

                try (ResultSet keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) {
                        mov.setId(keys.getInt(1));
                    }
                }
                conn.commit();
                return mov;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    private Movimentacao mapear(ResultSet rs) throws SQLException {
        Produto produto = new Produto(
                rs.getInt("id_produto"),
                rs.getString("nome_produto"),
                rs.getString("categoria"),
                rs.getDouble("preco"),
                rs.getInt("qtd_produto"),
                null
        );

        Cliente cliente = null;
        int idCliente = rs.getInt("id_cliente");
        if (!rs.wasNull()) {
            cliente = new Cliente(idCliente, rs.getString("nome_cliente"), rs.getString("telefone_cliente"));
        }

        Usuario usuario = null;
        int idUsuario = rs.getInt("id_usuario");
        if (!rs.wasNull()) {
            String perfilStr = rs.getString("perfil");
            usuario = new Usuario(
                    idUsuario,
                    rs.getString("nome_usuario"),
                    rs.getString("login"),
                    "",
                    perfilStr != null ? PerfilUsuario.valueOf(perfilStr) : PerfilUsuario.ATENDENTE_TECNICO
            );
        }

        Timestamp ts = rs.getTimestamp("data_mov");
        LocalDateTime data = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();

        return new Movimentacao(
                rs.getInt("id_movimentacao"),
                converterTipo(rs.getString("tipo")),
                rs.getInt("quantidade"),
                data,
                produto,
                cliente,
                usuario
        );
    }

    private TipoMovimentacao converterTipo(String valor) {
        if (valor == null) {
            return TipoMovimentacao.SAIDA;
        }
        String normalizado = valor.trim().toUpperCase();
        if (normalizado.startsWith("ENT")) {
            return TipoMovimentacao.ENTRADA;
        }
        if (normalizado.startsWith("REM")) {
            return TipoMovimentacao.REMOCAO;
        }
        return TipoMovimentacao.SAIDA;
    }
}
