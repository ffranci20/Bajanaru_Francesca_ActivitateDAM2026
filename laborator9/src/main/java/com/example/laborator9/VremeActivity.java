package com.example.laborator9;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class VremeActivity extends AppCompatActivity {

    //zpka_e05257f68fce4841a52502cbea04515b_6864fa42
    private EditText etOras;
    private Button btnSalveaza;
    private TextView tvRezultat;
    private Spinner spTemperaturi;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_vreme);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        etOras = findViewById(R.id.etOras);
        btnSalveaza = findViewById(R.id.btnSalveaza);
        tvRezultat = findViewById(R.id.tvRezultat);
        spTemperaturi = findViewById(R.id.spTemperaturi);

        String[] temperaturiSp = {"1 zi", "5 zile"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, temperaturiSp);
        spTemperaturi.setAdapter(adapter);

        btnSalveaza.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String oras = etOras.getText().toString().trim();
                // partea a 3 a: singurul lucru care se schimba in apel este numele metodei
                String metoda;
                if (spTemperaturi.getSelectedItemPosition() == 0) {
                    metoda = "1day";
                } else {
                    metoda = "5day";
                }

                Executor executor = Executors.newSingleThreadExecutor();
                Handler handler = new Handler(Looper.myLooper());

                executor.execute(new Runnable() {
                    @Override
                    public void run() {
                        String link = "https://dataservice.accuweather.com/locations/v1/cities/search?apikey=zpka_e05257f68fce4841a52502cbea04515b_6864fa42&q=" + oras;
                        try {
                            URL url = new URL(link);
                            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                            conn.setRequestProperty("Authorization", "Bearer zpka_e05257f68fce4841a52502cbea04515b_6864fa42");
                            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                            StringBuilder builder = new StringBuilder("");
                            String linie;
                            while ((linie = reader.readLine()) != null) {
                                builder.append(linie);
                            }
                            reader.close();

                            JSONArray vector = new JSONArray(builder.toString());
                            JSONObject obiect = vector.getJSONObject(0);
                            String cheieOras = obiect.getString("Key");
                            Log.d("VREME", "Cheie oras: " + cheieOras);

                            // partea a 2 a: apelam 1day cu cheia orasului, practic se face parsarea
                            String linkVreme = "https://dataservice.accuweather.com/forecasts/v1/daily/" + metoda + "/" + cheieOras
                                    + "?apikey=zpka_e05257f68fce4841a52502cbea04515b_6864fa42&metric=true";
                            URL urlVreme = new URL(linkVreme);
                            HttpURLConnection connVreme = (HttpURLConnection) urlVreme.openConnection();
                            connVreme.setRequestProperty("Authorization", "Bearer zpka_e05257f68fce4841a52502cbea04515b_6864fa42");
                            BufferedReader readerVreme = new BufferedReader(new InputStreamReader(connVreme.getInputStream()));
                            StringBuilder builderVreme = new StringBuilder("");
                            while ((linie = readerVreme.readLine()) != null) {
                                builderVreme.append(linie);
                            }
                            readerVreme.close();

                            //parsarea
                            JSONObject obiectVreme = new JSONObject(builderVreme.toString());
                            JSONArray dailyForecasts = obiectVreme.getJSONArray("DailyForecasts");

                            StringBuilder rezultat = new StringBuilder("Cheie oras: " + cheieOras + "\n");
                            for (int i = 0; i < dailyForecasts.length(); i++) {
                                JSONObject zi = dailyForecasts.getJSONObject(i);
                                String data = zi.getString("Date").substring(0, 10);
                                JSONObject temperatura = zi.getJSONObject("Temperature");
                                double minim = temperatura.getJSONObject("Minimum").getDouble("Value");
                                double maxim = temperatura.getJSONObject("Maximum").getDouble("Value");
                                rezultat.append("\n").append(data)
                                        .append(": min ").append(minim).append(" °C")
                                        .append(", max ").append(maxim).append(" °C");
                            }

                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvRezultat.setText(rezultat.toString());
                                }
                            });
                        } catch (Exception e) {
                            e.printStackTrace();

                            handler.post(new Runnable() {
                                @Override
                                public void run() {
                                    tvRezultat.setText("Eroare: " + e.toString());
                                }
                            });
                        }
                    }
                });
            }
        });
    }
}
