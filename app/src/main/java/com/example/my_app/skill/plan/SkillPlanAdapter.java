package com.example.my_app.skill.plan;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.my_app.R;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class SkillPlanAdapter extends RecyclerView.Adapter<SkillPlanAdapter.ViewHolder> {

    private List<PlanFormwork> dataList;
    private OnItemClickListener listener;
    private int visibleDeletePosition = -1;
    private boolean isMultiSelectMode = false;
    private Set<Integer> selectedPositions = new HashSet<>();

    // 点击事件接口
    public interface OnItemClickListener {
        void onItemClick(PlanFormwork item);
        void onItemLongClick(PlanFormwork item);
        void onSelectionChanged(int count);
        void onDeleteClick(PlanFormwork item);
        void onStatusChanged(PlanFormwork item, int newStatus);
    }

    public SkillPlanAdapter(List<PlanFormwork> dataList, OnItemClickListener listener) {
        this.dataList = dataList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.skillplan_formwork, parent, false);
        return new ViewHolder(view);
    }

    @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PlanFormwork item = dataList.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvTime.setText(item.getBeginTimeDisplay());
        holder.tvDuration.setText(item.formatDuration());
        holder.tvDuration.setText(item.formatDuration());
        Log.d("test", "duration = " + item.getDuration());
        Log.d("test", "formatDuration = " + item.formatDuration());

        // 设置状态 Spinner
        String[] statusItems = {"未完成", "已完成"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                holder.itemView.getContext(),
                android.R.layout.simple_spinner_item,
                statusItems
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.status.setAdapter(statusAdapter);
        holder.status.setSelection(item.getStatus());

        // 监听状态变化
        holder.status.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (position != item.getStatus()) {  // 状态有变化
                    item.setStatus(position);
                    if (listener != null) {
                        listener.onStatusChanged(item, position);
                    }
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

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
                    // 多选模式：切换选中状态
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
                    // 普通模式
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
        int count = dataList.size();
        Log.d("SkillPlanAdapter", "getItemCount = " + count);
        return count;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime,tvDuration;
        ImageButton delete;
        CheckBox cbSelect;
        Spinner status;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvTime = itemView.findViewById(R.id.tv_time);
            tvDuration = itemView.findViewById(R.id.tv_duration);
            delete = itemView.findViewById(R.id.btn_delete);
            cbSelect = itemView.findViewById(R.id.cb_select);
            status = itemView.findViewById(R.id.status);
        }
    }

    public void setVisibleDeletePosition(int position) {
        visibleDeletePosition = position;
    }
    public void setMultiSelectMode(boolean enabled) {
        if (this.isMultiSelectMode == enabled) return;
        this.isMultiSelectMode = enabled;
        if (!enabled) {
            selectedPositions.clear();  // 退出多选时清空选中状态
        }
        notifyDataSetChanged();  // 刷新列表，让所有条目重新显示（显示/隐藏 CheckBox）是recylerview自带的
    }

    public List<PlanFormwork> getSelectedItems() {
        List<PlanFormwork> selected = new ArrayList<>();
        for (int position : selectedPositions) {
            selected.add(dataList.get(position));
        }
        return selected;
    }
}