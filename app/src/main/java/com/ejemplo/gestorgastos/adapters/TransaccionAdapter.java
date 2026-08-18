package com.ejemplo.gestorgastos.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ejemplo.gestorgastos.R;
import com.ejemplo.gestorgastos.models.Transaccion; // Importación corregida

import java.util.List;

public class TransaccionAdapter extends RecyclerView.Adapter<TransaccionAdapter.ViewHolder> {

    private List<Transaccion> lista;
    private OnItemClickListener listener;

    public interface OnItemClickListener {
        void onEdit(Transaccion transaccion);
        void onDelete(Transaccion transaccion);
    }

    public TransaccionAdapter(List<Transaccion> lista, OnItemClickListener listener) {
        this.lista = lista;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_transaccion, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Transaccion transaccion = lista.get(position);

        holder.tvConcepto.setText(transaccion.getConcepto());
        holder.tvMonto.setText(String.valueOf(transaccion.getMonto()));
        holder.tvTipo.setText(transaccion.getTipo());

        holder.btnEditar.setOnClickListener(v -> listener.onEdit(transaccion));
        holder.btnEliminar.setOnClickListener(v -> listener.onDelete(transaccion));
    }

    @Override
    public int getItemCount() {
        return lista.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvConcepto, tvMonto, tvTipo;
        ImageButton btnEditar, btnEliminar;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            // Asegúrate de que estos IDs coincidan con los de tu archivo item_transaccion.xml
            tvConcepto = itemView.findViewById(R.id.tvConcepto);
            tvMonto = itemView.findViewById(R.id.tvMonto);
            tvTipo = itemView.findViewById(R.id.tvTipo);
            btnEditar = itemView.findViewById(R.id.btnEditar);
            btnEliminar = itemView.findViewById(R.id.btnEliminar);
        }
    }
}