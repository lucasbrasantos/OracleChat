package com.lbs.oraclechat.ui.feed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.Publicacao;

import java.util.ArrayList;
import java.util.List;

public class PublicacaoAdapter extends RecyclerView.Adapter<PublicacaoAdapter.ViewHolder> {

    public interface Listener {
        void onAbrirPublicacao(Publicacao publicacao);
        void onAbrirPerfilAutor(Publicacao publicacao);
        void onCurtir(Publicacao publicacao, int position);
    }

    private final List<Publicacao> publicacoes = new ArrayList<>();
    private final Listener listener;

    public PublicacaoAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Publicacao> items) {
        publicacoes.clear();
        if (items != null) {
            publicacoes.addAll(items);
        }
        notifyDataSetChanged();
    }

    public void addFirst(Publicacao publicacao) {
        publicacoes.add(0, publicacao);
        notifyItemInserted(0);
    }

    public void updateCurtida(int position, boolean curtido, int totalCurtidas) {
        if (position < 0 || position >= publicacoes.size()) {
            return;
        }
        Publicacao publicacao = publicacoes.get(position);
        publicacao.setCurtido(curtido);
        publicacao.setTotalCurtidas(totalCurtidas);
        notifyItemChanged(position);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_publicacao, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Publicacao publicacao = publicacoes.get(position);
        holder.autor.setText(formatarAutor(publicacao));
        holder.data.setText(publicacao.getDataPublicacao());
        holder.texto.setText(publicacao.getTexto());
        holder.curtir.setText((publicacao.isCurtido() ? "Curtido " : "Curtir ") + publicacao.getTotalCurtidas());
        holder.comentarios.setText("Comentarios " + publicacao.getTotalComentarios());
        holder.autor.setOnClickListener(view -> listener.onAbrirPerfilAutor(publicacao));
        holder.itemView.setOnClickListener(view -> listener.onAbrirPublicacao(publicacao));
        holder.comentarios.setOnClickListener(view -> listener.onAbrirPublicacao(publicacao));
        holder.curtir.setOnClickListener(view -> listener.onCurtir(publicacao, holder.getBindingAdapterPosition()));
    }

    @Override
    public int getItemCount() {
        return publicacoes.size();
    }

    private String formatarAutor(Publicacao publicacao) {
        String nome = publicacao.getAutorNome() == null ? "" : publicacao.getAutorNome();
        String apelido = publicacao.getAutorApelido() == null ? "" : publicacao.getAutorApelido();
        return nome + (apelido.isEmpty() ? "" : " @" + apelido);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView autor;
        final TextView data;
        final TextView texto;
        final Button curtir;
        final Button comentarios;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            autor = itemView.findViewById(R.id.publicacaoAutorTextView);
            data = itemView.findViewById(R.id.publicacaoDataTextView);
            texto = itemView.findViewById(R.id.publicacaoTextoTextView);
            curtir = itemView.findViewById(R.id.curtirButton);
            comentarios = itemView.findViewById(R.id.comentariosButton);
        }
    }
}
