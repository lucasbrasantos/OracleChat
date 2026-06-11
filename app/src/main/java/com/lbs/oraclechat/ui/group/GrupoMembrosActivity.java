package com.lbs.oraclechat.ui.group;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.GrupoApiService;
import com.lbs.oraclechat.model.MembroGrupo;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.chat.ChatActivity;
import com.lbs.oraclechat.ui.profile.OutroPerfilActivity;
import com.lbs.oraclechat.ui.profile.PerfilActivity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class GrupoMembrosActivity extends AppCompatActivity implements MembrosGrupoAdapter.Listener {

    private static final String TAG = "OracleChatGrupoMembros";
    public static final String EXTRA_ID_GRUPO = "extra_id_grupo";
    public static final String EXTRA_NOME_GRUPO = "extra_nome_grupo";

    private final GrupoApiService grupoApiService = new GrupoApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final NavigationService navigationService = new NavigationService(this);
    private final MembrosGrupoAdapter adapter = new MembrosGrupoAdapter(this);

    private Usuario usuario;
    private String idGrupo = "";
    private String nomeGrupo = "";
    private TextView emptyTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_grupo_membros);
        Log.d(TAG, "onCreate");

        carregarExtras();
        Log.d(TAG, "extras usuario=" + (usuario == null ? "null" : usuario.getId()) + " idGrupo=" + idGrupo + " nomeGrupo=" + nomeGrupo);
        if (usuario == null || idGrupo.isEmpty()) {
            Log.w(TAG, "Dados insuficientes para carregar membros");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configurarCabecalho();
        configurarRecycler();
        configurarAcoes();
        carregarMembros();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume carregarMembros");
        carregarMembros();
    }

    private void carregarExtras() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            usuario = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO, Usuario.class);
        } else {
            Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
            if (extra instanceof Usuario) {
                usuario = (Usuario) extra;
            }
        }

        idGrupo = getIntent().getStringExtra(EXTRA_ID_GRUPO);
        nomeGrupo = getIntent().getStringExtra(EXTRA_NOME_GRUPO);
    }

    private void configurarCabecalho() {
        TextView titulo = findViewById(R.id.tituloGrupoTextView);
        titulo.setText(nomeGrupo == null || nomeGrupo.trim().isEmpty() ? getString(R.string.groups_members_title) : nomeGrupo);
    }

    private void configurarRecycler() {
        emptyTextView = findViewById(R.id.membrosEmptyTextView);
        RecyclerView recyclerView = findViewById(R.id.membrosRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarAcoes() {
        Button botaoConvidar = findViewById(R.id.botaoConvidarMembro);
        botaoConvidar.setOnClickListener(view -> abrirConvidarMembro());
    }

    private void carregarMembros() {
        Log.d(TAG, "carregarMembros start id_grupo=" + idGrupo);
        executorService.execute(() -> {
            try {
                List<MembroGrupo> membros = grupoApiService.listarMembrosGrupo(idGrupo);
                runOnUiThread(() -> {
                    Log.d(TAG, "carregarMembros success itens=" + membros.size());
                    adapter.setItems(membros);
                    emptyTextView.setVisibility(membros.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarMembros ApiException", exception);
                runOnUiThread(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.groups_error_members), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarMembros erro inesperado", throwable);
                runOnUiThread(() -> Toast.makeText(this, R.string.groups_error_members, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void abrirConvidarMembro() {
        Log.d(TAG, "abrirConvidarMembro id_grupo=" + idGrupo);
        Intent intent = navigationService.createIntent(AppRoute.CONVIDAR_MEMBRO_GRUPO);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(EXTRA_ID_GRUPO, idGrupo);
        intent.putExtra(EXTRA_NOME_GRUPO, nomeGrupo);
        startActivity(intent);
    }

    @Override
    public void onSelecionarMembro(MembroGrupo membro) {
        if (membro == null) {
            return;
        }

        if (usuario != null && usuario.getId() != null && usuario.getId().equals(membro.getIdUsuario())) {
            abrirPerfilProprio();
            return;
        }

        abrirPerfilOutro(membro);
    }

    private void abrirChat(MembroGrupo membro) {
        Log.d(TAG, "abrirChat membro id_usuario=" + membro.getIdUsuario() + " nome=" + membro.getNome());
        Intent intent = navigationService.createIntent(AppRoute.CHAT);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(ChatActivity.EXTRA_ID_CONTATO, membro.getIdUsuario());
        intent.putExtra(ChatActivity.EXTRA_NOME_CONTATO, membro.getNome());
        intent.putExtra(ChatActivity.EXTRA_APELIDO_CONTATO, membro.getApelido());
        startActivity(intent);
    }

    private void abrirPerfilProprio() {
        Log.d(TAG, "abrirPerfilProprio");
        Intent intent = navigationService.createIntent(AppRoute.PERFIL);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    private void abrirPerfilOutro(MembroGrupo membro) {
        Log.d(TAG, "abrirPerfilOutro id_usuario=" + membro.getIdUsuario());
        Intent intent = navigationService.createIntent(AppRoute.OUTRO_PERFIL);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(OutroPerfilActivity.EXTRA_ID_USUARIO, membro.getIdUsuario());
        intent.putExtra(OutroPerfilActivity.EXTRA_NOME_USUARIO, membro.getNome());
        intent.putExtra(OutroPerfilActivity.EXTRA_APELIDO_USUARIO, membro.getApelido());
        startActivity(intent);
    }

    private String mensagemOuPadrao(String mensagem, int recursoPadrao) {
        if (mensagem == null || mensagem.trim().isEmpty()) {
            return getString(recursoPadrao);
        }
        return mensagem;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        executorService.shutdown();
    }
}
