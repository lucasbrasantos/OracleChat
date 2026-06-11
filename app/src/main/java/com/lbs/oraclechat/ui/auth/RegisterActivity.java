package com.lbs.oraclechat.ui.auth;

import android.app.DatePickerDialog;
import android.content.DialogInterface;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.core.errors.ErrorHandler;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.AuthApiService;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.navigation.AppRoute;
import com.lbs.oraclechat.navigation.NavigationService;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private static final String TAG = "OracleChatRegister";

    private EditText campoNome;
    private EditText campoApelido;
    private TextView campoDataNascimento;
    private RadioGroup grupoGenero;
    private NavigationService navigationService;
    private String dataNascimentoSelecionada;
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_register);

        campoNome = findViewById(R.id.campoNome);
        campoApelido = findViewById(R.id.campoApelido);
        campoDataNascimento = findViewById(R.id.campoDataNascimento);
        campoDataNascimento.setTextColor(ContextCompat.getColor(this, R.color.oc_text_primary));
        grupoGenero = findViewById(R.id.grupoGenero);
        navigationService = new NavigationService(this);

        findViewById(R.id.botaoVoltar).setOnClickListener(view -> finish());
        campoDataNascimento.setOnClickListener(view -> abrirDatePicker());
        findViewById(R.id.botaoCriarConta).setOnClickListener(view -> criarConta());
    }

    private void abrirDatePicker() {
        Calendar calendar = Calendar.getInstance();
        int ano = calendar.get(Calendar.YEAR) - 18;
        int mes = calendar.get(Calendar.MONTH);
        int dia = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, selectedYear, selectedMonth, selectedDay) -> {
                    Calendar selectedDate = Calendar.getInstance();
                    selectedDate.set(selectedYear, selectedMonth, selectedDay, 0, 0, 0);
                    selectedDate.set(Calendar.MILLISECOND, 0);
                    dataNascimentoSelecionada = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(selectedDate.getTime());
                    campoDataNascimento.setText(DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(selectedDate.getTime()));
                    campoDataNascimento.setTextColor(ContextCompat.getColor(this, R.color.oc_text_primary));
                },
                ano,
                mes,
                dia
        );

        dialog.setOnShowListener(dialogInterface -> {
            Button positiveButton = dialog.getButton(DialogInterface.BUTTON_POSITIVE);
            if (positiveButton != null) {
                positiveButton.setText(android.R.string.ok);
                positiveButton.setTextColor(ContextCompat.getColor(this, R.color.oc_accent));
                positiveButton.setTypeface(Typeface.DEFAULT_BOLD);
                positiveButton.setAllCaps(true);
            }

            Button negativeButton = dialog.getButton(DialogInterface.BUTTON_NEGATIVE);
            if (negativeButton != null) {
                negativeButton.setTextColor(ContextCompat.getColor(this, R.color.oc_text_secondary));
            }
        });

        dialog.show();
    }

    private void criarConta() {
        String nome = campoNome.getText().toString().trim();
        String apelido = campoApelido.getText().toString().trim();
        String genero = obterGeneroSelecionado();

        if (TextUtils.isEmpty(nome) || TextUtils.isEmpty(apelido)
                || dataNascimentoSelecionada == null || TextUtils.isEmpty(genero)) {
            Toast.makeText(this, R.string.form_required, Toast.LENGTH_SHORT).show();
            return;
        }

        executorService.execute(() -> {
            try {
                Usuario usuario = new AuthApiService().register(nome, apelido, dataNascimentoSelecionada, genero);
                mainHandler.post(() -> {
                    Toast.makeText(this, R.string.register_success, Toast.LENGTH_SHORT).show();
                    navigationService.navigateWithSerializable(AppRoute.FEED, HomeActivityContract.EXTRA_USUARIO, usuario);
                    finish();
                });
            } catch (ApiException exception) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Cadastrar usuario", exception));
            } catch (Throwable throwable) {
                mainHandler.post(() -> ErrorHandler.handle(this, TAG, "Cadastrar usuario", throwable));
            }
        });
    }

    private String obterGeneroSelecionado() {
        int selectedId = grupoGenero.getCheckedRadioButtonId();
        if (selectedId == R.id.radioGeneroHomem) {
            return "Homem";
        }
        if (selectedId == R.id.radioGeneroMulher) {
            return "Mulher";
        }
        return "";
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdown();
    }
}
