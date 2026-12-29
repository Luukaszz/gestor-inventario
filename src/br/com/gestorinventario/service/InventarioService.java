package br.com.gestorinventario.service;

import br.com.gestorinventario.dao.ClienteDAO;
import br.com.gestorinventario.dao.FornecedorDAO;
import br.com.gestorinventario.dao.LogExclusaoDAO;
import br.com.gestorinventario.dao.MovimentacaoDAO;
import br.com.gestorinventario.dao.ProdutoDAO;
import br.com.gestorinventario.dao.UsuarioDAO;
import br.com.gestorinventario.model.Cliente;
import br.com.gestorinventario.model.Fornecedor;
import br.com.gestorinventario.model.LogExclusao;
import br.com.gestorinventario.model.Movimentacao;
import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.model.TipoMovimentacao;
import br.com.gestorinventario.model.Usuario;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Camada definitiva de regras de negócio do Gestor de Inventário integrada ao MySQL via DAOs JDBC.
 */
public class InventarioService {
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final FornecedorDAO fornecedorDAO = new FornecedorDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProdutoDAO produtoDAO = new ProdutoDAO();
    private final MovimentacaoDAO movimentacaoDAO = new MovimentacaoDAO();
    private final LogExclusaoDAO logExclusaoDAO = new LogExclusaoDAO();

    public Usuario autenticar(String login, String senha) {
        if (login == null || login.trim().isEmpty() || senha == null) {
            return null;
        }
        try {
            return usuarioDAO.autenticar(login.trim(), senha);
        } catch (SQLException ex) {
            throw erroBanco("autenticar usuário", ex);
        }
    }

    public Fornecedor cadastrarFornecedor(String nome, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do fornecedor é obrigatório.");
        }
        try {
            Fornecedor fornecedor = new Fornecedor(0, nome.trim(), telefone != null ? telefone.trim() : "");
            return fornecedorDAO.inserir(fornecedor);
        } catch (SQLException ex) {
            throw erroBanco("cadastrar fornecedor", ex);
        }
    }

    public Fornecedor atualizarFornecedor(int idFornecedor, String nome, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do fornecedor é obrigatório.");
        }
        try {
            Fornecedor fornecedor = new Fornecedor(idFornecedor, nome.trim(), telefone != null ? telefone.trim() : "");
            fornecedorDAO.atualizar(fornecedor);
            return fornecedor;
        } catch (SQLException ex) {
            throw erroBanco("atualizar fornecedor", ex);
        }
    }

    public boolean removerFornecedor(int idFornecedor) {
        try {
            if (fornecedorDAO.possuiProdutosVinculados(idFornecedor)) {
                throw new IllegalStateException("Não é possível remover: existem produtos vinculados a este fornecedor.");
            }
            return fornecedorDAO.excluir(idFornecedor);
        } catch (SQLException ex) {
            throw erroBanco("remover fornecedor", ex);
        }
    }

    public Cliente cadastrarCliente(String nome, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório.");
        }
        try {
            Cliente cliente = new Cliente(0, nome.trim(), telefone != null ? telefone.trim() : "");
            return clienteDAO.inserir(cliente);
        } catch (SQLException ex) {
            throw erroBanco("cadastrar cliente", ex);
        }
    }

    public Cliente atualizarCliente(int idCliente, String nome, String telefone) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do cliente é obrigatório.");
        }
        try {
            Cliente cliente = new Cliente(idCliente, nome.trim(), telefone != null ? telefone.trim() : "");
            clienteDAO.atualizar(cliente);
            return cliente;
        } catch (SQLException ex) {
            throw erroBanco("atualizar cliente", ex);
        }
    }

    public boolean removerCliente(int idCliente) {
        try {
            return clienteDAO.excluir(idCliente);
        } catch (SQLException ex) {
            throw erroBanco("remover cliente", ex);
        }
    }

    public Produto cadastrarProduto(String nome, String categoria, double preco, int quantidade, Fornecedor fornecedor) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        String categoriaTratada = (categoria == null || categoria.trim().isEmpty()) ? "Geral" : categoria.trim();
        Produto produto = new Produto(0, nome.trim(), categoriaTratada, preco, quantidade, fornecedor);
        try {
            return produtoDAO.inserir(produto);
        } catch (SQLException ex) {
            throw erroBanco("cadastrar produto", ex);
        }
    }

    public Produto atualizarProduto(int idProduto, String nome, String categoria, double preco, int quantidade, Fornecedor fornecedor) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("O nome do produto é obrigatório.");
        }
        String categoriaTratada = (categoria == null || categoria.trim().isEmpty()) ? "Geral" : categoria.trim();
        Produto produto = new Produto(idProduto, nome.trim(), categoriaTratada, preco, quantidade, fornecedor);
        try {
            produtoDAO.atualizar(produto);
            return produto;
        } catch (SQLException ex) {
            throw erroBanco("atualizar produto", ex);
        }
    }

    public Produto buscarProdutoPorId(int idProduto) {
        try {
            return produtoDAO.buscarPorId(idProduto);
        } catch (SQLException ex) {
            throw erroBanco("buscar produto por ID", ex);
        }
    }

    /**
     * Pesquisa rápida por nome ou categoria do produto (RF007).
     */
    public List<Produto> buscarProdutos(String termo) {
        try {
            if (termo == null || termo.trim().isEmpty()) {
                return produtoDAO.listarTodos();
            }
            return produtoDAO.buscarPorTermo(termo);
        } catch (SQLException ex) {
            throw erroBanco("pesquisar produtos", ex);
        }
    }

    /**
     * Retorna produtos com quantidade inferior a 10 unidades (RF003 / RN01).
     */
    public List<Produto> listarProdutosEstoqueBaixo() {
        try {
            return produtoDAO.listarEstoqueBaixo(Produto.LIMITE_ESTOQUE_BAIXO);
        } catch (SQLException ex) {
            throw erroBanco("listar produtos com estoque baixo", ex);
        }
    }

    /**
     * Registra entrada de estoque e persiste o novo saldo no MySQL em transação (RF004 / RN02).
     */
    public Movimentacao registrarEntrada(int idProduto, int quantidade, Usuario usuario) {
        Produto produto = exigirProduto(idProduto);
        produto.adicionarEstoque(quantidade);
        Movimentacao mov = new Movimentacao(
                0,
                TipoMovimentacao.ENTRADA,
                quantidade,
                LocalDateTime.now(),
                produto,
                null,
                usuario
        );
        try {
            return movimentacaoDAO.registrarComAtualizacaoEstoque(mov, produto.getQuantidade());
        } catch (SQLException ex) {
            throw erroBanco("registrar entrada no estoque", ex);
        }
    }

    /**
     * Registra saída/venda com baixa automática validando saldo disponível no MySQL (RF004 / RN02 / RN03).
     */
    public Movimentacao registrarSaida(int idProduto, int quantidade, Cliente cliente, Usuario usuario) {
        Produto produto = exigirProduto(idProduto);
        produto.baixarEstoque(quantidade);
        Movimentacao mov = new Movimentacao(
                0,
                TipoMovimentacao.SAIDA,
                quantidade,
                LocalDateTime.now(),
                produto,
                cliente,
                usuario
        );
        try {
            return movimentacaoDAO.registrarComAtualizacaoEstoque(mov, produto.getQuantidade());
        } catch (SQLException ex) {
            throw erroBanco("registrar saída no estoque", ex);
        }
    }

    /**
     * Exclui produto validando perfil Gerente e gravando auditoria em log_remocoes (RF005 / RN05 / RN06).
     */
    public boolean excluirProduto(int idProduto, Usuario usuario) {
        if (usuario == null || !usuario.podeExcluirProdutos()) {
            throw new SecurityException("Apenas usuários com perfil Gerente podem excluir produtos.");
        }
        Produto produto = exigirProduto(idProduto);
        try {
            return produtoDAO.excluirComAuditoria(produto.getId(), produto.getNome(), usuario.getNome());
        } catch (SQLException ex) {
            throw erroBanco("excluir produto", ex);
        }
    }

    public double calcularValorTotalEstoque() {
        try {
            return produtoDAO.calcularValorTotalEstoque();
        } catch (SQLException ex) {
            throw erroBanco("calcular valor total em estoque", ex);
        }
    }

    public List<Produto> listarProdutos() {
        try {
            return produtoDAO.listarTodos();
        } catch (SQLException ex) {
            throw erroBanco("listar produtos", ex);
        }
    }

    public List<Fornecedor> listarFornecedores() {
        try {
            return fornecedorDAO.listarTodos();
        } catch (SQLException ex) {
            throw erroBanco("listar fornecedores", ex);
        }
    }

    public List<Cliente> listarClientes() {
        try {
            return clienteDAO.listarTodos();
        } catch (SQLException ex) {
            throw erroBanco("listar clientes", ex);
        }
    }

    public List<Movimentacao> listarMovimentacoes() {
        try {
            return movimentacaoDAO.listarTodas();
        } catch (SQLException ex) {
            throw erroBanco("listar movimentações", ex);
        }
    }

    public List<Usuario> listarUsuarios() {
        try {
            return usuarioDAO.listarTodos();
        } catch (SQLException ex) {
            throw erroBanco("listar usuários", ex);
        }
    }

    public List<LogExclusao> listarLogsExclusao() {
        try {
            return logExclusaoDAO.listarTodos();
        } catch (SQLException ex) {
            throw erroBanco("listar logs de exclusão", ex);
        }
    }

    private Produto exigirProduto(int idProduto) {
        Produto produto = buscarProdutoPorId(idProduto);
        if (produto == null) {
            throw new IllegalArgumentException("Produto não encontrado (ID: " + idProduto + ").");
        }
        return produto;
    }

    private RuntimeException erroBanco(String operacao, SQLException ex) {
        return new IllegalStateException("Erro ao " + operacao + " no banco MySQL: " + ex.getMessage(), ex);
    }
}
