package br.com.gestorinventario.dao;

import br.com.gestorinventario.model.PerfilUsuario;
import br.com.gestorinventario.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acesso a dados da tabela usuarios (MySQL).
 */
public class UsuarioDAO {

    public Usuario autenticar(String login, String senha) throws SQLException {
        String sql = "SELECT id_usuario, nome, login, senha, perfil FROM usuarios WHERE LOWER(login) = LOWER(?) AND senha = ?";
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            ps.setString(2, senha);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    public List<Usuario> listarTodos() throws SQLException {
        String sql = "SELECT id_usuario, nome, login, senha, perfil FROM usuarios ORDER BY nome";
        List<Usuario> lista = new ArrayList<>();
        try (Connection conn = ConexaoMySQL.conectar();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("id_usuario"),
                rs.getString("nome"),
                rs.getString("login"),
                rs.getString("senha"),
                PerfilUsuario.valueOf(rs.getString("perfil"))
        );
    }
}
