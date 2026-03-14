package com.example.attestation6;


import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    // Константы для сообщений
    private static final String ERROR_EMPTY_FIELD = "Поле не может быть пустым";
    private static final String ERROR_INVALID_GRADE = "Оценка должна быть от 2 до 5";
    private static final String ERROR_DUPLICATE = "Такая запись уже существует";
    private static final String ERROR_NO_SELECTION = "Сначала выберите элемент";
    private static final String ERROR_INVALID_NUMBER = "Номер должен быть от 0 до %d";
    private static final String SUCCESS_ADDED = "✓ Запись добавлена";
    private static final String SUCCESS_UPDATED = "✓ Запись обновлена";
    private static final String SUCCESS_DELETED = "✓ Запись удалена";
    private static final String SUCCESS_CLEARED = "✓ Поля очищены";
    private static final String INFO_NO_CHANGES = "ℹ Нет изменений";
    private static final String STATS_AVERAGE = "Средний балл: %.2f";
    private static final String STATS_COUNT_GRADE = "Количество оценок 5: %d";

    private final ArrayList<StudentResult> resultList = new ArrayList<>();

    // UI элементы
    private GridView gvMain;
    private EditText etNumber, etName, etSubject, etGrade;
    private Button btnAdd, btnRead, btnUpdate, btnDelete, btnClear;
    private Button btnAverage, btnCountGrades;
    private TextView tvStats;
    private StudentResultAdapter adapter;
    private int currentPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupWindowInsets();
        initViews();
        initData();
        initGridView();
        setupButtonListeners();
    }

    private void setupWindowInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void initViews() {
        gvMain = findViewById(R.id.gvMain);
        etNumber = findViewById(R.id.etNumber);
        etName = findViewById(R.id.etName);
        etSubject = findViewById(R.id.etSubject);
        etGrade = findViewById(R.id.etGrade);
        btnAdd = findViewById(R.id.btnAdd);
        btnRead = findViewById(R.id.btnRead);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        btnClear = findViewById(R.id.btnClear);
        btnAverage = findViewById(R.id.btnAverage);
        btnCountGrades = findViewById(R.id.btnCountGrades);
        tvStats = findViewById(R.id.tvStats);
    }

    private void initData() {
        // Добавляем тестовые данные
        addTestData("Ivan Petrov", "Mathematics", 5);
        addTestData("Anna Sidorova", "Physics", 4);
        addTestData("Peter Smirnov", "Chemistry", 3);
        addTestData("Maria Kuznetsova", "Mathematics", 5);
        addTestData("Alexey Volkov", "Physics", 4);
        addTestData("Elena Morozova", "Chemistry", 5);
        addTestData("Dmitry Ivanov", "Mathematics", 4);
        addTestData("Olga Novikova", "Physics", 3);
    }

    private void addTestData(String name, String subject, int grade) {
        resultList.add(new StudentResult(name, subject, grade));
    }

    private void initGridView() {
        adapter = new StudentResultAdapter(this, resultList);
        gvMain.setAdapter(adapter);

        gvMain.setOnItemClickListener((parent, view, position, id) -> {
            selectItem(position);
            adapter.setSelectedPosition(position); // Добавлено для подсветки
        });
    }

    private void selectItem(int position) {
        if (position >= 0 && position < resultList.size()) {
            currentPosition = position;
            StudentResult item = resultList.get(position);
            etNumber.setText(String.valueOf(position));
            etName.setText(item.getName());
            etSubject.setText(item.getSubject());
            etGrade.setText(String.valueOf(item.getGrade()));

            Toast.makeText(this,
                    String.format(Locale.US, "Selected: %s", item.getName()),
                    Toast.LENGTH_SHORT).show();
        }
    }

    private boolean isDuplicate(String name, String subject, int excludePosition) {
        for (int i = 0; i < resultList.size(); i++) {
            if (i != excludePosition) {
                StudentResult item = resultList.get(i);
                if (item.getName().equalsIgnoreCase(name.trim()) &&
                        item.getSubject().equalsIgnoreCase(subject.trim())) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean validateInput(boolean checkDuplicate, int excludePosition) {
        String name = etName.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        String gradeStr = etGrade.getText().toString().trim();

        if (TextUtils.isEmpty(name) || TextUtils.isEmpty(subject) || TextUtils.isEmpty(gradeStr)) {
            showToast(ERROR_EMPTY_FIELD);
            return false;
        }

        try {
            int grade = Integer.parseInt(gradeStr);
            if (grade < 2 || grade > 5) {
                showToast(ERROR_INVALID_GRADE);
                return false;
            }
        } catch (NumberFormatException e) {
            showToast(ERROR_INVALID_GRADE);
            return false;
        }

        if (checkDuplicate && isDuplicate(name, subject, excludePosition)) {
            showToast(ERROR_DUPLICATE);
            return false;
        }

        return true;
    }

    private void setupButtonListeners() {
        btnAdd.setOnClickListener(v -> handleAdd());
        btnRead.setOnClickListener(v -> handleRead());
        btnUpdate.setOnClickListener(v -> handleUpdate());
        btnDelete.setOnClickListener(v -> handleDelete());
        btnClear.setOnClickListener(v -> handleClear());
        btnAverage.setOnClickListener(v -> handleAverage());
        btnCountGrades.setOnClickListener(v -> handleCountGrades());
    }

    private void handleAdd() {
        if (!validateInput(true, -1)) return;

        String name = etName.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        int grade = Integer.parseInt(etGrade.getText().toString().trim());

        resultList.add(new StudentResult(name, subject, grade));
        adapter.notifyDataSetChanged();
        clearFields();
        showToast(SUCCESS_ADDED);
        updateStats();
    }

    private void handleRead() {
        String numberStr = etNumber.getText().toString().trim();

        if (TextUtils.isEmpty(numberStr)) {
            showToast("Введите номер");
            return;
        }

        try {
            int number = Integer.parseInt(numberStr);
            if (number >= 0 && number < resultList.size()) {
                selectItem(number);
            } else {
                showToast(String.format(Locale.US, ERROR_INVALID_NUMBER, resultList.size() - 1));
            }
        } catch (NumberFormatException e) {
            showToast("Некорректный номер");
        }
    }

    private void handleUpdate() {
        if (currentPosition == -1) {
            showToast(ERROR_NO_SELECTION);
            return;
        }

        if (!validateInput(true, currentPosition)) return;

        String name = etName.getText().toString().trim();
        String subject = etSubject.getText().toString().trim();
        int grade = Integer.parseInt(etGrade.getText().toString().trim());

        StudentResult currentItem = resultList.get(currentPosition);
        boolean changed = false;

        if (!currentItem.getName().equals(name)) {
            currentItem.setName(name);
            changed = true;
        }

        if (!currentItem.getSubject().equals(subject)) {
            currentItem.setSubject(subject);
            changed = true;
        }

        if (currentItem.getGrade() != grade) {
            currentItem.setGrade(grade);
            changed = true;
        }

        if (changed) {
            adapter.notifyDataSetChanged();
            adapter.setSelectedPosition(-1); // Сброс выделения
            showToast(SUCCESS_UPDATED);
            updateStats();
        } else {
            showToast(INFO_NO_CHANGES);
        }

        clearFields();
        currentPosition = -1;
    }

    private void handleDelete() {
        if (currentPosition == -1) {
            showToast(ERROR_NO_SELECTION);
            return;
        }

        resultList.remove(currentPosition);
        adapter.notifyDataSetChanged();
        adapter.setSelectedPosition(-1); // Сброс выделения
        clearFields();
        currentPosition = -1;
        showToast(SUCCESS_DELETED);
        updateStats();
    }


    private void handleClear() {
        clearFields();
        currentPosition = -1;
        adapter.setSelectedPosition(-1); // Сброс выделения
        showToast(SUCCESS_CLEARED);
    }
    private void handleAverage() {
        if (resultList.isEmpty()) {
            tvStats.setText("Нет данных для расчета");
            return;
        }

        double sum = 0;
        for (StudentResult result : resultList) {
            sum += result.getGrade();
        }
        double average = sum / resultList.size();
        tvStats.setText(String.format(Locale.US, STATS_AVERAGE, average));
    }

    private void handleCountGrades() {
        if (resultList.isEmpty()) {
            tvStats.setText("Нет данных для подсчета");
            return;
        }

        int count = 0;
        for (StudentResult result : resultList) {
            if (result.getGrade() == 5) {
                count++;
            }
        }
        tvStats.setText(String.format(Locale.US, STATS_COUNT_GRADE, count));
    }

    private void updateStats() {
        if (!resultList.isEmpty()) {
            handleAverage(); // Показываем средний балл по умолчанию
        }
    }

    private void clearFields() {
        etNumber.setText("");
        etName.setText("");
        etSubject.setText("");
        etGrade.setText("");
        etName.requestFocus();
    }

    private void showToast(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }
}