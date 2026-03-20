package com.example.nexo;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Locale;

public class Agendar_Citas extends AppCompatActivity {

    private LinearLayout containerDates;
    private GridLayout gridHours;
    private TextView tvSummaryService, tvSummaryDate, tvSummaryHour;
    
    private String selectedService = "Reparación";
    private String selectedDate = "-";
    private String selectedHour = "-";

    private LinearLayout lastSelectedType;
    private View lastSelectedDateView;
    private TextView lastSelectedHourView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_agendar_citas);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupServiceTypes();
        generateDates();
        generateHours();
        setupNavigation();
        
        findViewById(R.id.btn_confirmar).setOnClickListener(v -> {
            if (selectedDate.equals("-") || selectedHour.equals("-")) {
                Toast.makeText(this, "Por favor selecciona fecha y hora", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Cita agendada: " + selectedService + " el " + selectedDate + " a las " + selectedHour, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void initViews() {
        containerDates = findViewById(R.id.container_dates);
        gridHours = findViewById(R.id.grid_hours);
        tvSummaryService = findViewById(R.id.tv_summary_service);
        tvSummaryDate = findViewById(R.id.tv_summary_date);
        tvSummaryHour = findViewById(R.id.tv_summary_hour);
        
        lastSelectedType = findViewById(R.id.type_reparacion);
    }

    private void setupServiceTypes() {
        View.OnClickListener typeListener = v -> {
            if (lastSelectedType != null) {
                lastSelectedType.setBackgroundResource(R.drawable.chip_unselected_bg);
                // Reset colors of children
                updateTypeViewColors(lastSelectedType, false);
            }
            
            lastSelectedType = (LinearLayout) v;
            lastSelectedType.setBackgroundResource(R.drawable.chip_selected_bg);
            updateTypeViewColors(lastSelectedType, true);
            
            TextView tv = (TextView) lastSelectedType.getChildAt(1);
            selectedService = tv.getText().toString();
            tvSummaryService.setText(selectedService);
        };

        findViewById(R.id.type_reparacion).setOnClickListener(typeListener);
        findViewById(R.id.type_mantenimiento).setOnClickListener(typeListener);
        findViewById(R.id.type_asesoria).setOnClickListener(typeListener);
    }

    private void updateTypeViewColors(LinearLayout layout, boolean selected) {
        android.widget.ImageView icon = (android.widget.ImageView) layout.getChildAt(0);
        TextView text = (TextView) layout.getChildAt(1);
        int color = selected ? ContextCompat.getColor(this, R.color.primary_green) : ContextCompat.getColor(this, R.color.text_gray);
        icon.setColorFilter(color);
        text.setTextColor(color);
    }

    private void generateDates() {
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", new Locale("es", "ES"));
        SimpleDateFormat dateFormat = new SimpleDateFormat("d", Locale.getDefault());
        SimpleDateFormat monthFormat = new SimpleDateFormat("MMM", new Locale("es", "ES"));
        SimpleDateFormat fullDateFormat = new SimpleDateFormat("EEE d 'de' MMMM", new Locale("es", "ES"));

        for (int i = 0; i < 14; i++) {
            final String fullDate = fullDateFormat.format(calendar.getTime());
            
            LinearLayout dateView = new LinearLayout(this);
            dateView.setOrientation(LinearLayout.VERTICAL);
            dateView.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(dpToPx(80), dpToPx(100));
            params.setMargins(0, 0, dpToPx(12), 0);
            dateView.setLayoutParams(params);
            dateView.setBackgroundResource(R.drawable.chip_unselected_bg);
            dateView.setClickable(true);
            dateView.setFocusable(true);

            TextView tvDay = new TextView(this);
            tvDay.setText(dayFormat.format(calendar.getTime()));
            tvDay.setTextColor(Color.WHITE);
            tvDay.setTextSize(12);

            TextView tvDateNum = new TextView(this);
            tvDateNum.setText(dateFormat.format(calendar.getTime()));
            tvDateNum.setTextColor(Color.WHITE);
            tvDateNum.setTextSize(24);
            tvDateNum.setTypeface(null, Typeface.BOLD);

            TextView tvMonth = new TextView(this);
            tvMonth.setText(monthFormat.format(calendar.getTime()));
            tvMonth.setTextColor(Color.WHITE);
            tvMonth.setTextSize(12);

            dateView.addView(tvDay);
            dateView.addView(tvDateNum);
            dateView.addView(tvMonth);

            dateView.setOnClickListener(v -> {
                if (lastSelectedDateView != null) {
                    lastSelectedDateView.setBackgroundResource(R.drawable.chip_unselected_bg);
                }
                v.setBackgroundResource(R.drawable.chip_selected_bg);
                lastSelectedDateView = v;
                selectedDate = fullDate;
                tvSummaryDate.setText(selectedDate);
            });

            containerDates.addView(dateView);
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    private void generateHours() {
        String[] hours = {"08:00", "09:00", "10:00", "11:00", "12:00", "14:00", "15:00", "16:00", "17:00", "18:00"};
        
        for (String hour : hours) {
            TextView hourView = new TextView(this);
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = dpToPx(48);
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            params.setMargins(dpToPx(4), dpToPx(4), dpToPx(4), dpToPx(4));
            hourView.setLayoutParams(params);
            hourView.setGravity(Gravity.CENTER);
            hourView.setBackgroundResource(R.drawable.chip_unselected_bg);
            hourView.setText(hour);
            hourView.setTextColor(Color.WHITE);
            hourView.setClickable(true);
            hourView.setFocusable(true);

            hourView.setOnClickListener(v -> {
                if (lastSelectedHourView != null) {
                    lastSelectedHourView.setBackgroundResource(R.drawable.chip_unselected_bg);
                    lastSelectedHourView.setTextColor(Color.WHITE);
                    lastSelectedHourView.setTypeface(null, Typeface.NORMAL);
                }
                v.setBackgroundResource(R.drawable.button_primary_bg);
                ((TextView)v).setTextColor(Color.BLACK);
                ((TextView)v).setTypeface(null, Typeface.BOLD);
                lastSelectedHourView = (TextView) v;
                selectedHour = hour;
                tvSummaryHour.setText(selectedHour);
            });

            gridHours.addView(hourView);
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return Math.round((float) dp * density);
    }

    private void setupNavigation() {
        ImageButton btnBack = findViewById(R.id.btn_back);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        findViewById(R.id.nav_inicio).setOnClickListener(v -> {
            startActivity(new Intent(this, Dashboard_Personal.class));
            finish();
        });

        findViewById(R.id.nav_servicios).setOnClickListener(v -> {
            startActivity(new Intent(this, Mis_Reparaciones.class));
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
}
