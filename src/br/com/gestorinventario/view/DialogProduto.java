package br.com.gestorinventario.view;

import br.com.gestorinventario.model.Fornecedor;
import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.KeyEvent;

/**
 * Tela 03 — Cadastro e Edição de Produto (RF001 / RN04).
 */
public class DialogProduto extends JDialog {
    private final InventarioService service;
    private final Produto produtoEdicao;

    private final JTextField txtNome;
    private final JComboBox<String> cbCategoria;
    private final JComboBox<Fornecedor> cbFornecedor;
    private final JTextField txtPreco;
    private final JTextField txtQuantidade;
    private final JLabel lblAviso;
    private boolean salvo;

    public DialogProduto(JFrame parent, InventarioService service, Produto produtoEdicao) {
        super(parent, produtoEdicao == null ? "Cadastrar Novo Produto (RF001)" : "Editar Produto (RF001)", true);
        this.service = service;
        this.produtoEdicao = produtoEdicao;

        setSize(580, 440);
        setResizable(false);
        setLocationRelativeTo(parent);
        setLayout(new BorderLayout());

        JPanel container = new JPanel(new BorderLayout(12, 12));
        container.setBackground(TemaUI.COR_SUPERFICIE);
        container.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JPanel cabecalho = new JPanel(new BorderLayout(0, 4));
        cabecalho.setBackground(TemaUI.COR_SUPERFICIE);
        JLabel lblTitulo = new JLabel(produtoEdicao == null ? "Dados do Novo Produto" : "Editar Produto #" + produtoEdicao.getId());
        lblTitulo.setFont(TemaUI.FONTE_SUBTITULO);
        lblTitulo.setForeground(TemaUI.COR_TEXTO);
        JLabel lblSub = new JLabel("Campos marcados com * são obrigatórios (RN04).");
        lblSub.setFont(TemaUI.FONTE_LEGENDA);
        lblSub.setForeground(TemaUI.COR_TEXTO_SEC);
        cabecalho.add(lblTitulo, BorderLayout.NORTH);
        cabecalho.add(lblSub, BorderLayout.SOUTH);
        container.add(cabecalho, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(TemaUI.COR_SUPERFICIE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        txtNome = new JTextField();
        TemaUI.estilizarCampoTexto(txtNome);
        TemaUI.configurarAcessibilidade(txtNome, "Nome do Produto", "Informe o nome da peça ou produto");

        cbCategoria = new JComboBox<>(new String[]{"Periféricos", "Hardware", "Monitores", "Armazenamento", "Cabos e Acessórios", "Geral"});
        cbCategoria.setEditable(true);
        cbCategoria.setFont(TemaUI.FONTE_CORPO);
        TemaUI.configurarAcessibilidade(cbCategoria, "Categoria", "Selecione ou digite a categoria do produto");

        cbFornecedor = new JComboBox<>(service.listarFornecedores().toArray(new Fornecedor[0]));
        cbFornecedor.setFont(TemaUI.FONTE_CORPO);
        TemaUI.configurarAcessibilidade(cbFornecedor, "Fornecedor", "Selecione o fornecedor associado");

        txtPreco = new JTextField();
        TemaUI.estilizarCampoTexto(txtPreco);
        TemaUI.configurarAcessibilidade(txtPreco, "Preço Unitário", "Informe o preço unitário em reais");

        txtQuantidade = new JTextField();
        TemaUI.estilizarCampoTexto(txtQuantidade);
        TemaUI.configurarAcessibilidade(txtQuantidade, "Quantidade em Estoque", "Informe a quantidade inicial ou atual");

        // Linha 1: Nome + Categoria
        adicionarCampo(form, gbc, 0, 0, 2, "Nome do Produto *", txtNome);
        adicionarCampo(form, gbc, 2, 0, 1, "Categoria *", cbCategoria);

        // Linha 2: Fornecedor + Preço + Quantidade
        adicionarCampo(form, gbc, 0, 2, 1, "Fornecedor Associado *", cbFornecedor);
        adicionarCampo(form, gbc, 1, 2, 1, "Preço (R$) *", txtPreco);
        adicionarCampo(form, gbc, 2, 2, 1, "Quantidade *", txtQuantidade);

        // Aviso de regra de negócio
        lblAviso = new JLabel("[!] Regra RN01/RN04: valores negativos são bloqueados; qtd < 10 gera alerta.");
        lblAviso.setFont(TemaUI.FONTE_LEGENDA);
        lblAviso.setForeground(TemaUI.COR_AVISO_FG);
        lblAviso.setOpaque(true);
        lblAviso.setBackground(TemaUI.COR_AVISO_BG);
        lblAviso.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 3;
        gbc.insets = new Insets(12, 6, 4, 6);
        form.add(lblAviso, gbc);

        container.add(form, BorderLayout.CENTER);

        JPanel rodape = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rodape.setBackground(TemaUI.COR_SUPERFICIE);
        JButton btnCancelar = TemaUI.criarBotao("Cancelar (Esc)", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);
        JButton btnSalvar = TemaUI.criarBotao("Salvar Produto (Enter)", TemaUI.COR_PRIMARIA, TemaUI.COR_SUPERFICIE);

        btnCancelar.addActionListener(e -> dispose());
        btnSalvar.addActionListener(e -> salvar());

        rodape.add(btnCancelar);
        rodape.add(btnSalvar);
        container.add(rodape, BorderLayout.SOUTH);

        setContentPane(container);
        getRootPane().setDefaultButton(btnSalvar);
        getRootPane().registerKeyboardAction(e -> dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        preencherSeEdicao();
        txtNome.requestFocusInWindow();
    }

    private void adicionarCampo(JPanel form, GridBagConstraints gbc, int gridx, int gridy, int gridwidth,
                                String rotulo, JComponent campo) {
        JLabel lbl = new JLabel(rotulo);
        lbl.setFont(TemaUI.FONTE_LEGENDA);
        lbl.setForeground(TemaUI.COR_TEXTO);
        lbl.setLabelFor(campo);

        gbc.gridx = gridx;
        gbc.gridy = gridy;
        gbc.gridwidth = gridwidth;
        gbc.weightx = gridwidth > 1 ? 1.5 : 1.0;
        form.add(lbl, gbc);

        campo.setPreferredSize(new Dimension(campo.getPreferredSize().width, 36));
        gbc.gridy = gridy + 1;
        form.add(campo, gbc);
    }

    private void preencherSeEdicao() {
        if (produtoEdicao == null) {
            return;
        }
        txtNome.setText(produtoEdicao.getNome());
        cbCategoria.setSelectedItem(produtoEdicao.getCategoria());
        txtPreco.setText(String.format("%.2f", produtoEdicao.getPreco()));
        txtQuantidade.setText(String.valueOf(produtoEdicao.getQuantidade()));
        if (produtoEdicao.getFornecedor() != null) {
            for (int i = 0; i < cbFornecedor.getItemCount(); i++) {
                Fornecedor f = cbFornecedor.getItemAt(i);
                if (f.getId() == produtoEdicao.getFornecedor().getId()) {
                    cbFornecedor.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void salvar() {
        try {
            String nome = txtNome.getText().trim();
            Object catObj = cbCategoria.getSelectedItem();
            String categoria = catObj != null ? catObj.toString().trim() : "Geral";
            Fornecedor fornecedor = (Fornecedor) cbFornecedor.getSelectedItem();
            double preco = Double.parseDouble(txtPreco.getText().replace(",", ".").trim());
            int qtd = Integer.parseInt(txtQuantidade.getText().trim());

            if (produtoEdicao == null) {
                service.cadastrarProduto(nome, categoria, preco, qtd, fornecedor);
            } else {
                service.atualizarProduto(produtoEdicao.getId(), nome, categoria, preco, qtd, fornecedor);
            }
            salvo = true;
            dispose();
        } catch (NumberFormatException ex) {
            exibirErro("Informe valores numéricos válidos para preço e quantidade.");
        } catch (IllegalArgumentException ex) {
            exibirErro(ex.getMessage());
        }
    }

    private void exibirErro(String msg) {
        lblAviso.setText("[!] Erro de validação: " + msg);
        lblAviso.setForeground(TemaUI.COR_ERRO_FG);
        lblAviso.setBackground(TemaUI.COR_ERRO_BG);
        JOptionPane.showMessageDialog(this, msg, "Validação de Produto", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isSalvo() {
        return salvo;
    }
}
