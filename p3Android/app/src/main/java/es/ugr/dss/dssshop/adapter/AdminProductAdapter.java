package es.ugr.dss.dssshop.adapter;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.Locale;
import es.ugr.dss.dssshop.R;
import es.ugr.dss.dssshop.model.Product;
public class AdminProductAdapter extends RecyclerView.Adapter<AdminProductAdapter.AdminViewHolder> {
    public interface OnEliminar {
        void onEliminar(Product p);
    }
    private final List<Product> products;
    private final OnEliminar listener;
    public AdminProductAdapter(List<Product> products, OnEliminar listener) {
        this.products = products;
        this.listener = listener;
    }
    @NonNull
    @Override
    public AdminViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View row = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new AdminViewHolder(row);
    }
    @Override
    public void onBindViewHolder(@NonNull AdminViewHolder holder, int position) {
        Product p = products.get(position);
        holder.txtName.setText(p.getName());
        holder.txtPrice.setText(String.format(Locale.getDefault(), "%.2f EUR", p.getPrice()));
        holder.btnEliminar.setOnClickListener(v -> listener.onEliminar(p));
    }
    @Override
    public int getItemCount() {
        return products.size();
    }
    static class AdminViewHolder extends RecyclerView.ViewHolder {
        final TextView txtName;
        final TextView txtPrice;
        final Button btnEliminar;
        AdminViewHolder(@NonNull View itemView) {
            super(itemView);
            txtName     = itemView.findViewById(R.id.txtProductoNombre);
            txtPrice    = itemView.findViewById(R.id.txtProductoPrice);
            btnEliminar = itemView.findViewById(R.id.btnAniadirCarrito);
            btnEliminar.setText("Eliminar");
        }
    }
}