package br.com.gestorinventario.view;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.text.NumberFormat;
import java.util.Locale;

/**
 * Constantes visuais e componentes customizados de UI e acessibilidade definidos na Etapa 2.
 * Garante fidelidade das cores em qualquer LookAndFeel (inclusive Windows).
 */
public final class TemaUI {
    public static final Color COR_PRIMARIA = new Color(0x1E, 0x3A, 0x8A);
    public static final Color COR_PRIMARIA_HOVER = new Color(0x17, 0x2E, 0x6E);
    public static final Color COR_DESTAQUE = new Color(0x25, 0x63, 0xEB);
    public static final Color COR_DESTAQUE_HOVER = new Color(0x1D, 0x4E, 0xD8);
    public static final Color COR_FUNDO = new Color(0xF8, 0xFA, 0xFC);
    public static final Color COR_SUPERFICIE = Color.WHITE;
    public static final Color COR_BORDA = new Color(0xCB, 0xD5, 0xE1);
    public static final Color COR_BORDA_FORTE = new Color(0x94, 0xA3, 0xB8);
    public static final Color COR_TEXTO = new Color(0x0F, 0x17, 0x2A);
    public static final Color COR_TEXTO_SEC = new Color(0x47, 0x55, 0x69);
    public static final Color COR_SIDEBAR_MUTED = new Color(0xBF, 0xDB, 0xFE);
    public static final Color COR_TABELA_CABECALHO = new Color(0xEF, 0xF6, 0xFF);
    public static final Color COR_LINHA_ALT = new Color(0xF8, 0xFA, 0xFC);

    public static final Color COR_SUCESSO_FG = new Color(0x15, 0x80, 0x3D);
    public static final Color COR_SUCESSO_BG = new Color(0xDC, 0xFC, 0xE7);
    public static final Color COR_ERRO_FG = new Color(0xB9, 0x1C, 0x1C);
    public static final Color COR_ERRO_BG = new Color(0xFE, 0xE2, 0xE2);
    public static final Color COR_AVISO_FG = new Color(0xB4, 0x53, 0x09);
    public static final Color COR_AVISO_BG = new Color(0xFE, 0xF3, 0xC7);

    public static final Color COR_DESABILITADO_BG = new Color(0xE2, 0xE8, 0xF0);
    public static final Color COR_DESABILITADO_FG = new Color(0x64, 0x74, 0x8B);

    public static final Font FONTE_TITULO = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONTE_SUBTITULO = new Font("SansSerif", Font.BOLD, 15);
    public static final Font FONTE_CORPO = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONTE_CORPO_BOLD = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONTE_LEGENDA = new Font("SansSerif", Font.PLAIN, 12);

    private static final NumberFormat FORMATO_MOEDA = NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private TemaUI() {
    }

    public static String formatarMoeda(double valor) {
        return FORMATO_MOEDA.format(valor);
    }

    public static JButton criarBotao(String texto, Color fundo, Color textoCor) {
        Color borda = null;
        if (Color.WHITE.equals(fundo)) {
            borda = COR_BORDA_FORTE;
        } else if (COR_SUCESSO_BG.equals(fundo) || COR_ERRO_BG.equals(fundo) || COR_AVISO_BG.equals(fundo) || COR_TABELA_CABECALHO.equals(fundo)) {
            borda = textoCor;
        }
        return criarBotaoCustomizado(texto, fundo, textoCor, borda, 8, SwingConstants.CENTER, 38);
    }

    public static JButton criarBotaoSidebar(String texto, boolean ativo) {
        Color fundo = ativo ? COR_DESTAQUE : COR_PRIMARIA;
        JButton btn = criarBotaoCustomizado(texto, fundo, COR_SUPERFICIE, null, 8, SwingConstants.LEFT, 42);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        return btn;
    }

    public static void atualizarCorBotao(JButton btn, Color fundo, Color textoCor, Color borda) {
        if (btn instanceof BotaoEstilizado custom) {
            custom.definirCores(fundo, textoCor, borda);
        } else {
            btn.setBackground(fundo);
            btn.setForeground(textoCor);
        }
    }

    private static JButton criarBotaoCustomizado(String texto, Color fundo, Color textoCor, Color borda,
                                                 int raio, int alinhamento, int altura) {
        BotaoEstilizado btn = new BotaoEstilizado(texto, fundo, textoCor, borda, raio);
        btn.setFont(FONTE_CORPO_BOLD);
        btn.setHorizontalAlignment(alinhamento);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));
        Dimension pref = btn.getPreferredSize();
        btn.setPreferredSize(new Dimension(pref.width + 12, altura));
        configurarAcessibilidade(btn, texto, texto);
        return btn;
    }

    public static void estilizarCampoTexto(JTextField campo) {
        campo.setFont(FONTE_CORPO);
        campo.setForeground(COR_TEXTO);
        campo.setBackground(COR_SUPERFICIE);
        Border borda = BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COR_BORDA_FORTE, 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        );
        campo.setBorder(borda);
    }

    public static void estilizarTabela(JTable tabela) {
        tabela.setFont(FONTE_CORPO);
        tabela.setForeground(COR_TEXTO);
        tabela.setRowHeight(36);
        tabela.setShowGrid(true);
        tabela.setGridColor(COR_BORDA);
        tabela.setFillsViewportHeight(true);
        tabela.setSelectionBackground(new Color(0xDB, 0xEA, 0xFE));
        tabela.setSelectionForeground(COR_TEXTO);

        JTableHeader header = tabela.getTableHeader();
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(header.getPreferredSize().width, 38));
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONTE_CORPO_BOLD);
                lbl.setBackground(COR_TABELA_CABECALHO);
                lbl.setForeground(COR_TEXTO);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 1, COR_BORDA),
                        BorderFactory.createEmptyBorder(6, 10, 6, 10)
                ));
                return lbl;
            }
        });
    }

    public static void configurarAcessibilidade(JComponent comp, String nome, String descricao) {
        comp.getAccessibleContext().setAccessibleName(nome);
        comp.getAccessibleContext().setAccessibleDescription(descricao);
    }

    /**
     * Botão customizado que desenha fundo arredondado e bordas diretamente via Graphics2D,
     * evitando que o WindowsLookAndFeel sobrescreva as cores com cinza nativo.
     */
    private static class BotaoEstilizado extends JButton {
        private Color corFundo;
        private Color corTexto;
        private Color corBorda;
        private final int raio;

        BotaoEstilizado(String texto, Color corFundo, Color corTexto, Color corBorda, int raio) {
            super(texto);
            this.corFundo = corFundo;
            this.corTexto = corTexto;
            this.corBorda = corBorda;
            this.raio = raio;
            setForeground(corTexto);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setRolloverEnabled(true);
        }

        void definirCores(Color fundo, Color texto, Color borda) {
            this.corFundo = fundo;
            this.corTexto = texto;
            this.corBorda = borda;
            setForeground(texto);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            Color fundoAtual;
            Color bordaAtual = corBorda;
            if (!isEnabled()) {
                fundoAtual = COR_DESABILITADO_BG;
                bordaAtual = COR_BORDA;
                setForeground(COR_DESABILITADO_FG);
            } else {
                setForeground(corTexto);
                if (getModel().isPressed()) {
                    fundoAtual = ajustarBrilho(corFundo, 0.86f);
                } else if (getModel().isRollover()) {
                    fundoAtual = ajustarBrilho(corFundo, 0.93f);
                } else {
                    fundoAtual = corFundo;
                }
            }

            int w = getWidth();
            int h = getHeight();
            g2.setColor(fundoAtual);
            g2.fillRoundRect(0, 0, w - 1, h - 1, raio, raio);

            if (bordaAtual != null) {
                g2.setColor(bordaAtual);
                g2.drawRoundRect(0, 0, w - 1, h - 1, raio, raio);
            }

            if (isFocusOwner()) {
                g2.setColor(COR_DESTAQUE);
                g2.drawRoundRect(2, 2, w - 5, h - 5, Math.max(2, raio - 2), Math.max(2, raio - 2));
            }

            g2.dispose();
            super.paintComponent(g);
        }

        private Color ajustarBrilho(Color c, float fator) {
            int r = Math.max(0, Math.min(255, Math.round(c.getRed() * fator)));
            int g = Math.max(0, Math.min(255, Math.round(c.getGreen() * fator)));
            int b = Math.max(0, Math.min(255, Math.round(c.getBlue() * fator)));
            return new Color(r, g, b);
        }
    }
}
