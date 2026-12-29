package br.com.gestorinventario.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registra uma movimentação de entrada, saída ou remoção no inventário.
 */
public class Movimentacao {
    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private int id;
    private TipoMovimentacao tipo;
    private int quantidade;
    private LocalDateTime dataMovimentacao;
    private Produto produto;
    private Cliente cliente;
    private Usuario usuario;

    public Movimentacao() {
        this.dataMovimentacao = LocalDateTime.now();
    }

    public Movimentacao(int id, TipoMovimentacao tipo, int quantidade, LocalDateTime dataMovimentacao,
                        Produto produto, Cliente cliente, Usuario usuario) {
        this.id = id;
        this.tipo = tipo;
        this.quantidade = quantidade;
        this.dataMovimentacao = dataMovimentacao != null ? dataMovimentacao : LocalDateTime.now();
        this.produto = produto;
        this.cliente = cliente;
        this.usuario = usuario;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public TipoMovimentacao getTipo() {
        return tipo;
    }

    public void setTipo(TipoMovimentacao tipo) {
        this.tipo = tipo;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        this.quantidade = quantidade;
    }

    public LocalDateTime getDataMovimentacao() {
        return dataMovimentacao;
    }

    public void setDataMovimentacao(LocalDateTime dataMovimentacao) {
        this.dataMovimentacao = dataMovimentacao;
    }

    public Produto getProduto() {
        return produto;
    }

    public void setProduto(Produto produto) {
        this.produto = produto;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    @Override
    public String toString() {
        String nomeCliente = cliente != null ? " | Cliente: " + cliente.getNome() : "";
        String nomeUsuario = usuario != null ? " | Resp.: " + usuario.getNome() : "";
        return String.format("[%s] %s - %s (Qtd: %d)%s%s",
                dataMovimentacao.format(FORMATO_DATA),
                tipo,
                produto != null ? produto.getNome() : "Produto",
                quantidade,
                nomeCliente,
                nomeUsuario);
    }
}
