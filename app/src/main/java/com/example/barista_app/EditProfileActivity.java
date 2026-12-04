package com.example.barista_app;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.barista_app.data.UserRepository;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class EditProfileActivity extends AppCompatActivity {

    public static final String EXTRA_USERNAME = "profile_username";
    public static final String EXTRA_EMAIL = "profile_email";

    private final UserRepository userRepository = new UserRepository();
    private EditText usernameInput;
    private Button saveButton;
    private String currentUsername;
    private String email;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_edit_profile);

        View header = findViewById(R.id.editProfileHeader);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            header.setPadding(header.getPaddingLeft(),
                    systemBars.top + getResources().getDimensionPixelSize(R.dimen.spacing_card),
                    header.getPaddingRight(), header.getPaddingBottom());
            return insets;
        });

        Bundle profileData = getIntent().getExtras();
        if (profileData == null) {
            finish();
            return;
        }
        currentUsername = profileData.getString(EXTRA_USERNAME, "");
        email = profileData.getString(EXTRA_EMAIL, "");

        usernameInput = findViewById(R.id.editProfileUsernameInput);
        TextView emailTextView = findViewById(R.id.editProfileEmail);
        saveButton = findViewById(R.id.editProfileSaveButton);
        Button changePasswordButton = findViewById(R.id.editProfileChangePasswordButton);

        usernameInput.setText(currentUsername);
        emailTextView.setText(getString(R.string.edit_profile_email_format, email));

        findViewById(R.id.editProfileBackButton).setOnClickListener(v -> finish());
        saveButton.setOnClickListener(v -> saveUsername());
        changePasswordButton.setOnClickListener(v -> sendPasswordChangeEmail());
    }

    private void saveUsername() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            finish();
            return;
        }
        String newUsername = usernameInput.getText().toString().trim();
        if (newUsername.isEmpty()) {
            Toast.makeText(this, R.string.login_error_empty_username, Toast.LENGTH_SHORT).show();
            return;
        }
        if (newUsername.equals(currentUsername)) {
            Toast.makeText(this, R.string.edit_profile_no_changes, Toast.LENGTH_SHORT).show();
            return;
        }

        saveButton.setEnabled(false);
        userRepository.updateUsername(user.getUid(), newUsername, new UserRepository.UpdateCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(EditProfileActivity.this, R.string.edit_profile_saved, Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onUsernameTaken() {
                saveButton.setEnabled(true);
                Toast.makeText(EditProfileActivity.this, R.string.login_error_username_taken, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(Exception exception) {
                saveButton.setEnabled(true);
                Toast.makeText(EditProfileActivity.this, R.string.edit_profile_error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void sendPasswordChangeEmail() {
        if (email.isEmpty()) {
            Toast.makeText(this, R.string.reset_password_error, Toast.LENGTH_LONG).show();
            return;
        }
        FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                .addOnSuccessListener(unused -> Toast.makeText(this, getString(R.string.reset_password_sent, email), Toast.LENGTH_LONG).show())
                .addOnFailureListener(e -> Toast.makeText(this, R.string.reset_password_error, Toast.LENGTH_LONG).show());
    }
}
