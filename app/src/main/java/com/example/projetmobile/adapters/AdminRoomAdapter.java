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
 * AdminRoomAdapter — Affiche les salles avec leur statut de disponibilité du jour
 */
public class AdminRoomAdapter extends RecyclerView.Adapter<AdminRoomAdapter.RoomViewHolder> {

    private final RealmResults<Room> rooms;
    private final String today;
    private final Realm realm;

    public AdminRoomAdapter(RealmResults<Room> rooms, String today, Realm realm) {
        this.rooms = rooms;
        this.today = today;
        this.realm = realm;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = rooms.get(position);
        if (room == null) return;

        holder.tvName.setText(room.getName());
        holder.tvCapacity.setText("Capacité : " + room.getCapacity() + " personnes");
        holder.tvDescription.setText(room.getDescription());

        long bookingCount = realm.where(Booking.class)
                .equalTo("roomId", room.getId())
                .equalTo("date", today)
                .count();

        if (bookingCount == 0) {
            holder.tvStatus.setText("Libre aujourd'hui");
            holder.tvStatus.setTextColor(0xFF2E7D32);
        } else {
            holder.tvStatus.setText("Occupée aujourd'hui (" + bookingCount + " réservation(s))");
            holder.tvStatus.setTextColor(0xFFC62828);
        }
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCapacity, tvDescription, tvStatus;

        RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName        = itemView.findViewById(R.id.tvAdminRoomName);
            tvCapacity    = itemView.findViewById(R.id.tvAdminRoomCapacity);
            tvDescription = itemView.findViewById(R.id.tvAdminRoomDescription);
            tvStatus      = itemView.findViewById(R.id.tvAdminRoomStatus);
        }
    }
}
