package com.example.diaryapp;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class DiaryAdapter extends RecyclerView.Adapter<DiaryAdapter.DiaryViewHolder> {

    // 删除接口回调
    public interface OnDeleteListener {
        void onDelete(DiaryModel diary);
    }

    private final Context context;
    private List<DiaryModel> diaryList;
    private final OnDeleteListener deleteListener;

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    public DiaryAdapter(Context context, List<DiaryModel> diaryList, OnDeleteListener deleteListener) {
        this.context = context;
        this.diaryList = diaryList;
        this.deleteListener = deleteListener;
    }

    @NonNull
    @Override
    public DiaryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_diary, parent, false);
        return new DiaryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DiaryViewHolder holder, int position) {
        DiaryModel diary = diaryList.get(position);

        // 设置 ID 和 日期
        holder.tvId.setText("ID: " + diary.getId());
        holder.tvDate.setText("日期: " + formatDate(diary.getDate()));

        // 标签和内容
        holder.tvLabel.setText("标签: " + diary.getLabel());
        holder.tvContent.setText(diary.getContent());

        // 编辑按钮
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, EditDiaryActivity.class);
            intent.putExtra("id", diary.getId());
            intent.putExtra("content", diary.getContent());
            intent.putExtra("label", diary.getLabel());
            intent.putExtra("sensitivity", diary.getSensitivity());
            intent.putExtra("date", diary.getDate());
            context.startActivity(intent);
        });

        // 删除按钮
        holder.btnDelete.setOnClickListener(v -> {
            if (deleteListener != null) {
                deleteListener.onDelete(diary);
            }
        });
    }

    @Override
    public int getItemCount() {
        return diaryList.size();
    }

    public void updateList(List<DiaryModel> newList) {
        this.diaryList = newList;
        notifyDataSetChanged();
    }

    private String formatDate(String timestampStr) {
        try {
            long ts = Long.parseLong(timestampStr);
            return DATE_FORMAT.format(ts);
        } catch (Exception e) {
            return timestampStr;
        }
    }

    static class DiaryViewHolder extends RecyclerView.ViewHolder {
        TextView tvId, tvDate, tvLabel, tvContent;
        Button btnEdit, btnDelete;

        public DiaryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvId = itemView.findViewById(R.id.tvDiaryId);
            tvDate = itemView.findViewById(R.id.tvDiaryDate);
            tvLabel = itemView.findViewById(R.id.tvDiaryLabel);
            tvContent = itemView.findViewById(R.id.tvDiaryContent);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
