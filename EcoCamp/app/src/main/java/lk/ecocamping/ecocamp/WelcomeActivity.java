package lk.ecocamping.ecocamp;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import lk.ecocamping.ecocamp.adapter.OnboardingAdapter;

public class WelcomeActivity extends AppCompatActivity {

    private LinearLayout dotsLayout;
    private TextView[] dots;
    private Button nextButton;
    int totalPages = 3;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_welcome);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(new OnboardingAdapter(WelcomeActivity.this));

        dotsLayout = findViewById(R.id.dotsLinearLayout);
        nextButton = findViewById(R.id.nextButton);
        Button skipButton = findViewById(R.id.skipButton);

        //Create Indicators
        setupDotsIndicator();

        //ViewPager Page Change Listener
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                updateDots(position);
                updateButton(position);
            }
        });

        //Next Button Click Listener
        nextButton.setOnClickListener(v -> {
            int currentItem = viewPager.getCurrentItem();
            if (currentItem < totalPages - 1) {
                viewPager.setCurrentItem(currentItem + 1);
            } else {
                startActivity(new Intent(WelcomeActivity.this, SignUpActivity.class));
                finish();
            }
        });

        //Skip Button Click Listener
        skipButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                startActivity(new Intent(WelcomeActivity.this, SignUpActivity.class));
            }
        });

    }

    private void setupDotsIndicator() {

        dots = new TextView[totalPages];

        for (int i = 0; i < totalPages; i++) {
            dots[i] = new TextView(this);
            dots[i].setWidth(15);
            dots[i].setHeight(15);
            dots[i].setBackground(ContextCompat.getDrawable(this, R.drawable.dot_unselected));

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );

            params.setMargins(8, 0, 8, 0);
            dots[i].setLayoutParams(params);
            dotsLayout.addView(dots[i]);
        }
        updateDots(0);
    }

    private void updateDots(int position) {
        for (int i = 0; i < dots.length; i++) {
            if (i == position) {
                dots[i].setBackground(ContextCompat.getDrawable(this, R.drawable.dot_selected));
            } else {
                dots[i].setBackground(ContextCompat.getDrawable(this,R.drawable.dot_unselected));
            }
        }
    }

    private void updateButton(int position) {
        if (position == totalPages - 1) {
            nextButton.setText("Continue");
        } else {
            nextButton.setText("Next");
        }
    }
}