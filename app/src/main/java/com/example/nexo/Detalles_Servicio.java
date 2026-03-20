package com.example.nexo;

import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONException;
import org.json.JSONObject;

public class Detalles_Servicio extends AppCompatActivity {

    private TextView tvModel, tvBrand, tvRefCode, tvDescription, tvDate, tvStatus;
    private ImageView ivIcon;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_detalles_servicio);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupNavigation();
        loadServiceData();
    }

    private void initViews() {
        tvModel = findViewById(R.id.tv_device_model);
        tvBrand = findViewById(R.id.tv_device_brand);
        tvRefCode = findViewById(R.id.tv_ref_code);
        tvDescription = findViewById(R.id.tv_problem_description);
        tvDate = findViewById(R.id.tv_date);
        tvStatus = findViewById(R.id.tv_current_status);
        ivIcon = findViewById(R.id.iv_device_icon);
    }

    private void setupNavigation() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
    }

    private void loadServiceData() {
        String serviceJson = getIntent().getStringExtra("service_data");
        if (serviceJson == null) {
            Toast.makeText(this, "Error al cargar los detalles", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        try {
            JSONObject service = new JSONObject(serviceJson);
            
            String type = service.getString("type");
            String brand = service.getString("brand");
            String model = service.getString("model");
            String status = service.getString("status");
            String refCode = service.getString("refCode");
            String description = service.getString("description");

            tvModel.setText(model);
            tvBrand.setText(brand);
            tvRefCode.setText(refCode);
            tvDescription.setText(description);
            tvStatus.setText(status);
            
            // Fecha estática para el ejemplo si no se guardó, o usar la actual
            tvDate.setText("Recién registrado");

            // Configurar icono según tipo
            if ("Celular".equals(type)) {
                ivIcon.setImageResource(R.drawable.ic_phone);
                ivIcon.setColorFilter(ContextCompat.getColor(this, R.color.purple_main));
            } else if ("Consola".equals(type)) {
                ivIcon.setImageResource(R.drawable.ic_console);
                ivIcon.setColorFilter(ContextCompat.getColor(this, R.color.blue_main));
            } else {
                ivIcon.setImageResource(R.drawable.ic_laptop);
                ivIcon.setColorFilter(ContextCompat.getColor(this, R.color.primary_green));
            }

        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error en los datos del servicio", Toast.LENGTH_SHORT).show();
            finish();
        }
    }
}
