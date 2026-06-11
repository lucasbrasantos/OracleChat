package com.lbs.oraclechat.data.remote;

import com.lbs.oraclechat.model.ComentarioPublicacao;
import com.lbs.oraclechat.model.ConversaDTO;
import com.lbs.oraclechat.model.ConviteGrupo;
import com.lbs.oraclechat.model.EstatisticasUsuario;
import com.lbs.oraclechat.model.Grupo;
import com.lbs.oraclechat.model.MembroGrupo;
import com.lbs.oraclechat.model.MensagemChatDTO;
import com.lbs.oraclechat.model.Publicacao;
import com.lbs.oraclechat.model.Usuario;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public final class JsonUtils {

    private JsonUtils() {
    }

    public static Usuario toUsuario(JSONObject json) {
        if (json == null) {
            return null;
        }

        return new Usuario(
                json.optString("id", null),
                json.optString("nome", ""),
                json.optString("apelido", ""),
                json.optString("data_nascimento", ""),
                json.optString("genero", ""),
                json.optString("status", "A")
        );
    }

    public static EstatisticasUsuario toEstatisticasUsuario(JSONObject json) {
        if (json == null) {
            return new EstatisticasUsuario();
        }

        EstatisticasUsuario estatisticas = new EstatisticasUsuario();
        estatisticas.setTotalPublicacoes(json.optInt("total_publicacoes", 0));
        estatisticas.setTotalComentarios(json.optInt("total_comentarios", 0));
        estatisticas.setTotalCurtidasRecebidas(json.optInt("total_curtidas_recebidas", 0));
        return estatisticas;
    }

    public static JSONObject usuarioCadastro(String nome, String apelido, String dataNascimento, String genero) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("nome", nome);
        json.put("apelido", apelido);
        json.put("data_nascimento", dataNascimento);
        json.put("genero", genero);
        return json;
    }

    public static Publicacao toPublicacao(JSONObject json) {
        if (json == null) {
            return null;
        }

        Publicacao publicacao = new Publicacao(
                json.optString("id", null),
                json.optString("id_usuario", ""),
                json.optString("texto", ""),
                json.optString("data_publicacao", ""),
                json.optString("status", "A")
        );
        publicacao.setAutorNome(json.optString("autor_nome", ""));
        publicacao.setAutorApelido(json.optString("autor_apelido", ""));
        publicacao.setTotalCurtidas(json.optInt("total_curtidas", 0));
        publicacao.setTotalComentarios(json.optInt("total_comentarios", 0));
        publicacao.setCurtido(json.optBoolean("curtido", false));
        return publicacao;
    }

    public static List<Publicacao> toPublicacoes(JSONArray jsonArray) {
        List<Publicacao> publicacoes = new ArrayList<>();
        if (jsonArray == null) {
            return publicacoes;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            Publicacao publicacao = toPublicacao(jsonArray.optJSONObject(index));
            if (publicacao != null) {
                publicacoes.add(publicacao);
            }
        }
        return publicacoes;
    }

    public static ComentarioPublicacao toComentario(JSONObject json) {
        if (json == null) {
            return null;
        }

        ComentarioPublicacao comentario = new ComentarioPublicacao(
                json.optString("id", null),
                json.optString("id_publicacao", ""),
                json.optString("id_usuario", ""),
                json.optString("texto", ""),
                json.optString("data_comentario", "")
        );
        comentario.setAutorNome(json.optString("autor_nome", ""));
        comentario.setAutorApelido(json.optString("autor_apelido", ""));
        return comentario;
    }

    public static List<ComentarioPublicacao> toComentarios(JSONArray jsonArray) {
        List<ComentarioPublicacao> comentarios = new ArrayList<>();
        if (jsonArray == null) {
            return comentarios;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            ComentarioPublicacao comentario = toComentario(jsonArray.optJSONObject(index));
            if (comentario != null) {
                comentarios.add(comentario);
            }
        }
        return comentarios;
    }

    public static ConversaDTO toConversa(JSONObject json) {
        if (json == null) {
            return null;
        }

        return new ConversaDTO(
                json.optString("id_usuario_contato", ""),
                json.optString("nome", ""),
                json.optString("apelido", ""),
                json.optString("ultima_mensagem", ""),
                json.optString("ultima_data", "")
        );
    }

    public static List<ConversaDTO> toConversas(JSONArray jsonArray) {
        List<ConversaDTO> conversas = new ArrayList<>();
        if (jsonArray == null) {
            return conversas;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            ConversaDTO conversa = toConversa(jsonArray.optJSONObject(index));
            if (conversa != null) {
                conversas.add(conversa);
            }
        }
        return conversas;
    }

    public static MensagemChatDTO toMensagemChat(JSONObject json) {
        if (json == null) {
            return null;
        }

        return new MensagemChatDTO(
                json.optString("id", ""),
                json.optString("id_usuario_origem", ""),
                json.optString("id_usuario_destino", ""),
                json.optString("texto", ""),
                json.optString("data_mensagem", ""),
                json.optString("status", ""),
                toBoolean(json.opt("enviada_por_mim"))
        );
    }

    public static List<MensagemChatDTO> toMensagensChat(JSONArray jsonArray) {
        List<MensagemChatDTO> mensagens = new ArrayList<>();
        if (jsonArray == null) {
            return mensagens;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            MensagemChatDTO mensagem = toMensagemChat(jsonArray.optJSONObject(index));
            if (mensagem != null) {
                mensagens.add(mensagem);
            }
        }
        return mensagens;
    }

    public static List<Usuario> toUsuarios(JSONArray jsonArray) {
        List<Usuario> usuarios = new ArrayList<>();
        if (jsonArray == null) {
            return usuarios;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            Usuario usuario = toUsuario(jsonArray.optJSONObject(index));
            if (usuario != null) {
                usuarios.add(usuario);
            }
        }
        return usuarios;
    }

    public static Grupo toGrupo(JSONObject json) {
        if (json == null) {
            return null;
        }

        return new Grupo(
                json.optString("id", json.optString("id_grupo", "")),
                json.optString("nome", json.optString("nome_grupo", "")),
                json.optString("descricao", json.optString("descricao_grupo", "")),
                json.optString("status", json.optString("status_grupo", ""))
        );
    }

    public static List<Grupo> toGrupos(JSONArray jsonArray) {
        List<Grupo> grupos = new ArrayList<>();
        if (jsonArray == null) {
            return grupos;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            Grupo grupo = toGrupo(jsonArray.optJSONObject(index));
            if (grupo != null) {
                grupos.add(grupo);
            }
        }
        return grupos;
    }

    public static MembroGrupo toMembroGrupo(JSONObject json) {
        if (json == null) {
            return null;
        }

        return new MembroGrupo(
                json.optString("id_usuario", json.optString("id", json.optString("idUsuario", ""))),
                json.optString("nome", json.optString("nome_usuario", "")),
                json.optString("apelido", json.optString("apelido_usuario", "")),
                json.optString("data_entrada", json.optString("dataEntrada", ""))
        );
    }

    public static List<MembroGrupo> toMembrosGrupo(JSONArray jsonArray) {
        List<MembroGrupo> membros = new ArrayList<>();
        if (jsonArray == null) {
            return membros;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            MembroGrupo membro = toMembroGrupo(jsonArray.optJSONObject(index));
            if (membro != null) {
                membros.add(membro);
            }
        }
        return membros;
    }

    public static ConviteGrupo toConviteGrupo(JSONObject json) {
        if (json == null) {
            return null;
        }

        String nomeGrupo = json.optString("nome_grupo", json.optString("grupo_nome", json.optString("nome", "")));
        String idGrupo = json.optString("id_grupo", json.optString("grupo_id", json.optString("id", "")));
        String nomeRemetente = json.optString("nome_remetente", json.optString("remetente_nome", json.optString("nome_usuario_remetente", "")));

        return new ConviteGrupo(
                json.optString("id", ""),
                idGrupo,
                nomeGrupo,
                json.optString("id_remetente", json.optString("id_usuario_remetente", "")),
                nomeRemetente,
                json.optString("texto", "")
        );
    }

    public static List<ConviteGrupo> toConvitesGrupo(JSONArray jsonArray) {
        List<ConviteGrupo> convites = new ArrayList<>();
        if (jsonArray == null) {
            return convites;
        }

        for (int index = 0; index < jsonArray.length(); index++) {
            ConviteGrupo convite = toConviteGrupo(jsonArray.optJSONObject(index));
            if (convite != null) {
                convites.add(convite);
            }
        }
        return convites;
    }

    private static boolean toBoolean(Object value) {
        if (value instanceof Boolean) {
            return (Boolean) value;
        }

        if (value instanceof Number) {
            return ((Number) value).intValue() != 0;
        }

        if (value instanceof String) {
            String text = ((String) value).trim();
            if (text.isEmpty()) {
                return false;
            }

            return "1".equals(text) || Boolean.parseBoolean(text);
        }

        return false;
    }
}
