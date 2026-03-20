package com.example.nexo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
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

public class Mis_Reparaciones extends AppCompatActivity {

    private LinearLayout containerReparaciones;
    private TextView tvServicesCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mis_reparaciones);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        containerReparaciones = findViewById(R.id.container_reparaciones);
        tvServicesCount = findViewById(R.id.tv_services_count);

        setupNavigation();
        loadServices();
    }

    private void setupNavigation() {
        findViewById(R.id.btn_back).setOnClickListener(v -> finish());

        findViewById(R.id.nav_inicio).setOnClickListener(v -> {
            startActivity(new Intent(this, Dashboard_Personal.class));
            finish();
        });
        
        findViewById(R.id.nav_tienda).setOnClickListener(v -> {
            startActivity(new Intent(this, Store.class));
            finish();
        });

        findViewById(R.id.nav_perfil).setOnClickListener(v -> {
            startActivity(new Intent(this, Perfil.class));
            finish();
        });
    }

    private void loadServices() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserEmail = prefs.getString("currentUserEmail", "");
        String servicesKey = currentUserEmail + "_services";
        
        String servicesJson = prefs.getString(servicesKey, "[]");
        
        try {
            JSONArray servicesArray = new JSONArray(servicesJson);
            tvServicesCount.setText(servicesArray.length() + " servicios registrados");
            
            containerReparaciones.removeAllViews();
            
            for (int i = 0; i < servicesArray.length(); i++) {
                JSONObject service = servicesArray.getJSONObject(i);
                addServiceView(service);
            }
            
        } catch (JSONException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al cargar los servicios", Toast.LENGTH_SHORT).show();
        }
    }

    private void addServiceView(JSONObject service) throws JSONException {
        View itemView = LayoutInflater.from(this).inflate(R.layout.item_reparacion, containerReparaciones, false);
        
        TextView tvModel = itemView.findViewById(R.id.tv_device_model);
        TextView tvBrand = itemView.findViewById(R.id.tv_device_brand);
        TextView tvStatus = itemView.findViewById(R.id.tv_status_chip);
        TextView tvRefCode = itemView.findViewById(R.id.tv_ref_code);
        ImageView ivIcon = itemView.findViewById(R.id.iv_device_icon);
        View viewStatusDot = itemView.findViewById(R.id.view_status_dot);

        String type = service.getString("type");
        String brand = service.getString("brand");
        String model = service.getString("model");
        String status = service.getString("status");
        String refCode = service.getString("refCode");

        tvModel.setText(model);
        tvBrand.setText(brand);
        tvStatus.setText(status);
        tvRefCode.setText(refCode);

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

        // Configurar color según estado
        if ("Listo".equals(status)) {
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.primary_green));
            tvStatus.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.logo_glow));
            viewStatusDot.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.primary_green));
        } else if ("Diagnostico".equals(status)) {
            tvStatus.setTextColor(ContextCompat.getColor(this, R.color.orange_main));
            tvStatus.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange_glow));
            viewStatusDot.setBackgroundTintList(ContextCompat.getColorStateList(this, R.color.orange_main));
        }

        itemView.setOnClickListener(v -> {
            Intent intent = new Intent(this, Detalles_Servicio.class);
            intent.putExtra("service_data", service.toString());
            startActivity(intent);
        });

        containerReparaciones.addView(itemView);
    }
}
