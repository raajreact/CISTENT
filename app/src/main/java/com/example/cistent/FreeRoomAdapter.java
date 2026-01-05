package com.example.cistent;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class FreeRoomAdapter extends RecyclerView.Adapter<FreeRoomAdapter.RoomViewHolder> {
    private List<String> freeRooms;

    public FreeRoomAdapter(List<String> freeRooms) { this.freeRooms = freeRooms; }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_free_room, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        holder.textRoomName.setText(freeRooms.get(position));
    }

    @Override
    public int getItemCount() { return freeRooms.size(); }

    public void updateData(List<String> newFreeRooms) {
        this.freeRooms.clear();
        this.freeRooms.addAll(newFreeRooms);
        notifyDataSetChanged();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {
        public TextView textRoomName;
        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            textRoomName = itemView.findViewById(R.id.textRoomName);
        }
    }
}