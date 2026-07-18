package com.example.my_app.base;

import android.view.View;
import android.widget.CheckBox;
import android.widget.ImageButton;

import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public abstract class BaseAdapter<T, VH extends RecyclerView.ViewHolder>
        extends RecyclerView.Adapter<VH> {

    protected List<T> dataList;
    protected OnItemClickListener<T> listener;
    protected int visibleDeletePosition = -1;
    protected boolean isMultiSelectMode = false;
    protected Set<Integer> selectedPositions = new HashSet<>();

    public interface OnItemClickListener<T> {
        void onItemClick(T item);
        void onItemLongClick(T item);
        void onDeleteClick(T item);
        void onSelectionChanged(int count);
    }

    protected BaseAdapter(List<T> dataList, OnItemClickListener<T> listener) {
        this.dataList = dataList;
        this.listener = listener;
    }

    protected void bindCommonLogic(View itemView, CheckBox cbSelect, ImageButton btnDelete, int position, T item) {
        if (isMultiSelectMode) {
            cbSelect.setVisibility(View.VISIBLE);
            cbSelect.setChecked(selectedPositions.contains(position));
            btnDelete.setVisibility(View.GONE);
        } else {
            cbSelect.setVisibility(View.GONE);
            btnDelete.setVisibility(visibleDeletePosition == position ? View.VISIBLE : View.GONE);
        }

        itemView.setOnClickListener(v -> {
            if (isMultiSelectMode) {
                if (selectedPositions.contains(position)) {
                    selectedPositions.remove(position);
                } else {
                    selectedPositions.add(position);
                }
                cbSelect.setChecked(selectedPositions.contains(position));
                if (listener != null) {
                    listener.onSelectionChanged(selectedPositions.size());
                }
            } else {
                if (visibleDeletePosition != -1) {
                    int oldPos = visibleDeletePosition;
                    visibleDeletePosition = -1;
                    notifyItemChanged(oldPos);
                }
                if (listener != null) {
                    listener.onItemClick(item);
                }
            }
        });

        itemView.setOnLongClickListener(v -> {
            if (!isMultiSelectMode) {
                setMultiSelectMode(true);
                selectedPositions.add(position);
                notifyItemChanged(position);
                if (listener != null) {
                    listener.onSelectionChanged(selectedPositions.size());
                }
            }
            return true;
        });

        btnDelete.setOnClickListener(v -> {
            if (listener != null) {
                listener.onDeleteClick(item);
            }
        });
    }

    public void setVisibleDeletePosition(int position) {
        visibleDeletePosition = position;
    }

    public void setMultiSelectMode(boolean enabled) {
        if (this.isMultiSelectMode == enabled) return;
        this.isMultiSelectMode = enabled;
        if (!enabled) {
            selectedPositions.clear();
        }
        notifyDataSetChanged();
    }

    public boolean isMultiSelectMode() {
        return isMultiSelectMode;
    }

    public List<T> getSelectedItems() {
        List<T> selected = new ArrayList<>();
        for (int position : selectedPositions) {
            selected.add(dataList.get(position));
        }
        return selected;
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }
}
