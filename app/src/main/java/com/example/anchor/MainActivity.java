
package com.example.anchor;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;

public class MainActivity extends AppCompatActivity {

    private EditText emailInput;
    private EditText passwordInput;
    private Button loginButton;
    private TextView createAccountText;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.enableEdgeToEdge(getWindow());

        setContentView(R.layout.activity_main);

        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginButton = findViewById(R.id.loginButton);
        createAccountText = findViewById(R.id.createAccountText);

        loginButton.setOnClickListener(v -> login());

        createAccountText.setOnClickListener(v -> {
            Intent intent = new Intent(
                    MainActivity.this,
                    CreateAccountActivity.class
            );
            startActivity(intent);
        });
    }

    private void login() {

        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString();

        if (email.isEmpty()) {
            emailInput.setError("يرجى إدخال البريد الإلكتروني");
            emailInput.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("البريد الإلكتروني غير صحيح");
            emailInput.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            passwordInput.setError("يرجى إدخال كلمة المرور");
            passwordInput.requestFocus();
            return;
        }

        boolean valid = DonationStorage.loginUser(
                this,
                email,
                password
        );

        if (valid) {

            DonationStorage.saveCurrentEmail(this, email);

            Intent intent = new Intent(
                    MainActivity.this,
                    HomeActivity.class
            );

            intent.setFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK |
                            Intent.FLAG_ACTIVITY_CLEAR_TASK
            );

            startActivity(intent);
            finish();

        } else {

            Toast.makeText(
                    this,
                    "البريد الإلكتروني أو كلمة المرور غير صحيحة",
                    Toast.LENGTH_LONG
            ).show();
        }
    }
}
