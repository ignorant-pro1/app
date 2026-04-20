package com.example.my_app.skill.plan;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.my_app.R;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

import java.util.ArrayList;
import java.util.List;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;

public class SkillPlansFragment extends Fragment {
    private RecyclerView recyclerView;
    private SkillPlanAdapter adapter;
    private List<PlanFormwork> dataList = new ArrayList<>();
    private int currentUserId;
    private SkillPlanDao dao;
    private ImageButton btn_search;
    private LinearLayout bottomBar;
    private TextView tvSelectedCount;
    private Button btnBatchDelete,btnWeek,btnMonth;
    private BarChart barChartWeek;
    private LineChart lineChartMonth;

    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle saveInstanceState){
        View view = inflater.inflate(R.layout.activity_skill_plan,container,false);
        recyclerView = view.findViewById(R.id.rv_skill_plan);
        //布局管理器 确认竖向滚动
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        recyclerView.setLayoutManager(layoutManager);
        ImageButton add = view.findViewById(R.id.btn_add);
        dao = new SkillPlanDao(getContext());
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
        bottomBar = view.findViewById(R.id.bottom_bar);
        tvSelectedCount = view.findViewById(R.id.tv_selected_count);
        btnBatchDelete = view.findViewById(R.id.btn_batch_delete);
        btnWeek = view.findViewById(R.id.btn_week);
        btnMonth = view.findViewById(R.id.btn_month);
        barChartWeek = view.findViewById(R.id.bar_chart);
        lineChartMonth = view.findViewById(R.id.line_chart_month);
        btnBatchDelete.setOnClickListener(v -> batchDelete());
        btnWeek.setOnClickListener(v -> {
            showWeekChart();
        });

        btnMonth.setOnClickListener(v -> {
            showMonthChart();
        });
        add.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(getContext(), TimeActivity.class);
                startActivity(intent);
            }
        });
        btn_search = view.findViewById(R.id.btn_search);
        btn_search.setOnClickListener(v -> {
            LinearLayout layout = new LinearLayout(requireContext());
            layout.setOrientation(LinearLayout.VERTICAL);
            layout.setPadding(48, 32, 48, 32);
            EditText etYear = new EditText(requireContext());
            etYear.setHint("年份");
            etYear.setInputType(InputType.TYPE_CLASS_NUMBER);
            layout.addView(etYear);
            EditText etMonth = new EditText(requireContext());
            etMonth.setHint("月份");
            etMonth.setInputType(InputType.TYPE_CLASS_NUMBER);
            layout.addView(etMonth);
            EditText etDay = new EditText(requireContext());
            etDay.setHint("日期");
            etDay.setInputType(InputType.TYPE_CLASS_NUMBER);
            layout.addView(etDay);

            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("按开始时间查询");
            builder.setView(layout);

            builder.setPositiveButton("查询", (dialog, which) -> {
                String yearStr = etYear.getText().toString().trim();
                String monthStr = etMonth.getText().toString().trim();
                String dayStr = etDay.getText().toString().trim();

                if (yearStr.isEmpty()) {
                    Toast.makeText(requireContext(), "请输入年份", Toast.LENGTH_SHORT).show();
                    return;
                }

                int year = Integer.parseInt(yearStr);

                if (!dayStr.isEmpty()) {
                    int month = Integer.parseInt(monthStr);
                    int day = Integer.parseInt(dayStr);
                    dataList.clear();
                    dataList.addAll(dao.getByDate(currentUserId, year, month, day));
                    adapter.notifyDataSetChanged();
                } else if (!monthStr.isEmpty()) {
                    int month = Integer.parseInt(monthStr);
                    dataList.clear();
                    dataList.addAll(dao.getByMonth(currentUserId, year, month));
                    adapter.notifyDataSetChanged();
                }

                if (dataList.isEmpty()) {
                    Toast.makeText(requireContext(), "没有找到相关记录", Toast.LENGTH_SHORT).show();
                }
            });

            builder.setNegativeButton("取消", null);
            builder.show();
        });


        adapter = new SkillPlanAdapter(dataList, new SkillPlanAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(PlanFormwork item) {
                Intent intent = new Intent(getContext(), PlanActivity.class);
                intent.putExtra("id",item.getId());
                intent.putExtra("title",item.getTitle());
                intent.putExtra("content",item.getContent());
                intent.putExtra("beginYear", item.getBeginYear());
                intent.putExtra("beginMonth", item.getBeginMonth());
                intent.putExtra("beginDay", item.getBeginDay());
                intent.putExtra("beginHour", item.getBeginHour());
                intent.putExtra("beginMinute", item.getBeginMinute());
                intent.putExtra("finishYear", item.getFinishYear());
                intent.putExtra("finishMonth", item.getFinishMonth());
                intent.putExtra("finishDay", item.getFinishDay());
                intent.putExtra("finishHour", item.getFinishHour());
                intent.putExtra("finishMinute", item.getFinishMinute());
                intent.putExtra("durationMillis", item.getDuration());
                startActivity(intent);
//                Toast.makeText(getContext(), "点击了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onItemLongClick(PlanFormwork item) {
//                Toast.makeText(getContext(), "长按了: " + item.getTitle(), Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDeleteClick(PlanFormwork item){
                AlertDialog.Builder dialog = new AlertDialog.Builder(getContext());
                dialog.setTitle("删除");
                dialog.setMessage("确定要删除吗？");
                dialog.setCancelable(true);
                dialog.setPositiveButton("删除", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        SkillPlanDao dao = new SkillPlanDao(getContext());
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
                // 选中数量变化时的逻辑
                if (count > 0) {
                    bottomBar.setVisibility(View.VISIBLE);
                    tvSelectedCount.setText("已选择 " + count + " 项");
                } else {
                    bottomBar.setVisibility(View.GONE);
                    adapter.setMultiSelectMode(false);
                }
            }
            @Override
            public void onStatusChanged(PlanFormwork item, int newStatus) {
                dao.update(item.getId(),
                        item.getTitle(),
                        item.getContent(),
                        item.getBeginYear(),
                        item.getBeginMonth(),
                        item.getBeginDay(),
                        item.getBeginHour(),
                        item.getBeginMinute(),
                        item.getFinishYear(),
                        item.getFinishMonth(),
                        item.getFinishDay(),
                        item.getFinishHour(),
                        item.getFinishMinute(),
                        item.getDuration(),
                        newStatus);
                // 更新本地数据
                item.setStatus(newStatus);
                // 刷新列表
                adapter.notifyDataSetChanged();
            }
        });
        recyclerView.setAdapter(adapter);
        return view;
    }

    private void batchDelete() {
        List<PlanFormwork> selectedItems = adapter.getSelectedItems();
        if (selectedItems.isEmpty()) return;

        new AlertDialog.Builder(getContext())
                .setTitle("批量删除")
                .setMessage("确定要删除选中的 " + selectedItems.size() + " 条记录吗？")
                .setPositiveButton("删除", (dialog, which) -> {
                    for (PlanFormwork item : selectedItems) {
                        dao.delete(item.getId());
                    }
                    adapter.setMultiSelectMode(false);
                    bottomBar.setVisibility(View.GONE);
                    loadData();
                    Toast.makeText(getContext(), "已删除 " + selectedItems.size() + " 条记录", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("取消", null)
                .show();
    }

    private void showWeekChart() {
        barChartWeek.setVisibility(View.VISIBLE);
        lineChartMonth.setVisibility(View.GONE);
        List<Long> weekData = dao.getTimeByWeek(currentUserId);
        List<BarEntry> entries = new ArrayList<>();
        for (int i = 0; i < weekData.size(); i++) {
            float hours = weekData.get(i) / (60.0f * 60 * 1000);
            entries.add(new BarEntry(i, hours));
        }

        BarDataSet dataSet = new BarDataSet(entries, "学习时长（小时）");
        dataSet.setColor(Color.parseColor("#4FC3F7"));
        dataSet.setValueTextSize(12f);
        dataSet.setDrawValues(true);

        BarData barData = new BarData(dataSet);
        barChartWeek.setData(barData);

        XAxis xAxis = barChartWeek.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setDrawGridLines(false);
        String[] days = {"周一", "周二", "周三", "周四", "周五", "周六", "周日"};
        xAxis.setValueFormatter(new IndexAxisValueFormatter(days));

        YAxis leftAxis = barChartWeek.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setGranularity(1f);

        barChartWeek.getAxisRight().setEnabled(false);
        barChartWeek.setDescription(null);
        barChartWeek.invalidate();
        barChartWeek.animateY(1000);
    }


    private void showMonthChart() {
        barChartWeek.setVisibility(View.GONE);
        lineChartMonth.setVisibility(View.VISIBLE);
        List<Long> monthData = dao.getTimeByMonth(currentUserId);
        List<Entry> entries = new ArrayList<>();
        for (int i = 0; i < monthData.size(); i++) {
            float hours = monthData.get(i) / (60.0f * 60 * 1000);
            entries.add(new Entry(i, hours));
        }

        LineDataSet dataSet = new LineDataSet(entries, "学习时长（小时）");
        dataSet.setColor(Color.parseColor("#FF9800"));
        dataSet.setLineWidth(2f);
        dataSet.setCircleRadius(4f);
        dataSet.setCircleColor(Color.parseColor("#FF9800"));
        dataSet.setDrawCircleHole(false);
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(10f);

        LineData lineData = new LineData(dataSet);
        lineChartMonth.setData(lineData);

        // 配置 X 轴
        XAxis xAxis = lineChartMonth.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);

        // 本月标签（1号、2号...）
        String[] monthDays = new String[monthData.size()];
        for (int i = 0; i < monthData.size(); i++) {
            monthDays[i] = (i + 1) + "号";
        }
        xAxis.setValueFormatter(new IndexAxisValueFormatter(monthDays));

        YAxis leftAxis = lineChartMonth.getAxisLeft();
        leftAxis.setAxisMinimum(0f);

        lineChartMonth.getAxisRight().setEnabled(false);
        lineChartMonth.setDescription(null);
        lineChartMonth.invalidate();
        lineChartMonth.animateY(1000);
    }

    void loadData() {
        SkillPlanDao dao = new SkillPlanDao(getContext());
        List<PlanFormwork> list = dao.getAll(currentUserId);
        dataList.clear();
        dataList.addAll(list);
        adapter.notifyDataSetChanged();
    }
    private void searchByDate(int year, int month, int day) {
        dataList.clear();
        dataList.addAll(dao.getByDate(currentUserId, year, month, day));
        adapter.notifyDataSetChanged();

        if (dataList.isEmpty()) {
            Toast.makeText(getContext(), "没有找到" + year + "年" + month + "月" + day + "日的记录", Toast.LENGTH_SHORT).show();
        }
    }

    private void searchByMonth(int year, int month) {
        dataList.clear();
        dataList.addAll(dao.getByMonth(currentUserId, year, month));
        adapter.notifyDataSetChanged();

        if (dataList.isEmpty()) {
            Toast.makeText(getContext(), "没有找到" + year + "年" + month + "月的记录", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
        loadData();
        showWeekChart();
    }
}
