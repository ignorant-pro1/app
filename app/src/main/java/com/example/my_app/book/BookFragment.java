package com.example.my_app.book;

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

import java.util.ArrayList;
import java.util.List;

public class BookFragment extends BaseFragment<Book> {

    private BookAdapter bookAdapter;
    private BookDao dao;
    private TextView tvLatestTime;

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        dataList = new ArrayList<>();
        dao = new BookDao(getContext());
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
    }

    @Override
    protected int getLayoutResId() {
        return R.layout.activity_book;
    }

    @Override
    protected int getRecyclerViewId() {
        return R.id.rv_books;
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
        add.setOnClickListener(v -> startActivity(new Intent(getContext(), BookListActivity.class)));

        tvLatestTime = view.findViewById(R.id.tv_latest);
    }

    @Override
    protected void setupRecyclerView(View view) {
        bookAdapter = new BookAdapter(dataList, new BookAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(Book item) {
                Intent intent = new Intent(getContext(), BookListActivity.class);
                intent.putExtra("id", item.getId());
                intent.putExtra("title", item.getTitle());
                intent.putExtra("author", item.getAuthor());
                intent.putExtra("isbn", item.getIsbn());
                intent.putExtra("publishYear", item.getPublishYear());
                intent.putExtra("borrowerId", item.getBorrowerId());
                startActivity(intent);
            }

            @Override
            public void onItemLongClick(Book item) {
            }

            @Override
            public void onDeleteClick(Book item) {
                showDeleteConfirmDialog(item);
            }

            @Override
            public void onSelectionChanged(int count) {
                BookFragment.this.onSelectionChanged(count);
            }
        });
        recyclerView.setAdapter(bookAdapter);
    }

    @Override
    protected BaseAdapter<Book, ?> getAdapter() {
        return bookAdapter;
    }

    @Override
    protected void deleteItemById(int id) {
        dao.delete(id);
    }

    @Override
    protected List<Book> loadDataFromDao() {
        List<Book> list = dao.getAll();
        // 这里可以添加最后更新时间的逻辑
        tvLatestTime.setText("图书列表已加载");
        return list;
    }

    @Override
    public void onResume() {
        super.onResume();
        SharedPreferences sp = requireContext().getSharedPreferences("user", MODE_PRIVATE);
        currentUserId = sp.getInt("userId", -1);
        refreshData();
        if (bookAdapter != null && bookAdapter.isMultiSelectMode()) {
            bookAdapter.setMultiSelectMode(false);
            bottomBar.setVisibility(View.GONE);
        }
    }
}