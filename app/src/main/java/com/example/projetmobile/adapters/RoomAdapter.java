package com.example.projetmobile.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.projetmobile.R;
import com.example.projetmobile.models.Booking;
import com.example.projetmobile.models.Room;

import io.realm.Realm;
import io.realm.RealmResults;

/**
 * RoomAdapter — Adaptateur pour le RecyclerView des salles
 *
 * Affiche chaque salle avec son statut de disponibilité du jour.
 * Le hint "Appui long pour modifier" et le long-click sont visibles/actifs
 * UNIQUEMENT pour les administrateurs (paramètre isAdmin).
 */
public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomLongClickListener {
        void onLongClick(Room room);
    }

    private final RealmResults<Room> rooms;
    private final OnRoomLongClickListener listener;
    private final Realm realm;
    private final String today;
    private final boolean isAdmin;

    public RoomAdapter(RealmResults<Room> rooms, OnRoomLongClickListener listener,
                       Realm realm, String today, boolean isAdmin) {
        this.rooms   = rooms;
        this.listener = listener;
        this.realm   = realm;
        this.today   = today;
        this.isAdmin = isAdmin;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        if (room == null) return;

        holder.tvRoomName.setText(room.getName());
        holder.tvRoomDescription.setText(
                (room.getDescription() == null || room.getDescription().isEmpty())
                        ? "Pas de description"
                        : room.getDescription()
        );
        holder.tvRoomCapacity.setText("Capacité : " + room.getCapacity() + " personnes");

        // Vérifier si la salle est réservée aujourd'hui
        long bookingCount = realm.where(Booking.class)
                .equalTo("roomId", room.getId())
                .equalTo("date", today)
                .count();

        int colorFree     = 0xFF2E7D32; // vert
        int colorOccupied = 0xFFC62828; // rouge

        if (bookingCount == 0) {
            holder.tvAvailability.setText("Libre");
            holder.tvAvailability.setBackgroundColor(colorFree);
            holder.vAccentBar.setBackgroundColor(colorFree);
        } else {
            holder.tvAvailability.setText("Occupée");
            holder.tvAvailability.setBackgroundColor(colorOccupied);
            holder.vAccentBar.setBackgroundColor(colorOccupied);
        }

        // Hint "Appui long" et long-click : réservés aux admins uniquement
        if (isAdmin && listener != null) {
            holder.tvHint.setVisibility(View.VISIBLE);
            holder.itemView.setOnLongClickListener(v -> {
                listener.onLongClick(room);
                return true;
            });
        } else {
            holder.tvHint.setVisibility(View.GONE);
            holder.itemView.setOnLongClickListener(null);
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvRoomName, tvRoomDescription, tvRoomCapacity, tvAvailability, tvHint;
        View vAccentBar;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvRoomName        = itemView.findViewById(R.id.tvRoomName);
            tvRoomDescription = itemView.findViewById(R.id.tvRoomDescription);
            tvRoomCapacity    = itemView.findViewById(R.id.tvRoomCapacity);
            tvAvailability    = itemView.findViewById(R.id.tvRoomAvailability);
            tvHint            = itemView.findViewById(R.id.tvRoomHint);
            vAccentBar        = itemView.findViewById(R.id.vAccentBar);
        }
    }
}
