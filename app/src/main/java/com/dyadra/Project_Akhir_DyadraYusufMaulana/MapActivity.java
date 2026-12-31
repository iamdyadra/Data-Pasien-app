package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.LocationServices;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class MapActivity extends HalamanTerkunci {

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;

    // Titik awal sebelum lokasi pengguna diketahui: Jakarta
    private static final GeoPoint TITIK_AWAL = new GeoPoint(-6.2088, 106.8456);

    private MapView map;
    private MyLocationNewOverlay locationOverlay;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid", MODE_PRIVATE));
        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map);



        // 2. Dapatkan referensi MapView
        map = findViewById(R.id.map);
        map.setMultiTouchControls(true);
        map.getController().setZoom(15.0);

        // 3. Tambahkan overlay lokasi
        GpsMyLocationProvider locationProvider = new GpsMyLocationProvider(this);
        locationOverlay = new MyLocationNewOverlay(locationProvider, map);
        map.getOverlays().add(locationOverlay);

        // (Opsional) tambahkan tombol lokasi
        ImageButton btnMyLocation = findViewById(R.id.btnMyLocation);
        btnMyLocation.setOnClickListener(v -> {
            if (locationOverlay.getMyLocation() != null) {
                map.getController().animateTo(locationOverlay.getMyLocation());
                map.getController().setZoom(17.0);
            } else {
                Toast.makeText(this, "Lokasi belum tersedia", Toast.LENGTH_SHORT).show();
            }
        });

        // Peta tetap tampil walaupun izin lokasi ditolak.
        setupMap();
        if (hasPermissions()) {
            tampilkanLokasi();
        } else {
            requestPermissions();
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.map), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    protected void requestPermissions() {

        ActivityCompat.requestPermissions(this,
                new String[]{
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
        }, REQUEST_PERMISSIONS_REQUEST_CODE);

    }

    protected void setupMap(){

        IMapController mapController = map.getController();
        mapController.setZoom(15.0);
        mapController.setCenter(TITIK_AWAL);

        map.setTileSource(new OnlineTileSourceBase(
                "Esri Satellite",
                1, 20, 256, "",
                new String[]{"https://server.arcgisonline.com/ArcGIS/rest/services/World_Imagery/MapServer/tile/"}
        ) {
            @Override
            public String getTileURLString(long pMapTileIndex) {
                return getBaseUrl()
                        + MapTileIndex.getZoom(pMapTileIndex) + "/"
                        + MapTileIndex.getY(pMapTileIndex) + "/"
                        + MapTileIndex.getX(pMapTileIndex) + ".jpg";
            }
        });
    }

    @SuppressLint("MissingPermission") // hanya dipanggil setelah izin lokasi diberikan
    private void tampilkanLokasi() {
        locationOverlay.enableMyLocation();
        locationOverlay.enableFollowLocation();

        LocationServices.getFusedLocationProviderClient(this).getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        map.getController().setCenter(new GeoPoint(location.getLatitude(), location.getLongitude()));
                        map.getController().setZoom(17.0);
                    }
                });
    }

    protected boolean hasPermissions()
    {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                || ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults){

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == REQUEST_PERMISSIONS_REQUEST_CODE){
            if(hasPermissions()){
                Toast.makeText(this,"Izin lokasi diberikan",
                        Toast.LENGTH_SHORT).show();
                tampilkanLokasi();
            }else{
                Toast.makeText(this,"Izin lokasi ditolak",Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume(){
        super.onResume();
        map.onResume();
        if (hasPermissions()) {
            locationOverlay.enableMyLocation();
        }
    }

    @Override
    protected void onPause(){
        super.onPause();
        locationOverlay.disableMyLocation();
        map.onPause();
    }
}