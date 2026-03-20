package com.example.nexo;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class Solicitar_Servicio extends AppCompatActivity {

    private LinearLayout typePc, typePhone, typeConsole;
    private ImageView checkPc, checkPhone, checkConsole;
    private TextView textPc, textPhone, textConsole;
    private EditText etMarca, etModelo, etDescripcion;
    private String selectedType = "Computador";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_solicitar_servicio);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupListeners();
    }

    private void initViews() {
        typePc = findViewById(R.id.type_pc);
        typePhone = findViewById(R.id.type_phone);
        typeConsole = findViewById(R.id.type_console);
        
        checkPc = findViewById(R.id.check_pc);
        checkPhone = findViewById(R.id.check_phone);
        checkConsole = findViewById(R.id.check_console);
        
        textPc = findViewById(R.id.text_pc);
        textPhone = findViewById(R.id.text_phone);
        textConsole = findViewById(R.id.text_console);

        etMarca = findViewById(R.id.et_marca);
        etModelo = findViewById(R.id.et_modelo);
        etDescripcion = findViewById(R.id.et_descripcion);
    }

    private void setupListeners() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        typePc.setOnClickListener(v -> selectDeviceType("Computador"));
        typePhone.setOnClickListener(v -> selectDeviceType("Celular"));
        typeConsole.setOnClickListener(v -> selectDeviceType("Consola"));

        findViewById(R.id.btn_registrar).setOnClickListener(v -> registrarServicio());
    }

    private void selectDeviceType(String type) {
        selectedType = type;
        
        // Reset all
        typePc.setBackgroundResource(R.drawable.chip_unselected_bg);
        typePhone.setBackgroundResource(R.drawable.chip_unselected_bg);
        typeConsole.setBackgroundResource(R.drawable.chip_unselected_bg);
        
        checkPc.setVisibility(View.GONE);
        checkPhone.setVisibility(View.GONE);
        checkConsole.setVisibility(View.GONE);
        
        textPc.setTextColor(ContextCompat.getColor(this, R.color.text_gray));
        textPhone.setTextColor(ContextCompat.getColor(this, R.color.text_gray));
        textConsole.setTextColor(ContextCompat.getColor(this, R.color.text_gray));

        // Set selected
        switch (type) {
            case "Computador":
                typePc.setBackgroundResource(R.drawable.chip_selected_bg);
                checkPc.setVisibility(View.VISIBLE);
                textPc.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
                break;
            case "Celular":
                typePhone.setBackgroundResource(R.drawable.chip_selected_bg);
                checkPhone.setVisibility(View.VISIBLE);
                textPhone.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
                break;
            case "Consola":
                typeConsole.setBackgroundResource(R.drawable.chip_selected_bg);
                checkConsole.setVisibility(View.VISIBLE);
                textConsole.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
                break;
        }
    }

    private void registrarServicio() {
        String marca = etMarca.getText().toString().trim();
        String modelo = etModelo.getText().toString().trim();
        String descripcion = etDescripcion.getText().toString().trim();

        if (marca.isEmpty() || modelo.isEmpty() || descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserEmail = prefs.getString("currentUserEmail", "");
        String servicesKey = currentUserEmail + "_services";
        
        String currentServicesJson = prefs.getString(servicesKey, "[]");
        
        try {
            JSONArray servicesArray = new JSONArray(currentServicesJson);
            
            JSONObject newService = new JSONObject();
            newService.put("type", selectedType);
            newService.put("brand", marca);
            newService.put("model", modelo);
            newService.put("description", descripcion);
            newService.put("status", "Diagnostico"); // Default status
            
            String date = new SimpleDateFormat("yyyy", Locale.getDefault()).format(new Date());
            String refCode = "NEXO-" + date + "-" + String.format("%03d", servicesArray.length() + 1);
            newService.put("refCode", refCode);

            servicesArray.put(newService);
            
            prefs.edit().putString(servicesKey, servicesArray.toString()).apply();
            
            Toast.makeText(this, "Servicio registrado con éxito", Toast.LENGTH_SHORT).show();
            finish();
            
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al registrar el servicio", Toast.LENGTH_SHORT).show();
        }
    }
}
