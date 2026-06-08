package com.lbs.oraclechat.ui.feed;

import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.core.errors.ErrorHandler;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.FeedApiService;
import com.lbs.oraclechat.model.ComentarioPublicacao;
import com.lbs.oraclechat.model.Publicacao;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import org.json.JSONObject;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PublicacaoDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PUBLICACAO_ID = "extra_publicacao_id";
    private static final String TAG = "OracleChatPostDetail";

    private Usuario usuario;
    private String idPublicacao;
    private Publicacao publicacao;
    private ComentarioAdapter comentarioAdapter;
    private TextView autorTextView;
    private TextView dataTextView;
    private TextView textoTextView;
    private Button curtirButton;
    private EditText campoComentario;
    private final FeedApiService feedApiService = new FeedApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_publicacao_detail);

        carregarExtras();
        inicializarViews();
        carregarPublicacao();
        carregarComentarios();
    }

    private void carregarExtras() {
        idPublicacao = getIntent().getStringExtra(EXTRA_PUBLICACAO_ID);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            usuario = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO, Usuario.class);
            return;
        }

        Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
        }
    }

    private void inicializarViews() {
        autorTextView = findViewById(R.id.detailAutorTextView);
        dataTextView = findViewById(R.id.detailDataTextView);
        textoTextView = findViewById(R.id.detailTextoTextView);
        curtirButton = findViewById(R.id.detailCurtirButton);
        campoComentario = findViewById(R.id.campoComentario);

        comentarioAdapter = new ComentarioAdapter();
        RecyclerView comentariosRecyclerView = findViewById(R.id.comentariosRecyclerView);
        comentariosRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        comentariosRecyclerView.setAdapter(comentarioAdapter);

        findViewById(R.id.botaoVoltar).setOnClickListener(view -> finish());
        curtirButton.setOnClickListener(view -> alternarCurtida());
        findViewById(R.id.botaoComentar).setOnClickListener(view -> criarComentario());
    }

    private void carregarPublicacao() {
        executorService.execute(() -> {
            try {
                Publicacao resultado = feedApiService.buscarPublicacao(idPublicacao, idUsuario());
                mainHandler.post(() -> {
                    publicacao = resultado;
                    preencherPublicacao();
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Buscar publicacao", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Buscar publicacao", throwable));
            }
        });
    }

    private void carregarComentarios() {
        executorService.execute(() -> {
            try {
                List<ComentarioPublicacao> comentarios = feedApiService.listarComentarios(idPublicacao);
                mainHandler.post(() -> comentarioAdapter.setItems(comentarios));
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Listar comentarios", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Listar comentarios", throwable));
            }
        });
    }

    private void preencherPublicacao() {
        if (publicacao == null) {
            return;
        }

        String apelido = publicacao.getAutorApelido() == null ? "" : publicacao.getAutorApelido();
        String nome = publicacao.getAutorNome() == null ? "" : publicacao.getAutorNome();
        autorTextView.setText(nome + (apelido.isEmpty() ? "" : " @" + apelido));
        dataTextView.setText(publicacao.getDataPublicacao());
        textoTextView.setText(publicacao.getTexto());
        atualizarBotaoCurtida();
    }

    private void alternarCurtida() {
        if (publicacao == null) {
            return;
        }

        executorService.execute(() -> {
            try {
                JSONObject response = feedApiService.alternarCurtida(idUsuario(), publicacao.getId());
                boolean curtido = response.optBoolean("curtido", false);
                int totalCurtidas = response.optInt("totalCurtidas", publicacao.getTotalCurtidas());
                mainHandler.post(() -> {
                    publicacao.setCurtido(curtido);
                    publicacao.setTotalCurtidas(totalCurtidas);
                    atualizarBotaoCurtida();
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Curtir publicacao", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Curtir publicacao", throwable));
            }
        });
    }

    private void criarComentario() {
        String texto = campoComentario.getText().toString().trim();
        if (TextUtils.isEmpty(texto)) {
            Toast.makeText(this, R.string.form_required, Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                ComentarioPublicacao comentario = feedApiService.criarComentario(idUsuario(), idPublicacao, texto);
                mainHandler.post(() -> {
                    comentarioAdapter.addItem(comentario);
                    campoComentario.setText("");
                    Toast.makeText(this, R.string.feed_comment_created, Toast.LENGTH_SHORT).show();
                    if (publicacao != null) {
                        publicacao.setTotalComentarios(publicacao.getTotalComentarios() + 1);
                    }
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Criar comentario", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Criar comentario", throwable));
            }
        });
    }

    private void atualizarBotaoCurtida() {
        curtirButton.setText((publicacao.isCurtido() ? "Curtido " : "Curtir ") + publicacao.getTotalCurtidas());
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
