package com.lbs.oraclechat.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.ChatApiService;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SearchUserActivity extends AppCompatActivity implements UsuariosAdapter.Listener {

    private final ChatApiService chatApiService = new ChatApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final NavigationService navigationService = new NavigationService(this);

    private Usuario usuario;
    private UsuariosAdapter adapter;
    private EditText campoBuscaEditText;
    private android.widget.TextView emptyTextView;
    private Runnable debounceRunnable;
    private String ultimoTermoBuscado = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search_user);

        carregarUsuario();
        if (usuario == null) {
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configurarRecycler();
        configurarBottomNavigation();
        configurarBusca();
    }

    private void carregarUsuario() {
        Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
        }
    }

    private void configurarRecycler() {
        emptyTextView = findViewById(R.id.searchEmptyTextView);
        RecyclerView recyclerView = findViewById(R.id.usuariosRecyclerView);
        adapter = new UsuariosAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_chat);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_chat) {
                return true;
            }

            if (item.getItemId() == R.id.nav_feed) {
                Intent intent = navigationService.createIntent(AppRoute.FEED);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.nav_groups) {
                Intent intent = navigationService.createIntent(AppRoute.GRUPOS);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                Intent intent = navigationService.createIntent(AppRoute.PERFIL);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }

            Toast.makeText(this, R.string.bottom_not_ready, Toast.LENGTH_SHORT).show();
            return false;
        });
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

    private void agendarBusca(String termo) {
        if (debounceRunnable != null) {
            mainHandler.removeCallbacks(debounceRunnable);
        }

        final String termoAtual = termo.trim();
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
                List<Usuario> resultados = chatApiService.buscarUsuarios(idUsuario(), termo);
                mainHandler.post(() -> {
                    if (!termo.equals(ultimoTermoBuscado)) {
                        return;
                    }
                    adapter.setItems(resultados);
                    emptyTextView.setVisibility(resultados.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> Toast.makeText(this, exception.getMessage(), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                mainHandler.post(() -> Toast.makeText(this, R.string.chat_error_search, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onSelecionarUsuario(Usuario usuario) {
        Intent intent = new Intent(this, ChatActivity.class);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, this.usuario);
        intent.putExtra(ChatActivity.EXTRA_ID_CONTATO, usuario.getId());
        intent.putExtra(ChatActivity.EXTRA_NOME_CONTATO, usuario.getNome());
        intent.putExtra(ChatActivity.EXTRA_APELIDO_CONTATO, usuario.getApelido());
        startActivity(intent);
    }

    private String idUsuario() {
        return usuario == null ? "" : usuario.getId();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (debounceRunnable != null) {
            mainHandler.removeCallbacks(debounceRunnable);
        }
        executorService.shutdown();
    }
}
