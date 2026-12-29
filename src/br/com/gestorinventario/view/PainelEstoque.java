package br.com.gestorinventario.view;

import br.com.gestorinventario.model.PerfilUsuario;
import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.model.Usuario;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;

/**
 * Tela 02 — Painel de Estoque, Busca Rápida e Alertas de Estoque Baixo (RF001, RF003, RF007).
 */
public class PainelEstoque extends JPanel {
    private final InventarioService service;
    private final Usuario usuarioLogado;
    private final TelaPrincipalFrame principal;

    private final JLabel lblTotalProdutos;
    private final JLabel lblAlertasBaixo;
    private final JLabel lblValorTotal;
    private final JPanel cardAlertas;

    private final JTextField txtBusca;
    private final JCheckBox chkSomenteBaixo;
    private final DefaultTableModel modeloTabela;
    private final JTable tabelaProdutos;

    public PainelEstoque(InventarioService service, Usuario usuarioLogado, TelaPrincipalFrame principal) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;
        this.principal = principal;

        setLayout(new BorderLayout(0, 14));
        setBackground(TemaUI.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // 1. Cards de resumo no topo
        JPanel painelCards = new JPanel(new GridLayout(1, 3, 14, 0));
        painelCards.setBackground(TemaUI.COR_FUNDO);

        lblTotalProdutos = new JLabel("0 itens");
        lblAlertasBaixo = new JLabel("0 alertas");
        lblValorTotal = new JLabel("R$ 0,00");

        painelCards.add(criarCardResumo("Total de Produtos", lblTotalProdutos, TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO));
        cardAlertas = criarCardResumo("Estoque Baixo (< 10 un.)", lblAlertasBaixo, TemaUI.COR_ERRO_BG, TemaUI.COR_ERRO_FG);
        painelCards.add(cardAlertas);
        painelCards.add(criarCardResumo("Valor Total Estimado", lblValorTotal, TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO));

        // 2. Barra de busca e botão Novo Produto
        JPanel painelFiltro = new JPanel(new BorderLayout(10, 0));
        painelFiltro.setBackground(TemaUI.COR_FUNDO);

        JPanel esquerdaFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        esquerdaFiltro.setBackground(TemaUI.COR_FUNDO);

        JLabel lblBusca = new JLabel("Buscar (Ctrl+F):");
        lblBusca.setFont(TemaUI.FONTE_CORPO_BOLD);
        lblBusca.setForeground(TemaUI.COR_TEXTO);

        txtBusca = new JTextField(24);
        TemaUI.estilizarCampoTexto(txtBusca);
        TemaUI.configurarAcessibilidade(txtBusca, "Campo de Busca", "Pesquisar produto por nome ou categoria");
        lblBusca.setLabelFor(txtBusca);

        chkSomenteBaixo = new JCheckBox("Somente estoque baixo (< 10)");
        chkSomenteBaixo.setFont(TemaUI.FONTE_CORPO_BOLD);
        chkSomenteBaixo.setForeground(TemaUI.COR_TEXTO);
        chkSomenteBaixo.setBackground(TemaUI.COR_FUNDO);
        chkSomenteBaixo.addActionListener(e -> atualizarDados());

        esquerdaFiltro.add(lblBusca);
        esquerdaFiltro.add(txtBusca);
        esquerdaFiltro.add(chkSomenteBaixo);

        JButton btnNovo = TemaUI.criarBotao("+ Novo Produto", TemaUI.COR_PRIMARIA, TemaUI.COR_SUPERFICIE);
        btnNovo.addActionListener(e -> abrirCadastroNovo());
        if (usuarioLogado.getPerfil() == PerfilUsuario.ATENDENTE_TECNICO) {
            btnNovo.setEnabled(false);
            btnNovo.setToolTipText("Cadastro de novos produtos restrito a Gerente ou Almoxarife.");
        }

        painelFiltro.add(esquerdaFiltro, BorderLayout.WEST);
        painelFiltro.add(btnNovo, BorderLayout.EAST);

        JPanel topo = new JPanel(new BorderLayout(0, 12));
        topo.setBackground(TemaUI.COR_FUNDO);
        topo.add(painelCards, BorderLayout.NORTH);
        topo.add(painelFiltro, BorderLayout.SOUTH);
        add(topo, BorderLayout.NORTH);

        // 3. Tabela de produtos
        String[] colunas = {"ID", "Produto", "Categoria", "Fornecedor", "Preço (R$)", "Qtd", "Situação"};
        modeloTabela = new DefaultTableModel(colunas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tabelaProdutos = new JTable(modeloTabela);
        tabelaProdutos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        TemaUI.estilizarTabela(tabelaProdutos);
        tabelaProdutos.getColumnModel().getColumn(0).setPreferredWidth(55);
        tabelaProdutos.getColumnModel().getColumn(0).setMaxWidth(75);
        tabelaProdutos.getColumnModel().getColumn(1).setPreferredWidth(210);
        tabelaProdutos.getColumnModel().getColumn(2).setPreferredWidth(140);
        tabelaProdutos.getColumnModel().getColumn(3).setPreferredWidth(180);
        tabelaProdutos.getColumnModel().getColumn(4).setPreferredWidth(120);
        tabelaProdutos.getColumnModel().getColumn(5).setPreferredWidth(65);
        tabelaProdutos.getColumnModel().getColumn(5).setMaxWidth(90);
        tabelaProdutos.getColumnModel().getColumn(6).setPreferredWidth(195);
        configurarRenderizadorTabela();

        tabelaProdutos.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    editarSelecionado();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tabelaProdutos);
        scroll.setBorder(BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1));
        add(scroll, BorderLayout.CENTER);

        // 4. Barra inferior de ações
        JPanel rodape = new JPanel(new BorderLayout());
        rodape.setBackground(TemaUI.COR_FUNDO);

        JPanel acoesEsq = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        acoesEsq.setBackground(TemaUI.COR_FUNDO);
        JButton btnEntrada = TemaUI.criarBotao("+ Registrar Entrada", TemaUI.COR_SUCESSO_BG, TemaUI.COR_SUCESSO_FG);
        JButton btnSaida = TemaUI.criarBotao("- Registrar Saída / Venda", TemaUI.COR_DESTAQUE, TemaUI.COR_SUPERFICIE);
        JButton btnEditar = TemaUI.criarBotao("Editar Produto", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);

        btnEntrada.addActionListener(e -> enviarParaMovimentacao(true));
        btnSaida.addActionListener(e -> enviarParaMovimentacao(false));
        btnEditar.addActionListener(e -> editarSelecionado());

        if (usuarioLogado.getPerfil() == PerfilUsuario.ATENDENTE_TECNICO) {
            btnEntrada.setEnabled(false);
            btnEntrada.setToolTipText("Entradas são registradas pelo Almoxarife ou Gerente.");
            btnEditar.setEnabled(false);
            btnEditar.setToolTipText("Edição de catálogo restrita ao Almoxarife ou Gerente.");
        }
        if (usuarioLogado.getPerfil() == PerfilUsuario.ALMOXARIFE) {
            btnSaida.setEnabled(false);
            btnSaida.setToolTipText("Saídas/vendas são registradas pelo Atendente/Técnico ou Gerente.");
        }

        acoesEsq.add(btnEntrada);
        acoesEsq.add(btnSaida);
        acoesEsq.add(btnEditar);

        JPanel acoesDir = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        acoesDir.setBackground(TemaUI.COR_FUNDO);
        JButton btnExcluir = TemaUI.criarBotao("Excluir Produto (Gerente)", TemaUI.COR_ERRO_BG, TemaUI.COR_ERRO_FG);
        btnExcluir.addActionListener(e -> excluirSelecionado());
        if (!usuarioLogado.podeExcluirProdutos()) {
            btnExcluir.setEnabled(false);
            btnExcluir.setToolTipText("Exclusão permitida apenas para o perfil Gerente (RNF004 / RN06).");
        }
        acoesDir.add(btnExcluir);

        rodape.add(acoesEsq, BorderLayout.WEST);
        rodape.add(acoesDir, BorderLayout.EAST);
        add(rodape, BorderLayout.SOUTH);

        txtBusca.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarTabela();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarTabela();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarTabela();
            }
        });

        atualizarDados();
    }

    private JPanel criarCardResumo(String titulo, JLabel lblValor, Color bg, Color fg) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(12, 16, 12, 16)
        ));
        JLabel lblTit = new JLabel(titulo);
        lblTit.setFont(TemaUI.FONTE_LEGENDA);
        lblTit.setForeground(TemaUI.COR_TEXTO_SEC);
        lblValor.setFont(TemaUI.FONTE_TITULO);
        lblValor.setForeground(fg);
        card.add(lblTit, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);
        return card;
    }

    private void configurarRenderizadorTabela() {
        tabelaProdutos.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                Object sit = table.getValueAt(row, 6);
                boolean baixo = sit != null && sit.toString().contains("ESTOQUE BAIXO");
                c.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                c.setFont((baixo && (column == 1 || column == 5 || column == 6)) || column == 6
                        ? TemaUI.FONTE_CORPO_BOLD : TemaUI.FONTE_CORPO);
                if (!isSelected) {
                    if (column == 6) {
                        c.setBackground(baixo ? TemaUI.COR_ERRO_BG : TemaUI.COR_SUCESSO_BG);
                        c.setForeground(baixo ? TemaUI.COR_ERRO_FG : TemaUI.COR_SUCESSO_FG);
                    } else if (baixo) {
                        c.setBackground(TemaUI.COR_ERRO_BG);
                        c.setForeground(column == 5 ? TemaUI.COR_ERRO_FG : TemaUI.COR_TEXTO);
                    } else {
                        c.setBackground(row % 2 == 0 ? TemaUI.COR_SUPERFICIE : TemaUI.COR_LINHA_ALT);
                        c.setForeground(TemaUI.COR_TEXTO);
                    }
                }
                return c;
            }
        });
    }

    public void focarBusca() {
        txtBusca.requestFocusInWindow();
        txtBusca.selectAll();
    }

    public final void atualizarDados() {
        int total = service.listarProdutos().size();
        int qtdAlertas = service.listarProdutosEstoqueBaixo().size();
        double valorTotal = service.calcularValorTotalEstoque();

        lblTotalProdutos.setText(total + (total == 1 ? " item" : " itens"));
        lblAlertasBaixo.setText((qtdAlertas > 0 ? "[!] " : "") + qtdAlertas + (qtdAlertas == 1 ? " alerta" : " alertas"));
        cardAlertas.setBackground(qtdAlertas > 0 ? TemaUI.COR_ERRO_BG : TemaUI.COR_SUCESSO_BG);
        lblAlertasBaixo.setForeground(qtdAlertas > 0 ? TemaUI.COR_ERRO_FG : TemaUI.COR_SUCESSO_FG);
        lblValorTotal.setText(TemaUI.formatarMoeda(valorTotal));

        atualizarTabela();
    }

    private void atualizarTabela() {
        modeloTabela.setRowCount(0);
        List<Produto> lista = service.buscarProdutos(txtBusca.getText());
        boolean somenteBaixo = chkSomenteBaixo.isSelected();
        for (Produto p : lista) {
            if (somenteBaixo && !p.isEstoqueBaixo()) {
                continue;
            }
            modeloTabela.addRow(new Object[]{
                    p.getId(),
                    p.getNome(),
                    p.getCategoria(),
                    p.getFornecedor() != null ? p.getFornecedor().getNome() : "-",
                    TemaUI.formatarMoeda(p.getPreco()),
                    p.getQuantidade(),
                    p.isEstoqueBaixo() ? "[!] ESTOQUE BAIXO" : "OK | Normal"
            });
        }
    }

    private Produto obterProdutoSelecionado() {
        int linha = tabelaProdutos.getSelectedRow();
        if (linha < 0) {
            JOptionPane.showMessageDialog(this, "Selecione um produto na tabela primeiro.", "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return null;
        }
        int idProduto = (int) modeloTabela.getValueAt(linha, 0);
        return service.buscarProdutoPorId(idProduto);
    }

    private void abrirCadastroNovo() {
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogProduto dialog = new DialogProduto(owner, service, null);
        dialog.setVisible(true);
        if (dialog.isSalvo()) {
            principal.atualizarTodasTelas();
        }
    }

    private void editarSelecionado() {
        if (usuarioLogado.getPerfil() == PerfilUsuario.ATENDENTE_TECNICO) {
            return;
        }
        Produto selecionado = obterProdutoSelecionado();
        if (selecionado == null) {
            return;
        }
        JFrame owner = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogProduto dialog = new DialogProduto(owner, service, selecionado);
        dialog.setVisible(true);
        if (dialog.isSalvo()) {
            principal.atualizarTodasTelas();
        }
    }

    private void enviarParaMovimentacao(boolean isEntrada) {
        Produto selecionado = obterProdutoSelecionado();
        if (selecionado != null) {
            principal.abrirMovimentacaoParaProduto(selecionado, isEntrada);
        }
    }

    private void excluirSelecionado() {
        Produto selecionado = obterProdutoSelecionado();
        if (selecionado == null) {
            return;
        }
        int confirma = JOptionPane.showConfirmDialog(
                this,
                "Deseja realmente excluir '" + selecionado.getNome() + "'?\n"
                        + "A remoção será registrada no log de auditoria.",
                "Confirmar Exclusão (RF005)",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );
        if (confirma == JOptionPane.YES_OPTION) {
            try {
                service.excluirProduto(selecionado.getId(), usuarioLogado);
                principal.atualizarTodasTelas();
                JOptionPane.showMessageDialog(this, "Produto removido e registrado no log de auditoria.");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao Excluir", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
