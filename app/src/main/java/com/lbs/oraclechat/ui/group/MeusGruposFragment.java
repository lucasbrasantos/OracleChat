package com.lbs.oraclechat.ui.group;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.util.Log;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.data.remote.ApiException;
import com.lbs.oraclechat.data.services.GrupoApiService;
import com.lbs.oraclechat.model.Grupo;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MeusGruposFragment extends Fragment implements GruposAdapter.Listener {

    private static final String TAG = "OracleChatMeusGrupos";

    public interface Host {
        void onAbrirMembrosGrupo(Grupo grupo);
    }

    private final GrupoApiService grupoApiService = new GrupoApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final GruposAdapter adapter = new GruposAdapter(this);

    private Host host;
    private Usuario usuario;
    private TextView emptyTextView;

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof Host) {
            host = (Host) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_grupos_lista, container, false);
        Log.d(TAG, "onCreateView");
        emptyTextView = view.findViewById(R.id.gruposEmptyTextView);
        RecyclerView recyclerView = view.findViewById(R.id.gruposRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        carregarUsuario();
        carregarGrupos();
        return view;
    }

    private void carregarUsuario() {
        if (getActivity() == null) {
            return;
        }
        Object extra = getActivity().getIntent().getSerializableExtra(HomeActivityContract.EXTRA_USUARIO);
        if (extra instanceof Usuario) {
            usuario = (Usuario) extra;
            Log.d(TAG, "Usuario carregado id=" + usuario.getId());
        }
    }

    public void carregarGrupos() {
        if (usuario == null) {
            Log.w(TAG, "carregarGrupos ignorado - usuario nulo");
            return;
        }

        Log.d(TAG, "carregarGrupos start id_usuario=" + usuario.getId());
        executorService.execute(() -> {
            try {
                List<Grupo> grupos = grupoApiService.listarMeusGrupos(usuario.getId());
                mainHandler.post(() -> {
                    Log.d(TAG, "carregarGrupos success itens=" + grupos.size());
                    adapter.setItems(grupos);
                    emptyTextView.setVisibility(grupos.isEmpty() ? View.VISIBLE : View.GONE);
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarGrupos ApiException", exception);
                mainHandler.post(() -> Toast.makeText(requireContext(), mensagemOuPadrao(exception.getMessage(), R.string.groups_error_load), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarGrupos erro inesperado", throwable);
                mainHandler.post(() -> Toast.makeText(requireContext(), R.string.groups_error_load, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onVerMembros(Grupo grupo) {
        if (host != null) {
            host.onAbrirMembrosGrupo(grupo);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
        executorService.shutdown();
    }

    private String mensagemOuPadrao(String mensagem, int recursoPadrao) {
        if (mensagem == null || mensagem.trim().isEmpty()) {
            return getString(recursoPadrao);
        }
        return mensagem;
    }
}
