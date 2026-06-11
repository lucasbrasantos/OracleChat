package com.lbs.oraclechat.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.ChatApiService;
import com.lbs.oraclechat.model.ConversaDTO;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatListActivity extends AppCompatActivity implements ConversasAdapter.Listener {

    private static final String TAG = "OracleChatChatList";
    private final ChatApiService chatApiService = new ChatApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final NavigationService navigationService = new NavigationService(this);
    private final List<ConversaDTO> conversas = new java.util.ArrayList<>();

    private Usuario usuario;
    private ConversasAdapter adapter;
    private android.widget.TextView emptyTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);
        Log.d(TAG, "onCreate");

        carregarUsuario();
        if (usuario == null) {
            Log.w(TAG, "Usuario logado ausente no intent");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Log.d(TAG, "Usuario carregado id=" + usuario.getId() + " nome=" + usuario.getNome());

        configurarRecycler();
        configurarBottomNavigation();
        configurarAcoes();
        carregarConversas();
    }

    private void carregarUsuario() {
        Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
        }
    }

    private void configurarRecycler() {
        emptyTextView = findViewById(R.id.chatListEmptyTextView);
        RecyclerView recyclerView = findViewById(R.id.conversasRecyclerView);
        adapter = new ConversasAdapter(this);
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
                abrirFeed();
                return true;
            }
            if (item.getItemId() == R.id.nav_groups) {
                abrirGrupos();
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                abrirPerfil();
                return true;
            }

            Toast.makeText(this, R.string.bottom_not_ready, Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    private void configurarAcoes() {
        FloatingActionButton fab = findViewById(R.id.abrirBuscaUsuarioFab);
        fab.setOnClickListener(view -> abrirBuscaUsuario());
    }

    private void carregarConversas() {
        Log.d(TAG, "carregarConversas start id_usuario=" + idUsuario());
        executorService.execute(() -> {
            try {
                List<ConversaDTO> itens = chatApiService.getConversas(idUsuario());
                mainHandler.post(() -> {
                    Log.d(TAG, "carregarConversas success itens=" + itens.size());
                    conversas.clear();
                    conversas.addAll(itens);
                    adapter.setItems(conversas);
                    emptyTextView.setVisibility(conversas.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarConversas ApiException", exception);
                mainHandler.post(() -> Toast.makeText(this, exception.getMessage(), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarConversas erro inesperado", throwable);
                mainHandler.post(() -> Toast.makeText(this, R.string.chat_error_load, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void abrirBuscaUsuario() {
        Log.d(TAG, "abrirBuscaUsuario");
        Intent intent = navigationService.createIntent(AppRoute.SEARCH_USER);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    private void abrirFeed() {
        Log.d(TAG, "navegacao feed");
        Intent intent = navigationService.createIntent(AppRoute.FEED);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    private void abrirGrupos() {
        Log.d(TAG, "navegacao grupos");
        Intent intent = navigationService.createIntent(AppRoute.GRUPOS);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    private void abrirPerfil() {
        Log.d(TAG, "navegacao perfil");
        Intent intent = navigationService.createIntent(AppRoute.PERFIL);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    @Override
    public void onAbrirConversa(ConversaDTO conversa) {
        Log.d(TAG, "onAbrirConversa id_contato=" + conversa.getIdContato() + " nome=" + conversa.getNome());
        Intent intent = navigationService.createIntent(AppRoute.CHAT);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(ChatActivity.EXTRA_ID_CONTATO, conversa.getIdContato());
        intent.putExtra(ChatActivity.EXTRA_NOME_CONTATO, conversa.getNome());
        intent.putExtra(ChatActivity.EXTRA_APELIDO_CONTATO, conversa.getApelido());
        startActivity(intent);
    }

    private String idUsuario() {
        return usuario == null ? "" : usuario.getId();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        executorService.shutdown();
    }
}
