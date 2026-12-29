package br.com.gestorinventario.view;

import br.com.gestorinventario.model.Cliente;
import br.com.gestorinventario.model.Movimentacao;
import br.com.gestorinventario.model.PerfilUsuario;
import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.model.TipoMovimentacao;
import br.com.gestorinventario.model.Usuario;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Tela 04 — Registro de Entradas e Saídas com Baixa Automática e Prévia de Saldo (RF004 / RN02 / RN03).
 */
public class PainelMovimentacoes extends JPanel {
    private static final DateTimeFormatter FORMATO_HORA = DateTimeFormatter.ofPattern("dd/MM HH:mm");

    private final InventarioService service;
    private final Usuario usuarioLogado;
    private final TelaPrincipalFrame principal;

    private final JButton btnTipoEntrada;
    private final JButton btnTipoSaida;
    private boolean modoSaida;
    private final JComboBox<Produto> cbProduto;
    private final JTextField txtQuantidade;
    private final JComboBox<Cliente> cbCliente;
    private final JPanel painelPrevia;
    private final JLabel lblPreviaSaldo;
    private final JLabel lblPreviaAviso;
    private final JButton btnConfirmar;
    private final JPanel listaUltimas;

    public PainelMovimentacoes(InventarioService service, Usuario usuarioLogado, TelaPrincipalFrame principal) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;
        this.principal = principal;

        setLayout(new GridLayout(1, 2, 18, 0));
        setBackground(TemaUI.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Coluna esquerda: Formulário
        JPanel cardForm = new JPanel(new BorderLayout(0, 14));
        cardForm.setBackground(TemaUI.COR_SUPERFICIE);
        cardForm.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblTitForm = new JLabel("Nova Movimentação de Estoque");
        lblTitForm.setFont(TemaUI.FONTE_SUBTITULO);
        lblTitForm.setForeground(TemaUI.COR_TEXTO);
        cardForm.add(lblTitForm, BorderLayout.NORTH);

        JPanel corpoForm = new JPanel();
        corpoForm.setLayout(new BoxLayout(corpoForm, BoxLayout.Y_AXIS));
        corpoForm.setBackground(TemaUI.COR_SUPERFICIE);

        // Tipo de movimentação (botões estilizados conforme UI Etapa 2)
        JPanel painelTipo = new JPanel(new GridLayout(1, 2, 10, 0));
        painelTipo.setBackground(TemaUI.COR_SUPERFICIE);
        painelTipo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        painelTipo.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnTipoEntrada = TemaUI.criarBotao("( ) Entrada (Compra)", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);
        btnTipoSaida = TemaUI.criarBotao("(X) Saída / Venda", TemaUI.COR_DESTAQUE, TemaUI.COR_SUPERFICIE);

        if (usuarioLogado.getPerfil() == PerfilUsuario.ATENDENTE_TECNICO) {
            modoSaida = true;
            btnTipoEntrada.setEnabled(false);
        } else if (usuarioLogado.getPerfil() == PerfilUsuario.ALMOXARIFE) {
            modoSaida = false;
            btnTipoSaida.setEnabled(false);
        } else {
            modoSaida = true;
        }

        painelTipo.add(btnTipoEntrada);
        painelTipo.add(btnTipoSaida);

        JLabel lblProduto = new JLabel("Produto Selecionado *");
        lblProduto.setFont(TemaUI.FONTE_LEGENDA);
        lblProduto.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbProduto = new JComboBox<>();
        cbProduto.setFont(TemaUI.FONTE_CORPO);
        cbProduto.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        cbProduto.setAlignmentX(Component.LEFT_ALIGNMENT);
        lblProduto.setLabelFor(cbProduto);

        JPanel linhaQtdCliente = new JPanel(new GridLayout(1, 2, 12, 0));
        linhaQtdCliente.setBackground(TemaUI.COR_SUPERFICIE);
        linhaQtdCliente.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        linhaQtdCliente.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel boxQtd = new JPanel(new BorderLayout(0, 4));
        boxQtd.setBackground(TemaUI.COR_SUPERFICIE);
        JLabel lblQtd = new JLabel("Quantidade *");
        lblQtd.setFont(TemaUI.FONTE_LEGENDA);
        txtQuantidade = new JTextField("1");
        TemaUI.estilizarCampoTexto(txtQuantidade);
        lblQtd.setLabelFor(txtQuantidade);
        boxQtd.add(lblQtd, BorderLayout.NORTH);
        boxQtd.add(txtQuantidade, BorderLayout.CENTER);

        JPanel boxCli = new JPanel(new BorderLayout(0, 4));
        boxCli.setBackground(TemaUI.COR_SUPERFICIE);
        JLabel lblCli = new JLabel("Cliente (Opcional na Saída)");
        lblCli.setFont(TemaUI.FONTE_LEGENDA);
        cbCliente = new JComboBox<>();
        cbCliente.setFont(TemaUI.FONTE_CORPO);
        lblCli.setLabelFor(cbCliente);
        boxCli.add(lblCli, BorderLayout.NORTH);
        boxCli.add(cbCliente, BorderLayout.CENTER);

        linhaQtdCliente.add(boxQtd);
        linhaQtdCliente.add(boxCli);

        // Caixa de prévia de saldo
        painelPrevia = new JPanel(new GridLayout(3, 1, 0, 4));
        painelPrevia.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)
        ));
        painelPrevia.setMaximumSize(new Dimension(Integer.MAX_VALUE, 96));
        painelPrevia.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPreviaTit = new JLabel("Prévia do Saldo após Movimentação:");
        lblPreviaTit.setFont(TemaUI.FONTE_LEGENDA);
        lblPreviaSaldo = new JLabel("0 un.");
        lblPreviaSaldo.setFont(TemaUI.FONTE_SUBTITULO);
        lblPreviaAviso = new JLabel(" ");
        lblPreviaAviso.setFont(TemaUI.FONTE_LEGENDA);

        painelPrevia.add(lblPreviaTit);
        painelPrevia.add(lblPreviaSaldo);
        painelPrevia.add(lblPreviaAviso);

        // Botões
        JPanel painelBotoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        painelBotoes.setBackground(TemaUI.COR_SUPERFICIE);
        painelBotoes.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        painelBotoes.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton btnLimpar = TemaUI.criarBotao("Limpar", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);
        btnConfirmar = TemaUI.criarBotao("Confirmar Movimentação", TemaUI.COR_PRIMARIA, TemaUI.COR_SUPERFICIE);

        btnLimpar.addActionListener(e -> {
            txtQuantidade.setText("1");
            atualizarPrevia();
        });
        btnConfirmar.addActionListener(e -> confirmarMovimentacao());

        painelBotoes.add(btnLimpar);
        painelBotoes.add(btnConfirmar);

        corpoForm.add(painelTipo);
        corpoForm.add(Box.createVerticalStrut(14));
        corpoForm.add(lblProduto);
        corpoForm.add(Box.createVerticalStrut(4));
        corpoForm.add(cbProduto);
        corpoForm.add(Box.createVerticalStrut(14));
        corpoForm.add(linhaQtdCliente);
        corpoForm.add(Box.createVerticalStrut(16));
        corpoForm.add(painelPrevia);
        corpoForm.add(Box.createVerticalStrut(16));
        corpoForm.add(painelBotoes);
        cardForm.add(corpoForm, BorderLayout.CENTER);

        // Coluna direita: Últimas movimentações
        JPanel cardRecentes = new JPanel(new BorderLayout(0, 10));
        cardRecentes.setBackground(TemaUI.COR_SUPERFICIE);
        cardRecentes.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel lblRecentes = new JLabel("Últimas Movimentações Registradas");
        lblRecentes.setFont(TemaUI.FONTE_SUBTITULO);
        lblRecentes.setForeground(TemaUI.COR_TEXTO);
        cardRecentes.add(lblRecentes, BorderLayout.NORTH);

        listaUltimas = new JPanel();
        listaUltimas.setLayout(new BoxLayout(listaUltimas, BoxLayout.Y_AXIS));
        listaUltimas.setBackground(TemaUI.COR_SUPERFICIE);

        JScrollPane scrollRecentes = new JScrollPane(listaUltimas);
        scrollRecentes.setBorder(BorderFactory.createEmptyBorder());
        cardRecentes.add(scrollRecentes, BorderLayout.CENTER);

        add(cardForm);
        add(cardRecentes);

        // Listeners
        btnTipoEntrada.addActionListener(e -> definirModo(false));
        btnTipoSaida.addActionListener(e -> definirModo(true));
        cbProduto.addActionListener(e -> atualizarPrevia());
        txtQuantidade.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                atualizarPrevia();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                atualizarPrevia();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                atualizarPrevia();
            }
        });

        atualizarEstiloTipo();
        atualizarDados();
    }

    private void definirModo(boolean saida) {
        this.modoSaida = saida;
        atualizarEstiloTipo();
        atualizarPrevia();
    }

    private void atualizarEstiloTipo() {
        btnTipoEntrada.setText(modoSaida ? "( ) Entrada (Compra)" : "(X) Entrada (Compra)");
        btnTipoSaida.setText(modoSaida ? "(X) Saída / Venda" : "( ) Saída / Venda");
        TemaUI.atualizarCorBotao(btnTipoEntrada,
                modoSaida ? TemaUI.COR_SUPERFICIE : TemaUI.COR_SUCESSO_FG,
                modoSaida ? TemaUI.COR_TEXTO : TemaUI.COR_SUPERFICIE,
                modoSaida ? TemaUI.COR_BORDA_FORTE : null);
        TemaUI.atualizarCorBotao(btnTipoSaida,
                modoSaida ? TemaUI.COR_DESTAQUE : TemaUI.COR_SUPERFICIE,
                modoSaida ? TemaUI.COR_SUPERFICIE : TemaUI.COR_TEXTO,
                modoSaida ? null : TemaUI.COR_BORDA_FORTE);
    }

    public void selecionarProduto(Produto produto, boolean isEntrada) {
        if (isEntrada && btnTipoEntrada.isEnabled()) {
            modoSaida = false;
        } else if (!isEntrada && btnTipoSaida.isEnabled()) {
            modoSaida = true;
        }
        atualizarEstiloTipo();
        if (produto != null) {
            for (int i = 0; i < cbProduto.getItemCount(); i++) {
                if (cbProduto.getItemAt(i).getId() == produto.getId()) {
                    cbProduto.setSelectedIndex(i);
                    break;
                }
            }
        }
        txtQuantidade.setText("1");
        atualizarPrevia();
        txtQuantidade.requestFocusInWindow();
        txtQuantidade.selectAll();
    }

    public final void atualizarDados() {
        Produto selecionado = (Produto) cbProduto.getSelectedItem();
        cbProduto.removeAllItems();
        for (Produto p : service.listarProdutos()) {
            cbProduto.addItem(p);
        }
        if (selecionado != null) {
            for (int i = 0; i < cbProduto.getItemCount(); i++) {
                if (cbProduto.getItemAt(i).getId() == selecionado.getId()) {
                    cbProduto.setSelectedIndex(i);
                    break;
                }
            }
        }

        cbCliente.removeAllItems();
        cbCliente.addItem(null);
        for (Cliente c : service.listarClientes()) {
            cbCliente.addItem(c);
        }

        atualizarPrevia();
        atualizarListaRecentes();
    }

    private void atualizarPrevia() {
        boolean isSaida = modoSaida;
        cbCliente.setEnabled(isSaida);

        Produto produto = (Produto) cbProduto.getSelectedItem();
        if (produto == null) {
            lblPreviaSaldo.setText("Nenhum produto disponível.");
            lblPreviaAviso.setText(" ");
            btnConfirmar.setEnabled(false);
            return;
        }

        int atual = produto.getQuantidade();
        int qtd;
        try {
            qtd = Integer.parseInt(txtQuantidade.getText().trim());
        } catch (NumberFormatException ex) {
            painelPrevia.setBackground(TemaUI.COR_AVISO_BG);
            lblPreviaSaldo.setText("Saldo atual: " + atual + " un.");
            lblPreviaSaldo.setForeground(TemaUI.COR_TEXTO);
            lblPreviaAviso.setText("[!] Informe uma quantidade inteira positiva.");
            lblPreviaAviso.setForeground(TemaUI.COR_AVISO_FG);
            btnConfirmar.setEnabled(false);
            return;
        }

        if (qtd <= 0) {
            painelPrevia.setBackground(TemaUI.COR_ERRO_BG);
            lblPreviaSaldo.setText("Quantidade inválida.");
            lblPreviaSaldo.setForeground(TemaUI.COR_ERRO_FG);
            lblPreviaAviso.setText("[!] A quantidade deve ser maior que zero.");
            lblPreviaAviso.setForeground(TemaUI.COR_ERRO_FG);
            btnConfirmar.setEnabled(false);
            return;
        }

        int previsto = isSaida ? (atual - qtd) : (atual + qtd);
        String op = isSaida ? " - " : " + ";
        lblPreviaSaldo.setText(String.format("%d un.%s%d un. = %d unidades restantes", atual, op, qtd, previsto));

        if (previsto < 0) {
            painelPrevia.setBackground(TemaUI.COR_ERRO_BG);
            lblPreviaSaldo.setForeground(TemaUI.COR_ERRO_FG);
            lblPreviaAviso.setText("[!] Bloqueado (RN03): estoque insuficiente para esta saída.");
            lblPreviaAviso.setForeground(TemaUI.COR_ERRO_FG);
            btnConfirmar.setEnabled(false);
        } else if (previsto < Produto.LIMITE_ESTOQUE_BAIXO) {
            painelPrevia.setBackground(TemaUI.COR_ERRO_BG);
            lblPreviaSaldo.setForeground(TemaUI.COR_TEXTO);
            lblPreviaAviso.setText("[!] Atenção: produto ficará em ESTOQUE BAIXO (< 10 un.).");
            lblPreviaAviso.setForeground(TemaUI.COR_ERRO_FG);
            btnConfirmar.setEnabled(true);
        } else {
            painelPrevia.setBackground(TemaUI.COR_SUCESSO_BG);
            lblPreviaSaldo.setForeground(TemaUI.COR_SUCESSO_FG);
            lblPreviaAviso.setText("OK | Saldo previsto dentro do nível normal.");
            lblPreviaAviso.setForeground(TemaUI.COR_SUCESSO_FG);
            btnConfirmar.setEnabled(true);
        }
    }

    private void atualizarListaRecentes() {
        listaUltimas.removeAll();
        List<Movimentacao> movs = service.listarMovimentacoes();
        int inicio = Math.max(0, movs.size() - 8);
        for (int i = movs.size() - 1; i >= inicio; i--) {
            Movimentacao m = movs.get(i);
            JPanel item = new JPanel(new BorderLayout(8, 4));
            item.setBackground(TemaUI.COR_LINHA_ALT);
            item.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TemaUI.COR_BORDA, 1),
                    BorderFactory.createEmptyBorder(10, 12, 10, 12)
            ));
            item.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));

            boolean isEntrada = m.getTipo() == TipoMovimentacao.ENTRADA;
            String sinal = isEntrada ? "+" : "-";
            JLabel lblTopo = new JLabel(String.format("[%s] %s (%s%d)",
                    m.getTipo().getDescricao().toUpperCase(),
                    m.getProduto() != null ? m.getProduto().getNome() : "Produto",
                    sinal, m.getQuantidade()));
            lblTopo.setFont(TemaUI.FONTE_CORPO_BOLD);
            lblTopo.setForeground(isEntrada ? TemaUI.COR_SUCESSO_FG : TemaUI.COR_AVISO_FG);

            String detalhe = (m.getCliente() != null ? "Cliente: " + m.getCliente().getNome() : "Sem cliente")
                    + " | Resp.: " + (m.getUsuario() != null ? m.getUsuario().getNome() : "-");
            JLabel lblDetalhe = new JLabel(detalhe);
            lblDetalhe.setFont(TemaUI.FONTE_LEGENDA);
            lblDetalhe.setForeground(TemaUI.COR_TEXTO_SEC);

            JLabel lblHora = new JLabel(m.getDataMovimentacao().format(FORMATO_HORA));
            lblHora.setFont(TemaUI.FONTE_LEGENDA);
            lblHora.setForeground(TemaUI.COR_TEXTO_SEC);

            item.add(lblTopo, BorderLayout.NORTH);
            item.add(lblDetalhe, BorderLayout.WEST);
            item.add(lblHora, BorderLayout.EAST);

            listaUltimas.add(item);
            listaUltimas.add(Box.createVerticalStrut(8));
        }
        listaUltimas.revalidate();
        listaUltimas.repaint();
    }

    private void confirmarMovimentacao() {
        Produto produto = (Produto) cbProduto.getSelectedItem();
        if (produto == null) {
            return;
        }
        try {
            int qtd = Integer.parseInt(txtQuantidade.getText().trim());
            if (!modoSaida) {
                Movimentacao mov = service.registrarEntrada(produto.getId(), qtd, usuarioLogado);
                int novoSaldo = mov.getProduto().getQuantidade();
                JOptionPane.showMessageDialog(this, "Entrada registrada no MySQL! Novo saldo: " + novoSaldo + " un.");
            } else {
                Cliente cliente = (Cliente) cbCliente.getSelectedItem();
                Movimentacao mov = service.registrarSaida(produto.getId(), qtd, cliente, usuarioLogado);
                Produto atualizado = mov.getProduto();
                if (atualizado.isEstoqueBaixo()) {
                    JOptionPane.showMessageDialog(this,
                            "Baixa automática concluída no MySQL!\n[!] Alerta (RF003): '" + atualizado.getNome()
                                    + "' está com " + atualizado.getQuantidade() + " unidade(s).",
                            "Aviso de Estoque Baixo", JOptionPane.WARNING_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Saída registrada no MySQL! Novo saldo: " + atualizado.getQuantidade() + " un.");
                }
            }
            txtQuantidade.setText("1");
            principal.atualizarTodasTelas();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro na Movimentação", JOptionPane.ERROR_MESSAGE);
        }
    }
}
