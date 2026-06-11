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
import com.lbs.oraclechat.model.ConviteGrupo;
import com.lbs.oraclechat.model.Usuario;
import com.lbs.oraclechat.ui.auth.HomeActivityContract;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConvitesGruposFragment extends Fragment implements ConvitesGrupoAdapter.Listener {

    private static final String TAG = "OracleChatConvitesGrupo";

    public interface Host {
        void onConvitesAlterados();
    }

    private final GrupoApiService grupoApiService = new GrupoApiService();
    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());
    private final ConvitesGrupoAdapter adapter = new ConvitesGrupoAdapter(this);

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
        View view = inflater.inflate(R.layout.fragment_convites_grupo, container, false);
        Log.d(TAG, "onCreateView");
        emptyTextView = view.findViewById(R.id.convitesEmptyTextView);
        RecyclerView recyclerView = view.findViewById(R.id.convitesRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);
        carregarUsuario();
        carregarConvites();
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

    public void carregarConvites() {
        if (usuario == null) {
            Log.w(TAG, "carregarConvites ignorado - usuario nulo");
            return;
        }

        Log.d(TAG, "carregarConvites start id_usuario=" + usuario.getId());
        executorService.execute(() -> {
            try {
                List<ConviteGrupo> convites = grupoApiService.listarConvitesGrupoRecebidos(usuario.getId());
                mainHandler.post(() -> {
                    Log.d(TAG, "carregarConvites success itens=" + convites.size());
                    adapter.setItems(convites);
                    emptyTextView.setVisibility(convites.isEmpty() ? View.VISIBLE : View.GONE);
                });
            } catch (ApiException exception) {
                Log.e(TAG, "carregarConvites ApiException", exception);
                mainHandler.post(() -> Toast.makeText(requireContext(), mensagemOuPadrao(exception.getMessage(), R.string.groups_error_load), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "carregarConvites erro inesperado", throwable);
                mainHandler.post(() -> Toast.makeText(requireContext(), R.string.groups_error_load, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onAceitar(ConviteGrupo convite) {
        if (usuario == null) {
            return;
        }

        Log.d(TAG, "onAceitar id_convite=" + convite.getId());
        executorService.execute(() -> {
            try {
                grupoApiService.aceitarConviteGrupo(convite.getId(), usuario.getId());
                mainHandler.post(() -> {
                    carregarConvites();
                    if (host != null) {
                        host.onConvitesAlterados();
                    }
                    Toast.makeText(requireContext(), R.string.groups_invite_accepted, Toast.LENGTH_SHORT).show();
                });
            } catch (ApiException exception) {
                Log.e(TAG, "onAceitar ApiException", exception);
                mainHandler.post(() -> Toast.makeText(requireContext(), mensagemOuPadrao(exception.getMessage(), R.string.groups_error_load), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "onAceitar erro inesperado", throwable);
                mainHandler.post(() -> Toast.makeText(requireContext(), R.string.groups_error_load, Toast.LENGTH_SHORT).show());
            }
        });
    }

    @Override
    public void onRecusar(ConviteGrupo convite) {
        Log.d(TAG, "onRecusar id_convite=" + convite.getId());
        executorService.execute(() -> {
            try {
                grupoApiService.recusarConviteGrupo(convite.getId());
                mainHandler.post(() -> {
                    carregarConvites();
                    if (host != null) {
                        host.onConvitesAlterados();
                    }
                    Toast.makeText(requireContext(), R.string.groups_invite_rejected, Toast.LENGTH_SHORT).show();
                });
            } catch (ApiException exception) {
                Log.e(TAG, "onRecusar ApiException", exception);
                mainHandler.post(() -> Toast.makeText(requireContext(), mensagemOuPadrao(exception.getMessage(), R.string.groups_error_load), Toast.LENGTH_SHORT).show());
            } catch (Throwable throwable) {
                Log.e(TAG, "onRecusar erro inesperado", throwable);
                mainHandler.post(() -> Toast.makeText(requireContext(), R.string.groups_error_load, Toast.LENGTH_SHORT).show());
            }
        });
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
