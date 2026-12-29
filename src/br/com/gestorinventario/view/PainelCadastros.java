package br.com.gestorinventario.view;

import br.com.gestorinventario.model.Cliente;
import br.com.gestorinventario.model.Fornecedor;
import br.com.gestorinventario.model.PerfilUsuario;
import br.com.gestorinventario.model.Usuario;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Tela 05 — Cadastro e Manutenção de Fornecedores e Clientes (RF002).
 */
public class PainelCadastros extends JPanel {
    private final InventarioService service;
    private final Usuario usuarioLogado;
    private final TelaPrincipalFrame principal;

    private final AbaParceiro abaFornecedores;
    private final AbaParceiro abaClientes;

    public PainelCadastros(InventarioService service, Usuario usuarioLogado, TelaPrincipalFrame principal) {
        this.service = service;
        this.usuarioLogado = usuarioLogado;
        this.principal = principal;

        setLayout(new BorderLayout());
        setBackground(TemaUI.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        JTabbedPane abas = new JTabbedPane();
        abas.setFont(TemaUI.FONTE_CORPO_BOLD);

        boolean podeGerenciarFornecedor = usuarioLogado.getPerfil() != PerfilUsuario.ATENDENTE_TECNICO;
        boolean podeGerenciarCliente = usuarioLogado.getPerfil() != PerfilUsuario.ALMOXARIFE;

        abaFornecedores = new AbaParceiro(true, podeGerenciarFornecedor);
        abaClientes = new AbaParceiro(false, podeGerenciarCliente);

        abas.addTab("Fornecedores", abaFornecedores);
        abas.addTab("Clientes", abaClientes);
        add(abas, BorderLayout.CENTER);
    }

    public void atualizarDados() {
        abaFornecedores.carregarTabela();
        abaClientes.carregarTabela();
    }

    private class AbaParceiro extends JPanel {
        private final boolean isFornecedor;
        private final JTextField txtNome;
        private final JTextField txtTelefone;
        private final DefaultTableModel modelo;
        private final JTable tabela;
        private Integer idSelecionado;

        AbaParceiro(boolean isFornecedor, boolean editavel) {
            this.isFornecedor = isFornecedor;
            setLayout(new BorderLayout(0, 14));
            setBackground(TemaUI.COR_FUNDO);
            setBorder(BorderFactory.createEmptyBorder(12, 6, 6, 6));

            JPanel cardForm = new JPanel(new GridBagLayout());
            cardForm.setBackground(TemaUI.COR_SUPERFICIE);
            cardForm.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                    BorderFactory.createEmptyBorder(14, 16, 14, 16)
            ));

            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            txtNome = new JTextField(24);
            txtTelefone = new JTextField(16);
            TemaUI.estilizarCampoTexto(txtNome);
            TemaUI.estilizarCampoTexto(txtTelefone);

            JLabel lblNome = new JLabel(isFornecedor ? "Nome / Razão Social *" : "Nome do Cliente *");
            lblNome.setFont(TemaUI.FONTE_LEGENDA);
            JLabel lblTel = new JLabel("Telefone *");
            lblTel.setFont(TemaUI.FONTE_LEGENDA);

            gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 1.6;
            cardForm.add(lblNome, gbc);
            gbc.gridx = 1; gbc.weightx = 1.0;
            cardForm.add(lblTel, gbc);

            gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 1.6;
            cardForm.add(txtNome, gbc);
            gbc.gridx = 1; gbc.weightx = 1.0;
            cardForm.add(txtTelefone, gbc);

            JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            botoes.setBackground(TemaUI.COR_SUPERFICIE);
            JButton btnSalvar = TemaUI.criarBotao("+ Salvar Novo", TemaUI.COR_SUCESSO_BG, TemaUI.COR_SUCESSO_FG);
            JButton btnAtualizar = TemaUI.criarBotao("Atualizar Selecionado", TemaUI.COR_PRIMARIA, TemaUI.COR_SUPERFICIE);
            JButton btnLimpar = TemaUI.criarBotao("Limpar", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);
            JButton btnRemover = TemaUI.criarBotao("Remover", TemaUI.COR_ERRO_BG, TemaUI.COR_ERRO_FG);

            btnSalvar.addActionListener(e -> salvarNovo());
            btnAtualizar.addActionListener(e -> atualizarExistente());
            btnLimpar.addActionListener(e -> limparFormulario());
            btnRemover.addActionListener(e -> removerSelecionado());

            if (!editavel) {
                txtNome.setEnabled(false);
                txtTelefone.setEnabled(false);
                btnSalvar.setEnabled(false);
                btnAtualizar.setEnabled(false);
                btnRemover.setEnabled(false);
            }

            botoes.add(btnSalvar);
            botoes.add(btnAtualizar);
            botoes.add(btnLimpar);
            botoes.add(btnRemover);

            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
            gbc.insets = new Insets(10, 6, 2, 6);
            cardForm.add(botoes, gbc);
            add(cardForm, BorderLayout.NORTH);

            modelo = new DefaultTableModel(new String[]{"ID", "Nome / Razão Social", "Telefone"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };
            tabela = new JTable(modelo);
            tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
            TemaUI.estilizarTabela(tabela);

            tabela.getSelectionModel().addListSelectionListener(e -> {
                if (!e.getValueIsAdjusting() && tabela.getSelectedRow() >= 0) {
                    int row = tabela.getSelectedRow();
                    idSelecionado = (int) modelo.getValueAt(row, 0);
                    txtNome.setText(String.valueOf(modelo.getValueAt(row, 1)));
                    txtTelefone.setText(String.valueOf(modelo.getValueAt(row, 2)));
                }
            });

            JScrollPane scroll = new JScrollPane(tabela);
            scroll.setBorder(BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1));
            add(scroll, BorderLayout.CENTER);

            carregarTabela();
        }

        final void carregarTabela() {
            modelo.setRowCount(0);
            if (isFornecedor) {
                for (Fornecedor f : service.listarFornecedores()) {
                    modelo.addRow(new Object[]{f.getId(), f.getNome(), f.getTelefone()});
                }
            } else {
                for (Cliente c : service.listarClientes()) {
                    modelo.addRow(new Object[]{c.getId(), c.getNome(), c.getTelefone()});
                }
            }
        }

        private void limparFormulario() {
            idSelecionado = null;
            txtNome.setText("");
            txtTelefone.setText("");
            tabela.clearSelection();
        }

        private void salvarNovo() {
            try {
                if (isFornecedor) {
                    service.cadastrarFornecedor(txtNome.getText(), txtTelefone.getText());
                } else {
                    service.cadastrarCliente(txtNome.getText(), txtTelefone.getText());
                }
                limparFormulario();
                principal.atualizarTodasTelas();
                JOptionPane.showMessageDialog(this, "Cadastro salvo com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro de Validação", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void atualizarExistente() {
            if (idSelecionado == null) {
                JOptionPane.showMessageDialog(this, "Selecione um registro na tabela para atualizar.");
                return;
            }
            try {
                if (isFornecedor) {
                    service.atualizarFornecedor(idSelecionado, txtNome.getText(), txtTelefone.getText());
                } else {
                    service.atualizarCliente(idSelecionado, txtNome.getText(), txtTelefone.getText());
                }
                limparFormulario();
                principal.atualizarTodasTelas();
                JOptionPane.showMessageDialog(this, "Cadastro atualizado com sucesso!");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Erro ao Atualizar", JOptionPane.ERROR_MESSAGE);
            }
        }

        private void removerSelecionado() {
            if (idSelecionado == null) {
                JOptionPane.showMessageDialog(this, "Selecione um registro na tabela para remover.");
                return;
            }
            int op = JOptionPane.showConfirmDialog(this, "Deseja remover este registro?",
                    "Confirmar Remoção", JOptionPane.YES_NO_OPTION);
            if (op == JOptionPane.YES_OPTION) {
                try {
                    if (isFornecedor) {
                        service.removerFornecedor(idSelecionado);
                    } else {
                        service.removerCliente(idSelecionado);
                    }
                    limparFormulario();
                    principal.atualizarTodasTelas();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, ex.getMessage(), "Não foi possível remover", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }
}
