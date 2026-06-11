package com.lbs.oraclechat.ui.chat;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.ChatApiService;
import com.lbs.oraclechat.model.MensagemChatDTO;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.profile.OutroPerfilActivity;
import com.lbs.oraclechat.ui.profile.PerfilActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ChatActivity extends AppCompatActivity {

    private static final String TAG = "OracleChatChat";
    public static final String EXTRA_ID_CONTATO = "extra_id_contato";
    public static final String EXTRA_NOME_CONTATO = "extra_nome_contato";
    public static final String EXTRA_APELIDO_CONTATO = "extra_apelido_contato";

    private static final int LIMITE_PAGINA = 50;
    private static final long INTERVALO_POLLING_MS = 5000L;

    private final ChatApiService chatApiService = new ChatApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final Handler pollingHandler = new Handler(Looper.getMainLooper());
    private final NavigationService navigationService = new NavigationService(this);
    private final MensagensAdapter adapter = new MensagensAdapter();

    private Usuario usuario;
    private String idContato = "";
    private String nomeContato = "";
    private String apelidoContato = "";

    private LinearLayoutManager layoutManager;
    private RecyclerView mensagensRecyclerView;
    private TextView emptyTextView;
    private EditText campoMensagemEditText;

    private int offsetAtual = 0;
    private boolean loading = false;
    private boolean hasMoreOlder = true;
    private boolean pollingAtivo = false;
    private Runnable pollingRunnable;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);
        Log.d(TAG, "onCreate");

        carregarExtras();
        Log.d(TAG, "extras usuario=" + (usuario == null ? "null" : usuario.getId())
                + " idContato=" + idContato + " nomeContato=" + nomeContato + " apelidoContato=" + apelidoContato);
        if (usuario == null || TextUtils.isEmpty(idContato)) {
            Log.w(TAG, "Dados insuficientes para abrir conversa");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configurarCabecalho();
        configurarRecycler();
        configurarBottomNavigation();
        configurarEnvio();
        carregarMensagensIniciais();
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume iniciarPolling");
        iniciarPolling();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause pararPolling");
        pararPolling();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        pararPolling();
        executorService.shutdown();
    }

    private void carregarExtras() {
        Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
        }

        idContato = getIntent().getStringExtra(EXTRA_ID_CONTATO);
        nomeContato = getIntent().getStringExtra(EXTRA_NOME_CONTATO);
        apelidoContato = getIntent().getStringExtra(EXTRA_APELIDO_CONTATO);
    }

    private void configurarCabecalho() {
        TextView inicialTextView = findViewById(R.id.chatContatoInicialTextView);
        TextView nomeTextView = findViewById(R.id.chatContatoNomeTextView);
        TextView apelidoTextView = findViewById(R.id.chatContatoApelidoTextView);

        inicialTextView.setText(obterInicial(nomeContato));
        nomeTextView.setText(TextUtils.isEmpty(nomeContato) ? getString(R.string.chat_detail_title) : nomeContato);
        apelidoTextView.setText(TextUtils.isEmpty(apelidoContato) ? "" : getString(R.string.chat_user_label, apelidoContato));

        View.OnClickListener abrirPerfilListener = view -> abrirPerfilContato();
        inicialTextView.setOnClickListener(abrirPerfilListener);
        nomeTextView.setOnClickListener(abrirPerfilListener);
        apelidoTextView.setOnClickListener(abrirPerfilListener);
    }

    private void configurarRecycler() {
        emptyTextView = findViewById(R.id.chatEmptyTextView);
        mensagensRecyclerView = findViewById(R.id.mensagensRecyclerView);
        layoutManager = new LinearLayoutManager(this);
        mensagensRecyclerView.setLayoutManager(layoutManager);
        mensagensRecyclerView.setAdapter(adapter);
        mensagensRecyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@androidx.annotation.NonNull RecyclerView recyclerView, int dx, int dy) {
                super.onScrolled(recyclerView, dx, dy);
                if (!recyclerView.canScrollVertically(-1)) {
                    carregarMensagensAntigas();
                }
            }
        });
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_chat);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_chat) {
                return true;
            }

            if (item.getItemId() == R.id.nav_feed) {
                Log.d(TAG, "navegacao feed");
                Intent intent = navigationService.createIntent(AppRoute.FEED);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.nav_groups) {
                Log.d(TAG, "navegacao grupos");
                Intent intent = navigationService.createIntent(AppRoute.GRUPOS);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }
            if (item.getItemId() == R.id.nav_profile) {
                Log.d(TAG, "navegacao perfil");
                Intent intent = navigationService.createIntent(AppRoute.PERFIL);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
                return true;
            }

            Toast.makeText(this, R.string.bottom_not_ready, Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    private void configurarEnvio() {
        campoMensagemEditText = findViewById(R.id.campoMensagemEditText);
        Button botaoEnviar = findViewById(R.id.botaoEnviarMensagem);
        botaoEnviar.setOnClickListener(view -> enviarMensagem());
    }

    private void carregarMensagensIniciais() {
        Log.d(TAG, "carregarMensagensIniciais start id_usuario=" + idUsuario() + " id_contato=" + idContato);
        loading = true;
        offsetAtual = 0;
        hasMoreOlder = true;

        executorService.execute(() -> {
            try {
                List<MensagemChatDTO> mensagens = chatApiService.getMensagens(idUsuario(), idContato, LIMITE_PAGINA, 0);
                Collections.reverse(mensagens);
                mainHandler.post(() -> {
                    Log.d(TAG, "carregarMensagensIniciais success itens=" + mensagens.size());
                    adapter.setItems(mensagens);
                    atualizarEstadoVazio();
                    loading = false;
                    hasMoreOlder = mensagens.size() == LIMITE_PAGINA;
                    if (!mensagens.isEmpty()) {
                        rolarParaBaixo();
                    }
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarMensagensIniciais ApiException", exception);
                mainHandler.post(() -> {
                    loading = false;
                    Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.chat_error_load), Toast.LENGTH_SHORT).show();
                });
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarMensagensIniciais erro inesperado", throwable);
                mainHandler.post(() -> {
                    loading = false;
                    Toast.makeText(this, R.string.chat_error_load, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void carregarMensagensAntigas() {
        if (loading || !hasMoreOlder) {
            return;
        }

        int anchorPosition = layoutManager.findFirstVisibleItemPosition();
        View anchorView = layoutManager.findViewByPosition(anchorPosition);
        int anchorOffset = anchorView != null ? anchorView.getTop() : 0;
        int offsetSolicitado = offsetAtual + LIMITE_PAGINA;
        Log.d(TAG, "carregarMensagensAntigas start offset=" + offsetSolicitado + " anchorPosition=" + anchorPosition);

        loading = true;
        offsetAtual = offsetSolicitado;

        executorService.execute(() -> {
            try {
                List<MensagemChatDTO> mensagens = chatApiService.getMensagens(idUsuario(), idContato, LIMITE_PAGINA, offsetSolicitado);
                Collections.reverse(mensagens);
                mainHandler.post(() -> {
                    int inseridas = adapter.prependItems(mensagens);
                    Log.d(TAG, "carregarMensagensAntigas success itens=" + mensagens.size() + " inseridas=" + inseridas);
                    loading = false;
                    hasMoreOlder = mensagens.size() == LIMITE_PAGINA;
                    atualizarEstadoVazio();
                    if (inseridas > 0 && anchorPosition != RecyclerView.NO_POSITION) {
                        layoutManager.scrollToPositionWithOffset(anchorPosition + inseridas, anchorOffset);
                    }
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarMensagensAntigas ApiException", exception);
                mainHandler.post(() -> {
                    loading = false;
                    offsetAtual = Math.max(0, offsetAtual - LIMITE_PAGINA);
                    Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.chat_error_load), Toast.LENGTH_SHORT).show();
                });
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarMensagensAntigas erro inesperado", throwable);
                mainHandler.post(() -> {
                    loading = false;
                    offsetAtual = Math.max(0, offsetAtual - LIMITE_PAGINA);
                    Toast.makeText(this, R.string.chat_error_load, Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private void buscarNovasMensagens() {
        if (TextUtils.isEmpty(idContato)) {
            return;
        }

        Log.d(TAG, "buscarNovasMensagens start id_usuario=" + idUsuario() + " id_contato=" + idContato);
        executorService.execute(() -> {
            try {
                List<MensagemChatDTO> mensagens = chatApiService.getMensagens(idUsuario(), idContato, LIMITE_PAGINA, 0);
                Collections.reverse(mensagens);

                List<MensagemChatDTO> novas = new ArrayList<>();
                for (MensagemChatDTO mensagem : mensagens) {
                    if (!adapter.containsId(mensagem.getId())) {
                        novas.add(mensagem);
                    }
                }

                mainHandler.post(() -> {
                    Log.d(TAG, "buscarNovasMensagens retorno=" + mensagens.size() + " novas=" + novas.size());
                    if (novas.isEmpty()) {
                        return;
                    }

                    int adicionadas = adapter.appendItems(novas);
                    if (adicionadas > 0) {
                        atualizarEstadoVazio();
                        rolarParaBaixo();
                    }
                });
            } catch (ApiException exception) {
                Log.w(TAG, "buscarNovasMensagens ApiException", exception);
            } catch (Throwable throwable) {
                Log.w(TAG, "buscarNovasMensagens erro inesperado", throwable);
            }
        });
    }

    private void enviarMensagem() {
        String texto = campoMensagemEditText.getText().toString().trim();
        if (TextUtils.isEmpty(texto)) {
            Toast.makeText(this, R.string.form_required, Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "enviarMensagem start id_usuario=" + idUsuario() + " id_contato=" + idContato + " texto_tamanho=" + texto.length());
        executorService.execute(() -> {
            try {
                MensagemChatDTO mensagem = chatApiService.enviarMensagem(idUsuario(), idContato, texto);
                mainHandler.post(() -> {
                    Log.d(TAG, "enviarMensagem success id=" + (mensagem == null ? "null" : mensagem.getId()));
                    if (mensagem != null) {
                        adapter.addItem(mensagem);
                        atualizarEstadoVazio();
                        rolarParaBaixo();
                    }
                    campoMensagemEditText.setText("");
                });
            } catch (ApiException exception) {
                Log.e(TAG, "enviarMensagem ApiException", exception);
                mainHandler.post(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.chat_error_send), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "enviarMensagem erro inesperado", throwable);
                mainHandler.post(() -> Toast.makeText(this, R.string.chat_error_send, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private void iniciarPolling() {
        if (pollingAtivo) {
            return;
        }

        pollingAtivo = true;
        Log.d(TAG, "iniciarPolling intervaloMs=" + INTERVALO_POLLING_MS);
        if (pollingRunnable == null) {
            pollingRunnable = new Runnable() {
                @Override
                public void run() {
                    Log.d(TAG, "polling tick loading=" + loading);
                    if (!loading) {
                        buscarNovasMensagens();
                    }
                    if (pollingAtivo) {
                        pollingHandler.postDelayed(this, INTERVALO_POLLING_MS);
                    }
                }
            };
        }
        pollingHandler.postDelayed(pollingRunnable, INTERVALO_POLLING_MS);
    }

    private void pararPolling() {
        pollingAtivo = false;
        Log.d(TAG, "pararPolling");
        if (pollingRunnable != null) {
            pollingHandler.removeCallbacks(pollingRunnable);
        }
    }

    private void atualizarEstadoVazio() {
        emptyTextView.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    private void rolarParaBaixo() {
        if (adapter.getItemCount() == 0) {
            return;
        }

        mensagensRecyclerView.post(() -> mensagensRecyclerView.scrollToPosition(adapter.getItemCount() - 1));
    }

    private void abrirPerfilContato() {
        Log.d(TAG, "abrirPerfilContato id_contato=" + idContato + " nome=" + nomeContato);
        if (usuario != null && idContato.equals(usuario.getId())) {
            Log.d(TAG, "abrindo proprio perfil");
            Intent intent = navigationService.createIntent(AppRoute.PERFIL);
            intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
            startActivity(intent);
            return;
        }

        Log.d(TAG, "abrindo perfil de outro usuario");
        Intent intent = navigationService.createIntent(AppRoute.OUTRO_PERFIL);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        intent.putExtra(OutroPerfilActivity.EXTRA_ID_USUARIO, idContato);
        intent.putExtra(OutroPerfilActivity.EXTRA_NOME_USUARIO, nomeContato);
        intent.putExtra(OutroPerfilActivity.EXTRA_APELIDO_USUARIO, apelidoContato);
        startActivity(intent);
    }

    private String idUsuario() {
        return usuario == null ? "" : usuario.getId();
    }

    private String obterInicial(String nome) {
        if (TextUtils.isEmpty(nome)) {
            return "?";
        }

        return String.valueOf(Character.toUpperCase(nome.trim().charAt(0)));
    }

    private String mensagemOuPadrao(String mensagem, int recursoPadrao) {
        if (TextUtils.isEmpty(mensagem)) {
            return getString(recursoPadrao);
        }
        return mensagem;
    }
}
