package lk.ecocamping.ecocamp.navigations;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.ecocamping.ecocamp.MainActivity;
import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.adapter.ProductViewAdapter;
import lk.ecocamping.ecocamp.models.Product;

public class HomeFragment extends Fragment {

    private FirebaseAuth mAuth;
    private FirebaseFirestore firestore;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        //Initialize Firebase
        mAuth = FirebaseAuth.getInstance();
        firestore = FirebaseFirestore.getInstance();

        //Initialize Category Button
        Button category1 = view.findViewById(R.id.categoryButton1);
        Button category2 = view.findViewById(R.id.categoryButton2);
        Button category3 = view.findViewById(R.id.categoryButton3);
        Button category4 = view.findViewById(R.id.categoryButton4);
        Button category5 = view.findViewById(R.id.categoryButton5);
        Button category6 = view.findViewById(R.id.categoryButton6);
        Button category7 = view.findViewById(R.id.categoryButton7);
        Button category8 = view.findViewById(R.id.categoryButton8);

        //Set Click Listeners
        category1.setOnClickListener(v -> navigateToProductFragment("Shelter"));
        category2.setOnClickListener(v -> navigateToProductFragment("Apparel"));
        category3.setOnClickListener(v -> navigateToProductFragment("Backpack"));
        category4.setOnClickListener(v -> navigateToProductFragment("Drinkware"));
        category5.setOnClickListener(v -> navigateToProductFragment("Kitchen"));
        category6.setOnClickListener(v -> navigateToProductFragment("Furniture"));
        category7.setOnClickListener(v -> navigateToProductFragment("Lighting"));
        category8.setOnClickListener(v -> navigateToProductFragment("Other"));

        //Initialize Components
        ImageButton homeLeftMenu = view.findViewById(R.id.homeButton1);
        homeLeftMenu.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (getActivity() instanceof MainActivity) {
                    ((MainActivity) getActivity()).openNavigationDrawer();
                }
            }
        });

        ImageButton homeCartButton = view.findViewById(R.id.homeButton2);
        homeCartButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
                FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
                fragmentTransaction.add(R.id.frame_layout_1, CartFragment.class,null)
                        .setReorderingAllowed(true)
                        .commit();
            }
        });

        //Set Login User Name
        getUserFirstName();

        //Set Search Bar
        EditText searchInput = view.findViewById(R.id.searchText);
        searchInput.setOnClickListener( v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.frame_layout_1,ProductFragment.class,null)
                    .setReorderingAllowed(true)
                    .commit();
        });

        //Set See All Button
        TextView sellButton1 = view.findViewById(R.id.textView4);
        sellButton1.setOnClickListener( v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.frame_layout_1,ProductFragment.class,null)
                    .setReorderingAllowed(true)
                    .commit();
        });

        TextView sellButton2 = view.findViewById(R.id.itemtextView2);
        sellButton2.setOnClickListener( v -> {
            FragmentManager fragmentManager = getActivity().getSupportFragmentManager();
            FragmentTransaction fragmentTransaction = fragmentManager.beginTransaction();
            fragmentTransaction.add(R.id.frame_layout_1,ProductFragment.class,null)
                    .setReorderingAllowed(true)
                    .commit();
        });

        //Initialize RecyclerView
        RecyclerView rentItemRecyclerView = view.findViewById(R.id.latestRentItemRecyclerView);
        rentItemRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        //Set Adapter
        List<Product> productList = new ArrayList<>();
        ProductViewAdapter productViewAdapter = new ProductViewAdapter(productList);
        rentItemRecyclerView.setAdapter(productViewAdapter);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore
                .collection("product")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        productList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Product product = document.toObject(Product.class);
                            productList.add(product);
                        }
                        productViewAdapter.notifyDataSetChanged();
                    }
                });

        return view;
    }

    //Get User First Name
    private void getUserFirstName() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            String userId = user.getUid();

            DocumentReference userRef = firestore.collection("user").document(userId);
            userRef.get().addOnSuccessListener(documentSnapshot -> {
                if (documentSnapshot.exists()) {
                    String firstName = documentSnapshot.getString("firstName");
                    if (firstName != null) {
                        TextView loginUserFirstName = getView().findViewById(R.id.homeTextView1);
                        loginUserFirstName.setText(String.format("Hello..! "+firstName+","));
                    }
                }
            }).addOnFailureListener(e -> {});
        }
    }

    //Navigate Product Fragment
    private void navigateToProductFragment(String category) {
        ProductFragment productFragment = ProductFragment.newInstance(category);

        getParentFragmentManager().beginTransaction()
                .replace(R.id.frame_layout_1, productFragment)
                .setReorderingAllowed(true)
                .addToBackStack(null)
                .commit();
    }
}