package com.example.my_app.skill.plan;

import static android.content.Context.MODE_PRIVATE;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.my_app.R;
import com.example.my_app.base.BaseAdapter;
import com.example.my_app.base.BaseFragment;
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

import java.util.ArrayList;
import java.util.List;

public class SkillPlansFragment extends BaseFragment<PlanFormwork> {

    private SkillPlanAdapter skillPlanAdapter;
    private SkillPlanDao dao;
    private ImageButton btn_search;
    private Button btnWeek, btnMonth;
    private BarChart barChartWeek;
    private LineChart lineChartMonth;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataList = new ArrayList<>();
        dao = new SkillPlanDao(getContext());
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_skill_plan;
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.rv_skill_plan;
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
        ImageButton add = view.findViewById(R.id.btn_add);
        add.setOnClickListener(v -> startActivity(new Intent(getContext(), TimeActivity.class)));

        btn_search = view.findViewById(R.id.btn_search);
        btnWeek = view.findViewById(R.id.btn_week);
        btnMonth = view.findViewById(R.id.btn_month);
        barChartWeek = view.findViewById(R.id.bar_chart);
        lineChartMonth = view.findViewById(R.id.line_chart_month);

        btnWeek.setOnClickListener(v -> showWeekChart());
        btnMonth.setOnClickListener(v -> showMonthChart());

        btn_search.setOnClickListener(v -> showSearchDialog());
    }

    @Override
    protected void setupRecyclerView(View view) {
        skillPlanAdapter = new SkillPlanAdapter(dataList, new SkillPlanAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(PlanFormwork item) {
                Intent intent = new Intent(getContext(), PlanActivity.class);
                intent.putExtra("id", item.getId());
                intent.putExtra("title", item.getTitle());
                intent.putExtra("content", item.getContent());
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
            }

            @Override
            public void onItemLongClick(PlanFormwork item) {
            }

            @Override
            public void onDeleteClick(PlanFormwork item) {
                showDeleteConfirmDialog(item);
            }

            @Override
            public void onSelectionChanged(int count) {
                SkillPlansFragment.this.onSelectionChanged(count);
            }

            @Override
            public void onStatusChanged(PlanFormwork item, int newStatus) {
                dao.update(item.getId(),
                        item.getTitle(), item.getContent(),
                        item.getBeginYear(), item.getBeginMonth(), item.getBeginDay(),
                        item.getBeginHour(), item.getBeginMinute(),
                        item.getFinishYear(), item.getFinishMonth(), item.getFinishDay(),
                        item.getFinishHour(), item.getFinishMinute(),
                        item.getDuration(), newStatus);
                item.setStatus(newStatus);
                skillPlanAdapter.notifyDataSetChanged();
            }
        });
        recyclerView.setAdapter(skillPlanAdapter);
    }

    @Override
    protected BaseAdapter<PlanFormwork, ?> getAdapter() {
        return skillPlanAdapter;
    }

    @Override
    protected void deleteItemById(int id) {
        new SkillPlanDao(getContext()).delete(id);
    }

    @Override
    protected List<PlanFormwork> loadDataFromDao() {
        return new SkillPlanDao(getContext()).getAll(currentUserId);
    }

    private void showSearchDialog() {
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
                skillPlanAdapter.notifyDataSetChanged();
            } else if (!monthStr.isEmpty()) {
                int month = Integer.parseInt(monthStr);
                dataList.clear();
                dataList.addAll(dao.getByMonth(currentUserId, year, month));
                skillPlanAdapter.notifyDataSetChanged();
            }

            if (dataList.isEmpty()) {
                Toast.makeText(requireContext(), "没有找到相关记录", Toast.LENGTH_SHORT).show();
            }
        });

        builder.setNegativeButton("取消", null);
        builder.show();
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

        XAxis xAxis = lineChartMonth.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelRotationAngle(-45f);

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

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
        refreshData();
        showWeekChart();
    }
}
