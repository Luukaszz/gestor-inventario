package br.com.gestorinventario.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Gerencia a conexão JDBC com o banco de dados MySQL (db_gestor_inventario).
 */
public final class ConexaoMySQL {
    private static final String URL =
            "jdbc:mysql://localhost:3306/db_gestor_inventario?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=America/Sao_Paulo&characterEncoding=UTF-8";
    private static final String USUARIO = "root";
    private static final String SENHA = "root";

    private ConexaoMySQL() {
    }

    public static String getUrl() {
        return URL;
    }

    /**
     * Abre uma nova conexão com o banco de dados MySQL configurado.
     */
    public static Connection conectar() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException ex) {
            throw new SQLException("Driver JDBC do MySQL não encontrado no classpath.", ex);
        }
        String url = System.getProperty("gestor.db.url", URL);
        String usuario = System.getProperty("gestor.db.user", USUARIO);
        String senha = System.getProperty("gestor.db.password", SENHA);
        return DriverManager.getConnection(url, usuario, senha);
    }

    /**
     * Valida se o banco de dados MySQL está acessível.
     */
    public static void testarConexao() throws SQLException {
        try (Connection conn = conectar()) {
            if (conn == null || conn.isClosed()) {
                throw new SQLException("Não foi possível estabelecer conexão com o MySQL.");
            }
        }
    }
}
