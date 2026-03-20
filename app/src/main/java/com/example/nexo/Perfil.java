package com.example.nexo;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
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

public class Perfil extends AppCompatActivity {

    private TextView tvName, tvEmail, tvPhone;
    private TextView tvTotalStats, tvActivosStats, tvListosStats;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_perfil);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        tvName = findViewById(R.id.tv_profile_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvPhone = findViewById(R.id.tv_profile_phone);
        
        tvTotalStats = findViewById(R.id.tv_total_profile); 
        tvActivosStats = findViewById(R.id.tv_activos_profile);
        tvListosStats = findViewById(R.id.tv_listos_profile);

        setupOptions();
        setupBottomNavigation();
        
        findViewById(R.id.btn_logout).setOnClickListener(v -> {
            Intent intent = new Intent(Perfil.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        // Configurar edición de perfil
        View.OnClickListener goToEdit = v -> {
            startActivity(new Intent(Perfil.this, EditarPerfil.class));
        };
        findViewById(R.id.btn_settings).setOnClickListener(goToEdit);
        findViewById(R.id.profile_card).setOnClickListener(goToEdit);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadUserData();
        loadStats();
    }

    private void loadUserData() {
        SharedPreferences prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        String currentUserEmail = prefs.getString("currentUserEmail", "");
        String name = prefs.getString(currentUserEmail + "_name", "Usuario");
        String phone = prefs.getString(currentUserEmail + "_phone", "Sin teléfono");
        
        tvName.setText(name);
        tvEmail.setText(currentUserEmail);
        if (tvPhone != null) tvPhone.setText(phone);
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

            if (tvTotalStats != null) tvTotalStats.setText(String.valueOf(total));
            if (tvActivosStats != null) tvActivosStats.setText(String.valueOf(activos));
            if (tvListosStats != null) tvListosStats.setText(String.valueOf(listos));

        } catch (JSONException e) {
            e.printStackTrace();
        }
    }

    private void setupBottomNavigation() {
        findViewById(R.id.nav_inicio).setOnClickListener(v -> {
            startActivity(new Intent(this, Dashboard_Personal.class));
            finish();
        });
        findViewById(R.id.nav_servicios).setOnClickListener(v -> {
            startActivity(new Intent(this, Mis_Reparaciones.class));
            finish();
        });
        findViewById(R.id.nav_citas).setOnClickListener(v -> {
            startActivity(new Intent(this, Agendar_Citas.class));
            finish();
        });
        findViewById(R.id.nav_tienda).setOnClickListener(v -> {
            startActivity(new Intent(this, Store.class));
            finish();
        });
    }

    private void setupOptions() {
        View.OnClickListener comingSoon = v -> Toast.makeText(this, "Próximamente", Toast.LENGTH_SHORT).show();

        setupOptionItem(findViewById(R.id.opt_history), R.string.history_title, R.string.history_subtitle, R.drawable.ic_list_alt, R.color.logo_glow, R.color.primary_green, v -> {
            startActivity(new Intent(this, Mis_Reparaciones.class));
        });

        setupOptionItem(findViewById(R.id.opt_appointments), R.string.appointments_title, R.string.appointments_subtitle, R.drawable.ic_calendar, R.color.purple_glow, R.color.purple_main, v -> {
            startActivity(new Intent(this, Agendar_Citas.class));
        });

        setupOptionItem(findViewById(R.id.opt_notifications), R.string.notifications_title, R.string.notifications_subtitle, R.drawable.ic_notification, R.color.blue_glow, R.color.blue_main, comingSoon);
        setupOptionItem(findViewById(R.id.opt_security), R.string.security_title, R.string.security_subtitle, R.drawable.ic_shield, R.color.orange_glow, R.color.orange_main, comingSoon);
        setupOptionItem(findViewById(R.id.opt_help), R.string.help_title, R.string.help_subtitle, R.drawable.ic_help, R.color.magenta_glow, R.color.magenta_main, comingSoon);
        setupOptionItem(findViewById(R.id.opt_config), R.string.config_title, R.string.config_subtitle, R.drawable.ic_settings, R.color.gray_glow, R.color.white, comingSoon);
    }

    private void setupOptionItem(View view, int titleRes, int subtitleRes, int iconRes, int glowColorRes, int iconColorRes, View.OnClickListener listener) {
        TextView title = view.findViewById(R.id.tv_option_title);
        TextView subtitle = view.findViewById(R.id.tv_option_subtitle);
        ImageView icon = view.findViewById(R.id.iv_option_icon);
        View glow = view.findViewById(R.id.view_option_glow);

        title.setText(titleRes);
        subtitle.setText(subtitleRes);
        icon.setImageResource(iconRes);
        icon.setImageTintList(ColorStateList.valueOf(ContextCompat.getColor(this, iconColorRes)));
        glow.setBackgroundTintList(ColorStateList.valueOf(ContextCompat.getColor(this, glowColorRes)));
        
        view.setOnClickListener(listener);
    }
}
