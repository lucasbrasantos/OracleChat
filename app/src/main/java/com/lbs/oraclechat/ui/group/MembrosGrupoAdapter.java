package com.lbs.oraclechat.ui.group;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.MembroGrupo;
import com.lbs.oraclechat.ui.chat.ChatDateUtils;

import java.util.ArrayList;
import java.util.List;

public class MembrosGrupoAdapter extends RecyclerView.Adapter<MembrosGrupoAdapter.ViewHolder> {

    public interface Listener {
        void onSelecionarMembro(MembroGrupo membro);
    }

    private final List<MembroGrupo> membros = new ArrayList<>();
    private final Listener listener;

    public MembrosGrupoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<MembroGrupo> items) {
        membros.clear();
        if (items != null) {
            membros.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_membro_grupo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        MembroGrupo membro = membros.get(position);
        holder.inicial.setText(obterInicial(membro.getNome()));
        holder.nome.setText(membro.getNome());
        holder.apelido.setText(holder.itemView.getContext().getString(R.string.chat_user_label, membro.getApelido()));
        holder.entrada.setText(ChatDateUtils.formatarMensagem(membro.getDataEntrada()));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSelecionarMembro(membro);
            }
        });
    }

    @Override
    public int getItemCount() {
        return membros.size();
    }

    private String obterInicial(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            return "?";
        }
        return String.valueOf(Character.toUpperCase(nome.trim().charAt(0)));
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView inicial;
        final TextView nome;
        final TextView apelido;
        final TextView entrada;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            inicial = itemView.findViewById(R.id.membroInicialTextView);
            nome = itemView.findViewById(R.id.membroNomeTextView);
            apelido = itemView.findViewById(R.id.membroApelidoTextView);
            entrada = itemView.findViewById(R.id.membroEntradaTextView);
        }
    }
}
