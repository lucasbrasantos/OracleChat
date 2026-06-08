package com.lbs.oraclechat.ui.chat;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.MensagemChatDTO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class MensagensAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_RECEBIDA = 0;
    private static final int TYPE_ENVIADA = 1;

    private final List<MensagemChatDTO> itens = new ArrayList<>();
    private final Set<String> ids = new HashSet<>();

    public void setItems(List<MensagemChatDTO> mensagens) {
        itens.clear();
        ids.clear();
        if (mensagens != null) {
            for (MensagemChatDTO mensagem : mensagens) {
                if (mensagem == null || mensagem.getId() == null || ids.contains(mensagem.getId())) {
                    continue;
                }
                itens.add(mensagem);
                ids.add(mensagem.getId());
            }
        }
        notifyDataSetChanged();
    }

    public int prependItems(List<MensagemChatDTO> mensagens) {
        List<MensagemChatDTO> novas = filtrarNovas(mensagens);
        if (novas.isEmpty()) {
            return 0;
        }

        itens.addAll(0, novas);
        for (MensagemChatDTO mensagem : novas) {
            if (mensagem.getId() != null) {
                ids.add(mensagem.getId());
            }
        }
        notifyItemRangeInserted(0, novas.size());
        return novas.size();
    }

    public int appendItems(List<MensagemChatDTO> mensagens) {
        List<MensagemChatDTO> novas = filtrarNovas(mensagens);
        if (novas.isEmpty()) {
            return 0;
        }

        int start = itens.size();
        itens.addAll(novas);
        for (MensagemChatDTO mensagem : novas) {
            if (mensagem.getId() != null) {
                ids.add(mensagem.getId());
            }
        }
        notifyItemRangeInserted(start, novas.size());
        return novas.size();
    }

    public void addItem(MensagemChatDTO mensagem) {
        if (mensagem == null || mensagem.getId() == null || ids.contains(mensagem.getId())) {
            return;
        }

        int position = itens.size();
        itens.add(mensagem);
        ids.add(mensagem.getId());
        notifyItemInserted(position);
    }

    public boolean containsId(String id) {
        return id != null && ids.contains(id);
    }

    public List<MensagemChatDTO> getItens() {
        return new ArrayList<>(itens);
    }

    @Override
    public int getItemViewType(int position) {
        return itens.get(position).isEnviadaPorMim() ? TYPE_ENVIADA : TYPE_RECEBIDA;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_ENVIADA) {
            View view = inflater.inflate(R.layout.item_mensagem_enviada, parent, false);
            return new EnviadaViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_mensagem_recebida, parent, false);
        return new RecebidaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MensagemChatDTO mensagem = itens.get(position);
        if (holder instanceof EnviadaViewHolder) {
            ((EnviadaViewHolder) holder).bind(mensagem);
            return;
        }

        if (holder instanceof RecebidaViewHolder) {
            ((RecebidaViewHolder) holder).bind(mensagem);
        }
    }

    @Override
    public int getItemCount() {
        return itens.size();
    }

    private List<MensagemChatDTO> filtrarNovas(List<MensagemChatDTO> mensagens) {
        List<MensagemChatDTO> novas = new ArrayList<>();
        if (mensagens == null) {
            return novas;
        }

        for (MensagemChatDTO mensagem : mensagens) {
            if (mensagem == null || mensagem.getId() == null || ids.contains(mensagem.getId())) {
                continue;
            }
            if (!ids.contains(mensagem.getId())) {
                ids.add(mensagem.getId());
                novas.add(mensagem);
            }
        }
        return novas;
    }

    static class EnviadaViewHolder extends RecyclerView.ViewHolder {
        private final TextView textoTextView;
        private final TextView dataTextView;

        EnviadaViewHolder(@NonNull View itemView) {
            super(itemView);
            textoTextView = itemView.findViewById(R.id.mensagemTextoTextView);
            dataTextView = itemView.findViewById(R.id.mensagemDataTextView);
        }

        void bind(MensagemChatDTO mensagem) {
            textoTextView.setText(mensagem.getTexto());
            dataTextView.setText(ChatDateUtils.formatarMensagem(mensagem.getDataMensagem()));
        }
    }

    static class RecebidaViewHolder extends RecyclerView.ViewHolder {
        private final TextView textoTextView;
        private final TextView dataTextView;

        RecebidaViewHolder(@NonNull View itemView) {
            super(itemView);
            textoTextView = itemView.findViewById(R.id.mensagemTextoTextView);
            dataTextView = itemView.findViewById(R.id.mensagemDataTextView);
        }

        void bind(MensagemChatDTO mensagem) {
            textoTextView.setText(mensagem.getTexto());
            dataTextView.setText(ChatDateUtils.formatarMensagem(mensagem.getDataMensagem()));
        }
    }
}
