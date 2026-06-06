package lk.ecocamping.ecocamp;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.ConnectivityManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.google.android.material.bottomappbar.BottomAppBar;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.MaterialShapeDrawable;
import com.google.android.material.shape.ShapeAppearanceModel;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import lk.ecocamping.ecocamp.adapter.NetworkChangeReceiver;
import lk.ecocamping.ecocamp.adapter.NotificationService;
import lk.ecocamping.ecocamp.adapter.ShakeSensorManager;
import lk.ecocamping.ecocamp.models.ProfileDatabaseHelper;
import lk.ecocamping.ecocamp.navigations.BranchFragment;
import lk.ecocamping.ecocamp.navigations.CampsiteFragment;
import lk.ecocamping.ecocamp.navigations.CartFragment;
import lk.ecocamping.ecocamp.navigations.ContactFragment;
import lk.ecocamping.ecocamp.navigations.HomeFragment;
import lk.ecocamping.ecocamp.navigations.ProductFragment;
import lk.ecocamping.ecocamp.navigations.ProfileFragment;
import lk.ecocamping.ecocamp.navigations.SignOutFragment;

public class MainActivity extends AppCompatActivity {

    private FirebaseAuth mAuth;
    private ImageView headerImageView;
    private NetworkChangeReceiver networkChangeReceiver;
    private static final int PERMISSION_REQUEST_CODE = 100;
    private ShakeSensorManager shakeSensorManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LOCKED);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.navigation_drawer_layout), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, 0, systemBars.right, systemBars.bottom);
            return insets;
        });

        //Request Permissions
        checkPermissions();

        //Register BroadcastReceiver
        networkChangeReceiver = new NetworkChangeReceiver();
        IntentFilter intentFilter = new IntentFilter(ConnectivityManager.CONNECTIVITY_ACTION);
        registerReceiver(networkChangeReceiver, intentFilter);

        //Shake Sensor
        shakeSensorManager = new ShakeSensorManager(this);
        shakeSensorManager.setOnShakeListener(this::finishAffinity);

        //Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
        FirebaseUser currentUser = mAuth.getCurrentUser();

        //Initialize Components
        DrawerLayout drawerLayout = findViewById(R.id.navigation_drawer_layout);
        NavigationView navigationView = findViewById(R.id.left_navigation);
        View headerView = navigationView.getHeaderView(0);

        TextView headerTextView1 = headerView.findViewById(R.id.headerTextView1);
        TextView headerTextView2 = headerView.findViewById(R.id.headerTextView2);
        headerImageView = headerView.findViewById(R.id.headerImageView);

        if (currentUser != null) {

            String userId = currentUser.getUid();
            ProfileDatabaseHelper dbHelper = new ProfileDatabaseHelper(this);
            String profilePicturePath = "";
            String profileFirstName = "";
            String profileLastName = "";


            Cursor cursor = dbHelper.getProfileById(userId);
            if (cursor != null && cursor.moveToFirst()) {
                profilePicturePath = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_IMAGE_PATH));
                profileFirstName = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_FIRST_NAME));
                profileLastName = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_LAST_NAME));
                cursor.close();
            }

            String displayName = currentUser.getDisplayName();
            String profileName = profileFirstName + " " + profileLastName;
            String email = currentUser.getEmail();

            if (displayName != null && !displayName.isEmpty()) {
                headerTextView1.setText(displayName);
            } else {
                headerTextView1.setText(profileName);
            }

            if (email != null && !email.isEmpty()) {
                headerTextView2.setText(email);
            } else {
                headerTextView2.setText("");
            }

            //Load the Profile Picture
            if (profilePicturePath != null && !profilePicturePath.isEmpty()) {
                File imageFile = new File(profilePicturePath);
                if (imageFile.exists()) {
                    Glide.with(this)
                            .load(imageFile)
                            .circleCrop()
                            .skipMemoryCache(true)
                            .diskCacheStrategy(DiskCacheStrategy.NONE)
                            .into(headerImageView);
                } else {
                    headerImageView.setImageResource(R.drawable.bg_image_9);
                }
            } else {
                headerImageView.setImageResource(R.drawable.bg_image_9);
            }

        } else {
            headerTextView1.setText("");
            headerTextView2.setText("");
            headerImageView.setImageResource(R.drawable.bg_image_9);
        }

        //Left Side Navigation Drawer
        navigationView.setNavigationItemSelectedListener(new NavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                item.setChecked(true);
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();

                if (item.getItemId() == R.id.menu_item_1) {
                    fragmentTransaction.replace(R.id.frame_layout_1, new ProfileFragment())
                            .setReorderingAllowed(true)
                            .commit();
                } else if (item.getItemId() == R.id.menu_item_4) {
                    fragmentTransaction.replace(R.id.frame_layout_1, new BranchFragment())
                            .setReorderingAllowed(true)
                            .commit();
                } else if (item.getItemId() == R.id.menu_item_5) {
                    fragmentTransaction.replace(R.id.frame_layout_1, new ContactFragment())
                            .setReorderingAllowed(true)
                            .commit();
                } else if (item.getItemId() == R.id.menu_item_8) {
                    fragmentTransaction.replace(R.id.frame_layout_1, new SignOutFragment())
                            .setReorderingAllowed(true)
                            .commit();
                } else {
                    return false;
                }

                drawerLayout.closeDrawer(GravityCompat.START);
                drawerLayout.addDrawerListener(new DrawerLayout.SimpleDrawerListener() {
                    @Override
                    public void onDrawerClosed(View drawerView) {
                        item.setChecked(false);
                        drawerLayout.removeDrawerListener(this);
                    }
                });
                return true;
            }
        });

        //Bottom App Bar
        BottomAppBar bottomAppBar = findViewById(R.id.homeBottomAppBar);
        ShapeAppearanceModel shapeAppearanceModel = ShapeAppearanceModel.builder()
                .setTopLeftCorner(CornerFamily.ROUNDED, 40f)
                .setTopRightCorner(CornerFamily.ROUNDED, 40f)
                .build();
        MaterialShapeDrawable shapeDrawable = new MaterialShapeDrawable(shapeAppearanceModel);
        bottomAppBar.setBackground(shapeDrawable);

        //Back Button Process
        backPressed();

        //Main Fragment
        FragmentManager fragmentManager = getSupportFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.frame_layout_1, HomeFragment.class, null)
                .setReorderingAllowed(true)
                .commit();

        //Main Menu Button
        Button button = findViewById(R.id.homeButtonAppBar);
        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_1, HomeFragment.class, null)
                        .setReorderingAllowed(true)
                        .commit();
            }
        });

        //Sub Menu Button
        ImageButton button1 = findViewById(R.id.rentButtonAppBar);
        button1.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_1, ProductFragment.class, null)
                        .setReorderingAllowed(true)
                        .commit();
            }
        });

        ImageButton button2 = findViewById(R.id.favButtonAppBar);
        button2.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_1, CartFragment.class, null)
                        .setReorderingAllowed(true)
                        .commit();
            }
        });

        Button button3 = findViewById(R.id.campsiteButtonAppBar);
        button3.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_1, CampsiteFragment.class, null)
                        .setReorderingAllowed(true)
                        .commit();
            }
        });

        ImageButton button4 = findViewById(R.id.accountButtonAppBar);
        button4.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_1, ProfileFragment.class, null)
                        .setReorderingAllowed(true)
                        .commit();
            }
        });
    }

    //Pass Drawer Layout
    public void openNavigationDrawer() {
        DrawerLayout drawerLayout = findViewById(R.id.navigation_drawer_layout);
        if (drawerLayout != null) {
            drawerLayout.openDrawer(GravityCompat.START);
        }
    }

    //Update Profile Picture
    private void updateProfileImage() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userId = currentUser.getUid();
            ProfileDatabaseHelper dbHelper = new ProfileDatabaseHelper(this);
            Cursor cursor = dbHelper.getProfileById(userId);
            if (cursor != null && cursor.moveToFirst()) {
                String newProfilePicturePath = cursor.getString(cursor.getColumnIndexOrThrow(ProfileDatabaseHelper.COLUMN_IMAGE_PATH));
                cursor.close();

                if (newProfilePicturePath != null && !newProfilePicturePath.isEmpty()) {
                    File newImageFile = new File(newProfilePicturePath);
                    if (newImageFile.exists()) {
                        Glide.with(this)
                                .load(newImageFile)
                                .circleCrop()
                                .skipMemoryCache(true)
                                .diskCacheStrategy(DiskCacheStrategy.NONE)
                                .into(headerImageView);
                    }
                }
            }
        }
    }

    private void handleIntent() {
        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("openFragment")) {
            String fragmentName = intent.getStringExtra("openFragment");
            if ("cart".equals(fragmentName)) {
                //Open Cart Fragment
                FragmentManager fragmentManager = getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.replace(R.id.frame_layout_1, new CartFragment())
                        .setReorderingAllowed(true)
                        .commit();

                intent.removeExtra("openFragment");
                setIntent(intent);
            }
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            String userEmail = currentUser.getEmail();
            Log.i("EcoCamp", "User is Already Sign In!");

            if (userEmail != null) {
                if (userEmail.equals("admin123@gmail.com")) {
                    Intent intent = new Intent(MainActivity.this, AdminHomeActivity.class);
                    startActivity(intent);
                    finish();
                } else {
                    Log.i("EcoCamp", "User is Already Sign In!");
                }
            }

        } else {
            Intent intent = new Intent(MainActivity.this, SignInActivity.class);
            startActivity(intent);
        }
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

    //Check Permission
    private void checkPermissions() {
        String[] permissions = {
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.CALL_PHONE
        };

        if (hasPermissions(permissions)) {
            Log.i("Permission", "All permissions already granted!");
            return;
        }

        List<String> deniedPermissions = new ArrayList<>();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                deniedPermissions.add(permission);
            }
        }

        if (!deniedPermissions.isEmpty()) {
            boolean showRationale = false;
            for (String permission : deniedPermissions) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(this, permission)) {
                    showRationale = true;
                    break;
                }
            }

            if (showRationale) {
                new AlertDialog.Builder(this)
                        .setTitle("Permission Required")
                        .setMessage("This app requires location and call permissions to function properly. Please grant them.")
                        .setPositiveButton("OK", (dialog, which) -> ActivityCompat.requestPermissions(
                                MainActivity.this,
                                deniedPermissions.toArray(new String[0]),
                                PERMISSION_REQUEST_CODE))
                        .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                        .show();
            } else {
                ActivityCompat.requestPermissions(this, deniedPermissions.toArray(new String[0]), PERMISSION_REQUEST_CODE);
            }
        }
    }

    private boolean hasPermissions(String[] permissions) {
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission) != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            boolean someDeniedPermanently = false;

            for (int i = 0; i < permissions.length; i++) {
                if (grantResults[i] != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    if (!ActivityCompat.shouldShowRequestPermissionRationale(this, permissions[i])) {
                        someDeniedPermanently = true;
                    }
                }
            }

            if (allGranted) {
                Log.i("Permission", "All permissions granted!");
            } else if (someDeniedPermanently) {
                new AlertDialog.Builder(this)
                        .setTitle("Permission Required")
                        .setMessage("Some permissions are permanently denied. Please allow them in Settings.")
                        .setPositiveButton("Open Settings", (dialog, which) -> {
                            Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                            Uri uri = Uri.fromParts("package", getPackageName(), null);
                            intent.setData(uri);
                            startActivity(intent);
                        })
                        .setNegativeButton("Cancel", (dialog, which) -> dialog.dismiss())
                        .show();
            } else {
                Log.i("Permission", "Some permissions denied!");
            }
        }
    }

    //Custom Alert
    private void showAppCloseAlert(String alertTitle, String alertDescription) {

        LayoutInflater layoutInflater = LayoutInflater.from(MainActivity.this);
        View alertView = layoutInflater.inflate(R.layout.custom_alert_1, null, false);

        TextView alertTextView1 = alertView.findViewById(R.id.alertTitleTextView1);
        alertTextView1.setText(alertTitle);

        TextView alertTextView2 = alertView.findViewById(R.id.alertDescriptionTextView1);
        alertTextView2.setText(alertDescription);

        AlertDialog alertDialog = new AlertDialog.Builder(MainActivity.this)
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

    @Override
    protected void onResume() {
        super.onResume();
        handleIntent();
        shakeSensorManager.start();
        updateProfileImage();
    }

    @Override
    protected void onPause() {
        super.onPause();
        shakeSensorManager.stop();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        unregisterReceiver(networkChangeReceiver);
    }

}