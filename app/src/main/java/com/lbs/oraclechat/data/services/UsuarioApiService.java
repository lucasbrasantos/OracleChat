package com.lbs.oraclechat.data.services;

import android.util.Log;

import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.remote.ApiService;
import com.lbs.oraclechat.data.remote.JsonUtils;
import com.lbs.oraclechat.model.EstatisticasUsuario;
import com.lbs.oraclechat.model.Usuario;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;

public class UsuarioApiService {

    private static final String TAG = "OracleChatUsuarioApi";
    private final ApiService apiService;

    public UsuarioApiService() {
        this.apiService = new ApiService();
    }

    public Usuario buscarUsuarioPorId(String idUsuario) throws ApiException {
        Log.d(TAG, "GET usuario id_usuario=" + idUsuario);
        JSONObject data = apiService.get("/usuario/" + encode(idUsuario));
        Usuario usuario = JsonUtils.toUsuario(data);
        Log.d(TAG, "GET usuario concluido id_usuario=" + idUsuario + " nome=" + (usuario == null ? "null" : usuario.getNome()));
        return usuario;
    }

    public Usuario atualizarUsuario(String idUsuario, String nome, String dataNascimento, String genero) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("nome", nome);
            body.put("data_nascimento", dataNascimento);
            body.put("genero", genero);
            Log.d(TAG, "PUT usuario id_usuario=" + idUsuario + " nome='" + nome + "' data_nascimento=" + dataNascimento + " genero=" + genero);
            return JsonUtils.toUsuario(apiService.put("/usuario/" + encode(idUsuario), body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de usuario.", exception);
        }
    }

    public EstatisticasUsuario getEstatisticasUsuario(String idUsuario) throws ApiException {
        Log.d(TAG, "GET usuario_estatisticas id_usuario=" + idUsuario);
        JSONObject data = apiService.get("/usuario/" + encode(idUsuario) + "/estatisticas");
        EstatisticasUsuario estatisticas = JsonUtils.toEstatisticasUsuario(data);
        Log.d(TAG, "GET usuario_estatisticas concluido id_usuario=" + idUsuario
                + " publicacoes=" + estatisticas.getTotalPublicacoes()
                + " comentarios=" + estatisticas.getTotalComentarios()
                + " curtidas=" + estatisticas.getTotalCurtidasRecebidas());
        return estatisticas;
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
