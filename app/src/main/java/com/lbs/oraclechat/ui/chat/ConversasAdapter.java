package com.lbs.oraclechat.ui.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.ConversaDTO;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ConversasAdapter extends RecyclerView.Adapter<ConversasAdapter.ViewHolder> {

    public interface Listener {
        void onAbrirConversa(ConversaDTO conversa);
    }

    private final Listener listener;
    private final List<ConversaDTO> itens = new ArrayList<>();

    public ConversasAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ConversaDTO> conversas) {
        itens.clear();
        if (conversas != null) {
            itens.addAll(conversas);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_conversa, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ConversaDTO conversa = itens.get(position);
        holder.inicialTextView.setText(obterInicial(conversa.getNome()));
        holder.nomeTextView.setText(conversa.getNome());
        holder.apelidoTextView.setText(holder.itemView.getContext().getString(R.string.chat_user_label, conversa.getApelido()));
        holder.ultimaMensagemTextView.setText(conversa.getUltimaMensagem().isEmpty()
                ? holder.itemView.getContext().getString(R.string.chat_last_message_unknown)
                : conversa.getUltimaMensagem());
        holder.dataTextView.setText(ChatDateUtils.formatarMensagem(conversa.getUltimaData()));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAbrirConversa(conversa);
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
        final TextView ultimaMensagemTextView;
        final TextView dataTextView;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            inicialTextView = itemView.findViewById(R.id.conversaInicialTextView);
            nomeTextView = itemView.findViewById(R.id.conversaNomeTextView);
            apelidoTextView = itemView.findViewById(R.id.conversaApelidoTextView);
            ultimaMensagemTextView = itemView.findViewById(R.id.conversaUltimaMensagemTextView);
            dataTextView = itemView.findViewById(R.id.conversaDataTextView);
        }
    }
}
