package com.lbs.oraclechat.ui.profile;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.graphics.Typeface;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.UsuarioApiService;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class EditarPerfilActivity extends AppCompatActivity {

    private static final String TAG = "OracleChatEditarPerfil";
    private final UsuarioApiService usuarioApiService = new UsuarioApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();

    private Usuario usuario;
    private EditText nomeEditText;
    private TextView dataNascimentoTextView;
    private Spinner generoSpinner;
    private String dataNascimentoSelecionada = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_editar_perfil);
        Log.d(TAG, "onCreate");

        carregarUsuario();
        if (usuario == null) {
            Log.w(TAG, "Usuario ausente no intent");
            Toast.makeText(this, R.string.database_error, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Log.d(TAG, "Usuario carregado id=" + usuario.getId() + " nome=" + usuario.getNome());

        configurarViews();
        preencherCampos();
        configurarAcoes();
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
        nomeEditText = findViewById(R.id.campoNomeEditText);
        dataNascimentoTextView = findViewById(R.id.campoDataNascimentoTextView);
        generoSpinner = findViewById(R.id.campoGeneroSpinner);

        List<String> generos = Arrays.asList(
                getString(R.string.profile_gender_male),
                getString(R.string.profile_gender_female),
                getString(R.string.profile_gender_other)
        );
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, generos);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        generoSpinner.setAdapter(adapter);
    }

    private void preencherCampos() {
        nomeEditText.setText(usuario.getNome());
        dataNascimentoSelecionada = valorOuVazio(usuario.getDataNascimento());
        dataNascimentoTextView.setText(PerfilFormatUtils.formatarData(usuario.getDataNascimento()));
        dataNascimentoTextView.setOnClickListener(view -> abrirDatePicker());
        generoSpinner.setSelection(indexGenero(PerfilFormatUtils.generoExibicao(usuario.getGenero())));
    }

    private void configurarAcoes() {
        findViewById(R.id.botaoVoltar).setOnClickListener(view -> finish());
        Button botaoSalvar = findViewById(R.id.botaoSalvarPerfil);
        botaoSalvar.setOnClickListener(view -> salvar());
    }

    private void abrirDatePicker() {
        Calendar calendar = Calendar.getInstance();
        if (!dataNascimentoSelecionada.isEmpty()) {
            try {
                Calendar atual = Calendar.getInstance();
                java.util.Date data = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(dataNascimentoSelecionada);
                if (data != null) {
                    atual.setTime(data);
                    calendar = atual;
                }
            } catch (Exception ignored) {
            }
        }

        DatePickerDialog dialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    Calendar selecionada = Calendar.getInstance();
                    selecionada.set(year, month, dayOfMonth, 0, 0, 0);
                    selecionada.set(Calendar.MILLISECOND, 0);
                    dataNascimentoSelecionada = new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(selecionada.getTime());
                    dataNascimentoTextView.setText(PerfilFormatUtils.formatarData(dataNascimentoSelecionada));
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.setOnShowListener(dialogInterface -> {
            Button positiveButton = dialog.getButton(android.content.DialogInterface.BUTTON_POSITIVE);
            if (positiveButton != null) {
                positiveButton.setText(android.R.string.ok);
                positiveButton.setTextColor(ContextCompat.getColor(this, R.color.oc_accent));
                positiveButton.setTypeface(Typeface.DEFAULT_BOLD);
                positiveButton.setAllCaps(true);
            }

            Button negativeButton = dialog.getButton(android.content.DialogInterface.BUTTON_NEGATIVE);
            if (negativeButton != null) {
                negativeButton.setTextColor(ContextCompat.getColor(this, R.color.oc_text_secondary));
            }
        });
        dialog.show();
    }

    private void salvar() {
        String nome = nomeEditText.getText().toString().trim();
        String generoExibicao = (String) generoSpinner.getSelectedItem();
        String generoBanco = PerfilFormatUtils.generoBanco(generoExibicao);

        if (nome.isEmpty() || dataNascimentoSelecionada.isEmpty() || generoBanco.isEmpty()) {
            Toast.makeText(this, R.string.form_required, Toast.LENGTH_SHORT).show();
            return;
        }

        Log.d(TAG, "salvar start id_usuario=" + usuario.getId() + " nome=" + nome + " data_nascimento=" + dataNascimentoSelecionada + " genero=" + generoBanco);
        executorService.execute(() -> {
            try {
                Usuario atualizado = usuarioApiService.atualizarUsuario(usuario.getId(), nome, dataNascimentoSelecionada, generoBanco);
                runOnUiThread(() -> {
                    Log.d(TAG, "salvar success id_usuario=" + atualizado.getId());
                    Intent result = new Intent();
                    result.putExtra(HomeActivityContract.EXTRA_USUARIO, atualizado);
                    setResult(RESULT_OK, result);
                    finish();
                });
            } catch (ApiException exception) {
                Log.e(TAG, "salvar ApiException", exception);
                runOnUiThread(() -> Toast.makeText(this, mensagemOuPadrao(exception.getMessage(), R.string.profile_update_error), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "salvar erro inesperado", throwable);
                runOnUiThread(() -> Toast.makeText(this, R.string.profile_update_error, Toast.LENGTH_SHORT).show());
            }
        });
    }

    private int indexGenero(String genero) {
        if (getString(R.string.profile_gender_female).equals(genero)) {
            return 1;
        }
        if (getString(R.string.profile_gender_other).equals(genero)) {
            return 2;
        }
        return 0;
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
