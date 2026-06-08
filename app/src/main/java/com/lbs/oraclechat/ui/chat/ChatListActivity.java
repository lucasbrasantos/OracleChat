package com.lbs.oraclechat.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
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
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.feed.FeedActivity;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatListActivity extends AppCompatActivity implements ConversasAdapter.Listener {

    private final ChatApiService chatApiService = new ChatApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final List<ConversaDTO> conversas = new java.util.ArrayList<>();

    private Usuario usuario;
    private ConversasAdapter adapter;
    private android.widget.TextView emptyTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat_list);

        carregarUsuario();
        if (usuario == null) {
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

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

            Toast.makeText(this, R.string.bottom_not_ready, Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    private void configurarAcoes() {
        FloatingActionButton fab = findViewById(R.id.abrirBuscaUsuarioFab);
        fab.setOnClickListener(view -> abrirBuscaUsuario());
    }

    private void carregarConversas() {
        executorService.execute(() -> {
            try {
                List<ConversaDTO> itens = chatApiService.getConversas(idUsuario());
                mainHandler.post(() -> {
                    conversas.clear();
                    conversas.addAll(itens);
                    adapter.setItems(conversas);
                    emptyTextView.setVisibility(conversas.isEmpty() ? android.view.View.VISIBLE : android.view.View.GONE);
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> Toast.makeText(this, exception.getMessage(), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                mainHandler.post(() -> Toast.makeText(this, R.string.chat_error_load, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void abrirBuscaUsuario() {
        Intent intent = new Intent(this, SearchUserActivity.class);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    private void abrirFeed() {
        Intent intent = new Intent(this, FeedActivity.class);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivity(intent);
    }

    @Override
    public void onAbrirConversa(ConversaDTO conversa) {
        Intent intent = new Intent(this, ChatActivity.class);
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
        executorService.shutdown();
    }
}
