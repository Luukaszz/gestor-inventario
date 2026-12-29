package br.com.gestorinventario;

import br.com.gestorinventario.dao.ConexaoMySQL;
import br.com.gestorinventario.model.Cliente;
import br.com.gestorinventario.model.Fornecedor;
import br.com.gestorinventario.model.Movimentacao;
import br.com.gestorinventario.model.Produto;
import br.com.gestorinventario.model.Usuario;
import br.com.gestorinventario.service.InventarioService;
import br.com.gestorinventario.view.PainelHistorico;

import java.util.List;

/**
 * Testes de integração de ponta a ponta contra o banco de dados MySQL (db_gestor_inventario).
 */
public class InventarioServiceTest {

    public static void main(String[] args) throws Exception {
        ConexaoMySQL.testarConexao();
        InventarioService service = new InventarioService();

        // RF006: Autenticação no MySQL e perfis
        Usuario gerente = service.autenticar("admin", "1234");
        Usuario tecnico = service.autenticar("tecnico", "1234");
        assertTrue(gerente != null && gerente.podeExcluirProdutos(), "Gerente deve autenticar no MySQL e poder excluir");
        assertTrue(tecnico != null && !tecnico.podeExcluirProdutos(), "Técnico não pode excluir produtos");
        assertTrue(service.autenticar("admin", "errada") == null, "Senha inválida deve falhar");

        // RF001 e RF002: Inserção e atualização de produto no MySQL
        Fornecedor fornecedor = service.listarFornecedores().get(0);
        Produto novo = service.cadastrarProduto("Placa de Vídeo RTX", "Hardware", 2499.90, 12, fornecedor);
        assertTrue(novo.getId() > 0, "Produto inserido no MySQL deve receber AUTO_INCREMENT ID");
        assertTrue(!novo.isEstoqueBaixo(), "Produto com 12 unidades não está em estoque baixo");

        service.atualizarProduto(novo.getId(), "Placa de Vídeo RTX 4060", "Hardware", 2399.90, 12, fornecedor);
        Produto recarregado = service.buscarProdutoPorId(novo.getId());
        assertTrue(recarregado != null && "Placa de Vídeo RTX 4060".equals(recarregado.getNome()),
                "Produto atualizado deve persistir no MySQL");

        // RF004 e RN02: Baixa automática em transação SQL e alerta (< 10)
        Cliente cliente = service.listarClientes().get(0);
        Movimentacao movSaida = service.registrarSaida(novo.getId(), 5, cliente, tecnico);
        assertTrue(movSaida.getId() > 0, "Movimentação de saída deve ser inserida no MySQL");

        Produto aposSaida = service.buscarProdutoPorId(novo.getId());
        assertTrue(aposSaida.getQuantidade() == 7, "Saldo no MySQL deve cair automaticamente de 12 para 7");
        assertTrue(aposSaida.isEstoqueBaixo(), "Saldo 7 deve marcar estoque baixo (< 10)");

        List<Produto> alertas = service.listarProdutosEstoqueBaixo();
        assertTrue(alertas.stream().anyMatch(p -> p.getId() == novo.getId()),
                "Produto recém-reduzido deve aparecer na consulta SQL de estoque baixo");

        // RN03: Bloqueio de estoque negativo
        boolean bloqueouNegativo = false;
        try {
            service.registrarSaida(novo.getId(), 100, cliente, tecnico);
        } catch (IllegalStateException ex) {
            bloqueouNegativo = true;
        }
        assertTrue(bloqueouNegativo, "Saída acima do estoque deve ser bloqueada");

        // RF004: Entrada de estoque em transação SQL
        Movimentacao movEntrada = service.registrarEntrada(novo.getId(), 5, gerente);
        assertTrue(movEntrada.getId() > 0, "Movimentação de entrada deve ser inserida no MySQL");
        assertTrue(service.buscarProdutoPorId(novo.getId()).getQuantidade() == 12,
                "Entrada de 5 deve restaurar saldo para 12 no MySQL");

        // RF007: Busca rápida no MySQL e cálculo de valor total
        List<Produto> busca = service.buscarProdutos("RTX");
        assertTrue(busca.size() == 1 && busca.get(0).getNome().contains("RTX"), "Busca SQL deve encontrar produto");
        assertTrue(service.calcularValorTotalEstoque() > 0, "Valor total em estoque no MySQL deve ser positivo");

        // RF002: CRUD de Fornecedores e Clientes no MySQL + bloqueio de FK
        boolean bloqueouFornecedorVinculado = false;
        try {
            service.removerFornecedor(fornecedor.getId());
        } catch (IllegalStateException ex) {
            bloqueouFornecedorVinculado = true;
        }
        assertTrue(bloqueouFornecedorVinculado, "Não deve remover fornecedor vinculado a produtos");

        Fornecedor fTemp = service.cadastrarFornecedor("Fornecedor Teste", "(31) 90000-1111");
        service.atualizarFornecedor(fTemp.getId(), "Fornecedor Atualizado", "(31) 90000-2222");
        assertTrue(service.removerFornecedor(fTemp.getId()), "Fornecedor sem vínculo deve ser removido no MySQL");

        Cliente cTemp = service.cadastrarCliente("Cliente Teste", "(31) 91111-2222");
        service.atualizarCliente(cTemp.getId(), "Cliente Atualizado", "(31) 91111-3333");
        assertTrue(service.removerCliente(cTemp.getId()), "Cliente deve ser removido no MySQL");

        // RF005 e RN05/RN06: Restrição de exclusão e auditoria em log_remocoes no MySQL
        boolean bloqueouTecnico = false;
        try {
            service.excluirProduto(novo.getId(), tecnico);
        } catch (SecurityException ex) {
            bloqueouTecnico = true;
        }
        assertTrue(bloqueouTecnico, "Técnico não deve conseguir excluir produto");

        int logsAntes = service.listarLogsExclusao().size();
        boolean excluiu = service.excluirProduto(novo.getId(), gerente);
        assertTrue(excluiu, "Gerente deve conseguir excluir produto no MySQL");
        assertTrue(service.listarLogsExclusao().size() == logsAntes + 1, "Exclusão deve gravar registro em log_remocoes");
        assertTrue(service.buscarProdutoPorId(novo.getId()) == null, "Produto excluído não deve existir no MySQL");

        // Smoke check de painel conectado ao MySQL
        PainelHistorico painelHistorico = new PainelHistorico(service);
        painelHistorico.atualizarDados();

        System.out.println("Todos os 19 testes de integracao com MySQL passaram com sucesso!");
    }

    private static void assertTrue(boolean condicao, String mensagem) {
        if (!condicao) {
            throw new AssertionError("Falha na verificação: " + mensagem);
        }
    }
}
