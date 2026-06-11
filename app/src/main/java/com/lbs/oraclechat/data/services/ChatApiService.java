package com.lbs.oraclechat.data.services;

import android.util.Log;

import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.remote.ApiService;
import com.lbs.oraclechat.data.remote.JsonUtils;
import com.lbs.oraclechat.model.ConversaDTO;
import com.lbs.oraclechat.model.MensagemChatDTO;
import com.lbs.oraclechat.model.Usuario;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

public class ChatApiService {

    private static final String TAG = "OracleChatChatApi";
    private final ApiService apiService;

    public ChatApiService() {
        this.apiService = new ApiService();
    }

    public List<ConversaDTO> getConversas(String idUsuario) throws ApiException {
        String path = "/conversas?id_usuario=" + encode(idUsuario);
        Log.d(TAG, "GET conversas id_usuario=" + idUsuario + " path=" + path);
        JSONObject data = apiService.get(path);
        List<ConversaDTO> items = JsonUtils.toConversas(data.optJSONArray("items"));
        Log.d(TAG, "GET conversas concluido id_usuario=" + idUsuario + " itens=" + items.size());
        return items;
    }

    public List<MensagemChatDTO> getMensagens(String idUsuario, String idContato, int limite, int offset) throws ApiException {
        String path = "/mensagens/" + encode(idContato)
                + "?id_usuario=" + encode(idUsuario)
                + "&limite=" + limite
                + "&offset=" + offset;
        Log.d(TAG, "GET mensagens id_usuario=" + idUsuario + " id_contato=" + idContato + " limite=" + limite + " offset=" + offset);
        JSONObject data = apiService.get(path);
        List<MensagemChatDTO> items = JsonUtils.toMensagensChat(data.optJSONArray("items"));
        Log.d(TAG, "GET mensagens concluido id_usuario=" + idUsuario + " id_contato=" + idContato + " itens=" + items.size());
        return items;
    }

    public MensagemChatDTO enviarMensagem(String idUsuarioOrigem, String idDestino, String texto) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_usuario", idUsuarioOrigem);
            body.put("id_usuario_destino", idDestino);
            body.put("texto", texto);
            Log.d(TAG, "POST mensagem origem=" + idUsuarioOrigem + " destino=" + idDestino + " texto_tamanho=" + (texto == null ? 0 : texto.length()));
            MensagemChatDTO mensagem = JsonUtils.toMensagemChat(apiService.post("/mensagem", body));
            Log.d(TAG, "POST mensagem concluido origem=" + idUsuarioOrigem + " destino=" + idDestino + " mensagem_id=" + (mensagem == null ? "null" : mensagem.getId()));
            return mensagem;
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de mensagem.", exception);
        }
    }

    public List<Usuario> buscarUsuarios(String idUsuario, String termo) throws ApiException {
        String path = "/usuarios?search=" + encode(termo) + "&id_usuario=" + encode(idUsuario);
        Log.d(TAG, "GET usuarios search='" + termo + "' id_usuario=" + idUsuario);
        JSONObject data = apiService.get(path);
        List<Usuario> items = JsonUtils.toUsuarios(data.optJSONArray("items"));
        Log.d(TAG, "GET usuarios concluido search='" + termo + "' itens=" + items.size());
        return items;
    }

    private String encode(String value) {
        if (value == null) {
            return "";
        }

        try {
            return URLEncoder.encode(value, "UTF-8");
        } catch (UnsupportedEncodingException exception) {
            return value;
        }
    }
}
