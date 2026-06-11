package com.lbs.oraclechat.ui.group;

import android.os.Build;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.GrupoApiService;
import com.lbs.oraclechat.model.Grupo;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CriarGrupoActivity extends AppCompatActivity {

    private final GrupoApiService grupoApiService = new GrupoApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private Usuario usuario;
    private EditText campoNome;
    private EditText campoDescricao;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_criar_grupo);

        carregarUsuario();
        if (usuario == null) {
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        campoNome = findViewById(R.id.campoNomeGrupoEditText);
        campoDescricao = findViewById(R.id.campoDescricaoGrupoEditText);
        Button botaoCriar = findViewById(R.id.botaoCriarGrupo);
        botaoCriar.setOnClickListener(view -> criarGrupo());
    }

    private void carregarUsuario() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            usuario = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO, Usuario.class);
            return;
        }

        Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
        }
    }

    private void criarGrupo() {
        String nome = campoNome.getText().toString().trim();
        String descricao = campoDescricao.getText().toString().trim();

        if (TextUtils.isEmpty(nome)) {
            campoNome.setError(getString(R.string.form_required));
            campoNome.requestFocus();
            return;
        }

        executorService.execute(() -> {
            try {
                Grupo grupo = grupoApiService.criarGrupo(nome, descricao, usuario.getId());
                runOnUiThread(() -> {
                    if (grupo == null) {
                        Toast.makeText(this, R.string.groups_error_create, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    Toast.makeText(this, R.string.groups_create_success, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                });
            } catch (ApiException exception) {
                runOnUiThread(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.groups_error_create), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                runOnUiThread(() -> Toast.makeText(this, R.string.groups_error_create, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }

    private String mensagemOuPadrao(String mensagem, int recursoPadrao) {
        if (mensagem == null || mensagem.trim().isEmpty()) {
            return getString(recursoPadrao);
        }
        return mensagem;
    }
}
