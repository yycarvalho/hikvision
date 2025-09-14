-- Inserção de dados iniciais

-- Inserir usuário administrador padrão
INSERT INTO usuarios (username, senha, email, nome, role, ativo, criado_por) 
VALUES ('admin', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVEFDi', 'admin@controleacesso.com', 'Administrador do Sistema', 'SUPER_ADMIN', true, 'system');

-- Inserir alguns tipos de equipamentos de exemplo
INSERT INTO equipamentos (nome, ip, porta, tipo, usuario, senha, localizacao, descricao, ativo, criado_por) 
VALUES 
    ('Leitor Principal - Portaria', '192.168.1.100', 80, 'LEITOR_FACIAL', 'admin', 'admin123', 'Portaria Principal', 'Leitor facial principal da portaria', true, 'admin'),
    ('Leitor Garagem', '192.168.1.101', 80, 'LEITOR_FACIAL', 'admin', 'admin123', 'Garagem - Entrada', 'Leitor facial da garagem', true, 'admin'),
    ('Controlador Acesso - Bloco A', '192.168.1.102', 80, 'CONTROLADOR_ACESSO', 'admin', 'admin123', 'Bloco A - Portão', 'Controlador de acesso do Bloco A', true, 'admin');

-- Inserir algumas pessoas de exemplo
INSERT INTO pessoas (nome, cpf, telefone, email, tipo_pessoa, ativo, criado_por) 
VALUES 
    ('João Silva', '12345678901', '11999999999', 'joao.silva@email.com', 'MORADOR', true, 'admin'),
    ('Maria Santos', '12345678902', '11999999998', 'maria.santos@email.com', 'MORADOR', true, 'admin'),
    ('Pedro Oliveira', '12345678903', '11999999997', 'pedro.oliveira@email.com', 'FUNCIONARIO', true, 'admin'),
    ('Ana Costa', '12345678904', '11999999996', 'ana.costa@email.com', 'VISITANTE', true, 'admin');

-- Inserir veículos de exemplo
INSERT INTO veiculos (placa, modelo, cor, ano, pessoa_id, criado_em) 
SELECT 'ABC1234', 'Honda Civic', 'Prata', 2020, id, CURRENT_TIMESTAMP 
FROM pessoas WHERE nome = 'João Silva';

INSERT INTO veiculos (placa, modelo, cor, ano, pessoa_id, criado_em) 
SELECT 'XYZ9876', 'Toyota Corolla', 'Branco', 2019, id, CURRENT_TIMESTAMP 
FROM pessoas WHERE nome = 'Maria Santos';

-- Inserir tags de exemplo
INSERT INTO tags (codigo, tipo, descricao, pessoa_id, criado_em) 
SELECT 'RFID001', 'RFID', 'Tag RFID Principal', id, CURRENT_TIMESTAMP 
FROM pessoas WHERE nome = 'João Silva';

INSERT INTO tags (codigo, tipo, descricao, pessoa_id, criado_em) 
SELECT 'RFID002', 'RFID', 'Tag RFID Principal', id, CURRENT_TIMESTAMP 
FROM pessoas WHERE nome = 'Maria Santos';

-- Inserir regras de acesso de exemplo
INSERT INTO regras_acesso (pessoa_id, equipamento_id, dias_semana, hora_inicio, hora_fim, permitir_entrada, permitir_saida, permitir_biometria, permitir_rfid, criado_por) 
SELECT 
    p.id, 
    e.id, 
    '1234567', 
    '00:00:00', 
    '23:59:59', 
    true, 
    true, 
    true, 
    true, 
    'admin'
FROM pessoas p, equipamentos e 
WHERE p.tipo_pessoa = 'MORADOR' AND e.tipo = 'LEITOR_FACIAL';

-- Inserir alguns eventos de exemplo
INSERT INTO eventos_acesso (pessoa_id, equipamento_id, tipo_evento, data_evento, sucesso, metodo_acesso, score_biometria, processado) 
SELECT 
    p.id, 
    e.id, 
    'ENTRADA', 
    CURRENT_TIMESTAMP - INTERVAL '1 hour', 
    true, 
    'BIOMETRIA', 
    0.95, 
    true
FROM pessoas p, equipamentos e 
WHERE p.nome = 'João Silva' AND e.nome = 'Leitor Principal - Portaria';

INSERT INTO eventos_acesso (pessoa_id, equipamento_id, tipo_evento, data_evento, sucesso, metodo_acesso, score_biometria, processado) 
SELECT 
    p.id, 
    e.id, 
    'ENTRADA', 
    CURRENT_TIMESTAMP - INTERVAL '30 minutes', 
    true, 
    'RFID', 
    NULL, 
    true
FROM pessoas p, equipamentos e 
WHERE p.nome = 'Maria Santos' AND e.nome = 'Leitor Garagem';