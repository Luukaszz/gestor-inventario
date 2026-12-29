package br.com.gestorinventario.model;

/**
 * Representa um produto ou peça de hardware controlada no inventário.
 */
public class Produto {
    public static final int LIMITE_ESTOQUE_BAIXO = 10;

    private int id;
    private String nome;
    private String categoria;
    private double preco;
    private int quantidade;
    private Fornecedor fornecedor;

    public Produto() {
    }

    public Produto(int id, String nome, String categoria, double preco, int quantidade, Fornecedor fornecedor) {
        this.id = id;
        this.nome = nome;
        this.categoria = categoria;
        setPreco(preco);
        setQuantidade(quantidade);
        this.fornecedor = fornecedor;
    }

    /**
     * Indica se o produto está abaixo do limite mínimo de 10 unidades (RF003 / RN01).
     */
    public boolean isEstoqueBaixo() {
        return quantidade < LIMITE_ESTOQUE_BAIXO;
    }

    /**
     * Adiciona unidades ao saldo atual do produto.
     */
    public void adicionarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade de entrada deve ser maior que zero.");
        }
        this.quantidade += qtd;
    }

    /**
     * Realiza a baixa automática no estoque validando saldo disponível (RN02 / RN03).
     */
    public void baixarEstoque(int qtd) {
        if (qtd <= 0) {
            throw new IllegalArgumentException("A quantidade de saída deve ser maior que zero.");
        }
        if (qtd > this.quantidade) {
            throw new IllegalStateException(
                    String.format("Estoque insuficiente para '%s'. Disponível: %d, solicitado: %d.",
                            nome, this.quantidade, qtd)
            );
        }
        this.quantidade -= qtd;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public double getPreco() {
        return preco;
    }

    public void setPreco(double preco) {
        if (preco < 0) {
            throw new IllegalArgumentException("O preço do produto não pode ser negativo.");
        }
        this.preco = preco;
    }

    public int getQuantidade() {
        return quantidade;
    }

    public void setQuantidade(int quantidade) {
        if (quantidade < 0) {
            throw new IllegalArgumentException("A quantidade em estoque não pode ser negativa.");
        }
        this.quantidade = quantidade;
    }

    public Fornecedor getFornecedor() {
        return fornecedor;
    }

    public void setFornecedor(Fornecedor fornecedor) {
        this.fornecedor = fornecedor;
    }

    @Override
    public String toString() {
        return String.format("%s (%s) - R$ %.2f | Qtd: %d", nome, categoria, preco, quantidade);
    }
}
