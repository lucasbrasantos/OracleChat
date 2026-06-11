package com.lbs.oraclechat.ui.group;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.ChatApiService;
import com.lbs.oraclechat.data.services.GrupoApiService;
import com.lbs.oraclechat.model.MembroGrupo;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConvidarMembroActivity extends AppCompatActivity implements com.lbs.oraclechat.ui.chat.UsuariosAdapter.Listener {

    private final ChatApiService chatApiService = new ChatApiService();
    private final GrupoApiService grupoApiService = new GrupoApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final com.lbs.oraclechat.ui.chat.UsuariosAdapter adapter = new com.lbs.oraclechat.ui.chat.UsuariosAdapter(this);

    private Usuario usuario;
    private String idGrupo = "";
    private String nomeGrupo = "";
    private final Set<String> idsMembros = new HashSet<>();
    private EditText campoBuscaEditText;
    private android.widget.TextView emptyTextView;
    private Runnable debounceRunnable;
    private String ultimoTermoBuscado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_convidar_membro);

        carregarExtras();
        if (usuario == null || idGrupo.isEmpty()) {
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configurarCabecalho();
        configurarRecycler();
        configurarBusca();
        carregarMembrosExistentes();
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

        idGrupo = getIntent().getStringExtra(GrupoMembrosActivity.EXTRA_ID_GRUPO);
        nomeGrupo = getIntent().getStringExtra(GrupoMembrosActivity.EXTRA_NOME_GRUPO);
    }

    private void configurarCabecalho() {
        android.widget.TextView nomeGrupoTextView = findViewById(R.id.nomeGrupoTextView);
        nomeGrupoTextView.setText(nomeGrupo);
    }

    private void configurarRecycler() {
        emptyTextView = findViewById(R.id.emptyTextView);
        RecyclerView recyclerView = findViewById(R.id.usuariosRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarBusca() {
        campoBuscaEditText = findViewById(R.id.campoBuscaEditText);
        campoBuscaEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                agendarBusca(s == null ? "" : s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {
            }
        });
    }

    private void carregarMembrosExistentes() {
        executorService.execute(() -> {
            try {
                List<MembroGrupo> membros = grupoApiService.listarMembrosGrupo(idGrupo);
                idsMembros.clear();
                for (MembroGrupo membro : membros) {
                    idsMembros.add(membro.getIdUsuario());
                }
            } catch (Throwable ignored) {
                // O filtro de membros existentes é uma otimização; se falhar, a busca continua.
            }
        });
    }

    private void agendarBusca(String termo) {
        if (debounceRunnable != null) {
            mainHandler.removeCallbacks(debounceRunnable);
        }

        String termoAtual = termo.trim();
        if (termoAtual.isEmpty()) {
            ultimoTermoBuscado = "";
            adapter.setItems(java.util.Collections.<Usuario>emptyList());
            emptyTextView.setVisibility(android.view.View.VISIBLE);
            return;
        }

        ultimoTermoBuscado = termoAtual;
        debounceRunnable = () -> buscarUsuarios(termoAtual);
        mainHandler.postDelayed(debounceRunnable, 300);
    }

    private void buscarUsuarios(String termo) {
        executorService.execute(() -> {
            try {
                List<Usuario> resultados = chatApiService.buscarUsuarios(usuario.getId(), termo);
                resultados.removeIf(item -> item.getId() != null && idsMembros.contains(item.getId()));
                mainHandler.post(() -> {
                    if (!termo.equals(ultimoTermoBuscado)) {
                        return;
                    }
                    adapter.setItems(resultados);
                    emptyTextView.setVisibility(resultados.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.groups_error_invite), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                mainHandler.post(() -> Toast.makeText(this, R.string.groups_error_invite, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onSelecionarUsuario(Usuario usuarioSelecionado) {
        EditText input = new EditText(this);
        input.setHint(R.string.groups_invite_hint);
        input.setMinLines(3);
        input.setMaxLines(5);

        new AlertDialog.Builder(this)
                .setTitle(usuarioSelecionado.getNome())
                .setView(input)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.groups_invite_send, (dialog, which) -> convidar(usuarioSelecionado, input.getText().toString().trim()))
                .show();
    }

    private void convidar(Usuario usuarioSelecionado, String texto) {
        executorService.execute(() -> {
            try {
                grupoApiService.convidarParaGrupo(idGrupo, usuarioSelecionado.getId(), usuario.getId(), texto);
                mainHandler.post(() -> {
                    Toast.makeText(this, R.string.groups_invite_success, Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                    finish();
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.groups_error_invite), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                mainHandler.post(() -> Toast.makeText(this, R.string.groups_error_invite, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (debounceRunnable != null) {
            mainHandler.removeCallbacks(debounceRunnable);
        }
        executorService.shutdown();
    }

    private String mensagemOuPadrao(String mensagem, int recursoPadrao) {
        if (mensagem == null || mensagem.trim().isEmpty()) {
            return getString(recursoPadrao);
        }
        return mensagem;
    }
}
