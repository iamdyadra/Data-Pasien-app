package com.dyadra.Project_Akhir_DyadraYusufMaulana;

import android.Manifest;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.osmdroid.api.IMapController;
import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.OnlineTileSourceBase;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.util.MapTileIndex;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class MapActivity extends AppCompatActivity {

    private static final int REQUEST_PERMISSIONS_REQUEST_CODE = 1;

    private MapView map;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        Configuration.getInstance().load(getApplicationContext(), getSharedPreferences("osmdroid",MODE_PRIVATE));

        setContentView(R.layout.activity_map);



        // 2. Dapatkan referensi MapView
        map = findViewById(R.id.map);
        map.setMultiTouchControls(true);
        map.getController().setZoom(15.0);

        // 3. Tambahkan overlay lokasi
        GpsMyLocationProvider locationProvider = new GpsMyLocationProvider(this);
        MyLocationNewOverlay locationOverlay = new MyLocationNewOverlay(locationProvider, map);
        locationOverlay.enableMyLocation();         // aktifkan GPS
        locationOverlay.enableFollowLocation();     // auto-center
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

        if(!hasPermissions()){
            requestPermissions();
        }else{
            setupMap();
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
        FusedLocationProviderClient fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusedLocationClient.getLastLocation()
                .addOnSuccessListener(location -> {
                    if (location != null) {
                        double latitude = location.getLatitude();
                        double longitude = location.getLongitude();

                        GeoPoint currentPoint = new GeoPoint(latitude, longitude);

                        // Contoh: atur peta ke posisi ini
                        map.getController().setCenter(currentPoint);
                        map.getController().setZoom(17.0);
                    } else {
                        GeoPoint startPoint = new GeoPoint(-6.2088, 106.8456);
                        mapController.setCenter(startPoint);
                        map.getController().setZoom(15.0);


                    }
                });

    }


    protected boolean hasPermissions()
    {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults){

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if(requestCode == REQUEST_PERMISSIONS_REQUEST_CODE){
            if(grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED){
                Toast.makeText(this,"Izin lokasi diberikan",
                        Toast.LENGTH_SHORT).show();
                setupMap();
            }else{
                Toast.makeText(this,"Izin lokasi ditolak",Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onResume(){
        super.onResume();
        map.onResume();
    }

    protected void onPause(){
        super.onPause();
        map.onPause();
    }
}