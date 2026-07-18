package com.example.my_app.reflection;

import static android.content.Context.MODE_PRIVATE;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.my_app.R;
import com.example.my_app.base.BaseAdapter;
import com.example.my_app.base.BaseFragment;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReflectionFragment extends BaseFragment<ListFormwork> {

    private ReflectionAdapter reflectionAdapter;
    private ReflectionDao dao;
    private TextView tvLatestTime;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataList = new ArrayList<>();
        dao = new ReflectionDao(getContext());
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_reflection;
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.rv_reflection;
    }

    @Override
    protected int getBottomBarId() {
        return R.id.bottom_bar;
    }

    @Override
    protected int getSelectedCountTextId() {
        return R.id.tv_selected_count;
    }

    @Override
    protected int getBatchDeleteBtnId() {
        return R.id.btn_batch_delete;
    }

    @Override
    protected void setupViews(View view) {
        Button add = view.findViewById(R.id.btn_add);
        add.setOnClickListener(v -> startActivity(new Intent(getContext(), ListActivity.class)));

        tvLatestTime = view.findViewById(R.id.tv_latest);
    }

    @Override
    protected void setupRecyclerView(View view) {
        reflectionAdapter = new ReflectionAdapter(dataList, new ReflectionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(ListFormwork item) {
                Intent intent = new Intent(getContext(), ListActivity.class);
                intent.putExtra("id", item.getId());
                intent.putExtra("title", item.getTitle());
                intent.putExtra("date", item.getrDate());
                intent.putExtra("content", item.getContent());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(ListFormwork item) {
            }

            @Override
            public void onDeleteClick(ListFormwork item) {
                showDeleteConfirmDialog(item);
            }

            @Override
            public void onSelectionChanged(int count) {
                ReflectionFragment.this.onSelectionChanged(count);
            }
        });
        recyclerView.setAdapter(reflectionAdapter);
    }

    @Override
    protected BaseAdapter<ListFormwork, ?> getAdapter() {
        return reflectionAdapter;
    }

    @Override
    protected void deleteItemById(int id) {
        new ReflectionDao(getContext()).delete(id);
    }

    @Override
    protected List<ListFormwork> loadDataFromDao() {
        ReflectionDao d = new ReflectionDao(getContext());
        List<ListFormwork> list = d.getAll(currentUserId);
        SharedPreferences sp = getContext().getSharedPreferences("reflection", MODE_PRIVATE);
        String latestTime = sp.getString("lastest_time", "暂无");
        tvLatestTime.setText("最后更新时间：" + latestTime);
        return list;
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
        refreshData();
        if (reflectionAdapter != null && reflectionAdapter.isMultiSelectMode()) {
            reflectionAdapter.setMultiSelectMode(false);
            bottomBar.setVisibility(View.GONE);
        }
    }
}
