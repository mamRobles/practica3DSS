package es.ugr.dss.dssshop;

import android.Manifest;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import org.osmdroid.config.Configuration;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;
import java.util.List;
import es.ugr.dss.dssshop.api.ApiClient;
import es.ugr.dss.dssshop.model.Store;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MapActivity extends AppCompatActivity {
    private MapView map;
    private MyLocationNewOverlay miUbicacion;
    //Primero pedimos los permisos de ubicación al usuario de la aplicación.
    private final ActivityResultLauncher<String[]> pedirPermisos = registerForActivityResult(
            new ActivityResultContracts.RequestMultiplePermissions(),
            res -> { if (res.containsValue(true)) miUbicacion.enableMyLocation(); });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Configuration.getInstance().setUserAgentValue(getPackageName()); // obligatorio para los servidores de OSM
        setContentView(R.layout.activity_map);
        findViewById(R.id.btnVolverProductos).setOnClickListener(v -> finish());

        map = findViewById(R.id.map);
        map.setMultiTouchControls(true);
        map.getController().setZoom(13.0);
        map.getController().setCenter(new GeoPoint(37.1765, -3.5966)); // Granada

        miUbicacion = new MyLocationNewOverlay(new GpsMyLocationProvider(this), map);
        map.getOverlays().add(miUbicacion);
        pedirPermisos.launch(new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION});

        cargarTiendas();
    }
    //aquí pedimos el json del /api/stores y añadimos marcadores al mapa de las tiendas
    private void cargarTiendas() {
        ApiClient.getProductApi().getStores().enqueue(new Callback<List<Store>>() {
            @Override
            public void onResponse(Call<List<Store>> call, Response<List<Store>> response) {
                if (!response.isSuccessful() || response.body() == null) {
                    Toast.makeText(MapActivity.this, "HTTP " + response.code(), Toast.LENGTH_LONG).show();
                    return;
                }
                for (Store s : response.body()) {
                    Marker m = new Marker(map);
                    m.setPosition(new GeoPoint(s.getLat(), s.getLon()));
                    m.setTitle(s.getName());
                    m.setOnMarkerClickListener((marker, mapView) -> { mostrarIndicaciones(s); return true; });
                    map.getOverlays().add(m);
                }
                map.invalidate();
            }

            @Override
            public void onFailure(Call<List<Store>> call, Throwable error) {
                Toast.makeText(MapActivity.this, "Error: " + error.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }
    // mostrar indicaciones usa openstreetmap para llegar a las ubicaciones seleccionadas.
    private void mostrarIndicaciones(Store s) {
        GeoPoint yo = miUbicacion.getMyLocation(); // null si aún no hay ubicación
        String origen = (yo == null) ? "" : yo.getLatitude() + "," + yo.getLongitude();
        String url = "https://www.openstreetmap.org/directions?engine=fossgis_osrm_car&route="
                + origen + ";" + s.getLat() + "," + s.getLon();
        new AlertDialog.Builder(this)
                .setTitle(s.getName())
                .setMessage("¿Quieres ver cómo llegar a esta tienda?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Cómo llegar", (d, w) ->
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))))
                .show();
    }

    @Override protected void onResume() { super.onResume(); map.onResume(); }
    @Override protected void onPause()  { super.onPause();  map.onPause(); }
}