package lk.ecocamping.ecocamp;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.firebase.auth.FirebaseAuth;

public class AdminHomeActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_home);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        Button adminButton1 = findViewById(R.id.adminButton1);
        adminButton1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminHomeActivity.this, AdminUserActivity.class);
                startActivity(i);
            }
        });

        Button adminButton2 = findViewById(R.id.adminButton2);
        adminButton2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminHomeActivity.this, AdminProductActivity.class);
                startActivity(i);
            }
        });

        Button adminButton3 = findViewById(R.id.adminButton3);
        adminButton3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminHomeActivity.this, AdminCampsiteActivity.class);
                startActivity(i);
            }
        });

        Button adminButton6 = findViewById(R.id.adminButton6);
        adminButton6.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent i = new Intent(AdminHomeActivity.this, AdminReportActivity.class);
                startActivity(i);
            }
        });

        Button adminButton7 = findViewById(R.id.adminButton7);
        adminButton7.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });

        //Back Button Process
        backPressed();
    }

    //Logout Process
    private void logout() {
        mAuth.signOut();
        Intent intent = new Intent(AdminHomeActivity.this, AdminLogInActivity.class);
        startActivity(intent);
        finish();
    }

    //Back Pressed Process
    public void backPressed() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showAppCloseAlert("Close this app?", "Are you sure. Do you want to exit?");
            }
        });
    }

    //Custom Alert
    private void showAppCloseAlert(String alertTitle, String alertDescription) {

        LayoutInflater layoutInflater = LayoutInflater.from(AdminHomeActivity.this);
        View alertView = layoutInflater.inflate(R.layout.custom_alert_1, null, false);

        TextView alertTextView1 = alertView.findViewById(R.id.alertTitleTextView1);
        alertTextView1.setText(alertTitle);

        TextView alertTextView2 = alertView.findViewById(R.id.alertDescriptionTextView1);
        alertTextView2.setText(alertDescription);

        AlertDialog alertDialog = new AlertDialog.Builder(AdminHomeActivity.this)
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

}