-- Criação das tabelas iniciais do sistema de controle de acesso

-- Tabela de usuários do sistema
CREATE TABLE usuarios (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    username VARCHAR(100) NOT NULL UNIQUE,
    senha VARCHAR(255) NOT NULL,
    email VARCHAR(255) UNIQUE,
    nome VARCHAR(255) NOT NULL,
    role VARCHAR(50) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT true,
    mfa_habilitado BOOLEAN NOT NULL DEFAULT false,
    mfa_secret VARCHAR(255),
    ultimo_login TIMESTAMP,
    tentativas_login_falhadas INTEGER DEFAULT 0,
    conta_bloqueada_ate TIMESTAMP,
    senha_alterada_em TIMESTAMP,
    token_reset_senha VARCHAR(255),
    token_reset_expira_em TIMESTAMP,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255),
    atualizado_por VARCHAR(255),
    pessoa_id UUID
);

-- Tabela de pessoas
CREATE TABLE pessoas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(255) NOT NULL,
    cpf VARCHAR(11) UNIQUE,
    telefone VARCHAR(11),
    email VARCHAR(255),
    tipo_pessoa VARCHAR(50) NOT NULL,
    ativo BOOLEAN NOT NULL DEFAULT true,
    foto_url VARCHAR(500),
    template_facial_hash VARCHAR(64),
    qualidade_template DECIMAL(3,2),
    data_nascimento TIMESTAMP,
    observacoes VARCHAR(1000),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255),
    atualizado_por VARCHAR(255)
);

-- Tabela de veículos
CREATE TABLE veiculos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    placa VARCHAR(7) NOT NULL,
    modelo VARCHAR(100),
    cor VARCHAR(50),
    ano INTEGER,
    observacoes VARCHAR(500),
    ativo BOOLEAN NOT NULL DEFAULT true,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    pessoa_id UUID NOT NULL REFERENCES pessoas(id) ON DELETE CASCADE
);

-- Tabela de tags (RFID, NFC, etc.)
CREATE TABLE tags (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    codigo VARCHAR(50) NOT NULL UNIQUE,
    tipo VARCHAR(20) NOT NULL,
    descricao VARCHAR(255),
    ativo BOOLEAN NOT NULL DEFAULT true,
    data_expiracao TIMESTAMP,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    pessoa_id UUID NOT NULL REFERENCES pessoas(id) ON DELETE CASCADE
);

-- Tabela de equipamentos
CREATE TABLE equipamentos (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(255) NOT NULL,
    ip VARCHAR(15) NOT NULL,
    porta INTEGER DEFAULT 80,
    tipo VARCHAR(50) NOT NULL,
    usuario VARCHAR(100),
    senha VARCHAR(255),
    localizacao VARCHAR(500),
    descricao VARCHAR(1000),
    timeout INTEGER DEFAULT 30000,
    ativo BOOLEAN NOT NULL DEFAULT true,
    online BOOLEAN NOT NULL DEFAULT false,
    ultima_comunicacao TIMESTAMP,
    versao_firmware VARCHAR(50),
    serial_number VARCHAR(100),
    modelo VARCHAR(100),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255),
    atualizado_por VARCHAR(255)
);

-- Tabela de regras de acesso
CREATE TABLE regras_acesso (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pessoa_id UUID NOT NULL REFERENCES pessoas(id) ON DELETE CASCADE,
    equipamento_id UUID NOT NULL REFERENCES equipamentos(id) ON DELETE CASCADE,
    dias_semana VARCHAR(7),
    hora_inicio TIME,
    hora_fim TIME,
    data_inicio TIMESTAMP,
    data_fim TIMESTAMP,
    permitir_entrada BOOLEAN NOT NULL DEFAULT true,
    permitir_saida BOOLEAN NOT NULL DEFAULT true,
    permitir_biometria BOOLEAN NOT NULL DEFAULT true,
    permitir_rfid BOOLEAN NOT NULL DEFAULT true,
    permitir_senha BOOLEAN NOT NULL DEFAULT false,
    ativo BOOLEAN NOT NULL DEFAULT true,
    observacoes VARCHAR(1000),
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255),
    atualizado_por VARCHAR(255)
);

-- Tabela de exceções às regras
CREATE TABLE excecoes_regra (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    regra_acesso_id UUID NOT NULL REFERENCES regras_acesso(id) ON DELETE CASCADE,
    data_excecao TIMESTAMP NOT NULL,
    hora_inicio TIMESTAMP,
    hora_fim TIMESTAMP,
    motivo VARCHAR(500),
    permitir_acesso BOOLEAN NOT NULL DEFAULT false,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    criado_por VARCHAR(255)
);

-- Tabela de eventos de acesso
CREATE TABLE eventos_acesso (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    pessoa_id UUID REFERENCES pessoas(id) ON DELETE SET NULL,
    equipamento_id UUID REFERENCES equipamentos(id) ON DELETE SET NULL,
    tipo_evento VARCHAR(50) NOT NULL,
    data_evento TIMESTAMP NOT NULL,
    sucesso BOOLEAN NOT NULL,
    metodo_acesso VARCHAR(50),
    codigo_tag VARCHAR(50),
    score_biometria DECIMAL(5,4),
    tempo_resposta_ms BIGINT,
    ip_origem VARCHAR(45),
    user_agent VARCHAR(500),
    detalhes VARCHAR(2000),
    imagem_url VARCHAR(500),
    processado BOOLEAN NOT NULL DEFAULT false,
    criado_em TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Índices para performance
CREATE INDEX idx_usuario_username ON usuarios(username);
CREATE INDEX idx_usuario_email ON usuarios(email);
CREATE INDEX idx_usuario_ativo ON usuarios(ativo);

CREATE INDEX idx_pessoa_cpf ON pessoas(cpf);
CREATE INDEX idx_pessoa_email ON pessoas(email);
CREATE INDEX idx_pessoa_tipo ON pessoas(tipo_pessoa);

CREATE INDEX idx_veiculo_placa ON veiculos(placa);
CREATE INDEX idx_veiculo_pessoa ON veiculos(pessoa_id);

CREATE INDEX idx_tag_codigo ON tags(codigo);
CREATE INDEX idx_tag_pessoa ON tags(pessoa_id);

CREATE INDEX idx_equipamento_ip ON equipamentos(ip);
CREATE INDEX idx_equipamento_tipo ON equipamentos(tipo);
CREATE INDEX idx_equipamento_ativo ON equipamentos(ativo);

CREATE INDEX idx_regra_pessoa ON regras_acesso(pessoa_id);
CREATE INDEX idx_regra_equipamento ON regras_acesso(equipamento_id);
CREATE INDEX idx_regra_ativo ON regras_acesso(ativo);

CREATE INDEX idx_excecao_regra ON excecoes_regra(regra_acesso_id);
CREATE INDEX idx_excecao_data ON excecoes_regra(data_excecao);

CREATE INDEX idx_evento_pessoa ON eventos_acesso(pessoa_id);
CREATE INDEX idx_evento_equipamento ON eventos_acesso(equipamento_id);
CREATE INDEX idx_evento_tipo ON eventos_acesso(tipo_evento);
CREATE INDEX idx_evento_data ON eventos_acesso(data_evento);
CREATE INDEX idx_evento_sucesso ON eventos_acesso(sucesso);

-- Adicionar foreign key para pessoa_id em usuarios
ALTER TABLE usuarios ADD CONSTRAINT fk_usuario_pessoa FOREIGN KEY (pessoa_id) REFERENCES pessoas(id) ON DELETE SET NULL;