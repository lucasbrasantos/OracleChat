package com.lbs.oraclechat.ui.profile;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.core.errors.ErrorHandler;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.UsuarioApiService;
import com.lbs.oraclechat.model.EstatisticasUsuario;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.chat.ChatActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class OutroPerfilActivity extends AppCompatActivity {

    public static final String EXTRA_ID_USUARIO = "extra_id_usuario";
    public static final String EXTRA_NOME_USUARIO = "extra_nome_usuario";
    public static final String EXTRA_APELIDO_USUARIO = "extra_apelido_usuario";

    private static final String TAG = "OracleChatOutroPerfil";

    private final UsuarioApiService usuarioApiService = new UsuarioApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final NavigationService navigationService = new NavigationService(this);

    private Usuario usuarioLogado;
    private String idUsuario = "";
    private String nomeUsuario = "";
    private String apelidoUsuario = "";

    private TextView avatarTextView;
    private TextView nomeTextView;
    private TextView apelidoTextView;
    private TextView dataNascimentoTextView;
    private TextView generoTextView;
    private TextView totalPublicacoesTextView;
    private TextView totalComentariosTextView;
    private TextView totalCurtidasTextView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_outro_perfil);
        Log.d(TAG, "onCreate");

        carregarExtras();
        Log.d(TAG, "extras usuarioLogado=" + (usuarioLogado == null ? "null" : usuarioLogado.getId())
                + " idUsuario=" + idUsuario + " nomeUsuario=" + nomeUsuario + " apelidoUsuario=" + apelidoUsuario);
        if (usuarioLogado == null || idUsuario.isEmpty()) {
            Log.w(TAG, "Dados insuficientes para abrir perfil");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        configurarViews();
        configurarAcoes();
        preencherCabecalho();
        carregarUsuario();
    }

    private void carregarExtras() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            usuarioLogado = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO, Usuario.class);
        } else {
            Object extra = getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
            if (extra instanceof Usuario) {
                usuarioLogado = (Usuario) extra;
            }
        }

        idUsuario = valorOuVazio(getIntent().getStringExtra(EXTRA_ID_USUARIO));
        nomeUsuario = valorOuVazio(getIntent().getStringExtra(EXTRA_NOME_USUARIO));
        apelidoUsuario = valorOuVazio(getIntent().getStringExtra(EXTRA_APELIDO_USUARIO));
    }

    private void configurarViews() {
        avatarTextView = findViewById(R.id.avatarInicialTextView);
        nomeTextView = findViewById(R.id.nomeTextView);
        apelidoTextView = findViewById(R.id.apelidoTextView);
        dataNascimentoTextView = findViewById(R.id.dataNascimentoTextView);
        generoTextView = findViewById(R.id.generoTextView);
        totalPublicacoesTextView = findViewById(R.id.totalPublicacoesTextView);
        totalComentariosTextView = findViewById(R.id.totalComentariosTextView);
        totalCurtidasTextView = findViewById(R.id.totalCurtidasTextView);
    }

    private void configurarAcoes() {
        findViewById(R.id.botaoVoltar).setOnClickListener(view -> finish());
        Button botaoMensagem = findViewById(R.id.botaoEnviarMensagem);
        botaoMensagem.setOnClickListener(view -> abrirChat());
    }

    private void preencherCabecalho() {
        avatarTextView.setText(PerfilFormatUtils.inicial(nomeUsuario));
        nomeTextView.setText(nomeUsuario);
        apelidoTextView.setText(apelidoUsuario);
    }

    private void carregarUsuario() {
        Log.d(TAG, "carregarUsuario start id_usuario=" + idUsuario);
        executorService.execute(() -> {
            try {
                Usuario usuario = usuarioApiService.buscarUsuarioPorId(idUsuario);
                EstatisticasUsuario estatisticas = usuarioApiService.getEstatisticasUsuario(idUsuario);
                runOnUiThread(() -> {
                    Log.d(TAG, "carregarUsuario success nome=" + (usuario == null ? "null" : usuario.getNome())
                            + " publicacoes=" + estatisticas.getTotalPublicacoes()
                            + " comentarios=" + estatisticas.getTotalComentarios()
                            + " curtidas=" + estatisticas.getTotalCurtidasRecebidas());
                    preencherDados(usuario, estatisticas);
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarUsuario ApiException", exception);
                runOnUiThread(() -> ErrorHandler.handle(this, TAG, "Carregar perfil", exception));
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarUsuario erro inesperado", throwable);
                runOnUiThread(() -> ErrorHandler.handle(this, TAG, "Carregar perfil", throwable));
            }
        });
    }

    private void preencherDados(Usuario usuario, EstatisticasUsuario estatisticas) {
        if (usuario != null) {
            nomeTextView.setText(valorOuVazio(usuario.getNome()));
            apelidoTextView.setText(valorOuVazio(usuario.getApelido()));
            dataNascimentoTextView.setText(PerfilFormatUtils.formatarData(usuario.getDataNascimento()));
            generoTextView.setText(PerfilFormatUtils.generoExibicao(usuario.getGenero()));
            avatarTextView.setText(PerfilFormatUtils.inicial(usuario.getNome()));
        }

        totalPublicacoesTextView.setText(String.valueOf(estatisticas.getTotalPublicacoes()));
        totalComentariosTextView.setText(String.valueOf(estatisticas.getTotalComentarios()));
        totalCurtidasTextView.setText(String.valueOf(estatisticas.getTotalCurtidasRecebidas()));
    }

    private void abrirChat() {
        Log.d(TAG, "abrirChat id_usuario=" + idUsuario + " nome=" + nomeUsuario);
        Intent intent = navigationService.createIntent(AppRoute.CHAT);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuarioLogado);
        intent.putExtra(ChatActivity.EXTRA_ID_CONTATO, idUsuario);
        intent.putExtra(ChatActivity.EXTRA_NOME_CONTATO, nomeUsuario);
        intent.putExtra(ChatActivity.EXTRA_APELIDO_CONTATO, apelidoUsuario);
        startActivity(intent);
    }

    private String valorOuVazio(String valor) {
        return valor == null ? "" : valor;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        executorService.shutdown();
    }
}
