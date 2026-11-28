package es.ugr.dss.dssshop.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Cart;
import es.ugr.dss.dssshop.model.Product;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {
    private final TextView txtTotal;
    public CartAdapter(TextView txtTotal) {
        this.txtTotal = txtTotal;
        actualizarTotal();
    }
    private void actualizarTotal(){
        txtTotal.setText(String.format(Locale.getDefault(), "Total: %.2f EUR", Cart.getTotal()));
    }
    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new CartViewHolder(row);
    }
    @Override
    public void onBindViewHolder(CartViewHolder holder, int position) {
        Product p = Cart.getItems().get(position);
        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f EUR", p.getPrice()));
        holder.btnQuitar.setOnClickListener(v -> {
            Cart.remove(holder.getBindingAdapterPosition());
            notifyDataSetChanged(); // esto avisa al recycler view de los cambio sdel carrito y repinta la lista
            actualizarTotal();
        });
    }

    @Override
    public int getItemCount() {
        return Cart.getItems().size();
    }
    static class CartViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtPrice;
        final Button btnQuitar;

        CartViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName  = itemView.findViewById(R.id.txtCartNombre);
            txtPrice = itemView.findViewById(R.id.txtCartPrice);
            btnQuitar   = itemView.findViewById(R.id.btnQuitar);
        }
    }
}