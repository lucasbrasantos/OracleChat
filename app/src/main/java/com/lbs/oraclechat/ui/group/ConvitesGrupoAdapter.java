package com.lbs.oraclechat.ui.group;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.ConviteGrupo;

import java.util.ArrayList;
import java.util.List;

public class ConvitesGrupoAdapter extends RecyclerView.Adapter<ConvitesGrupoAdapter.ViewHolder> {

    public interface Listener {
        void onAceitar(ConviteGrupo convite);
        void onRecusar(ConviteGrupo convite);
    }

    private final List<ConviteGrupo> convites = new ArrayList<>();
    private final Listener listener;

    public ConvitesGrupoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<ConviteGrupo> items) {
        convites.clear();
        if (items != null) {
            convites.addAll(items);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_convite_grupo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ConviteGrupo convite = convites.get(position);
        holder.nomeGrupo.setText(convite.getNomeGrupo());
        holder.remetente.setText(holder.itemView.getContext().getString(R.string.groups_invite_from, convite.getNomeRemetente()));
        holder.texto.setText(convite.getTexto());
        holder.aceitar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAceitar(convite);
            }
        });
        holder.recusar.setOnClickListener(v -> {
            if (listener != null) {
                listener.onRecusar(convite);
            }
        });
    }

    @Override
    public int getItemCount() {
        return convites.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView nomeGrupo;
        final TextView remetente;
        final TextView texto;
        final Button aceitar;
        final Button recusar;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            nomeGrupo = itemView.findViewById(R.id.conviteGrupoNomeTextView);
            remetente = itemView.findViewById(R.id.conviteGrupoRemetenteTextView);
            texto = itemView.findViewById(R.id.conviteGrupoTextoTextView);
            aceitar = itemView.findViewById(R.id.botaoAceitarConvite);
            recusar = itemView.findViewById(R.id.botaoRecusarConvite);
        }
    }
}
