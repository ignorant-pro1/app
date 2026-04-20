package com.example.my_app.reflection;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.my_app.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ReflectionAdapter extends RecyclerView.Adapter<ReflectionAdapter.ViewHolder> {

    private List<ListFormwork> dataList;
    private OnItemClickListener listener;
    private int visibleDeletePosition = -1;
    private boolean isMultiSelectMode = false;
    private Set<Integer> selectedPositions = new HashSet<>();

    // 点击事件接口
    public interface OnItemClickListener {
        void onItemClick(ListFormwork item);
        void onItemLongClick(ListFormwork item);

        void onDeleteClick(ListFormwork item);

        void onSelectionChanged(int count);
    }

    public ReflectionAdapter(List<ListFormwork> dataList, OnItemClickListener listener) {
        this.dataList = dataList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.reflection_formwork, parent, false);
        return new ViewHolder(view);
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

    public void clearSelection() {
        selectedPositions.clear();
        notifyDataSetChanged();
    }

    public List<ListFormwork> getSelectedItems() {
        List<ListFormwork> selected = new ArrayList<>();
        for (int position : selectedPositions) {
            selected.add(dataList.get(position));
        }
        return selected;
    }

    public int getSelectedCount() {
        return selectedPositions.size();
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ListFormwork item = dataList.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvDate.setText(item.getrDate());

        if (isMultiSelectMode) {
            holder.cbSelect.setVisibility(View.VISIBLE);
            holder.cbSelect.setChecked(selectedPositions.contains(position));
            holder.delete.setVisibility(View.GONE);
        } else {
            holder.cbSelect.setVisibility(View.GONE);
            if (visibleDeletePosition == position) {
                holder.delete.setVisibility(View.VISIBLE);
            } else {
                holder.delete.setVisibility(View.GONE);
            }
        }

        if (visibleDeletePosition == position){
            holder.delete.setVisibility(View.VISIBLE);
        }else {
            holder.delete.setVisibility(View.GONE);
        }

        // 点击
        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (isMultiSelectMode) {
                    if (selectedPositions.contains(position)) {
                        selectedPositions.remove(position);
                    } else {
                        selectedPositions.add(position);
                    }
                    holder.cbSelect.setChecked(selectedPositions.contains(position));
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
            }
        });

        // 长按
        holder.itemView.setOnLongClickListener(new View.OnLongClickListener() {
            @Override
            public boolean onLongClick(View v) {
                if (!isMultiSelectMode) {
                    setMultiSelectMode(true);
                    selectedPositions.add(position);
                    notifyItemChanged(position);
                    if (listener != null) {
                        listener.onSelectionChanged(selectedPositions.size());
                    }
                }
                return true;
            }
        });


        holder.delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if(listener != null){
                    listener.onDeleteClick(item);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvDate;
        ImageButton delete;
        CheckBox cbSelect;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDate = itemView.findViewById(R.id.tv_date);
            delete = itemView.findViewById(R.id.btn_delete);
            cbSelect = itemView.findViewById(R.id.cb_select);
        }
    }

    public void setVisibleDeletePosition(int position) {
        visibleDeletePosition = position;
    }
}