package com.lbs.oraclechat.ui.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.Usuario;

import java.util.ArrayList;
import java.util.List;

public class UsuariosAdapter extends RecyclerView.Adapter<UsuariosAdapter.ViewHolder> {

    public interface Listener {
        void onSelecionarUsuario(Usuario usuario);
    }

    private final Listener listener;
    private final List<Usuario> itens = new ArrayList<>();

    public UsuariosAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Usuario> usuarios) {
        itens.clear();
        if (usuarios != null) {
            itens.addAll(usuarios);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_usuario, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Usuario usuario = itens.get(position);
        holder.inicialTextView.setText(obterInicial(usuario.getNome()));
        holder.nomeTextView.setText(usuario.getNome());
        holder.apelidoTextView.setText(holder.itemView.getContext().getString(R.string.chat_user_label, usuario.getApelido()));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSelecionarUsuario(usuario);
            }
        });
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    private String obterInicial(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return "?";
        }
        return String.valueOf(Character.toUpperCase(nome.trim().charAt(0)));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView inicialTextView;
        final TextView nomeTextView;
        final TextView apelidoTextView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            inicialTextView = itemView.findViewById(R.id.usuarioInicialTextView);
            nomeTextView = itemView.findViewById(R.id.usuarioNomeTextView);
            apelidoTextView = itemView.findViewById(R.id.usuarioApelidoTextView);
        }
    }
}
