package com.example.af;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.af.consumoapi.NominatimService;
import com.example.af.consumoapi.OverpassService;
import com.example.af.consumoapi.RetrofitClient;
import com.example.af.dto.NominatimResponse;
import com.example.af.dto.OverpassElement;
import com.example.af.dto.OverpassResponse;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private TextView tvRua, tvBairro, tvCidade, tvEstado, tvCep;
    private Button btnBuscarLocais;
    private RecyclerView rvPontosInteresse;

    private FusedLocationProviderClient fusorLocalizacao;

    private double latitudeAtual = 0.0;
    private double longitudeAtual = 0.0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvRua = findViewById(R.id.tvRua);
        tvBairro = findViewById(R.id.tvBairro);
        tvCidade = findViewById(R.id.tvCidade);
        tvEstado = findViewById(R.id.tvEstado);
        tvCep = findViewById(R.id.tvCep);
        btnBuscarLocais = findViewById(R.id.btnBuscarLocais);
        rvPontosInteresse = findViewById(R.id.rvPontosInteresse);

        fusorLocalizacao = LocationServices.getFusedLocationProviderClient(this);

        btnBuscarLocais.setEnabled(false);

        verificarPermissoesDoSistema();

        btnBuscarLocais.setOnClickListener(v -> {
            buscarPontosDeInteresseProximos();
        });
    }

    private void verificarPermissoesDoSistema() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            fluxoPermissaoConcedida();
        } else {
            String[] permissoesParaPedir = { Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION };
            ActivityCompat.requestPermissions(this, permissoesParaPedir, 100);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            Toast.makeText(this, "Permissão concedida!", Toast.LENGTH_SHORT).show();
            fluxoPermissaoConcedida();
        } else {
            fluxoPermissaoNegada();
        }
    }

    private void fluxoPermissaoConcedida() {
        // Mantivemos a sua estrutura visual limpa aqui
        btnBuscarLocais.setEnabled(true);
        tvRua.setText("Rua: Buscando sua localização...");

        capturarCoordenadasGps();
    }

    private void capturarCoordenadasGps() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        fusorLocalizacao.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                latitudeAtual = location.getLatitude();
                longitudeAtual = location.getLongitude();

                Log.d("Main", "Coordenadas capturadas: Lat=" + latitudeAtual + " Lon=" + longitudeAtual);

                buscarEnderecoNaApi(latitudeAtual, longitudeAtual);

            } else {
                tvRua.setText("Rua: Não foi possível obter o GPS.");
                Toast.makeText(MainActivity.this, "Por favor, ative o GPS do seu aparelho.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void buscarEnderecoNaApi(double lat, double lon) {
        NominatimService service = RetrofitClient.getNominatimInstance().create(NominatimService.class);
        Call<NominatimResponse> chamada = service.buscarCoordenadas(lat, lon);

        chamada.enqueue(new Callback<NominatimResponse>() {
            @Override
            public void onResponse(Call<NominatimResponse> call, Response<NominatimResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    NominatimResponse dadosApi = response.body();

                    // PROTEÇÃO CONTRA O CRASH: Verifica se a API realmente encontrou um endereço válido
                    if (dadosApi.address != null) {
                        tvRua.setText("Rua: " + (dadosApi.address.rua != null ? dadosApi.address.rua : "Não disponível"));
                        tvBairro.setText("Bairro: " + (dadosApi.address.bairro != null ? dadosApi.address.bairro : "Não disponível"));
                        tvCidade.setText("Cidade: " + (dadosApi.address.cidade != null ? dadosApi.address.cidade : "Não disponível"));
                        tvEstado.setText("Estado: " + (dadosApi.address.estado != null ? dadosApi.address.estado : "—"));
                        tvCep.setText("CEP: " + (dadosApi.address.cep != null ? dadosApi.address.cep : "—"));

                        btnBuscarLocais.setEnabled(true);
                    } else {
                        tvRua.setText("Rua: Endereço não encontrado.");
                        Log.w("Main", "A API respondeu, mas não encontrou um endereço válido.");
                    }
                }
            }

            @Override
            public void onFailure(Call<NominatimResponse> call, Throwable t) {
                Log.e("Main", "Falha na requisição de rede: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Falha de rede ao buscar endereço.", Toast.LENGTH_LONG).show();
                tvBairro.setText("Bairro: Erro de conexão.");
            }
        });
    }

    private void fluxoPermissaoNegada() {
        Toast.makeText(this, "A permissão é necessária para o funcionamento do app.", Toast.LENGTH_LONG).show();

        tvRua.setText("Rua: Permissão de localização negada.");
        tvBairro.setText("Bairro: Permissão de localização negada.");
        tvCidade.setText("Cidade: Permissão de localização negada.");
        tvEstado.setText("Estado: —");
        tvCep.setText("CEP: —");

        btnBuscarLocais.setEnabled(false);
    }


    private void buscarPontosDeInteresseProximos() {
        // Exemplo fixo: Vamos buscar Farmácias. Depois você pode ligar isso a um Spinner ou Botões.
        String categoria = "Farmácia";
        String tagOpenStreetMap = "[\"amenity\"=\"pharmacy\"]";

        Toast.makeText(this, "Buscando " + categoria + "s...", Toast.LENGTH_SHORT).show();

        // Raio de 2000m (2km)
        String query = "[out:json];" +
                "node(around:2000," + latitudeAtual + "," + longitudeAtual + ")" + tagOpenStreetMap + ";" +
                "out 20;";

        OverpassService service = RetrofitClient.getOverpassInstance().create(OverpassService.class);
        Call<OverpassResponse> chamada = service.buscarLocais(query);

        chamada.enqueue(new Callback<OverpassResponse>() {
            @Override
            public void onResponse(Call<OverpassResponse> call, Response<OverpassResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<OverpassElement> locais = response.body().elements;

                    if (locais == null || locais.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Nenhuma " + categoria + " encontrada.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // 1. Calcula a distância matemática para cada local encontrado
                    for (OverpassElement local : locais) {
                        float[] resultadoMetros = new float[1];
                        Location.distanceBetween(latitudeAtual, longitudeAtual, local.lat, local.lon, resultadoMetros);

                        local.distanciaKm = resultadoMetros[0] / 1000.0;
                        local.categoriaExibicao = categoria;
                    }

                    // 2. Ordena a lista do mais perto para o mais longe
                    Collections.sort(locais, (l1, l2) -> Double.compare(l1.distanciaKm, l2.distanciaKm));

                    // 3. Exibe na tela
                    LocaisAdapter adapter = new LocaisAdapter(locais);
                    rvPontosInteresse.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                    rvPontosInteresse.setAdapter(adapter);
                }
            }

            @Override
            public void onFailure(Call<OverpassResponse> call, Throwable t) {
                Log.e("Main", "Falha na Overpass API: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Erro ao buscar locais.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}