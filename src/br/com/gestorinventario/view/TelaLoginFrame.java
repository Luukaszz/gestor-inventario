package br.com.gestorinventario.view;

import br.com.gestorinventario.model.Usuario;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import java.awt.event.KeyEvent;

/**
 * Tela 01 — Autenticação de Usuários integrada ao banco de dados MySQL (RF006 / RNF004).
 */
public class TelaLoginFrame extends JFrame {
    private final InventarioService service;
    private final JTextField txtLogin;
    private final JPasswordField txtSenha;
    private final JLabel lblMensagem;

    public TelaLoginFrame(InventarioService service) {
        this.service = service;

        setTitle("Gestor de Inventário — Acesso ao Sistema");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(960, 640);
        setMinimumSize(new Dimension(760, 540));
        setLocationRelativeTo(null);

        JPanel fundo = new JPanel(new GridBagLayout());
        fundo.setBackground(TemaUI.COR_FUNDO);

        JPanel cartao = new JPanel(new BorderLayout());
        cartao.setPreferredSize(new Dimension(460, 445));
        cartao.setBackground(TemaUI.COR_SUPERFICIE);
        cartao.setBorder(BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1));

        // Cabeçalho azul marinho
        JPanel cabecalho = new JPanel();
        cabecalho.setLayout(new BoxLayout(cabecalho, BoxLayout.Y_AXIS));
        cabecalho.setBackground(TemaUI.COR_PRIMARIA);
        cabecalho.setBorder(BorderFactory.createEmptyBorder(22, 24, 20, 24));

        JLabel lblSistema = new JLabel("GESTOR DE INVENTÁRIO", SwingConstants.CENTER);
        lblSistema.setFont(TemaUI.FONTE_TITULO);
        lblSistema.setForeground(TemaUI.COR_SUPERFICIE);
        lblSistema.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = new JLabel("Sistema de Gestão de Hardware", SwingConstants.CENTER);
        lblSub.setFont(TemaUI.FONTE_LEGENDA);
        lblSub.setForeground(TemaUI.COR_SIDEBAR_MUTED);
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);

        cabecalho.add(lblSistema);
        cabecalho.add(Box.createVerticalStrut(4));
        cabecalho.add(lblSub);
        cartao.add(cabecalho, BorderLayout.NORTH);

        // Formulário
        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBackground(TemaUI.COR_SUPERFICIE);
        form.setBorder(BorderFactory.createEmptyBorder(24, 34, 24, 34));

        JLabel lblLogin = new JLabel("Login de Acesso *");
        lblLogin.setFont(TemaUI.FONTE_CORPO_BOLD);
        lblLogin.setForeground(TemaUI.COR_TEXTO);
        lblLogin.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtLogin = new JTextField();
        txtLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtLogin.setAlignmentX(Component.LEFT_ALIGNMENT);
        TemaUI.estilizarCampoTexto(txtLogin);
        TemaUI.configurarAcessibilidade(txtLogin, "Login de Acesso", "Digite seu login de usuário");
        lblLogin.setLabelFor(txtLogin);

        JLabel lblSenha = new JLabel("Senha *");
        lblSenha.setFont(TemaUI.FONTE_CORPO_BOLD);
        lblSenha.setForeground(TemaUI.COR_TEXTO);
        lblSenha.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtSenha = new JPasswordField();
        txtSenha.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        txtSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        TemaUI.estilizarCampoTexto(txtSenha);
        TemaUI.configurarAcessibilidade(txtSenha, "Senha", "Digite sua senha de acesso");
        lblSenha.setLabelFor(txtSenha);

        char ecoPadrao = txtSenha.getEchoChar();
        JCheckBox chkMostrarSenha = new JCheckBox("Mostrar senha (Alt+M)");
        chkMostrarSenha.setMnemonic(KeyEvent.VK_M);
        chkMostrarSenha.setFont(TemaUI.FONTE_LEGENDA);
        chkMostrarSenha.setForeground(TemaUI.COR_TEXTO_SEC);
        chkMostrarSenha.setBackground(TemaUI.COR_SUPERFICIE);
        chkMostrarSenha.setAlignmentX(Component.LEFT_ALIGNMENT);
        chkMostrarSenha.addActionListener(e -> txtSenha.setEchoChar(chkMostrarSenha.isSelected() ? (char) 0 : ecoPadrao));

        lblMensagem = new JLabel("Informe seu usuário e senha cadastrados no banco MySQL.");
        lblMensagem.setFont(TemaUI.FONTE_LEGENDA);
        lblMensagem.setForeground(TemaUI.COR_TEXTO_SEC);
        lblMensagem.setOpaque(true);
        lblMensagem.setBackground(TemaUI.COR_FUNDO);
        lblMensagem.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        lblMensagem.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        lblMensagem.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnEntrar = TemaUI.criarBotao("Entrar no Sistema (Enter)", TemaUI.COR_PRIMARIA, TemaUI.COR_SUPERFICIE);
        btnEntrar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnEntrar.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnEntrar.addActionListener(e -> autenticarUsuario());

        JLabel lblRodape = new JLabel("Conectado ao MySQL (db_gestor_inventario) | Tab alterna campos", SwingConstants.CENTER);
        lblRodape.setFont(TemaUI.FONTE_LEGENDA);
        lblRodape.setForeground(TemaUI.COR_TEXTO_SEC);
        lblRodape.setAlignmentX(Component.LEFT_ALIGNMENT);

        form.add(lblLogin);
        form.add(Box.createVerticalStrut(6));
        form.add(txtLogin);
        form.add(Box.createVerticalStrut(14));
        form.add(lblSenha);
        form.add(Box.createVerticalStrut(6));
        form.add(txtSenha);
        form.add(Box.createVerticalStrut(8));
        form.add(chkMostrarSenha);
        form.add(Box.createVerticalStrut(14));
        form.add(lblMensagem);
        form.add(Box.createVerticalStrut(16));
        form.add(btnEntrar);
        form.add(Box.createVerticalStrut(14));
        form.add(lblRodape);

        cartao.add(form, BorderLayout.CENTER);
        fundo.add(cartao);
        setContentPane(fundo);
        getRootPane().setDefaultButton(btnEntrar);
        txtLogin.requestFocusInWindow();
    }

    private void autenticarUsuario() {
        String login = txtLogin.getText().trim();
        String senha = new String(txtSenha.getPassword());

        if (login.isEmpty() || senha.isEmpty()) {
            exibirErro("Preencha o login e a senha para acessar o sistema.");
            return;
        }

        try {
            Usuario autenticado = service.autenticar(login, senha);
            if (autenticado == null) {
                exibirErro("Login ou senha inválidos. Verifique os dados e tente novamente.");
                txtSenha.requestFocusInWindow();
                txtSenha.selectAll();
                return;
            }
            TelaPrincipalFrame principal = new TelaPrincipalFrame(service, autenticado);
            principal.setVisible(true);
            dispose();
        } catch (Exception ex) {
            exibirErro("Falha ao consultar o MySQL: " + ex.getMessage());
        }
    }

    private void exibirErro(String texto) {
        lblMensagem.setText("[!] " + texto);
        lblMensagem.setForeground(TemaUI.COR_ERRO_FG);
        lblMensagem.setBackground(TemaUI.COR_ERRO_BG);
    }
}
