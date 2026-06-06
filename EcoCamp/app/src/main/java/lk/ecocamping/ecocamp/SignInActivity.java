package lk.ecocamping.ecocamp;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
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

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QuerySnapshot;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import lk.ecocamping.ecocamp.models.Validations;

public class SignInActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private FirebaseUser user;
    private FirebaseFirestore firestore;
    private GoogleSignInClient googleSignInClient;
    private static final int RC_SIGN_IN = 122;

    private TextInputEditText emailInput, passwordInput;
    private CheckBox rememberMeCheckBox;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign_in);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.ConstraintLayout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Configure Google Sign-In
        GoogleSignInOptions signInOptions = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, signInOptions);

        //Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        //Initialize SharedPreferences
        sharedPreferences = getSharedPreferences("lk.ecocamping.ecocamp.data", Context.MODE_PRIVATE);

        //Initialize UI components
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        rememberMeCheckBox = findViewById(R.id.rememberMeCheckBox);
        Button signInButton = findViewById(R.id.signInButton);

        //Google Sign-In Button
        Button googleSignInButton = findViewById(R.id.googleSignInButton);
        googleSignInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent signInIntent = googleSignInClient.getSignInIntent();
                startActivityForResult(signInIntent, RC_SIGN_IN);
            }
        });

        //Forgot Password
        TextView forgotPassowrd = findViewById(R.id.forgotPassword);
        forgotPassowrd.setMovementMethod(LinkMovementMethod.getInstance());
        forgotPassowrd.setOnClickListener( v -> forgotPasswordAlert(
                "Forgot Password",
                "Enter your email address to reset your password."
        ));

        //Remember Me Checked
        if (sharedPreferences.getBoolean("remember_me", false)) {
            emailInput.setText(sharedPreferences.getString("email", ""));
            passwordInput.setText(sharedPreferences.getString("password", ""));
            rememberMeCheckBox.setChecked(true);
        }

        //User SignIn
        TextView signUpNavigate = findViewById(R.id.signUpLink);
        signUpNavigate.setMovementMethod(LinkMovementMethod.getInstance());
        signUpNavigate.setOnClickListener( v -> {
            Intent intent = new Intent(SignInActivity.this,WelcomeActivity.class);
            startActivity(intent);
        });

        //SignIn Button Click Listener
        signInButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                signInUser();
            }
        });

        //Admin SignIn
        TextView adminLogin = findViewById(R.id.adminSignInLink);
        adminLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(SignInActivity.this, AdminLogInActivity.class);
                startActivity(i);
            }
        });

        //Back Press Function
        backPressed();

    }

    //Handle the Google Sign-In Result
    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == RC_SIGN_IN) {
            Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(data);
            handleGoogleSignInResult(task);
        }
    }

    private void handleGoogleSignInResult(Task<GoogleSignInAccount> task) {
        try {
            GoogleSignInAccount account = task.getResult(ApiException.class);
            if (account != null) {
                firebaseAuthWithGoogle(account.getIdToken());
            }
        } catch (ApiException e) {
            Log.e("EcoCamp", "Google Sign-In failed");
            showToast("Google Sign-In failed. Please try again.");
        }
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential)
                .addOnCompleteListener(this, new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            //Sign-In Success
                            user = mAuth.getCurrentUser();
                            if (user != null) {
                                //Save User Data to Firestore
                                saveUserDataToFirestore(user);

                                //Redirect to MainActivity
                                startActivity(new Intent(SignInActivity.this, MainActivity.class));
                                finish();
                            }
                        } else {
                            showToast("Google Sign-In failed. Please try again.");
                        }
                    }
                });
    }

    //Save Google Log In Data to Firestore
    private void saveUserDataToFirestore(FirebaseUser user) {
        Map<String, Object> userData = new HashMap<>();
        userData.put("email", user.getEmail());

        String displayName = user.getDisplayName();
        if (displayName != null) {
            String[] nameParts = displayName.split(" ");
            if (nameParts.length > 0) {
                userData.put("firstName", nameParts[0]);
            }
            if (nameParts.length > 1) {
                userData.put("lastName", nameParts[nameParts.length - 1]);
            }
        }

        firestore.collection("user")
                .document(user.getUid())
                .set(userData)
                .addOnCompleteListener(new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {
                            Log.d("EcoCamp", "User data saved to Firestore.");
                        } else {
                            Log.e("EcoCamp", "Failed to save user data.");
                        }
                    }
                });
    }

    //Get SignIn User
    private void signInUser() {

        String email = String.valueOf(emailInput.getText()).trim();
        String password = String.valueOf(passwordInput.getText()).trim();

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
            //Sign in with Firebase Authentication
            mAuth.signInWithEmailAndPassword(email, password)
                    .addOnCompleteListener(this, new OnCompleteListener<>() {
                        @Override
                        public void onComplete(@NonNull Task<AuthResult> task) {
                            if (task.isSuccessful()) {
                                FirebaseUser currentUser = mAuth.getCurrentUser();
                                //Sign-In Success
                                if (currentUser != null) {
                                    if (currentUser.isEmailVerified()) {
                                        //Verified User Save & Redirect to Main Activity
                                        saveUserDataToSharedPreferences(email, password);
                                        startActivity(new Intent(SignInActivity.this, MainActivity.class));
                                        finish();
                                    } else {
                                        //Not Verified User Redirect to Verification Activity
                                        showToast("Please verify your email before signing.");
                                        startActivity(new Intent(SignInActivity.this, VerificationActivity.class));
                                        finish();
                                    }
                                }
                            } else {
                                showToast("Sign In failed. Invalid email or password.");
                                clearInputFields();
                            }
                        }
                    });
        }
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
        emailInput.setText("");
        passwordInput.setText("");
        emailInput.requestFocus();
    }

    //Save Data Shared Preferences
    private void saveUserDataToSharedPreferences(String email, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (rememberMeCheckBox.isChecked()) {
            editor.putString("email", email);
            editor.putString("password", password);
            editor.putBoolean("remember_me", true);
        } else {
            editor.remove("email");
            editor.remove("password");
            editor.putBoolean("remember_me", false);
        }
        editor.apply();
    }

    //Forgot Password Alert
    private void forgotPasswordAlert(String alertTitle, String alertDescription) {

        LayoutInflater layoutInflater = LayoutInflater.from(SignInActivity.this);
        View dialogView = layoutInflater.inflate(R.layout.custom_alert_2, null, false);

        TextView alertTextView1 = dialogView.findViewById(R.id.alertTitleTextView2);
        alertTextView1.setText(alertTitle);

        TextView alertTextView2 = dialogView.findViewById(R.id.alertDescriptionTextView2);
        alertTextView2.setText(alertDescription);

        TextInputEditText  alertEmailInput = dialogView.findViewById(R.id.alertEmailInput);

        AlertDialog alertDialog = new AlertDialog.Builder(SignInActivity.this)
                .setView(dialogView)
                .setCancelable(false)
                .create();
        alertDialog.show();

        Button alertCancelButton = dialogView.findViewById(R.id.forgotButton1);
        alertCancelButton.setOnClickListener(v -> alertDialog.dismiss());

        Button alertConfirmButton = dialogView.findViewById(R.id.forgotButton2);
        alertConfirmButton.setOnClickListener(v -> {

            //Get User Email
            String email = String.valueOf(alertEmailInput.getText()).trim();

            if (email.isEmpty()) {
                showToast("Please enter your email.");
            } else if (!Validations.isEmailValid(email)) {
                showToast("Valid email is required.");
            } else {
                sendPasswordResetEmail(email);
            }
            alertDialog.dismiss();
        });
    }

    //Send Password Rest Email
    private void sendPasswordResetEmail(String email) {
        mAuth.sendPasswordResetEmail(email)
                .addOnCompleteListener(new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<Void> task) {
                        if (task.isSuccessful()) {

                            // Update Firestore Password Reset Status
                            updateFirestorePasswordResetStatus(email);

                            // Refresh the FirebaseUser object
                            refreshFirebaseUser();

                            showSuccessToast("Password reset email sent. Check inbox.");
                        } else {
                            showToast("Failed to send password reset email.");
                        }
                    }
                });
    }

    //Update Firestore with Password Reset Status
    private void updateFirestorePasswordResetStatus(String email) {
        HashMap<String, Object> updates = new HashMap<>();
        updates.put("password_reset_requested", true);
        updates.put("last_password_reset", new Date());

        firestore.collection("user")
                .whereEqualTo("email", email)
                .get()
                .addOnCompleteListener(new OnCompleteListener<>() {
                    @Override
                    public void onComplete(@NonNull Task<QuerySnapshot> task) {
                        if (task.isSuccessful() && !task.getResult().isEmpty()) {

                            DocumentSnapshot document = task.getResult().getDocuments().get(0);
                            firestore.collection("user").document(document.getId())
                                    .update(updates)
                                    .addOnCompleteListener(new OnCompleteListener<>() {
                                        @Override
                                        public void onComplete(@NonNull Task<Void> task) {
                                            if (task.isSuccessful()) {
                                                Log.d("EcoCamp", "Firestore Password reset status saved.");
                                            } else {
                                                Log.e("EcoCamp", "Failed to update Firestore ");
                                            }
                                        }
                                    });
                        } else {
                            Log.e("SignInActivity", "User not found in Firestore.");
                        }
                    }
                });
    }

    private void refreshFirebaseUser() {
        if (user != null) {
            user.reload().addOnCompleteListener(new OnCompleteListener<>() {
                @Override
                public void onComplete(@NonNull Task<Void> task) {
                    if (task.isSuccessful()) {
                        Log.d("EcoCamp", "FirebaseUser refreshed successfully.");
                    } else {
                        Log.e("EcoCamp", "Failed to refresh FirebaseUser: ");
                    }
                }
            });
        }
    }

    //Custom Toast
    private void showToast(String message) {

        LayoutInflater layoutInflater = LayoutInflater.from(SignInActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_1, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView1);
        toastTextView.setText(message);

        Toast toast = new Toast(SignInActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }

    //Custom Alert
    private void showAppCloseAlert(String alertTitle, String alertDescription) {

        LayoutInflater layoutInflater = LayoutInflater.from(SignInActivity.this);
        View alertView = layoutInflater.inflate(R.layout.custom_alert_1, null, false);

        TextView alertTextView1 = alertView.findViewById(R.id.alertTitleTextView1);
        alertTextView1.setText(alertTitle);

        TextView alertTextView2 = alertView.findViewById(R.id.alertDescriptionTextView1);
        alertTextView2.setText(alertDescription);

        AlertDialog alertDialog = new AlertDialog.Builder(SignInActivity.this)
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

        LayoutInflater layoutInflater = LayoutInflater.from(SignInActivity.this);
        View toastView = layoutInflater.inflate(R.layout.custom_toast_2, null, false);

        TextView toastTextView = toastView.findViewById(R.id.toastTextView2);
        toastTextView.setText(message);

        Toast toast = new Toast(SignInActivity.this);
        toast.setView(toastView);
        toast.setDuration(Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 30);
        toast.show();
    }
}