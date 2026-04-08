package com.example.projetmobile.activities;

import android.content.Intent;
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

public class RegisterActivity extends AppCompatActivity {

    private EditText editName, editEmail, editPassword;
    private Button btnRegister;
    private TextView tvGoLogin;

    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        realm = Realm.getDefaultInstance();

        editName     = findViewById(R.id.editName);
        editEmail    = findViewById(R.id.editEmail);
        editPassword = findViewById(R.id.editPassword);
        btnRegister  = findViewById(R.id.btnRegister);
        tvGoLogin    = findViewById(R.id.tvGoLogin);

        btnRegister.setOnClickListener(v -> handleRegister());
        tvGoLogin.setOnClickListener(v -> finish());
    }

    private void handleRegister() {
        String name     = editName.getText().toString().trim();
        String email    = editEmail.getText().toString().trim().toLowerCase();
        String password = editPassword.getText().toString().trim();

        // ---- Sécurité : Validation des entrées ----
        if (name.isEmpty() || email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!SecurityUtils.isValidEmail(email)) {
            Toast.makeText(this, "Format d'email invalide", Toast.LENGTH_SHORT).show();
            return;
        }

        if (password.length() < 6) {
            Toast.makeText(this, "Mot de passe trop court (min. 6 caractères)", Toast.LENGTH_SHORT).show();
            return;
        }

        // Vérifier si l'email est déjà pris
        User existing = realm.where(User.class).equalTo("email", email).findFirst();
        if (existing != null) {
            Toast.makeText(this, "Cet email est déjà utilisé", Toast.LENGTH_SHORT).show();
            return;
        }

        // ---- Sécurité : Hachage du mot de passe ----
        // On ne stocke jamais le mot de passe en clair dans la base de données.
        String hashedPassword = SecurityUtils.hashPassword(password);

        try {
            realm.executeTransaction(r -> {
                User newUser = new User(email, hashedPassword, name);
                r.insert(newUser);
            });
        } catch (Exception e) {
            Toast.makeText(this, "Erreur lors de l'enregistrement", Toast.LENGTH_LONG).show();
            return;
        }

        Toast.makeText(this, "Compte créé avec succès !", Toast.LENGTH_SHORT).show();
        finish(); // Retour à l'écran de connexion
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) realm.close();
    }
}
