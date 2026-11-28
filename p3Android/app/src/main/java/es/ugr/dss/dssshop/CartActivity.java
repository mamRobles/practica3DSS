package es.ugr.dss.dssshop;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import es.ugr.dss.dssshop.adapter.CartAdapter;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Cart;
import es.ugr.dss.dssshop.model.Product;
import okhttp3.Credentials;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CartActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        TextView txtTotal = findViewById(R.id.txtTotal);
        RecyclerView recyclerCart = findViewById(R.id.recyclerCart);
        recyclerCart.setLayoutManager(new LinearLayoutManager(this));
        recyclerCart.setAdapter(new CartAdapter(txtTotal));

        Button btnCheckout = findViewById(R.id.btnCheckout);
        btnCheckout.setOnClickListener(v -> {
            if (Cart.getItems().isEmpty()) {
                Toast.makeText(this, "El carrito está vacío", Toast.LENGTH_SHORT).show();
                return;
            }
            showCheckoutDialog();
        });

        Button btnVolver = findViewById(R.id.btnVolverCatalogo);
        btnVolver.setOnClickListener(v -> finish());
    }

    private void showCheckoutDialog() {

        EditText inputUsername = new EditText(this);
        inputUsername.setHint("Username");
        inputUsername.setSingleLine(true);

        EditText inputPassword = new EditText(this);
        inputPassword.setHint("Password");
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
                .setTitle("Checkout authentication")
                .setMessage(
                        "Enter your Spring Boot shop credentials")
                .setView(layout)
                .setNegativeButton("Cancel", null)
                .setPositiveButton("Continue", (dialog, which) -> {

                    String username =
                            inputUsername.getText().toString().trim();

                    String password =
                            inputPassword.getText().toString();

                    if (username.isEmpty() || password.isEmpty()) {
                        Toast.makeText(
                                this,
                                "Username and password are required",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    sendOrder(username, password);
                })
                .show();
    }

    private void sendOrder(String username, String password) {
        List<Map<String, Long>> items = new ArrayList<>();
        for (int i = 0; i < Cart.getItems().size(); i++) {
            items.add(Collections.singletonMap("productId", Cart.getItems().get(i).getId()));
        }
        Map<String, Object> request = new HashMap<>();
        request.put("items", items);

        ApiClient.getProductApi()
                .checkout(Credentials.basic(username, password), request)
                .enqueue(new Callback<Map<String, Object>>() {
                    @Override
                    public void onResponse(Call<Map<String, Object>> call,
                                           Response<Map<String, Object>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            StringBuilder detalle = new StringBuilder();
                            detalle.append("Usuario: ")
                                    .append(response.body().get("username"))
                                    .append("\n\n");
                            for (int i = 0; i < Cart.getItems().size(); i++) {
                                Product p = Cart.getItems().get(i);
                                detalle.append(p.getName())
                                        .append(String.format(Locale.getDefault(),
                                                ": %.2f EUR\n", p.getPrice()));
                            }
                            detalle.append(String.format(Locale.getDefault(),
                                    "\nTotal: %.2f EUR", response.body().get("total")));

                            Cart.clear();

                            new AlertDialog.Builder(CartActivity.this)
                                    .setTitle("Compra realizada")
                                    .setMessage(detalle.toString())
                                    .setCancelable(false)
                                    .setPositiveButton("OK", (dialog, which) -> finish())
                                    .show();
                        } else if (response.code() == 401) {
                            showError("Usuario o contraseña incorrectos");
                        } else {
                            showError("El servidor respondió con el código HTTP " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<Map<String, Object>> call, Throwable error) {
                        showError("No se pudo conectar con el servidor: " + error.getMessage());
                    }
                });
    }

    private void showError(String message) {
        new AlertDialog.Builder(this)
                .setTitle("Error en la compra")
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }
}