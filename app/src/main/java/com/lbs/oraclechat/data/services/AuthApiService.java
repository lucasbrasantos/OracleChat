package com.lbs.oraclechat.data.services;

import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.remote.ApiService;
import com.lbs.oraclechat.data.remote.JsonUtils;
import com.lbs.oraclechat.model.Usuario;

import org.json.JSONObject;

public class AuthApiService {

    private final ApiService apiService;

    public AuthApiService() {
        this.apiService = new ApiService();
    }

    public Usuario login(String identificador) throws ApiException {
        try {
            JSONObject body = new JSONObject();
            body.put("identificador", identificador);
            return JsonUtils.toUsuario(apiService.post("/auth/login", body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de login.", exception);
        }
    }

    public Usuario register(String nome, String apelido, String dataNascimento, String genero) throws ApiException {
        try {
            JSONObject body = JsonUtils.usuarioCadastro(nome, apelido, dataNascimento, genero);
            return JsonUtils.toUsuario(apiService.post("/auth/register", body));
        } catch (ApiException exception) {
            throw exception;
        } catch (Exception exception) {
            throw new ApiException("Erro ao montar requisicao de cadastro.", exception);
        }
    }
}
