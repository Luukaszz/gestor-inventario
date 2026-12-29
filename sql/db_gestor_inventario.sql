-- ============================================================================
-- PROJETO INTEGRADOR II - ETAPA 4
-- Banco de Dados: db_gestor_inventario
-- Sistema: Gestor de Inventário - Sistema de Gestão de Hardware
-- Responsável: Lucas Rodrigues Martins
-- ============================================================================

DROP DATABASE IF EXISTS db_gestor_inventario;
CREATE DATABASE db_gestor_inventario
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;
USE db_gestor_inventario;

-- 1. TABELA DE USUÁRIOS (RF006 / RNF004)
CREATE TABLE usuarios (
    id_usuario INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    login VARCHAR(50) NOT NULL UNIQUE,
    senha VARCHAR(100) NOT NULL,
    perfil VARCHAR(30) NOT NULL
);

-- 2. TABELA DE FORNECEDORES (RF002)
CREATE TABLE fornecedores (
    id_fornecedor INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20)
);

-- 3. TABELA DE CLIENTES (RF002)
CREATE TABLE clientes (
    id_cliente INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    telefone VARCHAR(20)
);

-- 4. TABELA DE PRODUTOS (RF001 / RF003)
CREATE TABLE produtos (
    id_produto INT PRIMARY KEY AUTO_INCREMENT,
    nome VARCHAR(100) NOT NULL,
    categoria VARCHAR(50) NOT NULL,
    preco DECIMAL(10,2) NOT NULL,
    quantidade INT NOT NULL DEFAULT 0,
    id_fornecedor INT NULL,
    CONSTRAINT fk_produtos_fornecedor
        FOREIGN KEY (id_fornecedor) REFERENCES fornecedores(id_fornecedor)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
);

-- 5. TABELA DE MOVIMENTAÇÕES (RF004)
CREATE TABLE movimentacoes (
    id_movimentacao INT PRIMARY KEY AUTO_INCREMENT,
    tipo VARCHAR(20) NOT NULL,
    quantidade INT NOT NULL,
    data_mov DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    id_produto INT NOT NULL,
    id_cliente INT NULL,
    id_usuario INT NULL,
    CONSTRAINT fk_movimentacoes_produto
        FOREIGN KEY (id_produto) REFERENCES produtos(id_produto)
        ON DELETE CASCADE
        ON UPDATE CASCADE,
    CONSTRAINT fk_movimentacoes_cliente
        FOREIGN KEY (id_cliente) REFERENCES clientes(id_cliente)
        ON DELETE SET NULL
        ON UPDATE CASCADE,
    CONSTRAINT fk_movimentacoes_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);

-- 6. TABELA DE LOG DE EXCLUSÕES / AUDITORIA (RF005 / RN05)
CREATE TABLE log_remocoes (
    id_log INT PRIMARY KEY AUTO_INCREMENT,
    id_produto_removido INT NOT NULL,
    nome_produto VARCHAR(100) NOT NULL,
    usuario_responsavel VARCHAR(100) NOT NULL,
    data_remocao DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- DADOS INICIAIS PARA TESTE
-- ============================================================================

INSERT INTO usuarios (nome, login, senha, perfil) VALUES
('Lucas Martins', 'admin', '1234', 'GERENTE'),
('Ana Técnica', 'tecnico', '1234', 'ATENDENTE_TECNICO'),
('João Almoxarife', 'estoque', '1234', 'ALMOXARIFE');

INSERT INTO fornecedores (nome, telefone) VALUES
('Tech Distribuidora', '(11) 9999-0001'),
('Logística Express', '(21) 8888-0002'),
('Mundo Digital', '(31) 7777-0003'),
('Peças & Cia', '(41) 6666-0004'),
('Fábrica de Hardware', '(51) 5555-0005');

INSERT INTO clientes (nome, telefone) VALUES
('Carlos Silva', '(31) 98888-1111'),
('Beatriz Souza', '(31) 97777-2222'),
('Ricardo Melo', '(31) 96666-3333'),
('Fernanda Lima', '(31) 95555-4444'),
('Roberto Junior', '(31) 94444-5555');

INSERT INTO produtos (nome, categoria, preco, quantidade, id_fornecedor) VALUES
('Mouse Gamer', 'Periféricos', 135.00, 20, 1),
('Teclado Mecânico', 'Periféricos', 350.00, 8, 1),
('Monitor 27', 'Monitores', 1200.00, 5, 2),
('SSD 1TB', 'Armazenamento', 450.00, 15, 3),
('Fonte 600W', 'Hardware', 380.00, 10, 4);

INSERT INTO movimentacoes (tipo, quantidade, id_produto, id_cliente, id_usuario) VALUES
('SAIDA', 1, 1, 1, 2),
('ENTRADA', 10, 2, NULL, 3),
('REMOCAO', 2, 3, NULL, 1),
('SAIDA', 1, 4, 2, 2);
