package com.example.nexo;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class EditarPerfil extends AppCompatActivity {

    private EditText etName, etPhone;
    private TextView tvEmail;
    private SharedPreferences prefs;
    private String currentUserEmail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_editar_perfil);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        prefs = getSharedPreferences("UserPrefs", MODE_PRIVATE);
        currentUserEmail = prefs.getString("currentUserEmail", "");

        etName = findViewById(R.id.et_edit_name);
        etPhone = findViewById(R.id.et_edit_phone);
        tvEmail = findViewById(R.id.tv_edit_email);

        loadUserData();

        findViewById(R.id.btn_back).setOnClickListener(v -> finish());
        findViewById(R.id.btn_save_profile).setOnClickListener(v -> saveProfile());
    }

    private void loadUserData() {
        String name = prefs.getString(currentUserEmail + "_name", "");
        String phone = prefs.getString(currentUserEmail + "_phone", "No asignado");

        etName.setText(name);
        etPhone.setText(phone);
        tvEmail.setText(currentUserEmail);
    }

    private void saveProfile() {
        String newName = etName.getText().toString().trim();
        String newPhone = etPhone.getText().toString().trim();

        if (newName.isEmpty()) {
            Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        SharedPreferences.Editor editor = prefs.edit();
        editor.putString(currentUserEmail + "_name", newName);
        editor.putString(currentUserEmail + "_phone", newPhone);
        editor.apply();

        Toast.makeText(this, "Perfil actualizado con éxito", Toast.LENGTH_SHORT).show();
        finish();
    }
}
