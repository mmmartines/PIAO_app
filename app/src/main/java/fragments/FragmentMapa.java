package fragments;

import android.Manifest;
import android.app.Fragment;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.v4.app.ActivityCompat;
import android.support.v4.content.ContextCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import adapters.Linha;

import com.example.tads.piao.MainActivity;
import com.example.tads.piao.R;

import adapters.Rota;

import com.google.android.gms.common.api.GoogleApiClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.MapFragment;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.gms.maps.model.PolylineOptions;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

//http://javapapers.com/android/get-current-location-in-android/
public class FragmentMapa extends Fragment implements OnMapReadyCallback,
        GoogleMap.OnMyLocationButtonClickListener,
        ActivityCompat.OnRequestPermissionsResultCallback{
    private GoogleMap mMap;
    private String acao = "";

    public void setAcao(String acao) {
        this.acao = acao;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        View view = inflater.inflate(R.layout.fragment_mapa, container, false);

        return view;
    }

    @Override
    public void onViewCreated(View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        MapFragment mapFragment = (MapFragment) getChildFragmentManager().findFragmentById(R.id.map);
        mapFragment.getMapAsync(this);

        /*MapFragment mapFragment = (MapFragment) getFragmentManager().findFragmentById(R.id.map);
        if (mapFragment != null) {
            LocationManager locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
            if (locationManager != null && mapFragment.getMap() != null) {
                mMap = mapFragment.getMap();
                //after this you do whatever you want with the map

                // Add a marker in Sydney and move the camera
                LatLng sydney = new LatLng(-34, 151);
                mMap.addMarker(new MarkerOptions().position(sydney).title("Marker in Sydney"));
                mMap.moveCamera(CameraUpdateFactory.newLatLng(sydney));
            }
        }*/
    }

    private JSONArray vetor = new JSONArray();

    public void setVetor(JSONArray vetor) {
        this.vetor = vetor;
    }

    private Linha linha;
    public void setLinha(Linha linha) {
        this.linha = linha;
    }

    private MainActivity m;
    public void setMain(MainActivity m) {
        this.m = m;
    }

    private void mostrarRota() {
        List<Rota> lista = new ArrayList<>();

        for (int i = 0; i < vetor.length(); i++) {
            JSONObject novo = null;
            try {
                novo = vetor.getJSONObject(i);

                Rota r = new Rota();
                r.setId(novo.getInt("id"));
                r.setLatitude(novo.getDouble("latitude"));
                r.setLongitude(novo.getDouble("longitude"));
                r.setIdLinha(novo.getInt("idLinha"));

                lista.add(r);
            } catch (Exception e) {
                e.printStackTrace();
            }
            //Toast.makeText(this, r.toString() , Toast.LENGTH_LONG).show();
        }

        PolylineOptions po = new PolylineOptions().geodesic(true);
        po.width(3f);
        for (Rota r : lista) {
            mMap.addPolyline(po.add(new LatLng(r.getLatitude(), r.getLongitude())));
        }

        for(int c = 1; c <= 4; c++) {
            int valor = (int) (Math.random() * lista.size());
            mMap.addMarker(new MarkerOptions().position(new LatLng(lista.get(valor).getLatitude(), lista.get(valor).getLongitude())).title(this.linha.getNome() + " " + c));
        }
    }

    @Override
    public void onMapReady(GoogleMap googleMap) {
        mMap = googleMap;

        // Add a marker in Lugar Nenhum and move the camera
        LatLng foz = new LatLng(-25.514880, -54.554217);
        //mMap.addMarker(new MarkerOptions().position(foz).title("foz"));
        mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(foz, 12));

        mMap.setOnMyLocationButtonClickListener(this);
        enableMyLocation();
        mMap.addMarker(new MarkerOptions().position(new LatLng(-25.504724, -54.575627)).title("Localização IF").icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_AZURE)));

        if(acao.equals("buscarPontosRota")){
            mostrarRota();
        }else {
        }
    }

    /**
     * Requisita código para a permissão de localização.
     *
     * @see #onRequestPermissionsResult(int, String[], int[])
     */
    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1;

    /**
     * Marcador indicando se a permissão requisitada foi negada após o retorno
     * {@link #onRequestPermissionsResult(int, String[], int[])}.
     */
    private boolean mPermissionDenied = false;

    /**
     * Habilita a camada My Location se a permissão de localização exata foi concedida.
     */
    private void enableMyLocation() {
        if (ContextCompat.checkSelfPermission(m, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            // A permissão para acessar a localização está faltando.
            PermissionUtils.requestPermission(m, LOCATION_PERMISSION_REQUEST_CODE,
                    Manifest.permission.ACCESS_FINE_LOCATION, true);
        } else if (mMap != null) {
            // Acesso à localização foi dado à aplicação.
            mMap.setMyLocationEnabled(true);
//            mMap.addMarker(new MarkerOptions().position(new LatLng(mMap.getMyLocation().getLatitude(), mMap.getMyLocation().getLongitude())).title("Localização"));
        }
    }

    @Override
    public boolean onMyLocationButtonClick() {
        Toast.makeText(m, "Buscando localização atual", Toast.LENGTH_SHORT).show();
        m.falar("Buscando localização atual");
        // Retorna falso para não consumir o evento e o comportamento padrão ainda ocorra
        // (animação da câmera até a posição atual do usuário).
        return false;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        if (requestCode != LOCATION_PERMISSION_REQUEST_CODE) {
            return;
        }

        if (PermissionUtils.isPermissionGranted(permissions, grantResults,
                Manifest.permission.ACCESS_FINE_LOCATION)) {
            // Habilita a camada minha localização se a permissão foi concedida.
            enableMyLocation();
        } else {
            // Mostra o diálogo de erro de permissão faltando quando os fragments retornam.
            mPermissionDenied = true;
        }
    }

//    @Override
//    protected void onResumeFragments() {
//        super.onResumeFragments();
//        if (mPermissionDenied) {
//            // Permissão não concedida, mostra diálogo de erro.
//            showMissingPermissionError();
//            mPermissionDenied = false;
//        }
//    }

    /**
     * Mostra um diálogo com mensagem de erro explicando que a permissão de localização está faltando.
     */
    private void showMissingPermissionError() {
        PermissionUtils.PermissionDeniedDialog
                .newInstance(true).show(m.getSupportFragmentManager(), "dialog");
    }

}