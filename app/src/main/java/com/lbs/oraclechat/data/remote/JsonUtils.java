package com.lbs.oraclechat.data.remote;

import com.lbs.oraclechat.model.Usuario;

import org.json.JSONException;
import org.json.JSONObject;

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

    public static JSONObject usuarioCadastro(String nome, String apelido, String dataNascimento, String genero) throws JSONException {
        JSONObject json = new JSONObject();
        json.put("nome", nome);
        json.put("apelido", apelido);
        json.put("data_nascimento", dataNascimento);
        json.put("genero", genero);
        return json;
    }
}
