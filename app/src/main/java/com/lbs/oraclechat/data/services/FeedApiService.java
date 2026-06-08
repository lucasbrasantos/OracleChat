package com.lbs.oraclechat.data.services;

import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.remote.ApiService;
import com.lbs.oraclechat.data.remote.JsonUtils;
import com.lbs.oraclechat.model.ComentarioPublicacao;
import com.lbs.oraclechat.model.Publicacao;

import org.json.JSONObject;

import java.util.List;

public class FeedApiService {

    private final ApiService apiService;

    public FeedApiService() {
        this.apiService = new ApiService();
    }

    public List<Publicacao> listarPublicacoes(String idUsuario, int page, int limit) throws ApiException {
        String path = "/publicacoes?page=" + page + "&limit=" + limit;
        if (idUsuario != null && !idUsuario.trim().isEmpty()) {
            path += "&id_usuario=" + idUsuario;
        }

        JSONObject data = apiService.get(path);
        return JsonUtils.toPublicacoes(data.optJSONArray("items"));
    }

    public Publicacao criarPublicacao(String idUsuario, String texto) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_usuario", idUsuario);
            body.put("texto", texto);
            return JsonUtils.toPublicacao(apiService.post("/publicacao", body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de publicacao.", exception);
        }
    }

    public Publicacao buscarPublicacao(String idPublicacao, String idUsuario) throws ApiException {
        String path = "/publicacao/" + idPublicacao;
        if (idUsuario != null && !idUsuario.trim().isEmpty()) {
            path += "?id_usuario=" + idUsuario;
        }
        return JsonUtils.toPublicacao(apiService.get(path));
    }

    public List<ComentarioPublicacao> listarComentarios(String idPublicacao) throws ApiException {
        JSONObject data = apiService.get("/publicacao/" + idPublicacao + "/comentarios");
        return JsonUtils.toComentarios(data.optJSONArray("items"));
    }

    public ComentarioPublicacao criarComentario(String idUsuario, String idPublicacao, String texto) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_usuario", idUsuario);
            body.put("id_publicacao", idPublicacao);
            body.put("texto", texto);
            return JsonUtils.toComentario(apiService.post("/comentario", body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de comentario.", exception);
        }
    }

    public JSONObject alternarCurtida(String idUsuario, String idPublicacao) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_usuario", idUsuario);
            body.put("id_publicacao", idPublicacao);
            return apiService.post("/curtir", body);
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de curtida.", exception);
        }
    }
}
