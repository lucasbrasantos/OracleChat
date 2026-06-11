package com.lbs.oraclechat.ui.group;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.Grupo;

import java.util.ArrayList;
import java.util.List;

public class GruposAdapter extends RecyclerView.Adapter<GruposAdapter.ViewHolder> {

    public interface Listener {
        void onVerMembros(Grupo grupo);
    }

    private final List<Grupo> grupos = new ArrayList<>();
    private final Listener listener;

    public GruposAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Grupo> items) {
        grupos.clear();
        if (items != null) {
            grupos.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_grupo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Grupo grupo = grupos.get(position);
        holder.nome.setText(grupo.getNome());
        holder.descricao.setText(grupo.getDescricao());
        holder.verMembros.setOnClickListener(v -> {
            if (listener != null) {
                listener.onVerMembros(grupo);
            }
        });
    }

    @Override
    public int getItemCount() {
        return grupos.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView nome;
        final TextView descricao;
        final Button verMembros;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nome = itemView.findViewById(R.id.grupoNomeTextView);
            descricao = itemView.findViewById(R.id.grupoDescricaoTextView);
            verMembros = itemView.findViewById(R.id.botaoVerMembros);
        }
    }
}
