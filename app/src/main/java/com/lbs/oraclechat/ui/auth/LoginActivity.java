package com.lbs.oraclechat.ui.auth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.core.errors.ErrorHandler;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.AuthApiService;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "OracleChatLogin";

    private EditText campoIdentificador;
    private NavigationService navigationService;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_login);

        campoIdentificador = findViewById(R.id.campoIdentificador);
        navigationService = new NavigationService(this);
        findViewById(R.id.botaoVoltar).setOnClickListener(view -> finish());
        findViewById(R.id.botaoAcessar).setOnClickListener(view -> autenticar());
    }

    private void autenticar() {
        String identificador = campoIdentificador.getText().toString().trim();
        if (TextUtils.isEmpty(identificador)) {
            Toast.makeText(this, R.string.form_required, Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                Usuario usuario = new AuthApiService().login(identificador);
                mainHandler.post(() -> {
                    if (usuario == null) {
                        Toast.makeText(this, R.string.login_not_found, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    navigationService.navigateWithSerializable(AppRoute.HOME, HomeActivityContract.EXTRA_USUARIO, usuario);
                    finish();
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Autenticar usuario", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Autenticar usuario", throwable));
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
