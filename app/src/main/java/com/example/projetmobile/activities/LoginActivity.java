package com.example.projetmobile.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.R;
import com.example.projetmobile.models.User;
import com.example.projetmobile.utils.SecurityUtils;

import io.realm.Realm;

public class LoginActivity extends AppCompatActivity {

    private EditText editEmail, editPassword;
    private Button btnLogin;
    private TextView tvGoRegister;

    private Realm realm;

    public static final String PREFS_NAME     = "RoomBookingPrefs";
    public static final String KEY_USER_EMAIL = "userEmail";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        realm = Realm.getDefaultInstance();

        editEmail    = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnLogin     = findViewById(R.id.btnLogin);
        tvGoRegister = findViewById(R.id.tvGoRegister);

        // Si déjà connecté → aller directement au menu
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (prefs.getString(KEY_USER_EMAIL, null) != null) {
            goToMain();
            return;
        }

        btnLogin.setOnClickListener(v -> handleLogin());

        tvGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void handleLogin() {
        String email    = editEmail.getText().toString().trim().toLowerCase();
        String password = editPassword.getText().toString().trim();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        // ---- Sécurité : Protection contre le brute-force (simplifié) ----
        // Dans une app réelle, on bloquerait après X tentatives.

        // Étape 1 : chercher l'utilisateur par email
        User user = realm.where(User.class)
                .equalTo("email", email)
                .findFirst();

        if (user == null) {
            // Message générique pour éviter l'énumération d'utilisateurs
            Toast.makeText(this, "Identifiants invalides", Toast.LENGTH_SHORT).show();
            return;
        }

        // Étape 2 : Hacher le mot de passe saisi et comparer avec le hash stocké
        String hashedInput = SecurityUtils.hashPassword(password);
        if (!user.getPassword().equals(hashedInput)) {
            Toast.makeText(this, "Identifiants invalides", Toast.LENGTH_SHORT).show();
            return;
        }

        // Connexion réussie
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
                .edit().putString(LoginActivity.KEY_USER_EMAIL, email).apply();

        Toast.makeText(this, "Bienvenue " + user.getName() + " !", Toast.LENGTH_SHORT).show();
        goToMain();
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) realm.close();
    }
}
