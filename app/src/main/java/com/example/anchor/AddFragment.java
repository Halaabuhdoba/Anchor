package com.example.anchor;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class AddFragment extends Fragment {

    private EditText itemNameInput;
    private EditText itemConditionInput;

    private Spinner itemCategorySpinner;
    private Spinner itemGradeSpinner;

    private ImageView itemImagePreview;
    private TextView imageHint;
    private TextView schoolNameText;

    private LinearLayout imagePickerArea;
    private Button submitDonationButton;

    private Uri selectedImageUri;

    private ActivityResultLauncher<String[]> imagePicker;

    private final String[] categories = {
            "اختر الفئة",
            "الكتب",
            "الدفاتر",
            "القرطاسية",
            "الملابس المدرسية",
            "الحقائب"
    };

    private final String[] grades = {
            "اختر الصف",
            "الصف الأول",
            "الصف الثاني",
            "الصف الثالث",
            "الصف الرابع",
            "الصف الخامس",
            "الصف السادس",
            "الصف السابع",
            "الصف الثامن",
            "الصف التاسع",
            "الصف العاشر",
            "الصف الحادي عشر",
            "الصف الثاني عشر"
    };

    public AddFragment() { }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        imagePicker = registerForActivityResult(
                new ActivityResultContracts.OpenDocument(),
                uri -> {

                    if (uri != null) {

                        selectedImageUri = uri;

                        try {

                            requireContext()
                                    .getContentResolver()
                                    .takePersistableUriPermission(
                                            uri,
                                            Intent.FLAG_GRANT_READ_URI_PERMISSION
                                    );

                        } catch (SecurityException ignored) { }

                        if (itemImagePreview != null) {

                            itemImagePreview.setImageURI(uri);
                            itemImagePreview.setVisibility(View.VISIBLE);
                        }

                        if (imageHint != null) {
                            imageHint.setText("تم اختيار الصورة");
                        }
                    }
                }
        );
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {

        View view = inflater.inflate(
                R.layout.fragment_add,
                container,
                false
        );

        itemNameInput = view.findViewById(R.id.itemNameInput);
        itemConditionInput = view.findViewById(R.id.itemConditionInput);

        itemCategorySpinner = view.findViewById(R.id.itemCategorySpinner);
        itemGradeSpinner = view.findViewById(R.id.itemGradeSpinner);

        itemImagePreview = view.findViewById(R.id.itemImagePreview);
        imageHint = view.findViewById(R.id.imageHint);

        schoolNameText = view.findViewById(R.id.schoolNameText);

        imagePickerArea = view.findViewById(R.id.imagePickerArea);

        submitDonationButton = view.findViewById(
                R.id.submitDonationButton
        );

        setupSpinner(itemCategorySpinner, categories);
        setupSpinner(itemGradeSpinner, grades);

        loadStudentSchool();

        imagePickerArea.setOnClickListener(
                v -> imagePicker.launch(new String[]{"image/*"})
        );

        submitDonationButton.setOnClickListener(
                v -> submitDonation()
        );

        return view;
    }

    private void setupSpinner(
            Spinner spinner,
            String[] values
    ) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                requireContext(),
                android.R.layout.simple_spinner_item,
                values
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);
    }

    // جلب مدرسة الطالب من حسابه

    private String loadStudentSchool() {

        String school = DonationStorage.getCurrentSchool(
                requireContext()
        );

        if (schoolNameText != null) {

            schoolNameText.setText(
                    school.isEmpty()
                            ? "لم يتم تحديد المدرسة"
                            : school
            );
        }

        return school;
    }

    private void submitDonation() {

        String name = itemNameInput.getText().toString().trim();

        String school = loadStudentSchool();

        String condition = itemConditionInput.getText()
                .toString().trim();

        String category = itemCategorySpinner.getSelectedItem()
                .toString();

        String grade = itemGradeSpinner.getSelectedItem()
                .toString();

        if (name.isEmpty()) {

            itemNameInput.setError("يرجى كتابة اسم الغرض");
            itemNameInput.requestFocus();
            return;
        }

        if (itemCategorySpinner.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    requireContext(),
                    "يرجى اختيار فئة الغرض",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (itemGradeSpinner.getSelectedItemPosition() == 0) {

            Toast.makeText(
                    requireContext(),
                    "يرجى اختيار الصف الدراسي",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (school.isEmpty()) {

            Toast.makeText(
                    requireContext(),
                    "تعذر تحديد مدرسة الحساب",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        if (condition.isEmpty()) {

            itemConditionInput.setError(
                    "يرجى كتابة حالة الغرض"
            );

            itemConditionInput.requestFocus();
            return;
        }

        if (selectedImageUri == null) {

            Toast.makeText(
                    requireContext(),
                    "يرجى اختيار صورة للغرض",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        saveDonation(
                name,
                category,
                grade,
                school,
                condition,
                selectedImageUri.toString()
        );
    }

    private void saveDonation(
            String name,
            String category,
            String grade,
            String school,
            String condition,
            String imageUri
    ) {

        try {

            String ownerEmail = DonationStorage.getCurrentEmail(
                    requireContext()
            );

            if (ownerEmail.isEmpty()) {

                Toast.makeText(
                        requireContext(),
                        "يرجى تسجيل الدخول مجددًا",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            DonationStorage.saveDonation(
                    requireContext(),
                    name,
                    category,
                    grade,
                    school,
                    condition,
                    imageUri,
                    ownerEmail
            );

            Toast.makeText(
                    requireContext(),
                    "تم حفظ الغرض بنجاح!",
                    Toast.LENGTH_LONG
            ).show();

            clearForm();

        } catch (Exception e) {

            Toast.makeText(
                    requireContext(),
                    "حدث خطأ أثناء حفظ الغرض",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void clearForm() {

        itemNameInput.setText("");

        itemConditionInput.setText("");

        itemCategorySpinner.setSelection(0);

        itemGradeSpinner.setSelection(0);

        selectedImageUri = null;

        itemImagePreview.setImageDrawable(null);

        itemImagePreview.setVisibility(View.INVISIBLE);

        imageHint.setText("اضغط هنا لاختيار صورة +");
    }
}