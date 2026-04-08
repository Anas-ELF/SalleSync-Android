package com.example.projetmobile.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.adapters.BookingAdapter;
import com.example.projetmobile.models.Booking;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * BookingListActivity — Mes réservations avec filtre À venir / Passées
 */
public class BookingListActivity extends AppCompatActivity {

    private Button btnTabUpcoming, btnTabPast;
    private RecyclerView recyclerView;
    private FloatingActionButton fabBook;
    private TextView tvEmpty;
    private Realm realm;
    private boolean showUpcoming = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Mes Réservations");
        }

        realm = Realm.getDefaultInstance();

        btnTabUpcoming = findViewById(R.id.btnTabUpcoming);
        btnTabPast     = findViewById(R.id.btnTabPast);
        recyclerView   = findViewById(R.id.recyclerBookings);
        fabBook        = findViewById(R.id.fabNewBooking);
        tvEmpty        = findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        btnTabUpcoming.setOnClickListener(v -> { showUpcoming = true;  loadBookings(); });
        btnTabPast.setOnClickListener(v    -> { showUpcoming = false; loadBookings(); });

        fabBook.setOnClickListener(v ->
                startActivity(new Intent(this, BookingActivity.class)));

        loadBookings();
    }

    private void loadBookings() {
        // Mettre à jour les couleurs des onglets
        btnTabUpcoming.setBackgroundTintList(ColorStateList.valueOf(
                showUpcoming ? Color.parseColor("#2E7D32") : Color.parseColor("#90A4AE")));
        btnTabPast.setBackgroundTintList(ColorStateList.valueOf(
                showUpcoming ? Color.parseColor("#90A4AE") : Color.parseColor("#2E7D32")));

        // Récupérer l'email connecté
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString(LoginActivity.KEY_USER_EMAIL, null);

        // Sécurité : si aucun email n'est trouvé (session invalide), ne rien afficher
        if (email == null || email.trim().isEmpty()) {
            tvEmpty.setText(showUpcoming ? "Aucune réservation à venir" : "Aucune réservation passée");
            tvEmpty.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            recyclerView.setAdapter(null);
            return;
        }

        // Uniquement les réservations appartenant à cet email (filtre strict)
        RealmResults<Booking> allBookings = realm.where(Booking.class)
                .equalTo("bookerEmail", email)
                .findAll();

        // Filtrer selon l'onglet actif
        List<Booking> filtered = new ArrayList<>();
        for (Booking b : allBookings) {
            if (showUpcoming == isUpcoming(b.getDate())) {
                filtered.add(realm.copyFromRealm(b));
            }
        }

        // Afficher le message vide si nécessaire
        tvEmpty.setText(showUpcoming ? "Aucune réservation à venir" : "Aucune réservation passée");
        tvEmpty.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(filtered.isEmpty() ? View.GONE : View.VISIBLE);

        BookingAdapter adapter = new BookingAdapter(
                filtered,
                // Bouton Annuler
                booking -> new AlertDialog.Builder(this)
                        .setTitle("Annuler la réservation")
                        .setMessage("Annuler la réservation pour \"" + booking.getRoomName()
                                + "\" le " + booking.getDate() + " ?")
                        .setPositiveButton("Oui, annuler", (dialog, which) -> {
                            cancelBooking(booking.getId());
                        })
                        .setNegativeButton("Non, garder", null)
                        .show(),
                // Bouton Modifier
                booking -> {
                    Intent intent = new Intent(this, EditBookingActivity.class);
                    intent.putExtra(EditBookingActivity.EXTRA_BOOKING_ID, booking.getId());
                    startActivity(intent);
                }
        );

        recyclerView.setAdapter(adapter);
    }

    /**
     * Retourne true si la date est aujourd'hui ou dans le futur.
     * Compare les dates après parsing du format "dd/MM/yyyy".
     */
    private boolean isUpcoming(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            java.util.Date bookingDate = sdf.parse(dateStr);
            Calendar todayCal = Calendar.getInstance();
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);
            return bookingDate != null && !bookingDate.before(todayCal.getTime());
        } catch (Exception e) {
            return true;
        }
    }

    private void cancelBooking(String bookingId) {
        realm.executeTransaction(r -> {
            Booking b = r.where(Booking.class).equalTo("id", bookingId).findFirst();
            if (b != null) b.deleteFromRealm();
        });
        Toast.makeText(this, "Réservation annulée", Toast.LENGTH_SHORT).show();
        loadBookings();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBookings();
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
