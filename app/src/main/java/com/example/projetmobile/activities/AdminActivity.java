package com.example.projetmobile.activities;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.adapters.AdminRoomAdapter;
import com.example.projetmobile.adapters.BookingAdapter;
import com.example.projetmobile.models.Booking;
import com.example.projetmobile.models.Room;
import com.example.projetmobile.models.User;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * AdminActivity — Tableau de bord administrateur
 * 3 onglets : Réservations | Salles | Statistiques
 */
public class AdminActivity extends AppCompatActivity {

    private Button btnTabBookings, btnTabRooms, btnTabStats;
    private RecyclerView recyclerBookings, recyclerRooms;
    private ScrollView scrollStats;
    private TextView tvStatUsers, tvStatRoomsAdmin, tvStatTotalBookings,
                     tvStatTodayBookings, tvStatTopRoom;
    private Realm realm;

    // 0 = Réservations, 1 = Salles, 2 = Statistiques
    private int currentTab = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Espace Admin");
        }

        realm = Realm.getDefaultInstance();

        btnTabBookings   = findViewById(R.id.btnTabBookings);
        btnTabRooms      = findViewById(R.id.btnTabRooms);
        btnTabStats      = findViewById(R.id.btnTabStats);
        recyclerBookings = findViewById(R.id.recyclerAdminBookings);
        recyclerRooms    = findViewById(R.id.recyclerAdminRooms);
        scrollStats      = findViewById(R.id.scrollStats);
        tvStatUsers          = findViewById(R.id.tvStatUsers);
        tvStatRoomsAdmin     = findViewById(R.id.tvStatRoomsAdmin);
        tvStatTotalBookings  = findViewById(R.id.tvStatTotalBookings);
        tvStatTodayBookings  = findViewById(R.id.tvStatTodayBookings);
        tvStatTopRoom        = findViewById(R.id.tvStatTopRoom);

        recyclerBookings.setLayoutManager(new LinearLayoutManager(this));
        recyclerRooms.setLayoutManager(new LinearLayoutManager(this));

        btnTabBookings.setOnClickListener(v -> showTab(0));
        btnTabRooms.setOnClickListener(v    -> showTab(1));
        btnTabStats.setOnClickListener(v    -> showTab(2));

        showTab(0); // Onglet réservations par défaut
    }

    private void showTab(int tab) {
        currentTab = tab;

        recyclerBookings.setVisibility(tab == 0 ? View.VISIBLE : View.GONE);
        recyclerRooms.setVisibility(   tab == 1 ? View.VISIBLE : View.GONE);
        scrollStats.setVisibility(     tab == 2 ? View.VISIBLE : View.GONE);

        String active   = "#1565C0";
        String inactive = "#90A4AE";
        btnTabBookings.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(tab == 0 ? active : inactive)));
        btnTabRooms.setBackgroundTintList(   ColorStateList.valueOf(Color.parseColor(tab == 1 ? active : inactive)));
        btnTabStats.setBackgroundTintList(   ColorStateList.valueOf(Color.parseColor(tab == 2 ? active : inactive)));

        if (tab == 0) loadBookings();
        if (tab == 1) loadRooms();
        if (tab == 2) loadStats();
    }

    private void loadBookings() {
        List<Booking> bookings = realm.copyFromRealm(realm.where(Booking.class).findAll());

        BookingAdapter adapter = new BookingAdapter(bookings, booking -> {
            new AlertDialog.Builder(this)
                    .setTitle("Supprimer la réservation")
                    .setMessage("Supprimer la réservation de \""
                            + booking.getBookerName() + "\" pour \""
                            + booking.getRoomName() + "\" ?")
                    .setPositiveButton("Supprimer", (dialog, which) -> {
                        String id = booking.getId();
                        realm.executeTransaction(r -> {
                            Booking b = r.where(Booking.class).equalTo("id", id).findFirst();
                            if (b != null) b.deleteFromRealm();
                        });
                        Toast.makeText(this, "Réservation supprimée", Toast.LENGTH_SHORT).show();
                        loadBookings(); // Recharger après suppression
                    })
                    .setNegativeButton("Annuler", null)
                    .show();
        }); // Pas de bouton Modifier pour l'admin

        recyclerBookings.setAdapter(adapter);
    }

    private void loadRooms() {
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        RealmResults<Room> rooms = realm.where(Room.class).findAll();
        AdminRoomAdapter adapter = new AdminRoomAdapter(rooms, today, realm);
        recyclerRooms.setAdapter(adapter);
    }

    private void loadStats() {
        // Utilisateurs (hors admin)
        long userCount = realm.where(User.class).equalTo("isAdmin", false).count();
        tvStatUsers.setText("Utilisateurs inscrits : " + userCount);

        // Salles
        long roomCount = realm.where(Room.class).count();
        tvStatRoomsAdmin.setText("Salles enregistrées : " + roomCount);

        // Réservations totales
        long totalBookings = realm.where(Booking.class).count();
        tvStatTotalBookings.setText("Réservations totales : " + totalBookings);

        // Réservations aujourd'hui
        String today = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
        long todayBookings = realm.where(Booking.class).equalTo("date", today).count();
        tvStatTodayBookings.setText("Réservations aujourd'hui : " + todayBookings);

        // Salle la plus réservée
        RealmResults<Booking> allBookings = realm.where(Booking.class).findAll();
        Map<String, Integer> countPerRoom = new HashMap<>();
        for (Booking b : allBookings) {
            countPerRoom.put(b.getRoomName(),
                    countPerRoom.getOrDefault(b.getRoomName(), 0) + 1);
        }

        String topRoom = "Aucune réservation";
        int topCount = 0;
        for (Map.Entry<String, Integer> entry : countPerRoom.entrySet()) {
            if (entry.getValue() > topCount) {
                topCount = entry.getValue();
                topRoom  = entry.getKey() + " (" + entry.getValue() + " réservation(s))";
            }
        }
        tvStatTopRoom.setText(topRoom);
    }

    @Override
    protected void onResume() {
        super.onResume();
        showTab(currentTab);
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
