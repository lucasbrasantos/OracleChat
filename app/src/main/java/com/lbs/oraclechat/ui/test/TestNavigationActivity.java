package com.lbs.oraclechat.ui.test;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.navigation.NavigationService;

public class TestNavigationActivity extends AppCompatActivity {

    public static final String EXTRA_TEST_MESSAGE = "extra_test_message";

    private NavigationService navigationService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_test_navigation);

        configurarInsets();
        inicializarNavegacao();
        exibirMensagemRecebida();
        configurarAcoes();
    }

    private void configurarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.testNavigationRoot), (view, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void inicializarNavegacao() {
        navigationService = new NavigationService(this);
    }

    private void exibirMensagemRecebida() {
        TextView mensagemRecebidaTextView = findViewById(R.id.mensagemRecebidaTextView);
        String mensagem = getIntent().getStringExtra(EXTRA_TEST_MESSAGE);

        if (TextUtils.isEmpty(mensagem)) {
            mensagemRecebidaTextView.setText(R.string.test_navigation_without_extra);
            return;
        }

        mensagemRecebidaTextView.setText(getString(R.string.test_navigation_received_extra, mensagem));
    }

    private void configurarAcoes() {
        Button botaoVoltarHome = findViewById(R.id.botaoVoltarHome);
        botaoVoltarHome.setOnClickListener(view -> navigationService.finishWithSuccess());
    }
}
