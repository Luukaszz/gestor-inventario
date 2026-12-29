package br.com.gestorinventario.view;

import br.com.gestorinventario.model.LogExclusao;
import br.com.gestorinventario.model.Movimentacao;
import br.com.gestorinventario.model.TipoMovimentacao;
import br.com.gestorinventario.service.InventarioService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.time.format.DateTimeFormatter;

/**
 * Tela 06 — Histórico de Movimentações e Log de Auditoria de Exclusões (RF005 / RN05).
 */
public class PainelHistorico extends JPanel {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private final InventarioService service;
    private final DefaultTableModel modeloMovs;
    private final DefaultTableModel modeloLogs;
    private TipoMovimentacao filtroAtual;

    public PainelHistorico(InventarioService service) {
        this.service = service;

        setLayout(new BorderLayout(0, 12));
        setBackground(TemaUI.COR_FUNDO);
        setBorder(BorderFactory.createEmptyBorder(16, 20, 16, 20));

        // Barra de filtros
        JPanel barraFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barraFiltros.setBackground(TemaUI.COR_FUNDO);

        JButton btnTodos = TemaUI.criarBotao("Todas", TemaUI.COR_PRIMARIA, TemaUI.COR_SUPERFICIE);
        JButton btnEntradas = TemaUI.criarBotao("Entradas", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);
        JButton btnSaidas = TemaUI.criarBotao("Saídas", TemaUI.COR_SUPERFICIE, TemaUI.COR_TEXTO);
        JButton btnRemocoes = TemaUI.criarBotao("Remoções", TemaUI.COR_ERRO_BG, TemaUI.COR_ERRO_FG);

        Runnable atualizarBotoesFiltro = () -> {
            TemaUI.atualizarCorBotao(btnTodos, filtroAtual == null ? TemaUI.COR_PRIMARIA : TemaUI.COR_SUPERFICIE,
                    filtroAtual == null ? TemaUI.COR_SUPERFICIE : TemaUI.COR_TEXTO,
                    filtroAtual == null ? null : TemaUI.COR_BORDA_FORTE);
            TemaUI.atualizarCorBotao(btnEntradas, filtroAtual == TipoMovimentacao.ENTRADA ? TemaUI.COR_SUCESSO_FG : TemaUI.COR_SUPERFICIE,
                    filtroAtual == TipoMovimentacao.ENTRADA ? TemaUI.COR_SUPERFICIE : TemaUI.COR_TEXTO,
                    filtroAtual == TipoMovimentacao.ENTRADA ? null : TemaUI.COR_BORDA_FORTE);
            TemaUI.atualizarCorBotao(btnSaidas, filtroAtual == TipoMovimentacao.SAIDA ? TemaUI.COR_DESTAQUE : TemaUI.COR_SUPERFICIE,
                    filtroAtual == TipoMovimentacao.SAIDA ? TemaUI.COR_SUPERFICIE : TemaUI.COR_TEXTO,
                    filtroAtual == TipoMovimentacao.SAIDA ? null : TemaUI.COR_BORDA_FORTE);
            TemaUI.atualizarCorBotao(btnRemocoes, filtroAtual == TipoMovimentacao.REMOCAO ? TemaUI.COR_ERRO_FG : TemaUI.COR_ERRO_BG,
                    filtroAtual == TipoMovimentacao.REMOCAO ? TemaUI.COR_SUPERFICIE : TemaUI.COR_ERRO_FG,
                    TemaUI.COR_ERRO_FG);
        };

        btnTodos.addActionListener(e -> { filtroAtual = null; atualizarBotoesFiltro.run(); atualizarTabelaMovs(); });
        btnEntradas.addActionListener(e -> { filtroAtual = TipoMovimentacao.ENTRADA; atualizarBotoesFiltro.run(); atualizarTabelaMovs(); });
        btnSaidas.addActionListener(e -> { filtroAtual = TipoMovimentacao.SAIDA; atualizarBotoesFiltro.run(); atualizarTabelaMovs(); });
        btnRemocoes.addActionListener(e -> { filtroAtual = TipoMovimentacao.REMOCAO; atualizarBotoesFiltro.run(); atualizarTabelaMovs(); });

        barraFiltros.add(btnTodos);
        barraFiltros.add(btnEntradas);
        barraFiltros.add(btnSaidas);
        barraFiltros.add(btnRemocoes);
        add(barraFiltros, BorderLayout.NORTH);

        // Tabela superior: Movimentações
        JPanel painelMovs = new JPanel(new BorderLayout(0, 6));
        painelMovs.setBackground(TemaUI.COR_SUPERFICIE);
        painelMovs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel lblMovs = new JLabel("Movimentações de Estoque");
        lblMovs.setFont(TemaUI.FONTE_SUBTITULO);
        lblMovs.setForeground(TemaUI.COR_TEXTO);
        painelMovs.add(lblMovs, BorderLayout.NORTH);

        modeloMovs = new DefaultTableModel(new String[]{"Data / Hora", "Tipo", "Produto", "Qtd", "Cliente", "Responsável"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelaMovs = new JTable(modeloMovs);
        TemaUI.estilizarTabela(tabelaMovs);
        painelMovs.add(new JScrollPane(tabelaMovs), BorderLayout.CENTER);

        // Tabela inferior: Log de Exclusões
        JPanel painelLogs = new JPanel(new BorderLayout(0, 6));
        painelLogs.setBackground(TemaUI.COR_SUPERFICIE);
        painelLogs.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(TemaUI.COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        JLabel lblLogs = new JLabel("Log de Auditoria — Produtos Excluídos (RF005)");
        lblLogs.setFont(TemaUI.FONTE_SUBTITULO);
        lblLogs.setForeground(TemaUI.COR_ERRO_FG);
        painelLogs.add(lblLogs, BorderLayout.NORTH);

        modeloLogs = new DefaultTableModel(new String[]{"ID Log", "ID Produto", "Produto Removido", "Excluído por", "Data / Hora"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabelaLogs = new JTable(modeloLogs);
        TemaUI.estilizarTabela(tabelaLogs);
        painelLogs.add(new JScrollPane(tabelaLogs), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, painelMovs, painelLogs);
        split.setResizeWeight(0.55);
        split.setBorder(null);
        add(split, BorderLayout.CENTER);

        atualizarDados();
    }

    public final void atualizarDados() {
        atualizarTabelaMovs();
        atualizarTabelaLogs();
    }

    private void atualizarTabelaMovs() {
        modeloMovs.setRowCount(0);
        for (Movimentacao m : service.listarMovimentacoes()) {
            if (filtroAtual != null && m.getTipo() != filtroAtual) {
                continue;
            }
            modeloMovs.addRow(new Object[]{
                    m.getDataMovimentacao().format(FORMATO_DATA),
                    m.getTipo().getDescricao(),
                    m.getProduto() != null ? m.getProduto().getNome() : "-",
                    m.getQuantidade(),
                    m.getCliente() != null ? m.getCliente().getNome() : "-",
                    m.getUsuario() != null ? m.getUsuario().getNome() : "-"
            });
        }
    }

    private void atualizarTabelaLogs() {
        modeloLogs.setRowCount(0);
        for (LogExclusao log : service.listarLogsExclusao()) {
            modeloLogs.addRow(new Object[]{
                    log.getId(),
                    "#" + log.getIdProdutoRemovido(),
                    log.getNomeProduto(),
                    log.getUsuarioResponsavel(),
                    log.getDataRemocao().format(FORMATO_DATA)
            });
        }
    }
}
