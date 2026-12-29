package br.com.gestorinventario;

import br.com.gestorinventario.dao.ConexaoMySQL;
import br.com.gestorinventario.service.InventarioService;
import br.com.gestorinventario.view.TelaLoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.GraphicsEnvironment;
import java.sql.SQLException;

/**
 * Classe principal do sistema Gestor de Inventário (versão definitiva integrada ao MySQL).
 */
public class GestorInventarioApp {

    public static void main(String[] args) {
        try {
            ConexaoMySQL.testarConexao();
        } catch (SQLException ex) {
            String mensagem = "Não foi possível conectar ao banco de dados MySQL (db_gestor_inventario).\n"
                    + "Verifique se o serviço MySQL está ativo e execute o script sql/db_gestor_inventario.sql.\n\n"
                    + "Detalhe técnico: " + ex.getMessage();
            System.err.println(mensagem);
            if (!GraphicsEnvironment.isHeadless()) {
                JOptionPane.showMessageDialog(null, mensagem, "Erro de Conexão com o MySQL", JOptionPane.ERROR_MESSAGE);
            }
            return;
        }

        InventarioService service = new InventarioService();

        System.out.println("====================================================");
        System.out.println("  GESTOR DE INVENTÁRIO - SISTEMA DESKTOP + MYSQL    ");
        System.out.println("====================================================");
        System.out.println("Banco conectado: db_gestor_inventario");
        System.out.println("Produtos cadastrados no MySQL: " + service.listarProdutos().size());
        System.out.println("Produtos em estoque baixo (< 10 un.): " + service.listarProdutosEstoqueBaixo().size());

        if (!GraphicsEnvironment.isHeadless()) {
            SwingUtilities.invokeLater(() -> {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // Mantém tema padrão caso o LookAndFeel do sistema não esteja disponível
                }
                TelaLoginFrame telaLogin = new TelaLoginFrame(service);
                telaLogin.setVisible(true);
            });
        }
    }
}
