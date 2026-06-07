-- Dados de teste para o OracleChat.
-- Execute depois do create.sql em um schema OracleChat ja criado.

insert into usuario (id, nome, apelido, data_nascimento, genero, status)
values ('USR0000000000000001', 'Lucas Braga', 'lucas', date '1998-05-12', 'Masculino', 'A');

insert into usuario (id, nome, apelido, data_nascimento, genero, status)
values ('USR0000000000000002', 'Ana Souza', 'ana', date '2000-09-04', 'Feminino', 'A');

insert into usuario (id, nome, apelido, data_nascimento, genero, status)
values ('USR0000000000000003', 'Marcos Lima', 'marcos', date '1997-02-18', 'Masculino', 'A');

insert into grupo (id, nome, descricao, status)
values ('GP00000000000000001', 'Amigos Oracle', 'Grupo para testar conversas do OracleChat.', 'A');

insert into grupo (id, nome, descricao, status)
values ('GP00000000000000002', 'Dev Mobile', 'Discussao sobre Android, banco e produto.', 'A');

insert into acao (id, descricao, imagem)
values ('AC00000000000000001', 'Curtir', empty_blob());

insert into acao (id, descricao, imagem)
values ('AC00000000000000002', 'Amei', empty_blob());

insert into usuario_grupo (id, id_usuario, id_grupo, data_entrada, status)
values ('USRGP00000000000001', 'USR0000000000000001', 'GP00000000000000001', current_timestamp, 'A');

insert into usuario_grupo (id, id_usuario, id_grupo, data_entrada, status)
values ('USRGP00000000000002', 'USR0000000000000002', 'GP00000000000000001', current_timestamp, 'A');

insert into publicacao (id, id_usuario, texto, data_publicacao, status)
values ('PUB0000000000000001', 'USR0000000000000001', 'Primeira publicacao do OracleChat.', current_timestamp, 'A');

insert into publicacao (id, id_usuario, texto, data_publicacao, status)
values ('PUB0000000000000002', 'USR0000000000000002', 'Testando o feed social com dados Oracle.', current_timestamp, 'A');

insert into acao_publicacao (id, id_usuario, id_publicacao, id_acao, data_acao)
values ('ACPUB0000000000001', 'USR0000000000000002', 'PUB0000000000000001', 'AC00000000000000001', current_timestamp);

insert into contato (id, id_usuario, tipo)
values ('CONTACT0000000000001', 'USR0000000000000001', 'principal');

insert into contato (id, id_usuario, tipo)
values ('CONTACT0000000000002', 'USR0000000000000002', 'principal');

insert into comentario_publicacao (id, id_publicacao, id_usuario, texto, data_comentario)
values ('COMMPUB000000000001', 'PUB0000000000000001', 'USR0000000000000002', 'Ficou muito bom.', current_timestamp);

insert into mensagem (id, id_usuario_origem, id_usuario_destino, texto, data_mensagem, status)
values ('MENS000000000000001', 'USR0000000000000001', 'USR0000000000000002', 'Oi Ana, bem-vinda ao OracleChat.', current_timestamp, 'A');

insert into mensagem (id, id_usuario_origem, id_usuario_destino, texto, data_mensagem, status)
values ('MENS000000000000002', 'USR0000000000000002', 'USR0000000000000001', 'Oi Lucas, vamos testar as conversas.', current_timestamp, 'A');

insert into acao_mensagem (id, id_acao, id_mensagem, data_acao)
values ('ACMENS000000000001', 'AC00000000000000001', 'MENS000000000000001', current_timestamp);

insert into convite (id, id_usuario, id_usuario_convidado, texto, tipo, data_convite)
values ('CONV000000000000001', 'USR0000000000000001', 'USR0000000000000003', 'Entre no grupo Amigos Oracle.', 'GRUPO', current_timestamp);

commit;
