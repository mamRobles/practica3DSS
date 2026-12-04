package es.ugr.dss.dssshop;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import es.ugr.dss.dssshop.adapter.ProductAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Product;
import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerProducts;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        recyclerProducts = findViewById(R.id.recyclerProducts);
        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));
        Button btnVerCarrito = findViewById(R.id.btnVerCarrito);
        btnVerCarrito.setOnClickListener(v->
                startActivity(new Intent(MainActivity.this, CartActivity.class)));
        findViewById(R.id.btnVerTiendas).setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, MapActivity.class)));
        findViewById(R.id.btnGestionProductos).setOnClickListener(v -> mostrarDialogoGestion());
    }
    @Override
    protected void onResume() {
        super.onResume();
        loadProducts();
    }
    // Comprueba si el usuario es ADMIN antes de abrir la gestión.
    // Envía un POST /api/products con cuerpo vacío. Spring Security comprueba el rol
    // antes de llegar al controlador, y el controlador rechaza el cuerpo sin crear nada:
    //   400 -> autenticado y ADMIN | 403 -> autenticado sin permisos | 401 -> credenciales incorrectas
    private void verificarAdmin(String username, String credenciales) {
        ApiClient.getProductApi()
                .addProduct(credenciales, new HashMap<>())
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {
                        if (isFinishing() || isDestroyed()) return;
                        switch (response.code()) {
                            case 400:
                                Intent intent = new Intent(MainActivity.this, AdminActivity.class);
                                intent.putExtra(AdminActivity.EXTRA_CRED, credenciales);
                                intent.putExtra(AdminActivity.EXTRA_USER, username);
                                startActivity(intent);
                                break;
                            case 401:
                                mostrarAccesoDenegado("Usuario o contraseña incorrectos");
                                break;
                            case 403:
                                mostrarAccesoDenegado("No tienes permisos de administración");
                                break;
                            default:
                                mostrarAccesoDenegado("El servidor respondió con el código HTTP " + response.code());
                        }
                    }
                    @Override
                    public void onFailure(Call<Product> call, Throwable error) {
                        if (isFinishing() || isDestroyed()) return;
                        mostrarAccesoDenegado("No se pudo conectar con el servidor: " + error.getMessage());
                    }
                });
    }

    private void mostrarAccesoDenegado(String mensaje) {
        new AlertDialog.Builder(this)
                .setTitle("Acceso denegado")
                .setMessage(mensaje)
                .setPositiveButton("OK", null)
                .show();
    }
    private void mostrarDialogoGestion() {
        EditText inputUsername = new EditText(this);
        inputUsername.setHint("Usuario");
        inputUsername.setSingleLine(true);
        EditText inputPassword = new EditText(this);
        inputPassword.setHint("Contraseña");
        inputPassword.setSingleLine(true);
        inputPassword.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_VARIATION_PASSWORD);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (
                20 * getResources().getDisplayMetrics().density);
        layout.setPadding(padding, 0, padding, 0);
        layout.addView(inputUsername);
        layout.addView(inputPassword);
        new AlertDialog.Builder(this)
                .setTitle("Gestión de productos")
                .setMessage("Introduce tus credenciales de administración")
                .setView(layout)
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Entrar", (dialog, which) -> {
                    String username =
                            inputUsername.getText().toString().trim();
                    String password =
                            inputPassword.getText().toString();
                    if (username.isEmpty() || password.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Usuario y contraseña son obligatorios",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }
                    verificarAdmin(username, Credentials.basic(username, password));
                })
                .show();
    }
    private void loadProducts() {
        ApiClient.getProductApi().getProducts()
                .enqueue(new Callback<List<Product>>() {
                    @Override
                    public void onResponse(Call<List<Product>> call,
                                           Response<List<Product>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            List<Product> products = response.body();
                            recyclerProducts.setAdapter(new ProductAdapter(products));
                        } else {
                            Toast.makeText(MainActivity.this,
                                    "HTTP " + response.code(), Toast.LENGTH_LONG).show();
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Product>> call, Throwable error) {
                        Log.e("DSSShop", "Fallo de red", error);
                        Toast.makeText(MainActivity.this,
                                "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}