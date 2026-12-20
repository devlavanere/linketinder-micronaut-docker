-- =====================================================================
-- Linketinder (Arquitetura de Microsserviços - Micronaut)
-- Script consolidado de DDL e DML (PostgreSQL)
-- Autor: Michel Lavanere Sampaio
-- =====================================================================

-- 1. TABELAS PRINCIPAIS
CREATE TABLE IF NOT EXISTS candidatos (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    sobrenome VARCHAR(50) NOT NULL,
    data_nascimento DATE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    pais VARCHAR(50) NOT NULL,
    cep VARCHAR(20) NOT NULL,
    descricao TEXT,
    senha VARCHAR(255) NOT NULL CHECK (LENGTH(senha) >= 6)
);

CREATE TABLE IF NOT EXISTS empresas (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    cnpj VARCHAR(18) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    descricao TEXT,
    pais VARCHAR(50) NOT NULL,
    cep VARCHAR(20) NOT NULL,
    senha VARCHAR(255) NOT NULL CHECK (LENGTH(senha) >= 6)
);

CREATE TABLE IF NOT EXISTS recrutadores (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(50) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    cpf VARCHAR(14) UNIQUE NOT NULL,
    senha VARCHAR(255) NOT NULL CHECK (LENGTH(senha) >= 8),
    data_nascimento DATE NOT NULL,
    area_recrutamento VARCHAR(100),
    descricao TEXT,
    id_empresa INTEGER NOT NULL REFERENCES empresas(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS competencias (
    id SERIAL PRIMARY KEY,
    nome VARCHAR(50) UNIQUE NOT NULL
);

CREATE TABLE IF NOT EXISTS vagas (
    id SERIAL PRIMARY KEY,
    id_empresa INTEGER NOT NULL REFERENCES empresas(id) ON DELETE CASCADE,
    nome VARCHAR(100) NOT NULL,
    descricao TEXT NOT NULL,
    local VARCHAR(100) NOT NULL
);

-- 2. TABELAS ASSOCIATIVAS (N:N)
CREATE TABLE IF NOT EXISTS candidato_competencia (
    id_candidato INTEGER NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_competencia INTEGER NOT NULL REFERENCES competencias(id) ON DELETE CASCADE,
    nivel VARCHAR(20) NOT NULL DEFAULT 'BASICO'
        CHECK (nivel IN ('BASICO', 'MEDIO', 'AVANCADO')),
    PRIMARY KEY (id_candidato, id_competencia)
);

CREATE TABLE IF NOT EXISTS vaga_competencia (
    id_vaga INTEGER NOT NULL REFERENCES vagas(id) ON DELETE CASCADE,
    id_competencia INTEGER NOT NULL REFERENCES competencias(id) ON DELETE CASCADE,
    PRIMARY KEY (id_vaga, id_competencia)
);

-- 3. TABELAS DE CURTIDAS E MATCHES
CREATE TABLE IF NOT EXISTS curtidas_candidatos (
    id_candidato INTEGER NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_vaga INTEGER NOT NULL REFERENCES vagas(id) ON DELETE CASCADE,
    PRIMARY KEY (id_candidato, id_vaga)
);

CREATE TABLE IF NOT EXISTS curtidas_empresas (
    id_empresa INTEGER NOT NULL REFERENCES empresas(id) ON DELETE CASCADE,
    id_candidato INTEGER NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_recrutador INTEGER REFERENCES recrutadores(id) ON DELETE SET NULL,
    PRIMARY KEY (id_empresa, id_candidato)
);

CREATE TABLE IF NOT EXISTS matches (
    id SERIAL PRIMARY KEY,
    id_candidato INTEGER NOT NULL REFERENCES candidatos(id) ON DELETE CASCADE,
    id_vaga INTEGER NOT NULL REFERENCES vagas(id) ON DELETE CASCADE,
    UNIQUE (id_candidato, id_vaga)
);

-- 4. DADOS MOCKADOS (DML)
INSERT INTO competencias (nome) VALUES
('Python'), ('Java'), ('Groovy'), ('Angular'), ('Vue.js'), ('TypeScript'), ('Micronaut')
ON CONFLICT (nome) DO NOTHING;

INSERT INTO candidatos (nome, sobrenome, data_nascimento, email, cpf, pais, cep, descricao, senha) VALUES
('Sandubinha', 'Silva', '1995-05-10', 'sandubinha@email.com', '11111111111', 'Brasil', '58000000', 'Desenvolvedor backend em busca de desafios.', 'senha123'),
('Maria', 'Souza', '1998-08-22', 'maria@email.com', '22222222222', 'Brasil', '58000001', 'Especialista em frontend apaixonada por design.', 'senha123'),
('Carlos', 'Ferreira', '1990-12-05', 'carlos@email.com', '33333333333', 'Portugal', '4000000', 'Arquiteto de software com 10 anos de experiência.', 'senha123'),
('Ana', 'Beatriz', '2001-03-15', 'ana@email.com', '44444444444', 'Brasil', '58000002', 'Dev fullstack aprendendo Groovy.', 'senha123'),
('João', 'Pedro', '1997-11-30', 'joao@email.com', '55555555555', 'Brasil', '58000003', 'Engenheiro de dados louco por Python.', 'senha123')
ON CONFLICT (email) DO NOTHING;

INSERT INTO empresas (nome, cnpj, email, descricao, pais, cep, senha) VALUES
('Pastelsoft', '11111111000111', 'recrutamento@pastelsoft.com', 'Especializada em ERPs para restaurantes.', 'Brasil', '01000000', 'senha123'),
('ZGHero Tech', '22222222000222', 'vagas@zghero.com', 'Empresa de inovação tecnológica.', 'Brasil', '02000000', 'senha123'),
('Tech Brasil', '33333333000333', 'rh@techbr.com', 'Consultoria de TI.', 'Brasil', '03000000', 'senha123'),
('DevParaiba', '44444444000444', 'contato@devpb.com', 'Fábrica de software nordestina.', 'Brasil', '58000000', 'senha123'),
('Global Systems', '55555555000555', 'hr@globalsystems.com', 'Multinacional de desenvolvimento.', 'Estados Unidos', '10001', 'senha123')
ON CONFLICT (email) DO NOTHING;

INSERT INTO recrutadores (nome, email, cpf, senha, data_nascimento, area_recrutamento, descricao, id_empresa) VALUES
('Ana Recruta', 'ana.recruta@mock.com', '99999999999', 'Senha@1234', '1990-06-15', 'TI', 'Especialista em recrutamento de desenvolvedores backend.', 1),
('Pedro Talent', 'pedro.talent@mock.com', '88888888888', 'Senha@1234', '1985-03-20', 'TI', 'Focado em talentos frontend e fullstack.', 2)
ON CONFLICT (email) DO NOTHING;

INSERT INTO vagas (id_empresa, nome, descricao, local) VALUES
(1, 'Desenvolvedor Backend Pleno', 'Atuar com Micronaut e Java.', 'São Paulo, SP'),
(1, 'Desenvolvedor Frontend Júnior', 'Criar telas com TypeScript e Angular.', 'Remoto'),
(2, 'Engenheiro de Software', 'Atuar com Groovy e Micronaut no backend.', 'João Pessoa, PB'),
(3, 'Cientista de Dados', 'Criar modelos em Python.', 'Rio de Janeiro, RJ'),
(4, 'Dev Fullstack', 'Vaga para Vue.js e Java.', 'Remoto');

INSERT INTO candidato_competencia (id_candidato, id_competencia, nivel) VALUES
(1, 2, 'AVANCADO'), (1, 3, 'MEDIO'), (1, 7, 'BASICO'),
(2, 4, 'AVANCADO'), (2, 5, 'MEDIO'), (2, 6, 'AVANCADO'),
(3, 1, 'MEDIO'), (3, 2, 'AVANCADO'), (3, 3, 'AVANCADO'),
(4, 3, 'BASICO'), (4, 6, 'MEDIO'),
(5, 1, 'AVANCADO')
ON CONFLICT (id_candidato, id_competencia) DO NOTHING;

INSERT INTO vaga_competencia (id_vaga, id_competencia) VALUES
(1, 2), (1, 7),
(2, 4), (2, 6),
(3, 3), (3, 7),
(4, 1),
(5, 2), (5, 5)
ON CONFLICT (id_vaga, id_competencia) DO NOTHING;

-- Curtidas e Match inicial (Sandubinha <-> Pastelsoft Vaga 1)
INSERT INTO curtidas_candidatos (id_candidato, id_vaga) VALUES
(1, 1), (2, 2)
ON CONFLICT DO NOTHING;

INSERT INTO curtidas_empresas (id_empresa, id_candidato, id_recrutador) VALUES
(1, 1, NULL),
(2, 2, NULL),
(1, 3, 1),
(2, 1, 2)
ON CONFLICT DO NOTHING;

INSERT INTO matches (id_candidato, id_vaga)
SELECT cc.id_candidato, cc.id_vaga
FROM curtidas_candidatos cc
JOIN vagas v ON cc.id_vaga = v.id
JOIN curtidas_empresas ce ON ce.id_empresa = v.id_empresa AND ce.id_candidato = cc.id_candidato
ON CONFLICT (id_candidato, id_vaga) DO NOTHING;

