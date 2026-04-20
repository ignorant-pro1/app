package com.example.my_app.reflection;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.my_app.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReflectionFragment extends Fragment {
    private RecyclerView recyclerView;
    private ReflectionAdapter adapter;
    private List<ListFormwork> dataList = new ArrayList<>();
    private int currentUserId;
    private ReflectionDao dao;
    private LinearLayout bottomBar;
    private TextView tvSelectedCount;
    private Button btnBatchDelete;
    private TextView tvLatestTime;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle saveInstanceState){
        View view = inflater.inflate(R.layout.activity_reflection,container,false);
        recyclerView = view.findViewById(R.id.rv_reflection);
        //布局管理器 确认竖向滚动
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        Button add = view.findViewById(R.id.btn_add);
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(),ListActivity.class);
                startActivity(intent);
            }
        });
        dao = new ReflectionDao(getContext());
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);

        bottomBar = view.findViewById(R.id.bottom_bar);
        tvSelectedCount = view.findViewById(R.id.tv_selected_count);
        btnBatchDelete = view.findViewById(R.id.btn_batch_delete);
        btnBatchDelete.setOnClickListener(v -> batchDelete());
        tvLatestTime = view.findViewById(R.id.tv_latest);

        adapter = new ReflectionAdapter(dataList, new ReflectionAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(ListFormwork item) {
                Intent intent = new Intent(getContext(), ListActivity.class);
                intent.putExtra("id",item.getId());
                intent.putExtra("title",item.getTitle());
                intent.putExtra("date",item.getrDate());
                intent.putExtra("content",item.getContent());
                startActivity(intent);
//                Toast.makeText(getContext(), "点击了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemLongClick(ListFormwork item) {
//                Toast.makeText(getContext(), "长按了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteClick(ListFormwork item){
                AlertDialog.Builder dialog = new AlertDialog.Builder(getContext());
                dialog.setTitle("删除");
                dialog.setMessage("确定要删除吗？");
                dialog.setCancelable(true);
                dialog.setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        ReflectionDao dao = new ReflectionDao(getContext());
                        dao.delete(item.getId());
                        loadData();
                        adapter.setVisibleDeletePosition(-1);
                        Toast.makeText(getContext(),"删除成功！",Toast.LENGTH_SHORT).show();
                    }
                });
                dialog.setNegativeButton("取消", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        adapter.setVisibleDeletePosition(-1);
                    }
                });
                dialog.show();
            }

            @Override
            public void onSelectionChanged(int count) {
                if (count > 0) {
                    bottomBar.setVisibility(View.VISIBLE);
                    tvSelectedCount.setText("已选择 " + count + " 项");
                } else {
                    bottomBar.setVisibility(View.GONE);
                    adapter.setMultiSelectMode(false);
                }
            }
        });
        recyclerView.setAdapter(adapter);
        return view;
    }

    private void batchDelete() {
        List<ListFormwork> selectedItems = adapter.getSelectedItems();
        if (selectedItems.isEmpty()) return;

        new AlertDialog.Builder(getContext())
                .setTitle("批量删除")
                .setMessage("确定要删除选中的 " + selectedItems.size() + " 条记录吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    for (ListFormwork item : selectedItems) {
                        dao.delete(item.getId());
                    }
                    adapter.setMultiSelectMode(false);
                    bottomBar.setVisibility(View.GONE);
                    loadData();
                    Toast.makeText(getContext(), "已删除 " + selectedItems.size() + " 条记录", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
        SharedPreferences sp = requireContext().getSharedPreferences("reflection", MODE_PRIVATE);
        String now = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date());
        sp.edit().putString("last_list_update", now).apply();
        loadData();
    }
    void loadData() {
        ReflectionDao dao = new ReflectionDao(getContext());
        dataList.clear();
        dataList.addAll(dao.getAll(currentUserId));
        adapter.notifyDataSetChanged();
        SharedPreferences sp = getContext().getSharedPreferences("reflection",MODE_PRIVATE);
        String latestTime = sp.getString("lastest_time","暂无");
        tvLatestTime.setText("最后更新时间：" + latestTime);
    }


    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
        loadData();
        if (adapter != null && adapter.isMultiSelectMode()) {
            adapter.setMultiSelectMode(false);
            bottomBar.setVisibility(View.GONE);
        }
    }
}
