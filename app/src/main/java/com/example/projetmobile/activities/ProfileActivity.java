package com.example.projetmobile.activities;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Booking;
import com.example.projetmobile.models.User;
import com.example.projetmobile.utils.SecurityUtils;

import io.realm.Realm;

/**
 * ProfileActivity — Page profil de l'utilisateur connecté
 */
public class ProfileActivity extends AppCompatActivity {

    private TextView tvAvatar, tvProfileName, tvProfileEmail, tvAdminBadge, tvStatBookings;
    private EditText editCurrentPassword, editNewPassword, editConfirmPassword;
    private Button btnSavePassword;
    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mon Profil");
        }

        realm = Realm.getDefaultInstance();

        tvAvatar             = findViewById(R.id.tvAvatar);
        tvProfileName        = findViewById(R.id.tvProfileName);
        tvProfileEmail       = findViewById(R.id.tvProfileEmail);
        tvAdminBadge         = findViewById(R.id.tvAdminBadge);
        tvStatBookings       = findViewById(R.id.tvStatBookings);
        editCurrentPassword  = findViewById(R.id.editCurrentPassword);
        editNewPassword      = findViewById(R.id.editNewPassword);
        editConfirmPassword  = findViewById(R.id.editConfirmPassword);
        btnSavePassword      = findViewById(R.id.btnSavePassword);

        loadProfile();

        btnSavePassword.setOnClickListener(v -> changePassword());
    }

    private void loadProfile() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString(LoginActivity.KEY_USER_EMAIL, null);
        if (email == null) { finish(); return; }

        User user = realm.where(User.class).equalTo("email", email).findFirst();
        if (user == null) { finish(); return; }

        tvProfileName.setText(user.getName());
        tvProfileEmail.setText(user.getEmail());

        if (!user.getName().isEmpty()) {
            tvAvatar.setText(String.valueOf(user.getName().charAt(0)).toUpperCase());
        }

        if (user.isAdmin()) {
            tvAdminBadge.setVisibility(View.VISIBLE);
        }

        long bookingCount = realm.where(Booking.class)
                .equalTo("bookerEmail", email)
                .count();
        tvStatBookings.setText("Réservations effectuées : " + bookingCount);
    }

    private void changePassword() {
        String current  = editCurrentPassword.getText().toString().trim();
        String newPass  = editNewPassword.getText().toString().trim();
        String confirm  = editConfirmPassword.getText().toString().trim();

        if (current.isEmpty() || newPass.isEmpty() || confirm.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (newPass.length() < 6) {
            editNewPassword.setError("Le mot de passe doit contenir au moins 6 caractères");
            return;
        }

        if (!newPass.equals(confirm)) {
            editConfirmPassword.setError("Les mots de passe ne correspondent pas");
            return;
        }

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString(LoginActivity.KEY_USER_EMAIL, null);
        if (email == null) return;

        User user = realm.where(User.class).equalTo("email", email).findFirst();
        if (user == null) return;

        // ---- Sécurité : Comparaison des Hashs ----
        String currentHashed = SecurityUtils.hashPassword(current);
        if (!user.getPassword().equals(currentHashed)) {
            editCurrentPassword.setError("Mot de passe actuel incorrect");
            return;
        }

        // Sauvegarder le nouveau hash
        String newHashed = SecurityUtils.hashPassword(newPass);
        realm.executeTransaction(r -> {
            User u = r.where(User.class).equalTo("email", email).findFirst();
            if (u != null) u.setPassword(newHashed);
        });

        Toast.makeText(this, "Mot de passe mis à jour", Toast.LENGTH_SHORT).show();
        editCurrentPassword.setText("");
        editNewPassword.setText("");
        editConfirmPassword.setText("");
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) realm.close();
    }
}
