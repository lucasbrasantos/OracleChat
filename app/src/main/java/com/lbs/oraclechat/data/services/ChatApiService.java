package com.lbs.oraclechat.data.services;

import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.remote.ApiService;
import com.lbs.oraclechat.data.remote.JsonUtils;
import com.lbs.oraclechat.model.ConversaDTO;
import com.lbs.oraclechat.model.MensagemChatDTO;
import com.lbs.oraclechat.model.Usuario;

import org.json.JSONObject;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class ChatApiService {

    private final ApiService apiService;

    public ChatApiService() {
        this.apiService = new ApiService();
    }

    public List<ConversaDTO> getConversas(String idUsuario) throws ApiException {
        String path = "/conversas?id_usuario=" + encode(idUsuario);
        JSONObject data = apiService.get(path);
        System.out.println(data.toString());
        return JsonUtils.toConversas(data.optJSONArray("items"));
    }

    public List<MensagemChatDTO> getMensagens(String idUsuario, String idContato, int limite, int offset) throws ApiException {
        String path = "/mensagens/" + encode(idContato)
                + "?id_usuario=" + encode(idUsuario)
                + "&limite=" + limite
                + "&offset=" + offset;
        JSONObject data = apiService.get(path);
        return JsonUtils.toMensagensChat(data.optJSONArray("items"));
    }

    public MensagemChatDTO enviarMensagem(String idUsuarioOrigem, String idDestino, String texto) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_usuario", idUsuarioOrigem);
            body.put("id_usuario_destino", idDestino);
            body.put("texto", texto);
            return JsonUtils.toMensagemChat(apiService.post("/mensagem", body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de mensagem.", exception);
        }
    }

    public List<Usuario> buscarUsuarios(String idUsuario, String termo) throws ApiException {
        String path = "/usuarios?search=" + encode(termo) + "&id_usuario=" + encode(idUsuario);
        JSONObject data = apiService.get(path);
        return JsonUtils.toUsuarios(data.optJSONArray("items"));
    }

    private String encode(String value) {
        if (value == null) {
            return "";
        }

        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
