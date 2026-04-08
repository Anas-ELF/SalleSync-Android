package com.example.projetmobile.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Booking;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * BookingAdapter — Adaptateur pour la liste des réservations
 *
 * La barre d'accentuation colorée (vBookingAccent) change selon la date :
 *   - Orange  : réservation aujourd'hui
 *   - Bleu    : réservation future
 *   - Gris    : réservation passée
 *
 * Le bouton "Modifier" est masqué si aucun editListener n'est fourni (vue admin).
 */
public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    public interface OnCancelClickListener {
        void onCancel(Booking booking);
    }

    public interface OnEditClickListener {
        void onEdit(Booking booking);
    }

    private final List<Booking> bookings;
    private final OnCancelClickListener cancelListener;
    private final OnEditClickListener editListener; // null = bouton Modifier masqué

    // Constructeur complet (avec bouton Modifier)
    public BookingAdapter(List<Booking> bookings,
                          OnCancelClickListener cancelListener,
                          OnEditClickListener editListener) {
        this.bookings       = bookings;
        this.cancelListener = cancelListener;
        this.editListener   = editListener;
    }

    // Constructeur simplifié (sans bouton Modifier, pour la vue admin)
    public BookingAdapter(List<Booking> bookings, OnCancelClickListener cancelListener) {
        this(bookings, cancelListener, null);
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        if (booking == null) return;

        holder.tvRoomName.setText(booking.getRoomName());
        holder.tvBookerName.setText("Réservé par : " + booking.getBookerName());
        holder.tvDate.setText(booking.getDate());
        holder.tvTime.setText(booking.getStartTime() + "  →  " + booking.getEndTime());

        // Couleur de la barre selon la date
        holder.vBookingAccent.setBackgroundColor(getAccentColor(booking.getDate()));

        // Bouton Annuler
        holder.btnCancel.setOnClickListener(v -> cancelListener.onCancel(booking));

        // Bouton Modifier : visible seulement si un listener est fourni
        if (editListener != null) {
            holder.btnEdit.setVisibility(View.VISIBLE);
            holder.btnEdit.setOnClickListener(v -> editListener.onEdit(booking));
        } else {
            holder.btnEdit.setVisibility(View.GONE);
        }
    }

    /**
     * Détermine la couleur de la barre selon la date de la réservation :
     *   - Orange  (#E65100) : c'est aujourd'hui
     *   - Bleu    (#1565C0) : dans le futur
     *   - Gris    (#90A4AE) : dans le passé
     */
    private int getAccentColor(String dateStr) {
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());
            Date bookingDate = sdf.parse(dateStr);

            // Minuit d'aujourd'hui (pour comparaison sans l'heure)
            Calendar todayCal = Calendar.getInstance();
            todayCal.set(Calendar.HOUR_OF_DAY, 0);
            todayCal.set(Calendar.MINUTE, 0);
            todayCal.set(Calendar.SECOND, 0);
            todayCal.set(Calendar.MILLISECOND, 0);

            Calendar bookingCal = Calendar.getInstance();
            bookingCal.setTime(bookingDate);
            bookingCal.set(Calendar.HOUR_OF_DAY, 0);
            bookingCal.set(Calendar.MINUTE, 0);
            bookingCal.set(Calendar.SECOND, 0);
            bookingCal.set(Calendar.MILLISECOND, 0);

            if (bookingCal.equals(todayCal)) return 0xFFE65100; // orange = aujourd'hui
            if (bookingCal.after(todayCal))  return 0xFF1565C0; // bleu   = futur
            return 0xFF90A4AE;                                   // gris   = passé
        } catch (Exception e) {
            return 0xFF1565C0; // bleu par défaut si erreur de parsing
        }
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvBookerName, tvDate, tvTime;
        Button btnCancel, btnEdit;
        View vBookingAccent;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName      = itemView.findViewById(R.id.tvRoomName);
            tvBookerName    = itemView.findViewById(R.id.tvBookerName);
            tvDate          = itemView.findViewById(R.id.tvDate);
            tvTime          = itemView.findViewById(R.id.tvTime);
            btnCancel       = itemView.findViewById(R.id.btnCancel);
            btnEdit         = itemView.findViewById(R.id.btnEdit);
            vBookingAccent  = itemView.findViewById(R.id.vBookingAccent);
        }
    }
}
