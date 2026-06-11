package com.lbs.oraclechat.ui.feed;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.lbs.oraclechat.R;
import com.lbs.oraclechat.core.errors.ErrorHandler;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.FeedApiService;
import com.lbs.oraclechat.model.Publicacao;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.chat.ChatListActivity;
import com.lbs.oraclechat.ui.group.GruposActivity;
import com.lbs.oraclechat.ui.profile.PerfilActivity;
import com.lbs.oraclechat.ui.profile.OutroPerfilActivity;

import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FeedActivity extends AppCompatActivity implements PublicacaoAdapter.Listener {

    private static final String TAG = "OracleChatFeed";

    private Usuario usuario;
    private PublicacaoAdapter adapter;
    private TextView emptyTextView;
    private NavigationService navigationService;
    private final FeedApiService feedApiService = new FeedApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_feed);

        navigationService = new NavigationService(this);
        carregarUsuario();
        configurarRecycler();
        configurarBottomNavigation();
        configurarAcoes();
        carregarPublicacoes();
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

    private void configurarRecycler() {
        emptyTextView = findViewById(R.id.feedEmptyTextView);
        RecyclerView recyclerView = findViewById(R.id.publicacoesRecyclerView);
        adapter = new PublicacaoAdapter(this);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_feed);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_feed) {
                return true;
            }
            if (item.getItemId() == R.id.nav_chat) {
                Intent intent = navigationService.createIntent(AppRoute.CHAT_LIST);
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

    private void configurarAcoes() {
        FloatingActionButton fab = findViewById(R.id.novaPublicacaoFab);
        fab.setOnClickListener(view -> abrirDialogNovaPublicacao());
    }

    private void carregarPublicacoes() {
        executorService.execute(() -> {
            try {
                List<Publicacao> publicacoes = feedApiService.listarPublicacoes(idUsuario(), 1, 20);
                mainHandler.post(() -> {
                    adapter.setItems(publicacoes);
                    emptyTextView.setVisibility(publicacoes.isEmpty() ? View.VISIBLE : View.GONE);
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Listar publicacoes", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Listar publicacoes", throwable));
            }
        });
    }

    private void abrirDialogNovaPublicacao() {
        EditText input = new EditText(this);
        input.setHint(R.string.feed_new_post_hint);
        input.setMinLines(3);
        input.setMaxLines(5);

        new AlertDialog.Builder(this)
                .setTitle(R.string.feed_new_post_title)
                .setView(input)
                .setNegativeButton(R.string.feed_cancel, null)
                .setPositiveButton(R.string.feed_publish, (dialog, which) -> criarPublicacao(input.getText().toString().trim()))
                .show();
    }

    private void criarPublicacao(String texto) {
        if (TextUtils.isEmpty(texto)) {
            Toast.makeText(this, R.string.form_required, Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                Publicacao publicacao = feedApiService.criarPublicacao(idUsuario(), texto);
                mainHandler.post(() -> {
                    adapter.addFirst(publicacao);
                    emptyTextView.setVisibility(View.GONE);
                    Toast.makeText(this, R.string.feed_post_created, Toast.LENGTH_SHORT).show();
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Criar publicacao", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Criar publicacao", throwable));
            }
        });
    }

    @Override
    public void onAbrirPublicacao(Publicacao publicacao) {
        Bundle extras = new Bundle();
        extras.putString(PublicacaoDetailActivity.EXTRA_PUBLICACAO_ID, publicacao.getId());
        extras.putSerializable(HomeActivityContract.EXTRA_USUARIO, usuario);
        navigationService.navigateWithExtras(AppRoute.PUBLICACAO_DETAIL, extras);
    }

    @Override
    public void onAbrirPerfilAutor(Publicacao publicacao) {
        if (publicacao == null) {
            return;
        }

        if (usuario != null && publicacao.getIdUsuario() != null && publicacao.getIdUsuario().equals(usuario.getId())) {
            Intent intent = navigationService.createIntent(AppRoute.PERFIL);
            intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
            startActivity(intent);
            return;
        }

        Intent intent = navigationService.createIntent(AppRoute.OUTRO_PERFIL);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(OutroPerfilActivity.EXTRA_ID_USUARIO, publicacao.getIdUsuario());
        intent.putExtra(OutroPerfilActivity.EXTRA_NOME_USUARIO, publicacao.getAutorNome());
        intent.putExtra(OutroPerfilActivity.EXTRA_APELIDO_USUARIO, publicacao.getAutorApelido());
        startActivity(intent);
    }

    @Override
    public void onCurtir(Publicacao publicacao, int position) {
        executorService.execute(() -> {
            try {
                JSONObject response = feedApiService.alternarCurtida(idUsuario(), publicacao.getId());
                boolean curtido = response.optBoolean("curtido", false);
                int totalCurtidas = response.optInt("totalCurtidas", publicacao.getTotalCurtidas());
                mainHandler.post(() -> adapter.updateCurtida(position, curtido, totalCurtidas));
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Curtir publicacao", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Curtir publicacao", throwable));
            }
        });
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
