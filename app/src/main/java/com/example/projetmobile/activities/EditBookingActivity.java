package com.example.projetmobile.activities;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Booking;
import com.example.projetmobile.models.Room;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * EditBookingActivity — Modification d'une réservation existante
 * Pré-remplit les champs et vérifie les conflits en excluant la réservation courante.
 */
public class EditBookingActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ID = "bookingId";

    private TextView tvBookerInfo;
    private Spinner spinnerRooms;
    private Button btnDate, btnStartTime, btnEndTime, btnSave;

    private String bookingId;
    private String selectedDate      = "";
    private String selectedStartTime = "";
    private String selectedEndTime   = "";

    private List<Room> roomList;
    private Realm realm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_booking);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Modifier la réservation");
        }

        realm = Realm.getDefaultInstance();

        tvBookerInfo  = findViewById(R.id.tvBookerInfo);
        spinnerRooms  = findViewById(R.id.spinnerRooms);
        btnDate       = findViewById(R.id.btnDate);
        btnStartTime  = findViewById(R.id.btnStartTime);
        btnEndTime    = findViewById(R.id.btnEndTime);
        btnSave       = findViewById(R.id.btnSaveBooking);

        bookingId = getIntent().getStringExtra(EXTRA_BOOKING_ID);
        if (bookingId == null) { finish(); return; }

        Booking booking = realm.where(Booking.class).equalTo("id", bookingId).findFirst();
        if (booking == null) { finish(); return; }

        // Pré-remplir les informations existantes
        tvBookerInfo.setText(booking.getBookerName() + " (" + booking.getBookerEmail() + ")");

        selectedDate      = booking.getDate();
        selectedStartTime = booking.getStartTime();
        selectedEndTime   = booking.getEndTime();

        btnDate.setText("Date : " + selectedDate);
        btnStartTime.setText("Début : " + selectedStartTime);
        btnEndTime.setText("Fin : " + selectedEndTime);

        // Charger les salles dans le spinner
        loadRoomsIntoSpinner(booking.getRoomId());

        btnDate.setOnClickListener(v -> showDatePicker());
        btnStartTime.setOnClickListener(v -> showTimePicker(true));
        btnEndTime.setOnClickListener(v -> showTimePicker(false));
        btnSave.setOnClickListener(v -> saveChanges());
    }

    private void loadRoomsIntoSpinner(String currentRoomId) {
        RealmResults<Room> results = realm.where(Room.class).findAll();
        roomList = new ArrayList<>(realm.copyFromRealm(results));

        List<String> roomNames = new ArrayList<>();
        int selectedIndex = 0;
        for (int i = 0; i < roomList.size(); i++) {
            Room r = roomList.get(i);
            roomNames.add(r.getName() + "  (capacité : " + r.getCapacity() + ")");
            if (r.getId().equals(currentRoomId)) selectedIndex = i;
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this, android.R.layout.simple_spinner_item, roomNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRooms.setAdapter(adapter);
        spinnerRooms.setSelection(selectedIndex);
    }

    private void showDatePicker() {
        // Parser la date actuelle pour pré-sélectionner dans le calendrier
        String[] parts = selectedDate.split("/");
        int day   = Integer.parseInt(parts[0]);
        int month = Integer.parseInt(parts[1]) - 1;
        int year  = Integer.parseInt(parts[2]);

        new DatePickerDialog(this,
                (view, y, m, d) -> {
                    selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m + 1, y);
                    btnDate.setText("Date : " + selectedDate);
                }, year, month, day).show();
    }

    private void showTimePicker(boolean isStart) {
        String time = isStart ? selectedStartTime : selectedEndTime;
        String[] parts = time.split(":");
        int hour   = Integer.parseInt(parts[0]);
        int minute = Integer.parseInt(parts[1]);

        new TimePickerDialog(this,
                (view, h, min) -> {
                    String t = String.format(Locale.getDefault(), "%02d:%02d", h, min);
                    if (isStart) {
                        selectedStartTime = t;
                        btnStartTime.setText("Début : " + t);
                    } else {
                        selectedEndTime = t;
                        btnEndTime.setText("Fin : " + t);
                    }
                }, hour, minute, true).show();
    }

    private void saveChanges() {
        if (selectedDate.isEmpty() || selectedStartTime.isEmpty() || selectedEndTime.isEmpty()) {
            Toast.makeText(this, "Veuillez renseigner tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }
        if (toMinutes(selectedStartTime) >= toMinutes(selectedEndTime)) {
            Toast.makeText(this, "L'heure de fin doit être après l'heure de début", Toast.LENGTH_SHORT).show();
            return;
        }

        Room selectedRoom = roomList.get(spinnerRooms.getSelectedItemPosition());

        // Vérifier les conflits en excluant la réservation en cours de modification
        if (hasConflict(bookingId, selectedRoom.getId(), selectedDate, selectedStartTime, selectedEndTime)) {
            Toast.makeText(this, "Conflit détecté ! Ce créneau est déjà pris.", Toast.LENGTH_LONG).show();
            return;
        }

        realm.executeTransaction(r -> {
            Booking b = r.where(Booking.class).equalTo("id", bookingId).findFirst();
            if (b != null) {
                b.setRoomId(selectedRoom.getId());
                b.setRoomName(selectedRoom.getName());
                b.setDate(selectedDate);
                b.setStartTime(selectedStartTime);
                b.setEndTime(selectedEndTime);
            }
        });

        Toast.makeText(this, "Réservation mise à jour", Toast.LENGTH_SHORT).show();
        finish();
    }

    private boolean hasConflict(String currentBookingId, String roomId, String date,
                                 String startTime, String endTime) {
        RealmResults<Booking> existing = realm.where(Booking.class)
                .equalTo("roomId", roomId)
                .equalTo("date", date)
                .notEqualTo("id", currentBookingId)
                .findAll();

        int newStart = toMinutes(startTime);
        int newEnd   = toMinutes(endTime);

        for (Booking b : existing) {
            if (newStart < toMinutes(b.getEndTime()) && newEnd > toMinutes(b.getStartTime()))
                return true;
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
