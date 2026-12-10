package com.example.laborator4;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AdaugareActivitate extends AppCompatActivity {

    private EditText et;
    private CheckBox cb;
    private RadioGroup rg;
    private Spinner sp;
    private RatingBar rb;
    private Switch sw;
    private Button btn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_adaugare_activitate);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        //leg variabilele de interfata grafica
        et = findViewById(R.id.etDenumire);
        cb = findViewById(R.id.cbSpini);
        rg = findViewById(R.id.rgMediu);
        sp = findViewById(R.id.spinnerCuloare);
        rb = findViewById(R.id.ratingBar);
        sw = findViewById(R.id.swPerena);
        btn = findViewById(R.id.btnSalvare);

        //construiesc lista derulanta a spinner ului
        String[] culori = {"Roșu", "Alb", "Galben", "Roz", "Violet"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, culori);
        sp.setAdapter(adapter);

        Intent it = getIntent();
        if(it.hasExtra("floare")){
            Floare floare = it.getParcelableExtra("floare");
            EditText et = findViewById(R.id.etDenumire);
            CheckBox cb = findViewById(R.id.cbSpini);
            RadioGroup rg = findViewById(R.id.rgMediu);
            Spinner sp = findViewById(R.id.spinnerCuloare);
            RatingBar rb = findViewById(R.id.ratingBar);
            Switch sw = findViewById(R.id.swPerena);

            et.setText(floare.getDenumire());
            cb.setChecked(floare.getAreSpini());
            if(floare.getTipMediu().equals("Gradina")){
                rg.check(R.id.rbGradina);
            }else{
                rg.check(R.id.rbGhiveci);
            }
            sp.setSelection(adapter.getPosition(floare.getCuloare()));
            rb.setRating(floare.getRating());
            sw.setChecked(floare.getEstePerena());
        }

        btn.setOnClickListener(v -> {

            String denumire = et.getText().toString().trim();
            if (denumire.isEmpty()) {
                et.setError("Câmp obligatoriu!");
                return;
            }

            boolean areSpini = cb.isChecked();
            boolean estePerena = sw.isChecked();
            float rating = rb.getRating();

            String culoare = sp.getSelectedItem().toString();

            int idSelectat = rg.getCheckedRadioButtonId();
            RadioButton rbSelectat = findViewById(idSelectat);
            String mediu = rbSelectat.getText().toString();

            Floare floareNoua = new Floare(denumire, areSpini, mediu, culoare, rating, estePerena);

            FloareDAO dao = FloriDatabase.getInstance(getApplicationContext()).getFloareDao();

            //adaugat in plus la seminarul de bd
            if (it.hasExtra("floare")) {
                Floare floareVeche = it.getParcelableExtra("floare");
                floareNoua.setId(floareVeche.getId());
            } else {
                if (dao.getFloareDupaDenumire(denumire) != null) {
                    Toast.makeText(this, "Exista deja o floare cu aceasta denumire", Toast.LENGTH_SHORT).show();
                    return;
                }
                //inserare in baza de date
                long idNou = dao.insertFloare(floareNoua);
                floareNoua.setId((int) idNou);
            }

            Intent intent = new Intent();
            intent.putExtra("floare_key", floareNoua);
            setResult(RESULT_OK, intent);
            finish();
        });
    }

}


