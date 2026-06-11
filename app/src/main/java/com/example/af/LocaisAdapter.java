package com.example.af;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.af.dto.OverpassElement;
import java.util.List;

public class LocaisAdapter extends RecyclerView.Adapter<LocaisAdapter.LocalViewHolder> {

    private List<OverpassElement> listaLocais;

    public LocaisAdapter(List<OverpassElement> listaLocais) {
        this.listaLocais = listaLocais;
    }

    @NonNull
    @Override
    public LocalViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(android.R.layout.simple_list_item_2, parent, false);
        return new LocalViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull LocalViewHolder holder, int position) {
        OverpassElement local = listaLocais.get(position);

        holder.tvNome.setText(local.getNome());

        String subtitulo = String.format("%s • %.1f km", local.categoriaExibicao, local.distanciaKm);
        holder.tvDetalhes.setText(subtitulo);
    }

    @Override
    public int getItemCount() {
        return listaLocais != null ? listaLocais.size() : 0;
    }

    static class LocalViewHolder extends RecyclerView.ViewHolder {
        TextView tvNome;
        TextView tvDetalhes;

        public LocalViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNome = itemView.findViewById(android.R.id.text1);
            tvDetalhes = itemView.findViewById(android.R.id.text2);
        }
    }
}
