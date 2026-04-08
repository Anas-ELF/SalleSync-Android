package com.example.projetmobile.activities;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;

import com.example.projetmobile.R;
import com.example.projetmobile.adapters.RoomAdapter;
import com.example.projetmobile.models.Room;
import com.example.projetmobile.models.User;
import com.example.projetmobile.utils.SecurityUtils;

import io.realm.Case;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * RoomListActivity — Liste des salles disponibles
 */
public class RoomListActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private FloatingActionButton fabAdd;
    private EditText editSearch;
    private Realm realm;
    private boolean isAdmin = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_room_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Salles disponibles");
        }

        realm = Realm.getDefaultInstance();

        recyclerView = findViewById(R.id.recyclerRooms);
        fabAdd       = findViewById(R.id.fabAddRoom);
        editSearch   = findViewById(R.id.editSearch);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        String email = prefs.getString(LoginActivity.KEY_USER_EMAIL, null);
        if (email != null) {
            User user = realm.where(User.class).equalTo("email", email).findFirst();
            isAdmin = (user != null && user.isAdmin());
        }

        if (isAdmin) {
            fabAdd.setVisibility(View.VISIBLE);
            fabAdd.setOnClickListener(v ->
                    startActivity(new Intent(this, AddRoomActivity.class)));
        } else {
            fabAdd.setVisibility(View.GONE);
        }

        loadRooms("");

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                loadRooms(s.toString());
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void insertDefaultRooms() {
        // ---- Sécurité : Initialisation sécurisée du compte admin ----
        if (realm.where(User.class).equalTo("email", "admin@admin.com").findFirst() == null) {
            realm.executeTransaction(r -> {
                // On hache aussi le mot de passe de l'admin par défaut
                String adminPass = SecurityUtils.hashPassword("admin1234");
                User admin = new User("admin@admin.com", adminPass, "Administrateur");
                admin.setAdmin(true);
                r.insert(admin);
            });
        }

        if (realm.where(Room.class).count() > 0) return;

        realm.executeTransaction(r -> {
            r.insert(new Room("Salle Atlas",           "Salle de réunion standard avec projecteur",        12));
            r.insert(new Room("Salle Rif",             "Petite salle pour réunions d'équipe",               6));
            r.insert(new Room("Salle Sahara",          "Grande salle de conférence",                       30));
            r.insert(new Room("Salle Zellige",         "Salle de formation avec tableau blanc interactif", 25));
            r.insert(new Room("Salle Andalous",        "Salle polyvalente avec équipement audiovisuel",    20));
            r.insert(new Room("Salle Ibn Battuta",     "Amphithéâtre pour grandes présentations",          60));
            r.insert(new Room("Salle Toubkal",         "Salle de conférence avec vue panoramique",         25));
            r.insert(new Room("Salle Oasis",           "Espace détente et réunions informelles",           15));
            r.insert(new Room("Salle Silicon",         "Salle tech avec postes informatiques",             20));
            r.insert(new Room("Salle DataLab",         "Laboratoire de données et analytics",              20));
            r.insert(new Room("Bibliothèque Noor",     "Espace de lecture et de travail silencieux",       30));
            r.insert(new Room("Salle Focus",           "Salle calme pour travail concentré",               10));
            r.insert(new Room("Salle Brainstorm",      "Salle créative avec murs blancs inscriptibles",    15));
            r.insert(new Room("Salle Studio",          "Studio d'enregistrement et de production",          8));
            r.insert(new Room("Salle TechLab Hardware","Laboratoire matériel et prototypage",              20));
        });
    }

    private void loadRooms(String filter) {
        insertDefaultRooms();

        RealmResults<Room> rooms;
        if (filter != null && !filter.trim().isEmpty()) {
            rooms = realm.where(Room.class)
                    .contains("name", filter.trim(), Case.INSENSITIVE)
                    .findAll();
        } else {
            rooms = realm.where(Room.class).findAll();
        }

        String today = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                .format(new java.util.Date());

        RoomAdapter.OnRoomLongClickListener longClickListener = isAdmin ? room -> {
            new AlertDialog.Builder(this)
                    .setTitle(room.getName())
                    .setItems(new String[]{"Modifier", "Supprimer"}, (dialog, which) -> {
                        if (which == 0) {
                            Intent intent = new Intent(this, EditRoomActivity.class);
                            intent.putExtra(EditRoomActivity.EXTRA_ROOM_ID, room.getId());
                            startActivity(intent);
                        } else {
                            new AlertDialog.Builder(this)
                                    .setTitle("Supprimer la salle")
                                    .setMessage("Supprimer \"" + room.getName() + "\" ? Toutes ses réservations seront perdues.")
                                    .setPositiveButton("Supprimer", (d, w) -> deleteRoom(room.getId()))
                                    .setNegativeButton("Annuler", null)
                                    .show();
                        }
                    })
                    .show();
        } : null;

        RoomAdapter adapter = new RoomAdapter(rooms, longClickListener, realm, today, isAdmin);
        recyclerView.setAdapter(adapter);
    }

    private void deleteRoom(String roomId) {
        realm.executeTransaction(r -> {
            Room room = r.where(Room.class).equalTo("id", roomId).findFirst();
            if (room != null) room.deleteFromRealm();
        });
        Toast.makeText(this, "Salle supprimée", Toast.LENGTH_SHORT).show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        String current = editSearch != null ? editSearch.getText().toString() : "";
        loadRooms(current);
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
