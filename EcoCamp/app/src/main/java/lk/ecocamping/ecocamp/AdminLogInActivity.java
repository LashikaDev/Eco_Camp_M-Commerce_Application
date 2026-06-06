package lk.ecocamping.ecocamp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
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
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import lk.ecocamping.ecocamp.models.Validations;

public class AdminLogInActivity extends AppCompatActivity {

    private EditText adminEmailInput, adminPasswordInput;
    private FirebaseFirestore firestore;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_log_in);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize UI components
        adminEmailInput = findViewById(R.id.adminEmailInput);
        adminPasswordInput = findViewById(R.id.adminPasswordInput);
        Button adminSignInButton = findViewById(R.id.adminSignInButton);

        //Initialize Firestore
        firestore  = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        //Set Listener Sign In Button
        adminSignInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = adminEmailInput.getText().toString().trim();
                String password = adminPasswordInput.getText().toString().trim();

                //Validate User Input
                if (email.isEmpty()) {
                    showToast("Please enter your email.");
                } else if (!Validations.isEmailValid(email)) {
                    showToast("Valid email is required.");
                } else if (password.isEmpty()) {
                    showToast("Please enter your password.");
                } else if (!Validations.isPasswordValid(password)) {
                    showToast("Valid password is required.");
                } else {
                    signInAdmin(email, password);
                }
            }
        });

        //Admin SignIn
         TextView userLogin = findViewById(R.id.userSignInLink);
         userLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminLogInActivity.this, SignInActivity.class);
                startActivity(i);
            }
        });

         //Back Press
         backPressed();
    }

    private void signInAdmin(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            String uid = mAuth.getCurrentUser().getUid();
                            firestore.collection("admin").document(uid).get()
                                    .addOnCompleteListener(new OnCompleteListener<>() {
                                        @Override
                                        public void onComplete(@NonNull Task<DocumentSnapshot> task) {
                                            if (task.isSuccessful()) {
                                                DocumentSnapshot document = task.getResult();
                                                if (document.exists()) {
                                                    clearInputFields();
                                                    showSuccessToast("Admin Login Successfully");
                                                    Intent i = new Intent(AdminLogInActivity.this, AdminHomeActivity.class);
                                                    startActivity(i);
                                                    finish();
                                                } else {
                                                    showToast("You are not authorized as an admin.");
                                                    mAuth.signOut();
                                                }
                                            } else {
                                                showToast("Failed to verify admin status.");
                                            }
                                        }
                                    });
                        } else {
                            showToast("Authentication Failed.");
                        }
                    }
                });
    }

    //Back Pressed Process
    public void backPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showAppCloseAlert("Close this app?","Are you sure. Do you want to exit?");
            }
        });
    }

    //Clear Text inputs
    private void clearInputFields() {
        adminEmailInput.setText("");
        adminPasswordInput.setText("");
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminLogInActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminLogInActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Alert
    private void showAppCloseAlert(String alertTitle, String alertDescription) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminLogInActivity.this);
        View alertView = layoutInflater.inflate(R.layout.custom_alert_1, null, false);

        TextView alertTextView1 = alertView.findViewById(R.id.alertTitleTextView1);
        alertTextView1.setText(alertTitle);

        TextView alertTextView2 = alertView.findViewById(R.id.alertDescriptionTextView1);
        alertTextView2.setText(alertDescription);

        AlertDialog alertDialog = new AlertDialog.Builder(AdminLogInActivity.this)
                .setView(alertView)
                .setCancelable(false)
                .create();
        alertDialog.show();

        Button alertCancelButton = alertView.findViewById(R.id.alertButton1);
        alertCancelButton.setOnClickListener(v -> alertDialog.dismiss());

        Button alertSendButton = alertView.findViewById(R.id.alertButton2);
        alertSendButton.setOnClickListener(v -> {
            alertDialog.dismiss();
            moveTaskToBack(true);
        });
    }

    //Custom Toast
    private void showSuccessToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminLogInActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(AdminLogInActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}