package com.example.projetmobile.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Room;

import io.realm.Realm;

/**
 * EditRoomActivity — Modification d'une salle existante
 * Reçoit l'ID de la salle via l'Intent, pré-remplit les champs,
 * et enregistre les modifications dans Realm.
 */
public class EditRoomActivity extends AppCompatActivity {

    public static final String EXTRA_ROOM_ID = "roomId";

    private EditText editRoomName, editDescription, editCapacity;
    private Button btnSave;
    private Realm realm;
    private String roomId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_room);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Modifier la salle");
        }

        realm = Realm.getDefaultInstance();

        editRoomName    = findViewById(R.id.editRoomName);
        editDescription = findViewById(R.id.editDescription);
        editCapacity    = findViewById(R.id.editCapacity);
        btnSave         = findViewById(R.id.btnSaveRoom);

        // Récupérer l'ID de la salle transmis par RoomListActivity
        roomId = getIntent().getStringExtra(EXTRA_ROOM_ID);
        if (roomId == null) { finish(); return; }

        // Pré-remplir les champs avec les valeurs actuelles
        Room room = realm.where(Room.class).equalTo("id", roomId).findFirst();
        if (room == null) { finish(); return; }

        editRoomName.setText(room.getName());
        editDescription.setText(room.getDescription());
        editCapacity.setText(String.valueOf(room.getCapacity()));

        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void saveChanges() {
        String name     = editRoomName.getText().toString().trim();
        String desc     = editDescription.getText().toString().trim();
        String capStr   = editCapacity.getText().toString().trim();

        if (name.isEmpty()) {
            editRoomName.setError("Le nom est obligatoire");
            editRoomName.requestFocus();
            return;
        }
        if (capStr.isEmpty()) {
            editCapacity.setError("La capacité est obligatoire");
            editCapacity.requestFocus();
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capStr);
            if (capacity <= 0) {
                editCapacity.setError("La capacité doit être > 0");
                return;
            }
        } catch (NumberFormatException e) {
            editCapacity.setError("Valeur invalide");
            return;
        }

        final int finalCapacity = capacity;

        realm.executeTransaction(r -> {
            Room room = r.where(Room.class).equalTo("id", roomId).findFirst();
            if (room != null) {
                room.setName(name);
                room.setDescription(desc);
                room.setCapacity(finalCapacity);
            }
        });

        Toast.makeText(this, "Salle mise à jour", Toast.LENGTH_SHORT).show();
        finish();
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
