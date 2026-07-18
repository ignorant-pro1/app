package com.example.my_app.base;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public abstract class BaseFragment<T extends Identifiable> extends Fragment {

    protected RecyclerView recyclerView;
    protected List<T> dataList;
    protected int currentUserId;
    protected LinearLayout bottomBar;
    protected TextView tvSelectedCount;
    protected Button btnBatchDelete;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(getLayoutResId(), container, false);
        recyclerView = view.findViewById(getRecyclerViewId());
        recyclerView.setLayoutManager(new androidx.recyclerview.widget.LinearLayoutManager(getContext()));

        setupViews(view);
        setupRecyclerView(view);

        bottomBar = view.findViewById(getBottomBarId());
        tvSelectedCount = view.findViewById(getSelectedCountTextId());
        btnBatchDelete = view.findViewById(getBatchDeleteBtnId());
        btnBatchDelete.setOnClickListener(v -> batchDelete());

        return view;
    }

    protected abstract int getLayoutResId();
    protected abstract int getRecyclerViewId();
    protected abstract int getBottomBarId();
    protected abstract int getSelectedCountTextId();
    protected abstract int getBatchDeleteBtnId();
    protected abstract void setupViews(View view);
    protected abstract void setupRecyclerView(View view);
    protected abstract BaseAdapter<T, ?> getAdapter();
    protected abstract void deleteItemById(int id);
    protected abstract List<T> loadDataFromDao();

    protected void onSelectionChanged(int count) {
        if (count > 0) {
            bottomBar.setVisibility(View.VISIBLE);
            tvSelectedCount.setText("已选择 " + count + " 项");
        } else {
            bottomBar.setVisibility(View.GONE);
            getAdapter().setMultiSelectMode(false);
        }
    }

    protected void showDeleteConfirmDialog(T item) {
        new AlertDialog.Builder(getContext())
                .setTitle("删除")
                .setMessage("确定要删除吗？")
                .setCancelable(true)
                .setPositiveButton("删除", (dialog, which) -> {
                    deleteItemById(item.getId());
                    refreshData();
                    getAdapter().setVisibleDeletePosition(-1);
                    Toast.makeText(getContext(), "删除成功！", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", (dialog, which) ->
                        getAdapter().setVisibleDeletePosition(-1))
                .show();
    }

    protected void batchDelete() {
        List<T> selectedItems = getAdapter().getSelectedItems();
        if (selectedItems.isEmpty()) return;

        new AlertDialog.Builder(getContext())
                .setTitle("批量删除")
                .setMessage("确定要删除选中的 " + selectedItems.size() + " 条记录吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    for (T item : selectedItems) {
                        deleteItemById(item.getId());
                    }
                    getAdapter().setMultiSelectMode(false);
                    bottomBar.setVisibility(View.GONE);
                    refreshData();
                    Toast.makeText(getContext(), "已删除 " + selectedItems.size() + " 条记录",
                            Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    protected void refreshData() {
        dataList.clear();
        dataList.addAll(loadDataFromDao());
        getAdapter().notifyDataSetChanged();
    }
}
