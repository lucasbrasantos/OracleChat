package com.lbs.oraclechat.data.services;

import android.util.Log;

import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.remote.ApiService;
import com.lbs.oraclechat.data.remote.JsonUtils;
import com.lbs.oraclechat.model.ConviteGrupo;
import com.lbs.oraclechat.model.Grupo;
import com.lbs.oraclechat.model.MembroGrupo;

import org.json.JSONObject;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;

public class GrupoApiService {

    private static final String TAG = "OracleChatGrupoApi";
    private final ApiService apiService;

    public GrupoApiService() {
        this.apiService = new ApiService();
    }

    public Grupo criarGrupo(String nome, String descricao, String idUsuarioCriador) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("nome", nome);
            body.put("descricao", descricao);
            body.put("id_usuario_criador", idUsuarioCriador);
            Log.d(TAG, "POST grupo nome='" + nome + "' id_usuario_criador=" + idUsuarioCriador);
            return JsonUtils.toGrupo(apiService.post("/grupo", body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de grupo.", exception);
        }
    }

    public List<Grupo> listarMeusGrupos(String idUsuario) throws ApiException {
        Log.d(TAG, "GET meus_grupos id_usuario=" + idUsuario);
        JSONObject data = apiService.get("/meus_grupos?id_usuario=" + encode(idUsuario));
        List<Grupo> items = JsonUtils.toGrupos(data.optJSONArray("items"));
        Log.d(TAG, "GET meus_grupos concluido id_usuario=" + idUsuario + " itens=" + items.size());
        return items;
    }

    public List<MembroGrupo> listarMembrosGrupo(String idGrupo) throws ApiException {
        Log.d(TAG, "GET membros_grupo id_grupo=" + idGrupo);
        JSONObject data = apiService.get("/grupo/" + encode(idGrupo) + "/membros");
        List<MembroGrupo> items = JsonUtils.toMembrosGrupo(data.optJSONArray("items"));
        Log.d(TAG, "GET membros_grupo concluido id_grupo=" + idGrupo + " itens=" + items.size());
        return items;
    }

    public List<ConviteGrupo> listarConvitesGrupoRecebidos(String idUsuario) throws ApiException {
        Log.d(TAG, "GET convites_grupo_recebidos id_usuario=" + idUsuario);
        JSONObject data = apiService.get("/convites_grupo_recebidos?id_usuario=" + encode(idUsuario));
        List<ConviteGrupo> items = JsonUtils.toConvitesGrupo(data.optJSONArray("items"));
        Log.d(TAG, "GET convites_grupo_recebidos concluido id_usuario=" + idUsuario + " itens=" + items.size());
        return items;
    }

    public void convidarParaGrupo(String idGrupo, String idUsuarioConvidado, String idUsuarioRemetente, String texto) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_grupo", idGrupo);
            body.put("id_usuario_convidado", idUsuarioConvidado);
            body.put("id_usuario_remetente", idUsuarioRemetente);
            body.put("texto", texto);
            Log.d(TAG, "POST convidar_grupo id_grupo=" + idGrupo + " convidado=" + idUsuarioConvidado + " remetente=" + idUsuarioRemetente);
            apiService.post("/convidar_grupo", body);
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de convite.", exception);
        }
    }

    public void aceitarConviteGrupo(String idConvite, String idUsuario) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_convite", idConvite);
            body.put("id_usuario", idUsuario);
            Log.d(TAG, "POST aceitar_convite_grupo id_convite=" + idConvite + " id_usuario=" + idUsuario);
            apiService.post("/aceitar_convite_grupo", body);
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de aceite.", exception);
        }
    }

    public void recusarConviteGrupo(String idConvite) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("id_convite", idConvite);
            Log.d(TAG, "POST recusar_convite_grupo id_convite=" + idConvite);
            apiService.post("/recusar_convite_grupo", body);
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de recusa.", exception);
        }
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
