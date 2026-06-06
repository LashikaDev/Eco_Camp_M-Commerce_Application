package lk.ecocamping.ecocamp.navigations;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.Toast;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.BitmapDescriptorFactory;
import com.google.android.gms.maps.model.CameraPosition;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.MarkerOptions;

import lk.ecocamping.ecocamp.R;

public class BranchFragment extends Fragment {

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_branches, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //Branches Location Map
        SupportMapFragment supportMapFragment = new SupportMapFragment();

        FragmentManager fragmentManager = getChildFragmentManager();
        FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
        fragmentTransaction.add(R.id.branchesMapView,supportMapFragment);
        fragmentTransaction.commit();

        supportMapFragment.getMapAsync(new OnMapReadyCallback() {
            @Override
            public void onMapReady(@NonNull GoogleMap googleMap) {

                LatLng[] locations = {
                        new LatLng(7.268118745110677, 80.59869362733092),
                        new LatLng(7.458265466382739, 80.61758532792406),
                        new LatLng(6.926264435247039, 79.85015827445274),
                        new LatLng(7.856220798043316, 80.65242149868406),
                };

                String[] titles = {
                        "Kandy eco Hub","Matale eco Hub","Colombo eco Hub","Dambulla eco Hub"
                };

                googleMap.animateCamera(
                        CameraUpdateFactory.newCameraPosition(
                                new CameraPosition.Builder()
                                        .target(locations[0])
                                        .zoom(8)
                                        .build()
                        )
                );

                Bitmap markerIcon = BitmapFactory.decodeResource(getResources(), R.drawable.branch_img_5);

                for (int i = 0; i < locations.length; i++) {
                    googleMap.addMarker(new MarkerOptions()
                                .position(locations[i])
                                .title(titles[i])
                                .icon(BitmapDescriptorFactory.fromBitmap(markerIcon)));
                }
            }
        });

        //Contact Process
        setupContactButtons(view);

        //Direction Process
        setupDirectionButtons(view);

        //Back Button Listener
        ImageButton branchBackButton = view.findViewById(R.id.branchesButton1);
        branchBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.frame_layout_1, new HomeFragment())
                        .setReorderingAllowed(true)
                        .addToBackStack(null)
                        .commit();
            }
        });
    }

    //Setup Contact Process
    private void setupContactButtons(View view) {

        int[] buttonIds = {
                R.id.branchContactButton1,
                R.id.branchContactButton2,
                R.id.branchContactButton3,
                R.id.branchContactButton4
        };

        String[] phoneNumbers = {
                "tel:0812222301",
                "tel:0261144301",
                "tel:0112222301",
                "tel:0372222301"
        };

        for (int i = 0; i < buttonIds.length; i++) {
            final int index = i;
            Button contactButton = view.findViewById(buttonIds[i]);
            contactButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    Intent intent = new Intent(Intent.ACTION_DIAL);
                    Uri uri = Uri.parse(phoneNumbers[index]);
                    intent.setData(uri);
                    startActivity(intent);
                }
            });
        }
    }

    //Setup Direction Process
    private void setupDirectionButtons(View view) {

        int[] buttonIds = {
                R.id.branchDirectionButton1,
                R.id.branchDirectionButton2,
                R.id.branchDirectionButton3,
                R.id.branchDirectionButton4,
        };

        double[][] locations = {
                {7.268118745110677, 80.59869362733092},
                {7.458265466382739, 80.61758532792406},
                {6.926264435247039, 79.85015827445274},
                {7.856220798043316, 80.65242149868406}
        };

        for (int i = 0; i < buttonIds.length; i++) {
            final int index = i;
            Button directionButton = view.findViewById(buttonIds[i]);
            directionButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    navigateToLocation(locations[index][0], locations[index][1]);
                }
            });
        }
    }

    private void navigateToLocation(double lat, double lng) {
        Uri gmmIntentUri = Uri.parse("google.navigation:q=" + lat + "," + lng);
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");

        try {
            startActivity(mapIntent);
        } catch (ActivityNotFoundException e) {
            String url = "https://www.google.com/maps/dir/?api=1&destination=" + lat + "," + lng;
            Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            startActivity(browserIntent);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}