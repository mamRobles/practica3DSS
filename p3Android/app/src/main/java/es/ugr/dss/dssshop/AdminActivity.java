package es.ugr.dss.dssshop;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import es.ugr.dss.dssshop.adapter.AdminProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
public class AdminActivity extends AppCompatActivity {
    public static final String EXTRA_CRED = "es.ugr.dss.dssshop.EXTRA_CRED";
    public static final String EXTRA_USER = "es.ugr.dss.dssshop.EXTRA_USER";
    private String credenciales;
    private RecyclerView recyclerAdmin;
    private EditText editNombre;
    private EditText editPrecio;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        credenciales = getIntent().getStringExtra(EXTRA_CRED);
        String usuario = getIntent().getStringExtra(EXTRA_USER);
        if (credenciales == null || credenciales.isEmpty()) {
            finish();
            return;
        }
        setContentView(R.layout.activity_admin);
        TextView txtTitulo = findViewById(R.id.txtTituloAdmin);
        txtTitulo.setText("Gestión de productos (" + usuario + ")");
        editNombre = findViewById(R.id.editNombreProducto);
        editPrecio = findViewById(R.id.editPrecioProducto);
        recyclerAdmin = findViewById(R.id.recyclerAdmin);
        recyclerAdmin.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.btnAniadirProducto).setOnClickListener(v -> aniadirProducto());
        findViewById(R.id.btnVolverAdmin).setOnClickListener(v -> finish());
        cargarProductos();
    }
    private boolean activityCerrada() {
        return isFinishing() || isDestroyed();
    }
    private void cargarProductos() {
        ApiClient.getProductApi().getProducts()
                .enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call,
                                           Response<List<Product>> response) {
                        if (activityCerrada()) return;
                        if (response.isSuccessful() && response.body() != null) {
                            recyclerAdmin.setAdapter(
                                    new AdminProductAdapter(response.body(), AdminActivity.this::confirmarEliminar));
                        } else {
                            manejarError(response.code());
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable error) {
                        if (activityCerrada()) return;
                        mostrarError("No se pudo conectar con el servidor: " + error.getMessage());
                    }
                });
    }
    private void aniadirProducto() {
        String nombre = editNombre.getText().toString().trim();
        String precioTexto = editPrecio.getText().toString().trim().replace(',', '.');
        boolean valido = true;
        if (nombre.isEmpty()) {
            editNombre.setError("El nombre es obligatorio");
            valido = false;
        }
        Double precio = null;
        try {
            precio = Double.parseDouble(precioTexto);
        } catch (NumberFormatException ignored) {
        }
        if (precio == null || precio.isNaN() || precio.isInfinite()) {
            editPrecio.setError("Introduce un precio numérico");
            valido = false;
        } else if (precio < 0) {
            editPrecio.setError("El precio no puede ser negativo");
            valido = false;
        }
        if (!valido) return;
        Map<String, Object> body = new HashMap<>();
        body.put("name", nombre);
        body.put("price", precio);
        ApiClient.getProductApi()
                .addProduct(credenciales, body)
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {
                        if (activityCerrada()) return;
                        if (response.isSuccessful()) {
                            String creado = response.body() != null ? response.body().getName() : nombre;
                            Toast.makeText(AdminActivity.this,
                                    "Producto añadido: " + creado, Toast.LENGTH_SHORT).show();
                            editNombre.setText("");
                            editPrecio.setText("");
                            editNombre.setError(null);
                            editPrecio.setError(null);
                            cargarProductos();
                        } else {
                            manejarError(response.code());
                        }
                    }
                    @Override
                    public void onFailure(Call<Product> call, Throwable error) {
                        if (activityCerrada()) return;
                        mostrarError("No se pudo conectar con el servidor: " + error.getMessage());
                    }
                });
    }
    private void confirmarEliminar(Product p) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar producto")
                .setMessage("¿Seguro que quieres eliminar \"" + p.getName() + "\"?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarProducto(p))
                .show();
    }
    private void eliminarProducto(Product p) {
        ApiClient.getProductApi()
                .deleteProduct(credenciales, p.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (activityCerrada()) return;
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminActivity.this,
                                    "Producto eliminado: " + p.getName(), Toast.LENGTH_SHORT).show();
                            cargarProductos();
                        } else {
                            manejarError(response.code());
                        }
                    }
                    @Override
                    public void onFailure(Call<Void> call, Throwable error) {
                        if (activityCerrada()) return;
                        mostrarError("No se pudo conectar con el servidor: " + error.getMessage());
                    }
                });
    }
    private void manejarError(int code) {
        switch (code) {
            case 401:
                volverAlCatalogo("Usuario o contraseña incorrectos");
                break;
            case 403:
                volverAlCatalogo("No tienes permisos de administración");
                break;
            case 404:
                mostrarError("El producto ya no existe");
                cargarProductos();
                break;
            case 400:
                mostrarError("Datos no válidos");
                break;
            default:
                mostrarError("HTTP " + code);
        }
    }
    private void volverAlCatalogo(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Acceso denegado")
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton("OK", (dialog, which) -> finish())
                .show();
    }
    private void mostrarError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Error en la gestión de productos")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}