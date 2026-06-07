
-- Tabelas do banco de dados -- 11
/*
    usuario (id, nome, apelido, data_nascimento, genero, status)
    grupo (id, nome, descricao, status)
    acao (id, descricao, imagem)
    usuario_grupo (id_usuario, id_grupo, data_entrada, status)
    publicacao (id, id_usuario, texto, data_publicacao, status)
    acao_publicacao (id_usuario, id_publicacao, id_acao, data_acao)
    contato (id, id_usuario, tipo)
    comentario_publicacao (id_publicacao, id_usuario, texto, data_comentario)
    mensagem (id, id_usuario_origem, id_usuario_destino, texto, data_mensagem, status)
    acao_mensagem (id_acao, id_mensagem, data_acao)
    convite (id, id_usuario, id_usuario_convidado, texto, tipo, data_convite)
*/

--
-- // ORACLE DATABASE //
--

-- ========================================================================
-- BLOCOS DE RESET (DROP SE EXISTIR)
-- ========================================================================

-- 1. Tabelas com chaves estrangeiras dependentes (Filhas)
BEGIN EXECUTE IMMEDIATE 'DROP TABLE acao_mensagem'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE acao_publicacao'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE comentario_publicacao'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE usuario_grupo'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE publicacao'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE contato'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE mensagem'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE convite'; EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- 2. Tabelas independentes (Mães)
BEGIN EXECUTE IMMEDIATE 'DROP TABLE usuario'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE grupo'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP TABLE acao'; EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- 3. Funções e Sequences
BEGIN EXECUTE IMMEDIATE 'DROP FUNCTION gerar_id'; EXCEPTION WHEN OTHERS THEN NULL; END;
/
BEGIN EXECUTE IMMEDIATE 'DROP SEQUENCE seq_global_id'; EXCEPTION WHEN OTHERS THEN NULL; END;
/

-- ========================================================================
-- CRIAÇÃO DAS TABELAS
-- ========================================================================

create table usuario(
	id varchar2(20) not null,
	nome varchar2(255) not null,
	apelido varchar2(255) not null,
	data_nascimento date not null,
	genero varchar2(50) not null,
	status char(1) not null check (status in ('A', 'I')),

	constraint PK_USUARIO primary key (id)
);

create table grupo(
	id varchar2(20) not null,
	nome varchar2(255) not null,
	descricao varchar2(255) not null,
	status char(1) not null check (status in ('A', 'I')),

	constraint PK_GRUPO primary key (id)
);

create table acao(
	id varchar2(20) not null,
	descricao varchar2(255) not null,
	imagem blob not null,

	constraint PK_ACAO primary key (id)
);

create table usuario_grupo(
	id varchar2(20) not null,
	id_usuario varchar2(20) not null,
	id_grupo varchar2(20) not null,
	data_entrada timestamp(6) default current_timestamp not null,
	status char(1) not null check (status in ('A', 'I')),

	constraint PK_USUARIO_GRUPO primary key (id),
	constraint FK_USUARIO foreign key (id_usuario) references usuario(id),
	constraint FK_GRUPO foreign key (id_grupo) references grupo(id)
);

create table publicacao(
	id varchar2(20) not null,
	id_usuario varchar2(20) not null,
	texto varchar2(255) not null,
	data_publicacao timestamp(6) default current_timestamp not null,
	status char(1) not null check (status in ('A', 'I')),

	constraint PK_PUBLICACAO primary key (id),
	constraint FK_USUARIO_PUBLICACAO foreign key (id_usuario) references usuario(id)
);

create table acao_publicacao(
	id varchar2(20) not null,
	id_usuario varchar2(20) not null,
	id_publicacao varchar2(20) not null,
	id_acao varchar2(20) not null,
	data_acao timestamp(6) default current_timestamp not null,

	constraint PK_ACAO_PUBLICACAO primary key (id),
	constraint FK_USUARIO_ACAO_PUBLICACAO foreign key (id_usuario) references usuario(id),
	constraint FK_PUBLICACAO_ACAO_PUBLICACAO foreign key (id_publicacao) references publicacao(id),
	constraint FK_ACAO_ACAO_PUBLICACAO foreign key (id_acao) references acao(id)
);

create table contato(
	id varchar2(20) not null,
	id_usuario varchar2(20) not null,
	tipo varchar2(50) not null,

	constraint PK_CONTATO primary key (id),
	constraint FK_USUARIO_CONTATO foreign key (id_usuario) references usuario(id)
);

create table comentario_publicacao(
	id varchar2(20) not null,
	id_publicacao varchar2(20) not null,
	id_usuario varchar2(20) not null,
	texto varchar2(255) not null,
	data_comentario timestamp(6) default current_timestamp not null,

	constraint PK_COMENTARIO_PUBLICACAO primary key (id),
	constraint FK_PUBLICACAO_COMENTARIO foreign key (id_publicacao) references publicacao(id),
	constraint FK_USUARIO_COMENTARIO foreign key (id_usuario) references usuario(id)
);

create table mensagem(
	id varchar2(20) not null,
	id_usuario_origem varchar2(20) not null,
	id_usuario_destino varchar2(20) not null,
	texto varchar2(4000 char) not null,
	data_mensagem timestamp(6) default current_timestamp not null,
	status char(1) not null check (status in ('A', 'I')),

	constraint PK_MENSAGEM primary key (id),
	constraint FK_USUARIO_ORIGEM foreign key (id_usuario_origem) references usuario(id),
	constraint FK_USUARIO_DESTINO foreign key (id_usuario_destino) references usuario(id)
);

create table acao_mensagem(
	id varchar2(20) not null,
	id_acao varchar2(20) not null,
	id_mensagem varchar2(20) not null,
	data_acao timestamp(6) default current_timestamp not null,

	constraint PK_ACAO_MENSAGEM primary key (id),
	constraint FK_ACAO_ACAO_MENSAGEM foreign key (id_acao) references acao(id),
	constraint FK_MENSAGEM_ACAO_MENSAGEM foreign key (id_mensagem) references mensagem(id)
);

create table convite(
	id varchar2(20) not null,
	id_usuario varchar2(20) not null,
	id_usuario_convidado varchar2(20) not null,
    id_grupo varchar2(20) not null,
    texto varchar2(255) not null,
	tipo varchar2(50) not null,
	data_convite timestamp(6) default current_timestamp not null,

	constraint PK_CONVITE primary key (id),
	constraint FK_USUARIO_CONVITE foreign key (id_usuario) references usuario(id),
	constraint FK_USUARIO_CONVIDADO foreign key (id_usuario_convidado) references usuario(id),
    constraint FK_CONVITE_GRUPO foreign key (id_grupo) references grupo(id)
);



-- ========================================================================
-- SEQUENCE E FUNCTION
-- ========================================================================

CREATE SEQUENCE seq_global_id
START WITH 1
INCREMENT BY 1
CACHE 1000;

CREATE OR REPLACE FUNCTION gerar_id (
    p_prefixo IN VARCHAR2,
    p_tamanho IN NUMBER
)
RETURN VARCHAR2
IS
BEGIN

    RETURN
        p_prefixo ||
        LPAD(
            seq_global_id.NEXTVAL,
            p_tamanho - LENGTH(p_prefixo),
            '0'
        );

END;
/

-- ========================================================================
-- TRIGGERS
-- ========================================================================

CREATE OR REPLACE TRIGGER trg_usuario
BEFORE INSERT ON usuario
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('USR', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_grupo
BEFORE INSERT ON grupo
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('GP', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_acao
BEFORE INSERT ON acao
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('AC', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_usuario_grupo
BEFORE INSERT ON usuario_grupo
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('USR_GP', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_publicacao
BEFORE INSERT ON publicacao
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('PUB', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_acao_publicacao
BEFORE INSERT ON acao_publicacao
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('AC_PUB', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_contato
BEFORE INSERT ON contato
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('CONTACT', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_comentario_publicacao
BEFORE INSERT ON comentario_publicacao
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('COMM_PUB', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_mensagem
BEFORE INSERT ON mensagem
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('MENS', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_acao_mensagem
BEFORE INSERT ON acao_mensagem
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('AC_MENS', 20);
	END IF;
END;
/


CREATE OR REPLACE TRIGGER trg_convite
BEFORE INSERT ON convite
FOR EACH ROW
BEGIN
	IF :NEW.id IS NULL THEN
		:NEW.id := gerar_id('CONV', 20);
	END IF;
END;
/

-- ========================================================================
-- INDEXES
-- ========================================================================

-- USUARIO
CREATE INDEX idx_usuario_nome ON usuario(nome);
CREATE INDEX idx_usuario_status ON usuario(status);

-- GRUPO
CREATE INDEX idx_grupo_nome ON grupo(nome);
CREATE INDEX idx_grupo_status ON grupo(status);

-- USUARIO_GRUPO
CREATE INDEX idx_usuariogrupo_usuario_status ON usuario_grupo(id_usuario, status);
CREATE INDEX idx_usuariogrupo_grupo ON usuario_grupo(id_grupo);

-- PUBLICACAO
CREATE INDEX idx_publicacao_usuario_status_data ON publicacao(id_usuario, status, data_publicacao DESC);
CREATE INDEX idx_publicacao_status_data ON publicacao(status, data_publicacao DESC);

-- ACAO_PUBLICACAO (apenas FKs)
CREATE INDEX idx_acaopub_publicacao ON acao_publicacao(id_publicacao);
CREATE INDEX idx_acaopub_usuario ON acao_publicacao(id_usuario);
CREATE INDEX idx_acaopub_acao ON acao_publicacao(id_acao);

-- CONTATO
CREATE INDEX idx_contato_usuario ON contato(id_usuario);

-- COMENTARIO_PUBLICACAO
CREATE INDEX idx_comentario_publicacao_data ON comentario_publicacao(id_publicacao, data_comentario DESC);
CREATE INDEX idx_comentario_usuario ON comentario_publicacao(id_usuario);

-- MENSAGEM
CREATE INDEX idx_mensagem_origem_data ON mensagem(id_usuario_origem, data_mensagem);
CREATE INDEX idx_mensagem_destino_data ON mensagem(id_usuario_destino, data_mensagem);

-- ACAO_MENSAGEM (apenas FKs)
CREATE INDEX idx_acaomsg_mensagem ON acao_mensagem(id_mensagem);
CREATE INDEX idx_acaomsg_acao ON acao_mensagem(id_acao);

-- CONVITE
CREATE INDEX idx_convite_usuario ON convite(id_usuario);
CREATE INDEX idx_convite_convidado ON convite(id_usuario_convidado);

-- ========================================================================
-- INSERTS
-- ========================================================================

INSERT INTO acao (descricao, imagem) VALUES ('CURTIR', EMPTY_BLOB());
