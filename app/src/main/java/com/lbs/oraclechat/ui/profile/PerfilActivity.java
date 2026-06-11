package com.lbs.oraclechat.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.lbs.oraclechat.R;
import com.lbs.oraclechat.core.errors.ErrorHandler;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.UsuarioApiService;
import com.lbs.oraclechat.model.EstatisticasUsuario;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.welcome.WelcomeActivity;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PerfilActivity extends AppCompatActivity {

    private static final String TAG = "OracleChatPerfil";
    private static final String PREFS_SESSION = "oraclechat_session";
    private static final int REQUEST_EDITAR_PERFIL = 7001;

    private final UsuarioApiService usuarioApiService = new UsuarioApiService();
    private final NavigationService navigationService = new NavigationService(this);
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private Usuario usuario;
    private TextView avatarTextView;
    private TextView nomeTextView;
    private TextView apelidoTextView;
    private TextView dataNascimentoTextView;
    private TextView generoTextView;
    private TextView totalPublicacoesTextView;
    private TextView totalComentariosTextView;
    private TextView totalCurtidasTextView;
    private Button botaoEditar;
    private Button botaoSair;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        Log.d(TAG, "onCreate");

        carregarUsuario();
        if (usuario == null) {
            Log.w(TAG, "Usuario logado ausente no intent");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Log.d(TAG, "Usuario carregado id=" + usuario.getId() + " nome=" + usuario.getNome());

        configurarViews();
        configurarBottomNavigation();
        configurarAcoes();
        preencherUsuario();
        carregarEstatisticas();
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

    private void configurarViews() {
        avatarTextView = findViewById(R.id.avatarInicialTextView);
        nomeTextView = findViewById(R.id.nomeTextView);
        apelidoTextView = findViewById(R.id.apelidoTextView);
        dataNascimentoTextView = findViewById(R.id.dataNascimentoTextView);
        generoTextView = findViewById(R.id.generoTextView);
        totalPublicacoesTextView = findViewById(R.id.totalPublicacoesTextView);
        totalComentariosTextView = findViewById(R.id.totalComentariosTextView);
        totalCurtidasTextView = findViewById(R.id.totalCurtidasTextView);
        botaoEditar = findViewById(R.id.botaoEditarPerfil);
        botaoSair = findViewById(R.id.botaoSair);
    }

    private void configurarAcoes() {
        botaoEditar.setOnClickListener(view -> abrirEditarPerfil());
        botaoSair.setOnClickListener(view -> confirmarLogout());
    }

    private void preencherUsuario() {
        avatarTextView.setText(PerfilFormatUtils.inicial(usuario.getNome()));
        nomeTextView.setText(valorOuVazio(usuario.getNome()));
        apelidoTextView.setText(valorOuVazio(usuario.getApelido()));
        dataNascimentoTextView.setText(PerfilFormatUtils.formatarData(usuario.getDataNascimento()));
        generoTextView.setText(PerfilFormatUtils.generoExibicao(usuario.getGenero()));
    }

    private void carregarEstatisticas() {
        Log.d(TAG, "carregarEstatisticas start id_usuario=" + usuario.getId());
        executorService.execute(() -> {
            try {
                EstatisticasUsuario estatisticas = usuarioApiService.getEstatisticasUsuario(usuario.getId());
                runOnUiThread(() -> {
                    Log.d(TAG, "carregarEstatisticas success publicacoes=" + estatisticas.getTotalPublicacoes()
                            + " comentarios=" + estatisticas.getTotalComentarios()
                            + " curtidas=" + estatisticas.getTotalCurtidasRecebidas());
                    preencherEstatisticas(estatisticas);
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarEstatisticas ApiException", exception);
                runOnUiThread(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.profile_stats_error), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarEstatisticas erro inesperado", throwable);
                runOnUiThread(() -> ErrorHandler.handle(this, TAG, "Carregar estatisticas", throwable));
            }
        });
    }

    private void preencherEstatisticas(EstatisticasUsuario estatisticas) {
        totalPublicacoesTextView.setText(String.valueOf(estatisticas.getTotalPublicacoes()));
        totalComentariosTextView.setText(String.valueOf(estatisticas.getTotalComentarios()));
        totalCurtidasTextView.setText(String.valueOf(estatisticas.getTotalCurtidasRecebidas()));
    }

    private void abrirEditarPerfil() {
        Log.d(TAG, "abrirEditarPerfil");
        Intent intent = navigationService.createIntent(AppRoute.EDITAR_PERFIL);
        intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
        startActivityForResult(intent, REQUEST_EDITAR_PERFIL);
    }

    private void confirmarLogout() {
        new AlertDialog.Builder(this)
                .setMessage(R.string.profile_logout_confirm)
                .setNegativeButton(android.R.string.cancel, null)
                .setPositiveButton(R.string.profile_logout, (dialog, which) -> logout())
                .show();
    }

    private void logout() {
        Log.d(TAG, "logout");
        getSharedPreferences(PREFS_SESSION, MODE_PRIVATE).edit().clear().apply();
        Intent intent = new Intent(this, WelcomeActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finishAffinity();
    }

    private void configurarBottomNavigation() {
        BottomNavigationView bottomNavigationView = findViewById(R.id.bottomNavigationView);
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_profile) {
                return true;
            }

            if (item.getItemId() == R.id.nav_feed) {
                Intent intent = navigationService.createIntent(AppRoute.FEED);
                intent.putExtra(HomeActivityContract.EXTRA_USUARIO, usuario);
                startActivity(intent);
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

            Toast.makeText(this, R.string.bottom_not_ready, Toast.LENGTH_SHORT).show();
            return false;
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_EDITAR_PERFIL || resultCode != Activity.RESULT_OK || data == null) {
            return;
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Usuario usuarioAtualizado = data.getSerializableExtra(HomeActivityContract.EXTRA_USUARIO, Usuario.class);
            if (usuarioAtualizado != null) {
                usuario = usuarioAtualizado;
                preencherUsuario();
                carregarEstatisticas();
            }
            return;
        }

        Object extra = data.getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
            preencherUsuario();
            carregarEstatisticas();
        }
    }

    private String valorOuVazio(String valor) {
        return valor == null ? "" : valor;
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
