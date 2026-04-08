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
 * AddRoomActivity — Formulaire d'ajout d'une salle
 */
public class AddRoomActivity extends AppCompatActivity {

    private EditText editRoomName, editDescription, editCapacity;
    private Button btnSave;
    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_room);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Ajouter une salle");
        }

        realm = Realm.getDefaultInstance();

        editRoomName    = findViewById(R.id.editRoomName);
        editDescription = findViewById(R.id.editDescription);
        editCapacity    = findViewById(R.id.editCapacity);
        btnSave         = findViewById(R.id.btnSaveRoom);

        btnSave.setOnClickListener(v -> saveRoom());
    }

    private void saveRoom() {
        String name        = editRoomName.getText().toString().trim();
        String description = editDescription.getText().toString().trim();
        String capStr      = editCapacity.getText().toString().trim();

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
                editCapacity.setError("La capacité doit être supérieure à 0");
                return;
            }
        } catch (NumberFormatException e) {
            editCapacity.setError("Valeur invalide");
            return;
        }

        final int finalCapacity = capacity;

        realm.executeTransaction(r -> {
            Room newRoom = new Room(name, description, finalCapacity);
            r.insert(newRoom);
        });

        Toast.makeText(this, "Salle \"" + name + "\" ajoutée !", Toast.LENGTH_SHORT).show();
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
