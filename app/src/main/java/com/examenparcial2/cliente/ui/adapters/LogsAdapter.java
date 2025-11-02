package com.examenparcial2.cliente.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.examenparcial2.cliente.R;
import com.examenparcial2.cliente.data.entities.LogApp;

import java.util.List;

public class LogsAdapter extends RecyclerView.Adapter<LogsAdapter.LogViewHolder> {

    private final List<LogApp> listaLogs;

    public LogsAdapter(List<LogApp> listaLogs) {
        this.listaLogs = listaLogs;
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_log, parent, false);
        return new LogViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        LogApp log = listaLogs.get(position);
        holder.tvFecha.setText(log.fechaHora);
        holder.tvDescripcion.setText(log.descripcionError);
        holder.tvClase.setText(log.claseOrigen);
    }

    @Override
    public int getItemCount() {
        return listaLogs.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        TextView tvFecha, tvDescripcion, tvClase;

        public LogViewHolder(@NonNull View itemView) {
            super(itemView);
            tvFecha = itemView.findViewById(R.id.tvFecha);
            tvDescripcion = itemView.findViewById(R.id.tvDescripcion);
            tvClase = itemView.findViewById(R.id.tvClase);
        }
    }
}

