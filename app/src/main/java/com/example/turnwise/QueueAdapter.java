package com.example.turnwise;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.VH> {

    public interface Listener {
        void onDetails(QueueItem item);
        void onEdit(QueueItem item);
        void onDelete(QueueItem item);
        void onTakeToken(QueueItem item);
        void onToggleStatus(QueueItem item);
    }

    private final List<QueueItem> items = new ArrayList<>();
    private final Listener listener;

    public QueueAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<QueueItem> newItems) {
        items.clear();
        items.addAll(newItems);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_queue, parent, false);
        return new VH(view);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        QueueItem item = items.get(position);
        Context ctx = holder.itemView.getContext();

        holder.tvName.setText(item.getName());
        holder.tvWaiting.setText(ctx.getString(R.string.a3_waiting_fmt, item.getWaiting()));
        holder.tvEta.setText(ctx.getString(R.string.a3_eta_fmt, item.getEstimatedWait()));
        holder.tvStatus.setText(item.isOpen() ? R.string.a3_status_open : R.string.a3_status_closed);
        holder.tvStatus.setTextColor(ContextCompat.getColor(ctx,
                item.isOpen() ? R.color.tw_on_success_container : R.color.tw_on_error_container));
        holder.tvStatus.setBackgroundResource(
                item.isOpen() ? R.drawable.bg_status_open : R.drawable.bg_status_closed);
        holder.itemView.setAlpha(1f);

        // tap the card -> details
        holder.itemView.setOnClickListener(v -> listener.onDetails(item));

        // popup menu on the three-dots button
        holder.ibMore.setOnClickListener(v -> showPopup(v, item));

        if (UserStore.isDoctor()) {
            holder.itemView.setOnCreateContextMenuListener((menu, v, info) -> {
                menu.setHeaderTitle(item.getName());
                menu.add(R.string.a3_ctx_edit).setOnMenuItemClickListener(m -> {
                    listener.onEdit(item);
                    return true;
                });
                menu.add(R.string.a3_ctx_delete).setOnMenuItemClickListener(m -> {
                    listener.onDelete(item);
                    return true;
                });
            });
        } else {
            holder.itemView.setOnCreateContextMenuListener(null);
        }
    }

    private void showPopup(View anchor, QueueItem item) {
        PopupMenu popup = new PopupMenu(anchor.getContext(), anchor);
        popup.getMenuInflater().inflate(R.menu.menu_item_popup, popup.getMenu());
        boolean doctor = UserStore.isDoctor();
        popup.getMenu().findItem(R.id.pop_take_token).setVisible(!doctor);
        popup.getMenu().findItem(R.id.pop_toggle).setVisible(doctor);
        popup.getMenu().findItem(R.id.pop_edit).setVisible(doctor);
        popup.getMenu().findItem(R.id.pop_delete).setVisible(doctor);
        popup.setOnMenuItemClickListener(menuItem -> {
            int id = menuItem.getItemId();
            if (id == R.id.pop_details) {
                listener.onDetails(item);
            } else if (id == R.id.pop_edit) {
                listener.onEdit(item);
            } else if (id == R.id.pop_delete) {
                listener.onDelete(item);
            } else if (id == R.id.pop_take_token) {
                listener.onTakeToken(item);
            } else if (id == R.id.pop_toggle) {
                listener.onToggleStatus(item);
            }
            return true;
        });
        popup.show();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvName, tvWaiting, tvEta, tvStatus;
        final ImageButton ibMore;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvWaiting = itemView.findViewById(R.id.tvWaiting);
            tvEta = itemView.findViewById(R.id.tvEta);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            ibMore = itemView.findViewById(R.id.ibMore);
        }
    }
}