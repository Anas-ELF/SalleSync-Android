package com.example.projetmobile.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Booking;
import com.example.projetmobile.models.Room;
import com.example.projetmobile.models.User;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * BookingActivity — Formulaire de réservation d'une salle
 */
public class BookingActivity extends AppCompatActivity {

    private Spinner spinnerRooms;
    private EditText editBookerName;
    private Button btnDate, btnStartTime, btnEndTime, btnSave;

    private String selectedDate      = "";
    private String selectedStartTime = "";
    private String selectedEndTime   = "";

    private List<Room> roomList;
    private Realm realm;
    private String loggedEmail = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Nouvelle réservation");
        }

        realm = Realm.getDefaultInstance();

        spinnerRooms   = findViewById(R.id.spinnerRooms);
        editBookerName = findViewById(R.id.editBookerName);
        btnDate        = findViewById(R.id.btnDate);
        btnStartTime   = findViewById(R.id.btnStartTime);
        btnEndTime     = findViewById(R.id.btnEndTime);
        btnSave        = findViewById(R.id.btnSaveBooking);

        // Auto-remplir le nom du réservant depuis le compte connecté
        SharedPreferences prefs = getSharedPreferences(LoginActivity.PREFS_NAME, MODE_PRIVATE);
        loggedEmail = prefs.getString(LoginActivity.KEY_USER_EMAIL, "");
        if (!loggedEmail.isEmpty()) {
            User user = realm.where(User.class).equalTo("email", loggedEmail).findFirst();
            if (user != null) {
                editBookerName.setText(user.getName());
            }
        }

        loadRoomsIntoSpinner();

        btnDate.setOnClickListener(v -> showDatePicker());
        btnStartTime.setOnClickListener(v -> showTimePicker(true));
        btnEndTime.setOnClickListener(v -> showTimePicker(false));
        btnSave.setOnClickListener(v -> saveBooking());
    }

    private void loadRoomsIntoSpinner() {
        RealmResults<Room> results = realm.where(Room.class).findAll();
        roomList = new ArrayList<>(realm.copyFromRealm(results));

        if (roomList.isEmpty()) {
            Toast.makeText(this, "Aucune salle disponible. Ajoutez d'abord une salle.", Toast.LENGTH_LONG).show();
            btnSave.setEnabled(false);
            return;
        }

        List<String> roomNames = new ArrayList<>();
        for (Room room : roomList) {
            roomNames.add(room.getName() + "  (capacité : " + room.getCapacity() + ")");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roomNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRooms.setAdapter(adapter);
    }

    private void showDatePicker() {
        Calendar today = Calendar.getInstance();
        new DatePickerDialog(this,
                (view, year, month, dayOfMonth) -> {
                    selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d",
                            dayOfMonth, month + 1, year);
                    btnDate.setText("Date : " + selectedDate);
                },
                today.get(Calendar.YEAR),
                today.get(Calendar.MONTH),
                today.get(Calendar.DAY_OF_MONTH)
        ).show();
    }

    private void showTimePicker(boolean isStart) {
        Calendar now = Calendar.getInstance();
        new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    String time = String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute);
                    if (isStart) {
                        selectedStartTime = time;
                        btnStartTime.setText("Début : " + time);
                    } else {
                        selectedEndTime = time;
                        btnEndTime.setText("Fin : " + time);
                    }
                },
                now.get(Calendar.HOUR_OF_DAY),
                now.get(Calendar.MINUTE),
                true
        ).show();
    }

    private void saveBooking() {
        if (roomList == null || roomList.isEmpty()) {
            Toast.makeText(this, "Aucune salle disponible", Toast.LENGTH_SHORT).show();
            return;
        }

        String bookerName = editBookerName.getText().toString().trim();

        if (bookerName.isEmpty()) {
            editBookerName.setError("Votre nom est obligatoire");
            editBookerName.requestFocus();
            return;
        }
        if (selectedDate.isEmpty()) {
            Toast.makeText(this, "Veuillez choisir une date", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedStartTime.isEmpty()) {
            Toast.makeText(this, "Veuillez choisir une heure de début", Toast.LENGTH_SHORT).show();
            return;
        }
        if (selectedEndTime.isEmpty()) {
            Toast.makeText(this, "Veuillez choisir une heure de fin", Toast.LENGTH_SHORT).show();
            return;
        }
        if (toMinutes(selectedStartTime) >= toMinutes(selectedEndTime)) {
            Toast.makeText(this, "L'heure de fin doit être après l'heure de début", Toast.LENGTH_SHORT).show();
            return;
        }

        Room selectedRoom = roomList.get(spinnerRooms.getSelectedItemPosition());

        if (hasConflict(selectedRoom.getId(), selectedDate, selectedStartTime, selectedEndTime)) {
            Toast.makeText(this, "Conflit détecté ! Cette salle est déjà réservée sur ce créneau.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        realm.executeTransaction(r -> {
            Booking booking = new Booking(
                    selectedRoom.getId(), selectedRoom.getName(),
                    bookerName, loggedEmail,
                    selectedDate, selectedStartTime, selectedEndTime);
            r.insert(booking);
        });

        Toast.makeText(this, "Réservation confirmée !", Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean hasConflict(String roomId, String date, String startTime, String endTime) {
        RealmResults<Booking> existingBookings = realm.where(Booking.class)
                .equalTo("roomId", roomId)
                .equalTo("date", date)
                .findAll();

        int newStart = toMinutes(startTime);
        int newEnd   = toMinutes(endTime);

        for (Booking existing : existingBookings) {
            int existStart = toMinutes(existing.getStartTime());
            int existEnd   = toMinutes(existing.getEndTime());
            if (newStart < existEnd && newEnd > existStart) return true;
        }
        return false;
    }

    private int toMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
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
