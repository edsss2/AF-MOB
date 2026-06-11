package com.example.af;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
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
import com.example.af.dto.PontoSalvo;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private FirebaseFirestore db;


    private TextView txtRua, txtBairro, txtCidade, txtEstado, txtCep, txtCoordenadasPoi;
    private Spinner spnCategoria;
    private EditText edtObservacao;
    private Button btnBuscarProximos, btnBuscarSalvos, btnSalvar;
    private RecyclerView rvPontosInteresse;

    private PontoSalvo localSelecionado = null;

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
        db = FirebaseFirestore.getInstance();

        txtRua = findViewById(R.id.tvRua);
        txtBairro = findViewById(R.id.tvBairro);
        txtCidade = findViewById(R.id.tvCidade);
        txtEstado = findViewById(R.id.tvEstado);
        txtCep = findViewById(R.id.tvCep);

        txtCoordenadasPoi = findViewById(R.id.tvCoordenadasPoi);
        spnCategoria = findViewById(R.id.spinnerCategoria);
        edtObservacao = findViewById(R.id.etObservacao);

        btnBuscarProximos = findViewById(R.id.btnBuscarProximos);
        btnBuscarSalvos = findViewById(R.id.btnBuscarSalvos);
        btnSalvar = findViewById(R.id.btnSalvar);
        rvPontosInteresse = findViewById(R.id.rvPontosInteresse);

        preencherSpinner();
        fusorLocalizacao = LocationServices.getFusedLocationProviderClient(this);

        btnBuscarProximos.setEnabled(false);
        verificarPermissoesDoSistema();


        btnBuscarProximos.setOnClickListener(v -> {
            buscarPontosDeInteresseProximos();
        });

        btnBuscarSalvos.setOnClickListener(v -> {
            buscarLocaisSalvosNoFirebase();
        });

        btnSalvar.setOnClickListener(v -> {
            salvar();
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
        btnBuscarProximos.setEnabled(true);
        txtRua.setText("Rua: Buscando sua localização...");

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
                txtRua.setText("Rua: Não foi possível obter o GPS.");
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

                    if (dadosApi.address != null) {
                        txtRua.setText("Rua: " + (dadosApi.address.rua != null ? dadosApi.address.rua : "Não disponível"));
                        txtBairro.setText("Bairro: " + (dadosApi.address.bairro != null ? dadosApi.address.bairro : "Não disponível"));
                        txtCidade.setText("Cidade: " + (dadosApi.address.cidade != null ? dadosApi.address.cidade : "Não disponível"));
                        txtEstado.setText("Estado: " + (dadosApi.address.estado != null ? dadosApi.address.estado : "—"));
                        txtCep.setText("CEP: " + (dadosApi.address.cep != null ? dadosApi.address.cep : "—"));

                        btnBuscarProximos.setEnabled(true);
                    } else {
                        txtRua.setText("Rua: Endereço não encontrado.");
                        Log.w("Main", "A API respondeu, mas não encontrou um endereço válido.");
                    }
                }
            }

            @Override
            public void onFailure(Call<NominatimResponse> call, Throwable t) {
                Log.e("Main", "Falha na requisição de rede: " + t.getMessage());
                Toast.makeText(MainActivity.this, "Falha de rede ao buscar endereço.", Toast.LENGTH_LONG).show();
                txtBairro.setText("Bairro: Erro de conexão.");
            }
        });
    }

    private void fluxoPermissaoNegada() {
        Toast.makeText(this, "A permissão é necessária para o funcionamento do app.", Toast.LENGTH_LONG).show();

        txtRua.setText("Rua: Permissão de localização negada.");
        txtBairro.setText("Bairro: Permissão de localização negada.");
        txtCidade.setText("Cidade: Permissão de localização negada.");
        txtEstado.setText("Estado: —");
        txtCep.setText("CEP: —");

        btnBuscarProximos.setEnabled(false);
    }


    private void buscarPontosDeInteresseProximos() {
        CategoriaLocal categoriaSelecionada = (CategoriaLocal) spnCategoria.getSelectedItem();

        String query = "[out:json];" +
                "node(around:2000," + latitudeAtual + "," + longitudeAtual + ")" +
                categoriaSelecionada.getTagOverpass() + ";" +
                "out 20;";

        OverpassService service = RetrofitClient.getOverpassInstance().create(OverpassService.class);
        Call<OverpassResponse> chamada = service.buscarLocais(query);

        chamada.enqueue(new Callback<OverpassResponse>() {
            @Override
            public void onResponse(Call<OverpassResponse> call, Response<OverpassResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<OverpassElement> locaisAPI = response.body().elements;

                    if (locaisAPI == null || locaisAPI.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Nenhuma " + categoriaSelecionada.getNomeExibicao() + " encontrada.", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    List<PontoSalvo> listaConvertida = new java.util.ArrayList<>();

                    for (OverpassElement element : locaisAPI) {
                        PontoSalvo ponto = new PontoSalvo(
                                element.getNome(),
                                categoriaSelecionada.getNomeExibicao(),
                                element.lat,
                                element.lon,
                                ""
                        );
                        listaConvertida.add(ponto);
                    }

                    LocaisAdapter adapter = new LocaisAdapter(listaConvertida, new LocaisAdapter.OnItemClickListener() {
                        //Clique curto
                        @Override
                        public void onItemClick(PontoSalvo local) {
                            preencherCamposComLocal(local);
                        }

                        //Clique longo
                        @Override
                        public void onItemLongClick(PontoSalvo local) {
                            //Só exclui no caso de ser um elemento do firebase
                            if (local.idFirebase != null) {
                                excluirDoFirebase(local);
                            } else {
                                Toast.makeText(MainActivity.this, "Este local é da busca.", Toast.LENGTH_SHORT).show();
                            }
                        }
                    });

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

    private void preencherSpinner() {
        ArrayAdapter<CategoriaLocal> adapterSpinner = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                CategoriaLocal.values()
        );
        spnCategoria.setAdapter(adapterSpinner);
    }

    public void salvar() {
        if (localSelecionado == null) {
            Toast.makeText(this, "Selecione um local na lista primeiro.", Toast.LENGTH_SHORT).show();
            return;
        }

        String obs = edtObservacao.getText().toString().trim();
        if (obs.isEmpty()) {
            edtObservacao.setError("A observação é obrigatória!");
            return;
        }

        localSelecionado.observacoes = obs;
        CategoriaLocal catSelecionada = (CategoriaLocal) spnCategoria.getSelectedItem();
        localSelecionado.categoria = catSelecionada.getNomeExibicao();

        if (localSelecionado.idFirebase == null) {
            db.collection("pontosInteresse")
                    .add(localSelecionado)
                    .addOnSuccessListener(documentReference -> {
                        Toast.makeText(MainActivity.this, "Salvo com sucesso!", Toast.LENGTH_SHORT).show();
                        localSelecionado.idFirebase = documentReference.getId();
                    })
                    .addOnFailureListener(e -> {
                        Toast.makeText(MainActivity.this, "Erro ao salvar no banco.", Toast.LENGTH_SHORT).show();
                        Log.e("Firebase", "Erro: ", e);
                    });
        } else {
            db.collection("pontosInteresse").document(localSelecionado.idFirebase)
                    .set(localSelecionado)
                    .addOnSuccessListener(aVoid -> Toast.makeText(MainActivity.this, "Local atualizado com sucesso!", Toast.LENGTH_SHORT).show())
                    .addOnFailureListener(e -> Toast.makeText(MainActivity.this, "Erro ao atualizar.", Toast.LENGTH_SHORT).show());
        }
    }

    private void preencherCamposComLocal(PontoSalvo local) {
        localSelecionado = local;

        txtCoordenadasPoi.setText("Coordenadas: Lat " + local.latitude + " | Lon " + local.longitude);
        edtObservacao.setText(local.observacoes != null ? local.observacoes : "");

        for (int i = 0; i < spnCategoria.getCount(); i++) {
            CategoriaLocal cat = (CategoriaLocal) spnCategoria.getItemAtPosition(i);
            if (cat.getNomeExibicao().equals(local.categoria)) {
                spnCategoria.setSelection(i);
                break;
            }
        }
    }

    private void buscarLocaisSalvosNoFirebase() {
        CategoriaLocal categoriaSelecionada = (CategoriaLocal) spnCategoria.getSelectedItem();
        String nomeCategoria = categoriaSelecionada.getNomeExibicao();

        Toast.makeText(this, "Buscando " + nomeCategoria + "s salvos...", Toast.LENGTH_SHORT).show();

        db.collection("pontosInteresse")
                .whereEqualTo("categoria", nomeCategoria)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {

                    List<PontoSalvo> listaSalvos = new ArrayList<>();

                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        PontoSalvo ponto = document.toObject(PontoSalvo.class);

                        ponto.idFirebase = document.getId();

                        listaSalvos.add(ponto);
                    }

                    if (listaSalvos.isEmpty()) {
                        Toast.makeText(MainActivity.this, "Nenhum(a) " + nomeCategoria + " salvo(a) ainda.", Toast.LENGTH_SHORT).show();
                    }

                    LocaisAdapter adapter = new LocaisAdapter(listaSalvos, new LocaisAdapter.OnItemClickListener() {
                        //Clique curto
                        @Override
                        public void onItemClick(PontoSalvo local) {
                            preencherCamposComLocal(local);
                        }

                        //Clique longo
                        @Override
                        public void onItemLongClick(PontoSalvo local) {
                            excluirDoFirebase(local);
                        }
                    });

                    rvPontosInteresse.setLayoutManager(new LinearLayoutManager(MainActivity.this));
                    rvPontosInteresse.setAdapter(adapter);

                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "Erro ao buscar locais salvos", e);
                    Toast.makeText(MainActivity.this, "Erro ao consultar banco de dados.", Toast.LENGTH_SHORT).show();
                });
    }

    private void excluirDoFirebase(PontoSalvo local) {
        db.collection("pontosInteresse").document(local.idFirebase)
                .delete()
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(MainActivity.this, "Local excluído com sucesso!", Toast.LENGTH_SHORT).show();

                    if (localSelecionado != null && local.idFirebase.equals(localSelecionado.idFirebase)) {
                        localSelecionado = null;
                        edtObservacao.setText("");
                        txtCoordenadasPoi.setText("Coordenadas: Selecione um local na lista");
                    }

                    buscarLocaisSalvosNoFirebase();
                })
                .addOnFailureListener(e -> {
                    Log.e("Firebase", "Erro ao excluir documento", e);
                    Toast.makeText(MainActivity.this, "Erro ao tentar excluir.", Toast.LENGTH_SHORT).show();
                });
    }
}