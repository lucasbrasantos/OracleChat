package com.lbs.oraclechat.ui.home;

import android.os.Bundle;
import android.os.Build;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;
import com.lbs.oraclechat.ui.test.TestNavigationActivity;

public class HomeActivity extends AppCompatActivity {

    private NavigationService navigationService;
    private Usuario usuario;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        configurarInsets();
        inicializarNavegacao();
        carregarUsuario();
        preencherUsuario();
        configurarAcoes();
    }

    private void configurarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.homeRoot), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void inicializarNavegacao() {
        navigationService = new NavigationService(this);
    }

    private void configurarAcoes() {
        Button botaoTestarNavegacao = findViewById(R.id.botaoTestarNavegacao);
        botaoTestarNavegacao.setOnClickListener(view ->
                navigationService.navigateWithString(
                        AppRoute.TEST,
                        TestNavigationActivity.EXTRA_TEST_MESSAGE,
                        "Navegacao enviada pela Home"
                )
        );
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

    private void preencherUsuario() {
        TextView avatarInicialTextView = findViewById(R.id.avatarInicialTextView);
        TextView homeWelcomeTextView = findViewById(R.id.homeWelcomeTextView);
        TextView homeUsernameTextView = findViewById(R.id.homeUsernameTextView);

        if (usuario == null) {
            avatarInicialTextView.setText("O");
            homeWelcomeTextView.setText(getString(R.string.home_welcome, "OracleChat"));
            homeUsernameTextView.setText(getString(R.string.home_username, "oraclechat"));
            return;
        }

        avatarInicialTextView.setText(usuario.getInitial());
        homeWelcomeTextView.setText(getString(R.string.home_welcome, usuario.getNome()));
        homeUsernameTextView.setText(getString(R.string.home_username, usuario.getApelido()));
    }
}
