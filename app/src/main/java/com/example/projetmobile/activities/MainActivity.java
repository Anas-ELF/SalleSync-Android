package com.example.projetmobile.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Booking;
import com.example.projetmobile.models.Room;
import com.example.projetmobile.models.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import io.realm.Realm;

/**
 * MainActivity — Tableau de bord principal de SalleSync
 *
 * Architecture visuelle :
 * - Bandeau bleu en haut : salutation + 3 stats en temps réel
 * - Zone blanche : cartes de navigation cliquables
 */
public class MainActivity extends AppCompatActivity {

    // Stats et bienvenue (dans le header bleu)
    private TextView tvWelcome, tvStatRooms, tvStatToday, tvStatMine;

    // Cartes de navigation (CardView cliquables)
    private View cardRooms, cardBookings, cardAdmin;

    // Boutons
    private Button btnProfile, btnLogout;

    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Masquer la barre d'action sur cet écran (le header bleu fait office de barre)
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        realm = Realm.getDefaultInstance();

        // Lier les vues
        tvWelcome    = findViewById(R.id.tvWelcome);
        tvStatRooms  = findViewById(R.id.tvStatRooms);
        tvStatToday  = findViewById(R.id.tvStatToday);
        tvStatMine   = findViewById(R.id.tvStatMine);
        cardRooms    = findViewById(R.id.cardRooms);
        cardBookings = findViewById(R.id.cardBookings);
        cardAdmin    = findViewById(R.id.cardAdmin);
        btnProfile   = findViewById(R.id.btnProfile);
        btnLogout    = findViewById(R.id.btnLogout);

        // Navigation
        cardRooms.setOnClickListener(v ->
                startActivity(new Intent(this, RoomListActivity.class)));

        cardBookings.setOnClickListener(v ->
                startActivity(new Intent(this, BookingListActivity.class)));

        cardAdmin.setOnClickListener(v ->
                startActivity(new Intent(this, AdminActivity.class)));

        btnProfile.setOnClickListener(v ->
                startActivity(new Intent(this, ProfileActivity.class)));

        btnLogout.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
            prefs.edit().remove(LoginActivity.KEY_USER_EMAIL).apply();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Rafraîchit les stats et le message de bienvenue à chaque retour sur l'écran
        refreshDashboard();
    }

    private void refreshDashboard() {
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString(LoginActivity.KEY_USER_EMAIL, null);

        // Message de bienvenue personnalisé
        if (email != null) {
            User user = realm.where(User.class).equalTo("email", email).findFirst();
            if (user != null) {
                tvWelcome.setText("Bienvenue, " + user.getName() + " 👋");
                // Afficher la carte admin uniquement pour les administrateurs
                cardAdmin.setVisibility(user.isAdmin() ? View.VISIBLE : View.GONE);
            }
        }

        // Stat 1 : nombre total de salles
        long roomCount = realm.where(Room.class).count();
        tvStatRooms.setText(String.valueOf(roomCount));

        // Stat 2 : réservations du jour (toute l'application)
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        long todayCount = realm.where(Booking.class).equalTo("date", today).count();
        tvStatToday.setText(String.valueOf(todayCount));

        // Stat 3 : mes réservations personnelles (filtrées par email)
        long mineCount = (email != null)
                ? realm.where(Booking.class).equalTo("bookerEmail", email).count()
                : 0;
        tvStatMine.setText(String.valueOf(mineCount));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (realm != null && !realm.isClosed()) realm.close();
    }
}
