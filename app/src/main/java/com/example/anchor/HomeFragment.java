
package com.example.anchor;

import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;

public class HomeFragment extends Fragment {

    private LinearLayout donationsContainer;
    private TextView emptyDonations;
    private TextView profileName;
    private TextView profileEmail;
    private TextView profileSchool;

    public HomeFragment() {
    }

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_home,
                container,
                false
        );

        donationsContainer = view.findViewById(R.id.donationsContainer);
        emptyDonations = view.findViewById(R.id.emptyDonations);
        profileName = view.findViewById(R.id.profileName);
        profileEmail = view.findViewById(R.id.profileEmail);
        profileSchool = view.findViewById(R.id.profileSchool);

        Button logoutButton = view.findViewById(R.id.logoutButton);

        logoutButton.setOnClickListener(v -> showLogoutDialog());

        loadProfile();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (isAdded() && donationsContainer != null) {
            loadProfile();
        }
    }

    // تحميل بيانات الملف الشخصي
    private void loadProfile() {

        if (!isAdded()) return;

        // جلب البريد الإلكتروني للحساب الحالي
        String email = DonationStorage.getCurrentEmail(requireContext());

        // جلب الاسم الحقيقي من بيانات الحساب
        String name = DonationStorage.getCurrentName(requireContext());

        // جلب المدرسة من بيانات الحساب
        String school = DonationStorage.getCurrentSchool(requireContext());

        // عرض الاسم
        profileName.setText(
                name.isEmpty() ? "غير محدد" : name
        );

        // عرض البريد الإلكتروني
        profileEmail.setText(
                email.isEmpty() ? "غير مسجل" : email
        );

        // عرض اسم المدرسة
        profileSchool.setText(
                school.isEmpty() ? "غير محدد" : school
        );

        // جلب أغراض المستخدم
        ArrayList<Item> myItems =
                DonationStorage.getItemsForUser(requireContext(), email);

        // عرض التبرعات
        showMyDonations(myItems);
    }

    // عرض أغراض المستخدم
    private void showMyDonations(ArrayList<Item> items) {

        donationsContainer.removeAllViews();

        if (items.isEmpty()) {

            emptyDonations.setVisibility(View.VISIBLE);
            donationsContainer.addView(emptyDonations);

            return;
        }

        emptyDonations.setVisibility(View.GONE);

        TextView count = new TextView(requireContext());

        count.setText("عدد أغراضي: " + items.size());
        count.setTextColor(Color.rgb(36, 91, 69));
        count.setTextSize(15);
        count.setTypeface(null, Typeface.BOLD);
        count.setPadding(0, 0, 0, dp(12));

        donationsContainer.addView(count);

        for (Item item : items) {
            donationsContainer.addView(createDonationCard(item));
        }
    }

    // إنشاء بطاقة الغرض
    private View createDonationCard(Item item) {

        LinearLayout card = new LinearLayout(requireContext());

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(12), dp(12), dp(12), dp(12));
        card.setBackground(
                createBackground(Color.rgb(246, 240, 224), dp(14))
        );

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );

        cardParams.bottomMargin = dp(12);
        card.setLayoutParams(cardParams);

        LinearLayout productRow = new LinearLayout(requireContext());

        productRow.setOrientation(LinearLayout.HORIZONTAL);
        productRow.setGravity(Gravity.CENTER_VERTICAL);

        // صورة الغرض
        if (item.getImageUri() != null &&
                !item.getImageUri().isEmpty()) {

            ImageView image = new ImageView(requireContext());

            LinearLayout.LayoutParams imageParams =
                    new LinearLayout.LayoutParams(dp(90), dp(90));

            imageParams.setMarginEnd(dp(12));

            image.setLayoutParams(imageParams);
            image.setScaleType(ImageView.ScaleType.CENTER_CROP);

            try {
                image.setImageURI(Uri.parse(item.getImageUri()));
            } catch (Exception e) {
                image.setImageResource(
                        android.R.drawable.ic_menu_gallery
                );
            }

            productRow.addView(image);

        } else {

            TextView emoji = new TextView(requireContext());

            emoji.setText(item.getEmoji());
            emoji.setTextSize(38);
            emoji.setGravity(Gravity.CENTER);

            LinearLayout.LayoutParams emojiParams =
                    new LinearLayout.LayoutParams(dp(90), dp(90));

            emojiParams.setMarginEnd(dp(12));

            emoji.setLayoutParams(emojiParams);

            productRow.addView(emoji);
        }

        // معلومات الغرض
        LinearLayout information = new LinearLayout(requireContext());

        information.setOrientation(LinearLayout.VERTICAL);

        information.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0,
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        1
                )
        );

        TextView name = new TextView(requireContext());

        name.setText(item.getName());
        name.setTextColor(Color.rgb(36, 91, 69));
        name.setTextSize(17);
        name.setTypeface(null, Typeface.BOLD);

        TextView category = new TextView(requireContext());

        category.setText(item.getCategory());
        category.setTextColor(Color.DKGRAY);
        category.setTextSize(14);
        category.setPadding(0, dp(6), 0, dp(4));

        TextView grade = new TextView(requireContext());

        grade.setText("الصف: " + item.getGrade());
        grade.setTextColor(Color.DKGRAY);
        grade.setTextSize(13);

        TextView condition = new TextView(requireContext());

        condition.setText(item.getCondition());
        condition.setTextColor(Color.DKGRAY);
        condition.setTextSize(13);

        information.addView(name);
        information.addView(category);
        information.addView(grade);
        information.addView(condition);

        productRow.addView(information);

        card.addView(productRow);

        // زر حذف الغرض
        Button deleteButton = new Button(requireContext());

        deleteButton.setText("حذف الغرض");
        deleteButton.setTextColor(Color.WHITE);
        deleteButton.setTextSize(13);
        deleteButton.setAllCaps(false);

        deleteButton.setBackgroundTintList(
                android.content.res.ColorStateList.valueOf(
                        Color.rgb(180, 70, 65)
                )
        );

        LinearLayout.LayoutParams buttonParams =
                new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        dp(45)
                );

        buttonParams.topMargin = dp(12);

        deleteButton.setLayoutParams(buttonParams);

        deleteButton.setOnClickListener(
                v -> showDeleteConfirmation(item)
        );

        card.addView(deleteButton);

        return card;
    }

    // تأكيد حذف الغرض
    private void showDeleteConfirmation(Item item) {

        new AlertDialog.Builder(requireContext())

                .setTitle("تأكيد الحذف")

                .setMessage(
                        "هل أنت متأكد أنك تريد حذف «"
                                + item.getName()
                                + "»؟\n\n"
                                + "سيُحذف الغرض من صفحة البحث ومن ملفك الشخصي."
                )

                .setPositiveButton("نعم، احذف", (dialog, which) -> {

                    String email =
                            DonationStorage.getCurrentEmail(requireContext());

                    boolean deleted =
                            DonationStorage.deleteDonation(
                                    requireContext(),
                                    item.getId(),
                                    email
                            );

                    if (deleted) {

                        Toast.makeText(
                                requireContext(),
                                "تم حذف الغرض بنجاح",
                                Toast.LENGTH_SHORT
                        ).show();

                        loadProfile();

                    } else {

                        Toast.makeText(
                                requireContext(),
                                "تعذر حذف الغرض",
                                Toast.LENGTH_SHORT
                        ).show();
                    }
                })

                .setNegativeButton("إلغاء", null)

                .show();
    }

    // تصميم خلفية البطاقات
    private GradientDrawable createBackground(int color, int radius) {

        GradientDrawable background = new GradientDrawable();

        background.setColor(color);
        background.setCornerRadius(radius);

        background.setStroke(
                dp(1),
                Color.rgb(225, 218, 203)
        );

        return background;
    }

    // تحويل dp إلى pixels
    private int dp(int value) {

        return (int) (
                value * getResources()
                        .getDisplayMetrics()
                        .density
        );
    }

    // تسجيل الخروج
    private void showLogoutDialog() {

        if (!isAdded()) return;

        new AlertDialog.Builder(requireContext())

                .setTitle("تسجيل الخروج")

                .setMessage("هل أنت متأكد أنك تريد تسجيل الخروج؟")

                .setPositiveButton("نعم", (dialog, which) -> {

                    DonationStorage.clearCurrentEmail(requireContext());

                    Intent intent = new Intent(
                            requireActivity(),
                            MainActivity.class
                    );

                    intent.setFlags(
                            Intent.FLAG_ACTIVITY_NEW_TASK |
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                    );

                    startActivity(intent);
                })

                .setNegativeButton("إلغاء", null)

                .show();
    }
}
