package com.example.attestation6;


import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import java.util.List;

public class StudentResultAdapter extends ArrayAdapter<StudentResult> {
    private Context context;
    private List<StudentResult> results;
    private int selectedPosition = -1;

    public StudentResultAdapter(@NonNull Context context, @NonNull List<StudentResult> results) {
        super(context, R.layout.item_student_result, results);
        this.context = context;
        this.results = results;
    }

    public void setSelectedPosition(int position) {
        this.selectedPosition = position;
        notifyDataSetChanged();
    }
    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_student_result, parent, false);
        }

        StudentResult result = results.get(position);

        TextView tvName = convertView.findViewById(R.id.tvName);
        TextView tvSubject = convertView.findViewById(R.id.tvSubject);
        TextView tvGrade = convertView.findViewById(R.id.tvGrade);
        View colorIndicator = convertView.findViewById(R.id.colorIndicator);

        tvName.setText(result.getName());
        tvSubject.setText(result.getSubject());
        tvGrade.setText(String.valueOf(result.getGrade()));

        // Устанавливаем цвет в зависимости от оценки
        int gradeColor;
        switch (result.getGrade()) {
            case 5:
                gradeColor = ContextCompat.getColor(context, R.color.grade_5);
                break;
            case 4:
                gradeColor = ContextCompat.getColor(context, R.color.grade_4);
                break;
            case 3:
                gradeColor = ContextCompat.getColor(context, R.color.grade_3);
                break;
            default:
                gradeColor = ContextCompat.getColor(context, R.color.grade_2);
                break;
        }

        // Устанавливаем цвет для индикатора
        colorIndicator.setBackgroundColor(gradeColor);

        // Устанавливаем цвет для кружка с оценкой
        tvGrade.setBackgroundTintList(android.content.res.ColorStateList.valueOf(gradeColor));

        // Подсветка выбранного элемента
        if (position == selectedPosition) {
            convertView.setBackgroundColor(ContextCompat.getColor(context, R.color.selected_item));
        } else {
            convertView.setBackgroundColor(ContextCompat.getColor(context, android.R.color.transparent));
        }

        return convertView;
    }
}