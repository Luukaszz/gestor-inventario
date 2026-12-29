# Gestor de Inventário — Sistema de Gestão de Hardware

## Status do Projeto
**Em desenvolvimento**

## Tecnologias Aplicadas
- **Linguagem de Programação:** Java (Java SE / JDK)
- **Interface Gráfica Desktop:** Java Swing
- **IDE de Desenvolvimento:** Apache NetBeans
- **Banco de Dados:** MySQL 8.0 (`db_gestor_inventario`) e MySQL Workbench
- **Acesso a Dados:** JDBC (`mysql-connector-j-8.4.0.jar`)
- **Prototipagem de Telas (UX/UI):** Figma
- **Versionamento de Código:** Git e GitHub

## Time de Desenvolvedores
- **Lucas Rodrigues Martins**

## Objetivo do Software
O **Gestor de Inventário** é um sistema desktop criado para auxiliar lojas de informática e oficinas de manutenção de hardware no controle de peças, periféricos, fornecedores, clientes e movimentações de estoque. O software substitui controles manuais em papel ou planilhas isoladas por uma base centralizada em banco de dados MySQL, oferecendo alertas automáticos para itens com estoque baixo (menos de 10 unidades) e controle de acesso por perfil de usuário.

## Funcionalidades do Sistema (Requisitos)
- **RF001 – Cadastro de Produtos:** Cadastro, consulta, edição e exclusão de peças/produtos (nome, categoria, preço unitário, quantidade em estoque e fornecedor associado).
- **RF002 – Cadastro de Fornecedores e Clientes:** Manutenção dos dados de fornecedores e clientes (nome/razão social e telefone) com proteção de integridade referencial.
- **RF003 – Aviso de Estoque Baixo:** Destaque visual e textual (`[!] ESTOQUE BAIXO`) e filtro dedicado para todos os produtos com menos de 10 unidades em estoque.
- **RF004 – Controle de Movimentações e Baixa Automática:** Registro de entradas (compras/reposições) e saídas (vendas/serviços) com atualização automática do saldo no MySQL em transação, prévia de saldo e bloqueio de estoque negativo.
- **RF005 – Histórico de Movimentações e Auditoria de Exclusões:** Consulta filtrada por tipo de movimentação e gravação automática em log (`log_remocoes`) identificando qual produto foi excluído, por qual usuário e em qual data/hora.
- **RF006 – Autenticação e Controle por Perfil:** Acesso mediante login e senha com permissões diferenciadas para os cargos **Gerente**, **Atendente / Técnico** e **Almoxarife**.
- **RF007 – Pesquisa Rápida de Produtos:** Busca instantânea por nome ou categoria do produto e atalhos de teclado (`F1`–`F4`, `Ctrl+F`, `Esc`).

## Como Executar o Projeto
1. Execute o script `sql/db_gestor_inventario.sql` no **MySQL Workbench** para criar e popular o banco `db_gestor_inventario`.
2. Ajuste, se necessário, o usuário e a senha do MySQL em `src/br/com/gestorinventario/dao/ConexaoMySQL.java`.
3. Abra o projeto no **Apache NetBeans** e execute (`Run Project / F6`).
4. Usuários iniciais para teste (senha padrão `1234`):
   - **Gerente:** `admin`
   - **Atendente / Técnico:** `tecnico`
   - **Almoxarife:** `estoque`
