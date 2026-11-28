
package com.example.anchor;

import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class SearchFragment extends Fragment {

    private EditText searchInput;
    private RadioGroup categoryGroup;
    private Spinner gradeSpinner;

    private RecyclerView resultsRecyclerView;
    private TextView resultsCount;
    private TextView emptyMessage;

    private ItemAdapter itemAdapter;

    private final ArrayList<Item> allItems = new ArrayList<>();

    private static final String ALL = "الكل";

    public SearchFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_search,
                container,
                false
        );

        searchInput = view.findViewById(R.id.searchInput);
        categoryGroup = view.findViewById(R.id.categoryGroup);
        gradeSpinner = view.findViewById(R.id.gradeSpinner);

        resultsRecyclerView =
                view.findViewById(R.id.resultsRecyclerView);

        resultsCount = view.findViewById(R.id.resultsCount);
        emptyMessage = view.findViewById(R.id.emptyMessage);

        searchInput.setInputType(
                InputType.TYPE_CLASS_TEXT |
                        InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        );

        searchInput.setTextDirection(
                View.TEXT_DIRECTION_FIRST_STRONG
        );

        searchInput.setLayoutDirection(
                View.LAYOUT_DIRECTION_RTL
        );

        searchInput.setGravity(
                Gravity.CENTER_VERTICAL | Gravity.START
        );

        setupGrades();
        setupRecyclerView();

        Button searchButton = view.findViewById(R.id.searchButton);

        searchButton.setOnClickListener(v -> performSearch());

        loadSavedItems();
        performSearch();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (isAdded() && itemAdapter != null) {
            loadSavedItems();
            performSearch();
        }
    }

    // تحميل المنتجات المحفوظة
    private void loadSavedItems() {

        allItems.clear();

        allItems.addAll(
                DonationStorage.getAllItems(requireContext())
        );
    }

    // تجهيز قائمة الصفوف
    private void setupGrades() {

        List<String> grades = new ArrayList<>();

        grades.add("جميع الصفوف");

        for (int i = 1; i <= 12; i++) {
            grades.add("الصف " + gradeName(i));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                grades
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        gradeSpinner.setAdapter(adapter);
    }

    // تحويل رقم الصف إلى اسمه
    private String gradeName(int grade) {

        String[] names = {
                "الأول", "الثاني", "الثالث", "الرابع",
                "الخامس", "السادس", "السابع", "الثامن",
                "التاسع", "العاشر", "الحادي عشر", "الثاني عشر"
        };

        if (grade < 1 || grade > 12) {
            return "غير محدد";
        }

        return names[grade - 1];
    }

    // إعداد RecyclerView
    private void setupRecyclerView() {

        GridLayoutManager layoutManager =
                new GridLayoutManager(requireContext(), 2);

        resultsRecyclerView.setLayoutManager(layoutManager);

        itemAdapter = new ItemAdapter(
                new ArrayList<>(),
                item -> showItemDetails(item)
        );

        resultsRecyclerView.setAdapter(itemAdapter);
    }

    // تحديد الفئة المختارة
    private String getSelectedCategory() {

        int selectedId = categoryGroup.getCheckedRadioButtonId();

        if (selectedId == R.id.catBooks) return "الكتب";

        if (selectedId == R.id.catNotebooks) return "الدفاتر";

        if (selectedId == R.id.catStationery) return "القرطاسية";

        if (selectedId == R.id.catClothes) return "الملابس المدرسية";

        if (selectedId == R.id.catBags) return "الحقائب";

        return ALL;
    }

    // توحيد النص للمقارنة
    private String normalizeText(String text) {

        if (text == null) return "";

        return text.trim()
                .toLowerCase(Locale.ROOT)
                .replace("أ", "ا")
                .replace("إ", "ا")
                .replace("آ", "ا")
                .replace("ى", "ي");
    }

    // تنفيذ البحث والتصفية
    private void performSearch() {

        if (searchInput == null || itemAdapter == null) {
            return;
        }

        String query = normalizeText(
                searchInput.getText().toString()
        );

        String category = getSelectedCategory();

        int selectedGrade =
                gradeSpinner.getSelectedItemPosition();

        ArrayList<Item> filteredItems = new ArrayList<>();

        for (Item item : allItems) {

            boolean matchesText =
                    normalizeText(item.getName()).contains(query)
                            ||
                            normalizeText(item.getDescription()).contains(query);

            boolean matchesCategory =
                    category.equals(ALL)
                            ||
                            item.getCategory().equals(category);

            boolean matchesGrade =
                    selectedGrade == 0
                            ||
                            item.getGrade() == selectedGrade;

            if (matchesText && matchesCategory && matchesGrade) {
                filteredItems.add(item);
            }
        }

        showResults(filteredItems);
    }

    // تحديث النتائج
    private void showResults(ArrayList<Item> items) {

        resultsCount.setText(
                "عدد النتائج: " + items.size()
        );

        if (items.isEmpty()) {

            emptyMessage.setVisibility(View.VISIBLE);
            resultsRecyclerView.setVisibility(View.GONE);

        } else {

            emptyMessage.setVisibility(View.GONE);
            resultsRecyclerView.setVisibility(View.VISIBLE);
        }

        itemAdapter.updateItems(items);
    }

    // نافذة تفاصيل الغرض
    private void showItemDetails(Item item) {

        android.widget.ScrollView scrollView =
                new android.widget.ScrollView(requireContext());

        scrollView.setFillViewport(true);

        scrollView.setBackgroundColor(
                Color.rgb(246, 240, 224)
        );

        android.widget.LinearLayout content =
                new android.widget.LinearLayout(requireContext());

        content.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        content.setPadding(dp(18), dp(18), dp(18), dp(18));

        content.setBackgroundColor(
                Color.rgb(246, 240, 224)
        );

        // لوحة صورة الغرض
        android.widget.FrameLayout imagePanel =
                new android.widget.FrameLayout(requireContext());

        imagePanel.setBackground(createRoundedBackground(
                Color.rgb(232, 240, 231),
                dp(20),
                Color.rgb(220, 228, 215)
        ));

        // صورة الغرض الحقيقية
        ImageView productImage = new ImageView(requireContext());

        // التعديل: عرض الصورة كاملة دون قص
        productImage.setScaleType(ImageView.ScaleType.FIT_CENTER);

        android.widget.FrameLayout.LayoutParams imageParams =
                new android.widget.FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(190),
                        Gravity.CENTER
                );

        productImage.setLayoutParams(imageParams);

        boolean imageLoaded = false;

        if (item.getImageUri() != null
                && !item.getImageUri().trim().isEmpty()) {

            try {

                productImage.setImageURI(
                        Uri.parse(item.getImageUri())
                );

                imageLoaded = productImage.getDrawable() != null;

            } catch (Exception ignored) {

                imageLoaded = false;
            }
        }

        if (imageLoaded) {

            imagePanel.addView(productImage);

        } else {

            TextView emoji = new TextView(requireContext());

            emoji.setText(item.getEmoji());
            emoji.setTextSize(86);
            emoji.setGravity(Gravity.CENTER);

            android.widget.FrameLayout.LayoutParams emojiParams =
                    new android.widget.FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            dp(190),
                            Gravity.CENTER
                    );

            imagePanel.addView(emoji, emojiParams);
        }

        content.addView(
                imagePanel,
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(190)
                )
        );

        // اسم الغرض
        TextView name = new TextView(requireContext());

        name.setText(item.getName());
        name.setTextColor(Color.rgb(36, 91, 69));
        name.setTextSize(23);
        name.setTypeface(null, Typeface.BOLD);
        name.setGravity(Gravity.CENTER);
        name.setPadding(0, dp(16), 0, dp(6));

        content.addView(name);

        // فئة الغرض
        TextView category = new TextView(requireContext());

        category.setText("✦  " + item.getCategory());
        category.setTextColor(Color.rgb(36, 91, 69));
        category.setTextSize(14);
        category.setTypeface(null, Typeface.BOLD);
        category.setGravity(Gravity.CENTER);
        category.setPadding(dp(14), dp(8), dp(14), dp(8));

        category.setBackground(createRoundedBackground(
                Color.rgb(225, 236, 222),
                dp(30),
                Color.TRANSPARENT
        ));

        android.widget.LinearLayout.LayoutParams categoryParams =
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        categoryParams.gravity = Gravity.CENTER;
        categoryParams.bottomMargin = dp(18);

        content.addView(category, categoryParams);

        // عنوان المعلومات
        TextView detailsTitle = new TextView(requireContext());

        detailsTitle.setText("معلومات الغرض");
        detailsTitle.setTextColor(Color.rgb(36, 91, 69));
        detailsTitle.setTextSize(17);
        detailsTitle.setTypeface(null, Typeface.BOLD);
        detailsTitle.setPadding(0, 0, 0, dp(10));

        content.addView(detailsTitle);

        // الصف المناسب
        content.addView(createDetailRow(
                "الصف المناسب",
                gradeName(item.getGrade())
        ));

        // حالة الغرض
        content.addView(createDetailRow(
                "حالة الغرض",
                item.getCondition()
        ));

        // المدرسة
        content.addView(createDetailRow(
                "المدرسة",
                item.getSchool()
        ));

        // اسم صاحب التبرع
        String ownerName = DonationStorage.getUserNameByEmail(
                requireContext(),
                item.getOwnerEmail()
        );

        content.addView(createDetailRow(
                "صاحب التبرع",
                ownerName
        ));

        scrollView.addView(content);

        // إنشاء نافذة التفاصيل
        AlertDialog dialog = new AlertDialog.Builder(requireContext())

                .setTitle("تفاصيل الغرض")

                .setView(scrollView)

                .setPositiveButton(
                        "طلب الحصول على الغرض",
                        (d, which) -> Toast.makeText(
                                requireContext(),
                                "سيتم تفعيل نظام الطلبات لاحقًا",
                                Toast.LENGTH_SHORT
                        ).show()
                )

                .setNegativeButton(
                        "إغلاق",
                        (d, which) -> d.dismiss()
                )

                .create();

        dialog.setOnShowListener(d -> {

            Button requestButton =
                    dialog.getButton(AlertDialog.BUTTON_POSITIVE);

            Button closeButton =
                    dialog.getButton(AlertDialog.BUTTON_NEGATIVE);

            if (requestButton != null) {

                requestButton.setTextColor(
                        Color.rgb(36, 91, 69)
                );

                requestButton.setTextSize(14);

                requestButton.setTypeface(null, Typeface.BOLD);
            }

            if (closeButton != null) {

                closeButton.setTextColor(
                        Color.rgb(110, 110, 110)
                );

                closeButton.setTextSize(14);
            }
        });

        dialog.show();
    }

    // إنشاء سطر معلومات
    private View createDetailRow(String label, String value) {

        android.widget.LinearLayout row =
                new android.widget.LinearLayout(requireContext());

        row.setOrientation(
                android.widget.LinearLayout.VERTICAL
        );

        row.setPadding(dp(13), dp(10), dp(13), dp(10));

        row.setBackground(createRoundedBackground(
                Color.WHITE,
                dp(13),
                Color.rgb(230, 222, 207)
        ));

        android.widget.LinearLayout.LayoutParams rowParams =
                new android.widget.LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        rowParams.bottomMargin = dp(8);

        TextView labelView = new TextView(requireContext());

        labelView.setText(label);
        labelView.setTextColor(Color.rgb(110, 120, 110));
        labelView.setTextSize(12);
        labelView.setTypeface(null, Typeface.BOLD);

        TextView valueView = new TextView(requireContext());

        valueView.setText(value);
        valueView.setTextColor(Color.rgb(38, 53, 45));
        valueView.setTextSize(15);
        valueView.setPadding(0, dp(4), 0, 0);

        row.addView(labelView);
        row.addView(valueView);

        row.setLayoutParams(rowParams);

        return row;
    }

    // إنشاء خلفية دائرية
    private GradientDrawable createRoundedBackground(
            int color,
            int radius,
            int strokeColor
    ) {

        GradientDrawable background = new GradientDrawable();

        background.setColor(color);
        background.setCornerRadius(radius);

        if (strokeColor != Color.TRANSPARENT) {
            background.setStroke(dp(1), strokeColor);
        }

        return background;
    }

    // تحويل dp
    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }
}
