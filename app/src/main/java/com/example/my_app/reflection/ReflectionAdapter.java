package com.example.my_app.reflection;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.my_app.R;
import com.example.my_app.base.BaseAdapter;

import java.util.List;

public class ReflectionAdapter extends BaseAdapter<ListFormwork, ReflectionAdapter.ViewHolder> {

    public interface OnItemClickListener extends BaseAdapter.OnItemClickListener<ListFormwork> {
    }

    public ReflectionAdapter(List<ListFormwork> dataList, OnItemClickListener listener) {
        super(dataList, listener);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.reflection_formwork, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ListFormwork item = dataList.get(position);
        holder.tvTitle.setText(item.getTitle());
        holder.tvDate.setText(item.getrDate());

        bindCommonLogic(holder.itemView, holder.cbSelect, holder.delete, position, item);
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
}
