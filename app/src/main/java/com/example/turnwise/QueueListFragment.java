package com.example.turnwise;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.List;

public class QueueListFragment extends Fragment implements QueueAdapter.Listener {

    private static final String ARG_FILTER = "filter";

    private int filter;
    private QueueAdapter adapter;
    private TextView tvEmpty;

    public static QueueListFragment newInstance(int filter) {
        QueueListFragment fragment = new QueueListFragment();
        Bundle args = new Bundle();
        args.putInt(ARG_FILTER, filter);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        filter = requireArguments().getInt(ARG_FILTER, DbHelper.FILTER_ALL);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_queue_list, container, false);
        RecyclerView recyclerView = view.findViewById(R.id.rvQueues);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new QueueAdapter(this);
        recyclerView.setAdapter(adapter);
        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        adapter = null;
        tvEmpty = null;
    }

    /** Reads the queues from SQLite and shows them through the adapter. */
    public void reload() {
        if (adapter == null || getContext() == null) {
            return;
        }
        List<QueueItem> items = DbHelper.getInstance(requireContext()).getQueues(filter);
        adapter.setItems(items);
        tvEmpty.setVisibility(items.isEmpty() ? View.VISIBLE : View.GONE);
    }

    private void refreshAllTabs() {
        if (getActivity() instanceof QueuesActivity) {
            ((QueuesActivity) getActivity()).reloadAll();
        }
    }

    @Override
    public void onDetails(QueueItem item) {
        String status = getString(item.isOpen() ? R.string.a3_status_open : R.string.a3_status_closed);
        String message = getString(R.string.a3_details_body,
                item.getWaiting(), item.getAvgMinutes(), item.getEstimatedWait(), status);
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(item.getName())
                .setMessage(message)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    @Override
    public void onEdit(QueueItem item) {
        QueueDialogs.showForm(requireContext(), item, this::refreshAllTabs);
    }

    @Override
    public void onDelete(QueueItem item) {
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.a3_delete_title)
                .setMessage(getString(R.string.a3_delete_message, item.getName()))
                .setNegativeButton(R.string.btn_cancel, null)
                .setPositiveButton(R.string.a3_ctx_delete, (dialog, which) -> {
                    DbHelper.getInstance(requireContext()).deleteQueue(item.getId());
                    Toast.makeText(requireContext(), R.string.a3_msg_deleted, Toast.LENGTH_SHORT).show();
                    refreshAllTabs();
                })
                .show();
    }

    @Override
    public void onTakeToken(QueueItem item) {
        if (!item.isOpen()) {
            Toast.makeText(requireContext(), R.string.a3_msg_closed, Toast.LENGTH_SHORT).show();
            return;
        }
        item.setWaiting(item.getWaiting() + 1);
        DbHelper.getInstance(requireContext()).updateQueue(item);
        Toast.makeText(requireContext(),
                getString(R.string.a3_msg_token, item.getWaiting()), Toast.LENGTH_SHORT).show();
        refreshAllTabs();
    }

    @Override
    public void onToggleStatus(QueueItem item) {
        item.setOpen(!item.isOpen());
        DbHelper.getInstance(requireContext()).updateQueue(item);
        Toast.makeText(requireContext(),
                item.isOpen() ? R.string.a3_msg_now_open : R.string.a3_msg_now_closed,
                Toast.LENGTH_SHORT).show();
        refreshAllTabs();
    }
}