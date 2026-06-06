package lk.ecocamping.ecocamp;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.View;
import android.webkit.WebView;
import android.widget.ImageButton;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class CampDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_camp_details);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Get Intent Data
        Intent campsiteIntent = getIntent();
        String campsiteUrl = campsiteIntent.getStringExtra("campsiteUrl");

        //Initialize Components
        ImageButton campDetailsBackButton = findViewById(R.id.campDetailsButton1);
        WebView campDetailsWebView   = findViewById(R.id.campDetailsWebView);

        //Back Button Process
        campDetailsBackButton.setOnClickListener(v -> finish());

        //Web View Process
        campDetailsWebView.loadUrl(campsiteUrl);

    }
}