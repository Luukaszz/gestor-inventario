package br.com.gestorinventario.view;

import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.model.Usuario;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Janela principal do sistema desktop (1280x720) com navegação lateral por CardLayout e atalhos de teclado.
 */
public class TelaPrincipalFrame extends JFrame {
    private static final String CARD_ESTOQUE = "ESTOQUE";
    private static final String CARD_MOVIMENTACOES = "MOVIMENTACOES";
    private static final String CARD_CADASTROS = "CADASTROS";
    private static final String CARD_HISTORICO = "HISTORICO";

    private final InventarioService service;
    private final CardLayout cardLayout;
    private final JPanel painelConteudo;
    private final JLabel lblTituloPagina;

    private final PainelEstoque painelEstoque;
    private final PainelMovimentacoes painelMovimentacoes;
    private final PainelCadastros painelCadastros;
    private final PainelHistorico painelHistorico;
    private final Map<String, JButton> botoesMenu = new LinkedHashMap<>();

    public TelaPrincipalFrame(InventarioService service, Usuario usuarioLogado) {
        this.service = service;

        setTitle("Gestor de Inventário — Sistema de Gestão de Hardware");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setMinimumSize(new Dimension(1024, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Menu lateral esquerdo (Sidebar)
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setPreferredSize(new Dimension(235, 720));
        sidebar.setBackground(TemaUI.COR_PRIMARIA);
        sidebar.setBorder(BorderFactory.createEmptyBorder(22, 14, 18, 14));

        JLabel lblMarca = new JLabel("GESTOR DE INVENTÁRIO");
        lblMarca.setFont(TemaUI.FONTE_SUBTITULO);
        lblMarca.setForeground(TemaUI.COR_SUPERFICIE);
        lblMarca.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblSubMarca = new JLabel("Hardware & Oficina");
        lblSubMarca.setFont(TemaUI.FONTE_LEGENDA);
        lblSubMarca.setForeground(TemaUI.COR_SIDEBAR_MUTED);
        lblSubMarca.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(lblMarca);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(lblSubMarca);
        sidebar.add(Box.createVerticalStrut(20));

        adicionarBotaoMenu(sidebar, CARD_ESTOQUE, "[F1] Estoque e Alertas", "Painel de Estoque e Alertas");
        adicionarBotaoMenu(sidebar, CARD_MOVIMENTACOES, "[F2] Entradas / Saídas", "Registro de Entradas e Saídas");
        adicionarBotaoMenu(sidebar, CARD_CADASTROS, "[F3] Fornec. e Clientes", "Cadastro de Fornecedores e Clientes");
        adicionarBotaoMenu(sidebar, CARD_HISTORICO, "[F4] Histórico e Logs", "Histórico de Movimentações e Auditoria");

        sidebar.add(Box.createVerticalGlue());

        JButton btnSair = TemaUI.criarBotaoSidebar("[Esc] Trocar Usuário / Sair", false);
        TemaUI.atualizarCorBotao(btnSair, TemaUI.COR_PRIMARIA, TemaUI.COR_SIDEBAR_MUTED, null);
        btnSair.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btnSair.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnSair.addActionListener(e -> trocarUsuario());
        sidebar.add(btnSair);
        add(sidebar, BorderLayout.WEST);

        // Área direita (Topo + CardLayout)
        JPanel areaDireita = new JPanel(new BorderLayout());
        areaDireita.setBackground(TemaUI.COR_FUNDO);

        JPanel barraTopo = new JPanel(new BorderLayout());
        barraTopo.setBackground(TemaUI.COR_SUPERFICIE);
        barraTopo.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TemaUI.COR_BORDA),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)
        ));

        lblTituloPagina = new JLabel("Painel de Estoque e Alertas");
        lblTituloPagina.setFont(TemaUI.FONTE_TITULO);
        lblTituloPagina.setForeground(TemaUI.COR_TEXTO);

        JLabel lblUsuario = new JLabel("Usuário: " + usuarioLogado.toString());
        lblUsuario.setFont(TemaUI.FONTE_CORPO_BOLD);
        lblUsuario.setForeground(TemaUI.COR_TEXTO_SEC);

        barraTopo.add(lblTituloPagina, BorderLayout.WEST);
        barraTopo.add(lblUsuario, BorderLayout.EAST);
        areaDireita.add(barraTopo, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        painelConteudo = new JPanel(cardLayout);
        painelConteudo.setBackground(TemaUI.COR_FUNDO);

        painelEstoque = new PainelEstoque(service, usuarioLogado, this);
        painelMovimentacoes = new PainelMovimentacoes(service, usuarioLogado, this);
        painelCadastros = new PainelCadastros(service, usuarioLogado, this);
        painelHistorico = new PainelHistorico(service);

        painelConteudo.add(painelEstoque, CARD_ESTOQUE);
        painelConteudo.add(painelMovimentacoes, CARD_MOVIMENTACOES);
        painelConteudo.add(painelCadastros, CARD_CADASTROS);
        painelConteudo.add(painelHistorico, CARD_HISTORICO);
        areaDireita.add(painelConteudo, BorderLayout.CENTER);

        add(areaDireita, BorderLayout.CENTER);

        registrarAtalhosTeclado();
        exibirTela(CARD_ESTOQUE, "Painel de Estoque e Alertas");
    }

    private void adicionarBotaoMenu(JPanel sidebar, String cardKey, String rotulo, String tituloPagina) {
        JButton btn = criarBotaoSidebar(rotulo);
        btn.addActionListener(e -> exibirTela(cardKey, tituloPagina));
        botoesMenu.put(cardKey, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(8));
    }

    private JButton criarBotaoSidebar(String rotulo) {
        JButton btn = TemaUI.criarBotaoSidebar(rotulo, false);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        TemaUI.configurarAcessibilidade(btn, rotulo, "Navegar para " + rotulo);
        return btn;
    }

    private void exibirTela(String cardKey, String tituloPagina) {
        cardLayout.show(painelConteudo, cardKey);
        lblTituloPagina.setText(tituloPagina);
        for (Map.Entry<String, JButton> entry : botoesMenu.entrySet()) {
            boolean ativo = entry.getKey().equals(cardKey);
            TemaUI.atualizarCorBotao(entry.getValue(),
                    ativo ? TemaUI.COR_DESTAQUE : TemaUI.COR_PRIMARIA,
                    TemaUI.COR_SUPERFICIE,
                    null);
        }
    }

    public void abrirMovimentacaoParaProduto(Produto produto, boolean isEntrada) {
        painelMovimentacoes.selecionarProduto(produto, isEntrada);
        exibirTela(CARD_MOVIMENTACOES, "Registro de Entradas e Saídas");
    }

    public void atualizarTodasTelas() {
        painelEstoque.atualizarDados();
        painelMovimentacoes.atualizarDados();
        painelCadastros.atualizarDados();
        painelHistorico.atualizarDados();
    }

    private void registrarAtalhosTeclado() {
        getRootPane().registerKeyboardAction(e -> exibirTela(CARD_ESTOQUE, "Painel de Estoque e Alertas"),
                KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> exibirTela(CARD_MOVIMENTACOES, "Registro de Entradas e Saídas"),
                KeyStroke.getKeyStroke(KeyEvent.VK_F2, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> exibirTela(CARD_CADASTROS, "Cadastro de Fornecedores e Clientes"),
                KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> exibirTela(CARD_HISTORICO, "Histórico de Movimentações e Auditoria"),
                KeyStroke.getKeyStroke(KeyEvent.VK_F4, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> {
            exibirTela(CARD_ESTOQUE, "Painel de Estoque e Alertas");
            painelEstoque.focarBusca();
        }, KeyStroke.getKeyStroke(KeyEvent.VK_F, InputEvent.CTRL_DOWN_MASK), JComponent.WHEN_IN_FOCUSED_WINDOW);
        getRootPane().registerKeyboardAction(e -> trocarUsuario(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), JComponent.WHEN_IN_FOCUSED_WINDOW);
    }

    private void trocarUsuario() {
        int confirma = JOptionPane.showConfirmDialog(this, "Deseja encerrar a sessão atual e voltar ao login?",
                "Trocar Usuário", JOptionPane.YES_NO_OPTION);
        if (confirma == JOptionPane.YES_OPTION) {
            TelaLoginFrame login = new TelaLoginFrame(service);
            login.setVisible(true);
            dispose();
        }
    }
}
