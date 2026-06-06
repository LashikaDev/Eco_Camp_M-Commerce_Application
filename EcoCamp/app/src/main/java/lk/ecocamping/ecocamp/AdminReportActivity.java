package lk.ecocamping.ecocamp;

import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.QuerySnapshot;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class AdminReportActivity extends AppCompatActivity {

    private Map<String, Double> dailyProfits = new HashMap<>();
    private Map<String, Double> weeklyProfits = new HashMap<>();
    private Map<String, Double> monthlyProfits = new HashMap<>();
    private FirebaseFirestore firestore;
    private BarChart barChart;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_admin_report);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Initialize Firestore
        firestore = FirebaseFirestore.getInstance();

        //Initialize BarChart
        barChart = findViewById(R.id.profitBarChart);

        //Initialize Spinner
        Spinner spinner = findViewById(R.id.reportSpinner);
        ArrayList<String> duration = new ArrayList<>();
        duration.add("Daily Profit");
        duration.add("Weekly Profit");
        duration.add("Monthly Profit");

        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<>(
                AdminReportActivity.this,
                R.layout.custom_spinner_item,
                duration
        );
        spinner.setAdapter(arrayAdapter);
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                switch (position) {
                    case 0:
                        if (dailyProfits != null) {
                            displayBarChart(dailyProfits);
                        }
                        break;
                    case 1:
                        if (weeklyProfits != null) {
                            displayBarChart(weeklyProfits);
                        }
                        break;
                    case 2:
                        if (monthlyProfits != null) {
                            displayBarChart(monthlyProfits);
                        }
                        break;
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        //Get Order Data
        getOrderData();

        //Back Button
        ImageButton reportBackButton = findViewById(R.id.reportButton1);
        reportBackButton.setOnClickListener(v -> finish());
    }

    //Order Data
    private void getOrderData() {
        firestore.collection("orders")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        QuerySnapshot querySnapshot = task.getResult();
                        if (querySnapshot != null) {

                            dailyProfits = new HashMap<>();
                            weeklyProfits = new HashMap<>();
                            monthlyProfits = new HashMap<>();

                            //Process Order Data
                            processOrderData(querySnapshot);
                            displayBarChart(dailyProfits);
                        }
                    } else {
                        Log.i("AdminReportActivity","Failed to fetch orders");
                    }
                });
    }

    //Process Order Data
    private void processOrderData(QuerySnapshot querySnapshot) {

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss", Locale.getDefault());

        for (QueryDocumentSnapshot document : querySnapshot) {

            String totalAmountStr = document.getString("totalAmount");
            String orderDateStr = document.getString("orderDate");

            try {
                double totalAmount = parseTotalAmount(totalAmountStr);
                Date orderDate = dateFormat.parse(orderDateStr);
                if (orderDate != null) {
                    //Calculate Daily Profit
                    String dayKey = new SimpleDateFormat("dd-MM", Locale.getDefault()).format(orderDate);
                    dailyProfits.put(dayKey, dailyProfits.getOrDefault(dayKey, 0.0) + totalAmount);

                    //Calculate Weekly Profit
                    Calendar calendar = Calendar.getInstance();
                    calendar.setTime(orderDate);
                    int week = calendar.get(Calendar.WEEK_OF_YEAR);
                    int year = calendar.get(Calendar.YEAR);
                    String weekKey = year + "-W" + week;
                    weeklyProfits.put(weekKey, weeklyProfits.getOrDefault(weekKey, 0.0) + totalAmount);

                    //Calculate Monthly Profit
                    String monthKey = new SimpleDateFormat("MM-yyyy", Locale.getDefault()).format(orderDate);
                    monthlyProfits.put(monthKey, monthlyProfits.getOrDefault(monthKey, 0.0) + totalAmount);
                }
            } catch (ParseException e) {
                e.printStackTrace();
            }
        }
    }

    private double parseTotalAmount(String totalAmountStr) {
        if (totalAmountStr == null || totalAmountStr.isEmpty()) {
            return 0.0;
        }

        String numericValue = totalAmountStr.replace("Rs. ", "").replaceAll("[^\\d.]", "");

        try {
            return Double.parseDouble(numericValue);
        } catch (NumberFormatException e) {
            e.printStackTrace();
            return 0.0;
        }
    }


    private void displayBarChart(Map<String, Double> profitData) {

        ArrayList<BarEntry> barEntries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        ArrayList<Map.Entry<String, Double>> sortedEntries = new ArrayList<>(profitData.entrySet());

        sortedEntries.sort((entry1, entry2) -> {
            try {
                SimpleDateFormat format = new SimpleDateFormat("dd-MM", Locale.getDefault());
                Date date1 = format.parse(entry1.getKey());
                Date date2 = format.parse(entry2.getKey());
                return date1.compareTo(date2);
            } catch (ParseException e) {
                e.printStackTrace();
                return 0;
            }
        });

        int index = 0;
        for (Map.Entry<String, Double> entry : sortedEntries) {
            barEntries.add(new BarEntry(index, entry.getValue().floatValue()));
            labels.add(entry.getKey());
            index++;
        }

        BarDataSet barDataSet = new BarDataSet(barEntries, "Profit");
        barDataSet.setColors(getColor(R.color.bar_color1), getColor(R.color.bar_color2), getColor(R.color.bar_color3),
                getColor(R.color.bar_color4), getColor(R.color.bar_color5), getColor(R.color.bar_color6),
                getColor(R.color.bar_color7));

        BarData barData = new BarData(barDataSet);
        barData.setBarWidth(0.9f);

        barChart.setData(barData);
        barChart.setFitBars(true);
        barChart.getDescription().setText("Profit Report");
        barChart.animateY(2000, Easing.EaseInBounce);

        //X-axis
        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new IndexAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(labels.size());

        barChart.invalidate();
    }
}