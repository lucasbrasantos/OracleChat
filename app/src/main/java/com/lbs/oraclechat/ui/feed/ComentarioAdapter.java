package com.lbs.oraclechat.ui.feed;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.lbs.oraclechat.R;
import com.lbs.oraclechat.model.ComentarioPublicacao;

import java.util.ArrayList;
import java.util.List;

public class ComentarioAdapter extends RecyclerView.Adapter<ComentarioAdapter.ViewHolder> {

    private final List<ComentarioPublicacao> comentarios = new ArrayList<>();

    public void setItems(List<ComentarioPublicacao> items) {
        comentarios.clear();
        if (items != null) {
            comentarios.addAll(items);
        }
        notifyDataSetChanged();
    }

    public void addItem(ComentarioPublicacao comentario) {
        comentarios.add(comentario);
        notifyItemInserted(comentarios.size() - 1);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_comentario, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ComentarioPublicacao comentario = comentarios.get(position);
        String apelido = comentario.getAutorApelido() == null ? "" : comentario.getAutorApelido();
        String nome = comentario.getAutorNome() == null ? "" : comentario.getAutorNome();
        holder.autor.setText(nome + (apelido.isEmpty() ? "" : " @" + apelido));
        holder.texto.setText(comentario.getTexto());
    }

    @Override
    public int getItemCount() {
        return comentarios.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView autor;
        final TextView texto;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            autor = itemView.findViewById(R.id.comentarioAutorTextView);
            texto = itemView.findViewById(R.id.comentarioTextoTextView);
        }
    }
}
