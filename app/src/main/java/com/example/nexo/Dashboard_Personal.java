package com.example.nexo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class Dashboard_Personal extends AppCompatActivity {

    private TextView tvUserName;
    private TextView tvTotalStats, tvActivosStats, tvListosStats;
    private TextView tvBannerTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_dashboard_personal);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvUserName = findViewById(R.id.tv_user_name);
        tvTotalStats = findViewById(R.id.tv_total_stats);
        tvActivosStats = findViewById(R.id.tv_activos_stats);
        tvListosStats = findViewById(R.id.tv_listos_stats);
        tvBannerTitle = findViewById(R.id.tv_banner_title);

        SharedPreferences sharedPreferences = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserEmail = sharedPreferences.getString("currentUserEmail", "");
        String name = sharedPreferences.getString(currentUserEmail + "_name", "Usuario");
        
        tvUserName.setText(name);

        setupNavigation();
        loadStats();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStats();
    }

    private void loadStats() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserEmail = prefs.getString("currentUserEmail", "");
        String servicesKey = currentUserEmail + "_services";
        String servicesJson = prefs.getString(servicesKey, "[]");

        try {
            JSONArray servicesArray = new JSONArray(servicesJson);
            int total = servicesArray.length();
            int activos = 0;
            int listos = 0;

            for (int i = 0; i < total; i++) {
                JSONObject service = servicesArray.getJSONObject(i);
                String status = service.getString("status");
                if ("Listo".equals(status)) {
                    listos++;
                } else {
                    activos++;
                }
            }

            tvTotalStats.setText(String.valueOf(total));
            tvActivosStats.setText(String.valueOf(activos));
            tvListosStats.setText(String.valueOf(listos));

            if (activos > 0) {
                tvBannerTitle.setText("Tienes " + activos + " servicios activos");
            } else {
                tvBannerTitle.setText("No tienes servicios activos");
            }

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void setupNavigation() {
        // Card de Solicitar Servicio
        View cardSolicitar = findViewById(R.id.card_solicitar_servicio);
        if (cardSolicitar != null) {
            cardSolicitar.setOnClickListener(v -> {
                startActivity(new Intent(Dashboard_Personal.this, Solicitar_Servicio.class));
            });
        }

        // Card de Mis Reparaciones
        View cardReparaciones = findViewById(R.id.card_mis_reparaciones);
        if (cardReparaciones != null) {
            cardReparaciones.setOnClickListener(v -> {
                startActivity(new Intent(Dashboard_Personal.this, Mis_Reparaciones.class));
            });
        }

        // Banner de servicios activos
        View bannerServicios = findViewById(R.id.banner_servicios);
        if (bannerServicios != null) {
            bannerServicios.setOnClickListener(v -> {
                startActivity(new Intent(Dashboard_Personal.this, Mis_Reparaciones.class));
            });
        }

        // Card de Agendar Cita
        View cardAgendar = findViewById(R.id.card_agendar_cita);
        if (cardAgendar != null) {
            cardAgendar.setOnClickListener(v -> {
                startActivity(new Intent(Dashboard_Personal.this, Agendar_Citas.class));
            });
        }

        // Card de Tienda en el GridLayout
        View cardTienda = findViewById(R.id.card_tienda);
        if (cardTienda != null) {
            cardTienda.setOnClickListener(v -> {
                startActivity(new Intent(Dashboard_Personal.this, Store.class));
            });
        }

        // Soporte 24/7 -> Perfil
        View cardSoporte = findViewById(R.id.card_soporte);
        if (cardSoporte != null) {
            cardSoporte.setOnClickListener(v -> {
                startActivity(new Intent(Dashboard_Personal.this, Perfil.class));
            });
        }

        // No accesibles (Cotizar, Notificaciones top)
        View.OnClickListener comingSoon = v -> Toast.makeText(this, "Próximamente", Toast.LENGTH_SHORT).show();
        
        View cardCotizar = findViewById(R.id.card_cotizar);
        if (cardCotizar != null) cardCotizar.setOnClickListener(comingSoon);
        
        View btnNotifTop = findViewById(R.id.btn_notifications_top);
        if (btnNotifTop != null) btnNotifTop.setOnClickListener(comingSoon);

        // Bottom Navigation
        findViewById(R.id.nav_servicios).setOnClickListener(v -> {
            startActivity(new Intent(this, Mis_Reparaciones.class));
        });

        findViewById(R.id.nav_citas).setOnClickListener(v -> {
            startActivity(new Intent(this, Agendar_Citas.class));
        });

        findViewById(R.id.nav_tienda).setOnClickListener(v -> {
            startActivity(new Intent(this, Store.class));
        });

        findViewById(R.id.nav_perfil).setOnClickListener(v -> {
            startActivity(new Intent(this, Perfil.class));
        });
    }
}
