package br.com.gestorinventario.dao;

import br.com.gestorinventario.model.LogExclusao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso a dados da tabela log_remocoes (auditoria de exclusões em MySQL).
 */
public class LogExclusaoDAO {

    public List<LogExclusao> listarTodos() throws SQLException {
        String sql = "SELECT id_log, id_produto_removido, nome_produto, usuario_responsavel, data_remocao "
                + "FROM log_remocoes ORDER BY data_remocao DESC, id_log DESC";
        List<LogExclusao> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("data_remocao");
                LocalDateTime data = ts != null ? ts.toLocalDateTime() : LocalDateTime.now();
                lista.add(new LogExclusao(
                        rs.getInt("id_log"),
                        rs.getInt("id_produto_removido"),
                        rs.getString("nome_produto"),
                        rs.getString("usuario_responsavel"),
                        data
                ));
            }
        }
        return lista;
    }
}
