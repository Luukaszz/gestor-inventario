package br.com.gestorinventario.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registro de auditoria para exclusões de produtos do catálogo (RF005 / RN05).
 */
public class LogExclusao {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private int idProdutoRemovido;
    private String nomeProduto;
    private String usuarioResponsavel;
    private LocalDateTime dataRemocao;

    public LogExclusao() {
        this.dataRemocao = LocalDateTime.now();
    }

    public LogExclusao(int id, int idProdutoRemovido, String nomeProduto,
                       String usuarioResponsavel, LocalDateTime dataRemocao) {
        this.id = id;
        this.idProdutoRemovido = idProdutoRemovido;
        this.nomeProduto = nomeProduto;
        this.usuarioResponsavel = usuarioResponsavel;
        this.dataRemocao = dataRemocao != null ? dataRemocao : LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getIdProdutoRemovido() {
        return idProdutoRemovido;
    }

    public void setIdProdutoRemovido(int idProdutoRemovido) {
        this.idProdutoRemovido = idProdutoRemovido;
    }

    public String getNomeProduto() {
        return nomeProduto;
    }

    public void setNomeProduto(String nomeProduto) {
        this.nomeProduto = nomeProduto;
    }

    public String getUsuarioResponsavel() {
        return usuarioResponsavel;
    }

    public void setUsuarioResponsavel(String usuarioResponsavel) {
        this.usuarioResponsavel = usuarioResponsavel;
    }

    public LocalDateTime getDataRemocao() {
        return dataRemocao;
    }

    public void setDataRemocao(LocalDateTime dataRemocao) {
        this.dataRemocao = dataRemocao;
    }

    @Override
    public String toString() {
        return String.format("[%s] Produto #%d (%s) removido por %s",
                dataRemocao.format(FORMATO_DATA), idProdutoRemovido, nomeProduto, usuarioResponsavel);
    }
}
