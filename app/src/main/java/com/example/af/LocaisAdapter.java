package com.example.af;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.af.dto.PontoSalvo;
import java.util.List;

public class LocaisAdapter extends RecyclerView.Adapter<LocaisAdapter.LocalViewHolder> {

    private List<PontoSalvo> listaLocais;
    private OnItemClickListener listener;

    // Interface para a MainActivity escutar os cliques
    public interface OnItemClickListener {
        void onItemClick(PontoSalvo local);
        void onItemLongClick(PontoSalvo local); // Preparado para o Delete no futuro
    }

    public LocaisAdapter(List<PontoSalvo> listaLocais, OnItemClickListener listener) {
        this.listaLocais = listaLocais;
        this.listener = listener;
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
        PontoSalvo local = listaLocais.get(position);

        holder.tvNome.setText(local.nome);

        String subtitulo = String.format("%s • Lat: %.4f | Lon: %.4f",
                local.categoria, local.latitude, local.longitude);
        holder.tvDetalhes.setText(subtitulo);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onItemClick(local);
            }
        });

        holder.itemView.setOnLongClickListener(v -> {
            if (listener != null) {
                listener.onItemLongClick(local);
            }
            return true;
        });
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