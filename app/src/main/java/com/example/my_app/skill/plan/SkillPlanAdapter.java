package com.example.my_app.skill.plan;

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
import com.example.my_app.base.BaseAdapter;

import java.util.List;

public class SkillPlanAdapter extends BaseAdapter<PlanFormwork, SkillPlanAdapter.ViewHolder> {

    public interface OnItemClickListener extends BaseAdapter.OnItemClickListener<PlanFormwork> {
        void onStatusChanged(PlanFormwork item, int newStatus);
    }

    private OnItemClickListener skillListener;

    public SkillPlanAdapter(List<PlanFormwork> dataList, OnItemClickListener listener) {
        super(dataList, listener);
        this.skillListener = listener;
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

        String[] statusItems = {"未完成", "已完成"};
        ArrayAdapter<String> statusAdapter = new ArrayAdapter<>(
                holder.itemView.getContext(),
                android.R.layout.simple_spinner_item,
                statusItems
        );
        statusAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        holder.status.setAdapter(statusAdapter);
        holder.status.setSelection(item.getStatus());

        holder.status.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (pos != item.getStatus() && skillListener != null) {
                    item.setStatus(pos);
                    skillListener.onStatusChanged(item, pos);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        bindCommonLogic(holder.itemView, holder.cbSelect, holder.delete, position, item);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvTime, tvDuration;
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
}
