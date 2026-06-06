package lk.ecocamping.ecocamp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

import lk.ecocamping.ecocamp.models.Validations;

public class SignUpActivity extends AppCompatActivity {

    private TextInputEditText firstNameInput, lastNameInput, emailInput, passwordInput, conPasswordInput;
    private CheckBox agreeCheckBox;

    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_up);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ConstraintLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize UI Components
        firstNameInput = findViewById(R.id.firstNameInput);
        lastNameInput = findViewById(R.id.lastNameInput);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        conPasswordInput = findViewById(R.id.conPasswordInput);
        agreeCheckBox = findViewById(R.id.agreeCheckBox);

        TextView termsConditions = findViewById(R.id.signUpTextView1);
        termsConditions.setMovementMethod(LinkMovementMethod.getInstance());
        termsConditions.setOnClickListener( v -> {
            Intent intent = new Intent(SignUpActivity.this,PoliciesActivity.class);
            startActivity(intent);
        });

        TextView signInNavigate = findViewById(R.id.signUpTextView2);
        signInNavigate.setMovementMethod(LinkMovementMethod.getInstance());
        signInNavigate.setOnClickListener( v -> {
            Intent intent = new Intent(SignUpActivity.this,SignInActivity.class);
            startActivity(intent);
        });

        //Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        //Set SignUp Button Listener
        Button signUpButton = findViewById(R.id.signUpButton);
        signUpButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signUpUser();
            }
        });

        //Back Press Function
        backPressed();
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            currentUser.reload();
        }
    }

    private void signUpUser() {

        //Get User Input
        String firstName = String.valueOf(firstNameInput.getText()).trim();
        String lastName = String.valueOf(lastNameInput.getText()).trim();
        String email = String.valueOf(emailInput.getText()).trim();
        String password = String.valueOf(passwordInput.getText()).trim();
        String confirmPassword = String.valueOf(conPasswordInput.getText()).trim();

        //Validate User Input
        if (firstName.isEmpty()) {
            showToast("Please enter your first name.");
        } else if (lastName.isEmpty()) {
            showToast("Please enter your last name.");
        } else if (email.isEmpty()) {
            showToast("Please enter your email.");
        } else if (!Validations.isEmailValid(email)) {
            showToast("Enter a valid email address.");
        } else if (password.isEmpty()) {
            showToast("Please enter your password.");
        } else if (!Validations.isPasswordValid(password)) {
            showToast("Password must be 8+ chars, one upper & lowercase, digit & special character.");
        } else if (confirmPassword.isEmpty()) {
            showToast("Please enter your confirm password.");
        } else if (!password.equals(confirmPassword)) {
            showToast("Passwords do not match.");
        } else if (!agreeCheckBox.isChecked()) {
            showToast("Please agree to the Terms and Conditions.");
        } else {
            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, new OnCompleteListener<>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {

                                //SignUp Success, Save User Date to Firestore
                                FirebaseUser user = mAuth.getCurrentUser();

                                if (user != null) {
                                    sendVerificationEmail(user);
                                    saveUserDataToFirestore(user.getUid(), firstName, lastName, email);
                                }
                                showSuccessToast("Signup Successfully!");

                                clearInputFields();

                                //Redirect SignIn Activity
                                Intent intent = new Intent(SignUpActivity.this, VerificationActivity.class);
                                startActivity(intent);
                                finish();

                            } else {

                                if (task.getException() instanceof FirebaseAuthUserCollisionException) {
                                    //Email is already in use
                                    showToast("Email is already registered. Please use a different email.");
                                } else {
                                    //Signup Failed
                                    showToast("Signup failed.");
                                }
                                clearInputFields();
                            }
                        }
                    });
        }
    }

    //Save User Data to Firestore
    private void saveUserDataToFirestore(String userId, String firstName, String lastName, String email) {
        //User Data Map
        Map<String, Object> user = new HashMap<>();
        user.put("firstName", firstName);
        user.put("lastName", lastName);
        user.put("email", email);

        firestore.collection("user")
                .document(userId)
                .set(user)
                .addOnCompleteListener(new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.i("EcoCamp", "User data saved to firestore.");
                        } else {
                            Log.e("EcoCamp", "Failed to save user date.");
                        }
                    }
                });
    }

    //Send Email Verification Code
    private void sendVerificationEmail(FirebaseUser user) {
        user.sendEmailVerification()
                .addOnCompleteListener(new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d("SignUpActivity", "Verification email sent.");
                        } else {
                            Log.e("SignUpActivity", "Failed to send verification email.");
                        }
                    }
                });
    }

    //Clear Text inputs
    private void clearInputFields() {
        firstNameInput.setText("");
        lastNameInput.setText("");
        emailInput.setText("");
        passwordInput.setText("");
        conPasswordInput.setText("");
        agreeCheckBox.setChecked(false);
        firstNameInput.requestFocus();
    }

    public void backPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showAppCloseAlert("Close this app?","Are you sure. Do you want to exit?");
            }
        });
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(SignUpActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(SignUpActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(SignUpActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(SignUpActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Alert
    private void showAppCloseAlert(String alertTitle, String alertDescription) {

        LayoutInflater layoutInflater = LayoutInflater.from(SignUpActivity.this);
        View alertView = layoutInflater.inflate(R.layout.custom_alert_1, null, false);

        TextView alertTextView1 = alertView.findViewById(R.id.alertTitleTextView1);
        alertTextView1.setText(alertTitle);

        TextView alertTextView2 = alertView.findViewById(R.id.alertDescriptionTextView1);
        alertTextView2.setText(alertDescription);

        AlertDialog alertDialog = new AlertDialog.Builder(SignUpActivity.this)
                .setView(alertView)
                .setCancelable(false)
                .create();
        alertDialog.show();

        Button alertCancelButton = alertView.findViewById(R.id.alertButton1);
        alertCancelButton.setOnClickListener(v -> alertDialog.dismiss());

        Button alertConfirmButton = alertView.findViewById(R.id.alertButton2);
        alertConfirmButton.setOnClickListener(v -> {
            alertDialog.dismiss();
            moveTaskToBack(true);
        });
    }
}