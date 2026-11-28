package com.example.anchor;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class CreateAccountActivity extends AppCompatActivity {

    private EditText firstNameInput, lastNameInput;
    private EditText emailInput, passwordInput;
    private Spinner schoolSpinner;
    private Button createButton;

    private final String[] schools = {
            "اختر مدرستك",
            "مدرسة عهد للعلوم",
            "مدرسة نجوم الصحراء",
            "مدرسة عرعرة النقب",
            "مدرسة النور",
            "مدرسة السلام"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        firstNameInput = findViewById(R.id.firstNameInput);
        lastNameInput = findViewById(R.id.lastNameInput);
        emailInput = findViewById(R.id.registerEmailInput);
        passwordInput = findViewById(R.id.registerPasswordInput);
        schoolSpinner = findViewById(R.id.schoolSpinner);
        createButton = findViewById(R.id.createAccountButton);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                schools
        );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        schoolSpinner.setAdapter(adapter);

        createButton.setOnClickListener(v -> createAccount());
    }

    private void createAccount() {

        String firstName = firstNameInput.getText().toString().trim();
        String lastName = lastNameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();
        String school = schoolSpinner.getSelectedItem().toString();

        if (firstName.isEmpty()) {
            firstNameInput.setError("يرجى كتابة الاسم");
            firstNameInput.requestFocus();
            return;
        }

        if (lastName.isEmpty()) {
            lastNameInput.setError("يرجى كتابة اسم العائلة");
            lastNameInput.requestFocus();
            return;
        }

        if (email.isEmpty() ||
                !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("يرجى إدخال بريد إلكتروني صحيح");
            emailInput.requestFocus();
            return;
        }

        if (password.length() < 6) {
            passwordInput.setError(
                    "كلمة المرور يجب أن تتكون من 6 أحرف أو أكثر"
            );
            passwordInput.requestFocus();
            return;
        }

        if (schoolSpinner.getSelectedItemPosition() == 0) {
            Toast.makeText(
                    this,
                    "يرجى اختيار مدرستك",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        boolean saved = DonationStorage.registerUser(
                this,
                firstName,
                lastName,
                email,
                password,
                school
        );

        if (!saved) {
            Toast.makeText(
                    this,
                    "هذا البريد الإلكتروني مسجل مسبقًا",
                    Toast.LENGTH_LONG
            ).show();
            return;
        }

        DonationStorage.saveCurrentEmail(this, email);

        Toast.makeText(
                this,
                "تم إنشاء حسابك بنجاح!",
                Toast.LENGTH_SHORT
        ).show();

        android.content.Intent intent =
                new android.content.Intent(
                        CreateAccountActivity.this,
                        HomeActivity.class
                );

        intent.setFlags(
                android.content.Intent.FLAG_ACTIVITY_NEW_TASK |
                        android.content.Intent.FLAG_ACTIVITY_CLEAR_TASK
        );

        startActivity(intent);
        finish();
    }
}