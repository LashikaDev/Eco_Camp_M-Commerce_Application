package lk.ecocamping.ecocamp.navigations;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.Spinner;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.adapter.ProductListAdapter;
import lk.ecocamping.ecocamp.models.Product;

public class ProductFragment extends Fragment {

    private static final String ARG_CATEGORY = "category";

    private ProductListAdapter productListAdapter;
    private Spinner categorySpinner;
    private Spinner sortingSpinner;
    private String currentSearchQuery = "";
    private FirebaseFirestore firestore;
    private List<Product> originalProductList;

    public static ProductFragment newInstance(String category) {
        ProductFragment fragment = new ProductFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CATEGORY, category);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return  inflater.inflate(R.layout.fragment_product, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        //Initialize Firestore
        firestore = FirebaseFirestore.getInstance();
        originalProductList = new ArrayList<>();

        //Initialize RecyclerView
        RecyclerView productAllRecyclerView = view.findViewById(R.id.productAllRecyclerView);
        productAllRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.VERTICAL, false));

        //Set Adapter
        productListAdapter = new ProductListAdapter(originalProductList);
        productAllRecyclerView.setAdapter(productListAdapter);

        //Firestore Products Lists
        getFirestoreProducts();

        //Initialize Search Bar
        EditText searchBar = view.findViewById(R.id.productAllTextView2);
        searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence sequence, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence sequence, int start, int before, int count) {
                productListAdapter.searchedProduct(sequence.toString());
                currentSearchQuery = sequence.toString();
                categorySpinner.setSelection(0);
            }

            @Override
            public void afterTextChanged(Editable sequence) {

            }
        });

        //Initialize Spinners
        categorySpinner = view.findViewById(R.id.productAllSpinner1);
        sortingSpinner  = view.findViewById(R.id.productAllSpinner2);
        setupCategorySpinner();
        setupSortingSpinner();

        //Setup Sorting Listener
        sortingSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedSorting = parent.getItemAtPosition(position).toString();
                productListAdapter.sortProducts(selectedSorting);

                if (selectedSorting.equals("Default Sorting")) {
                    categorySpinner.setSelection(0);
                    searchBar.setText("");
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {

            }
        });

        //Setup Category Listener
        categorySpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = parent.getItemAtPosition(position).toString();
                productListAdapter.filterByCategory(selectedCategory, currentSearchQuery);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        //Back Button
        ImageButton productBackButton = view.findViewById(R.id.productAllButton1);
        productBackButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                getParentFragmentManager().beginTransaction()
                        .replace(R.id.frame_layout_1, new HomeFragment())
                        .setReorderingAllowed(true)
                        .addToBackStack(null)
                        .commit();
            }
        });

        //Category Argument
        if (getArguments() != null) {
            String category = getArguments().getString(ARG_CATEGORY);
            Log.d("ProductFragment", "Received category: " + category); // Log the category
            if (category != null) {
                // Set the spinner to the passed category
                int categoryPosition = getCategoryPosition(category);
                if (categoryPosition != -1) {
                    categorySpinner.setSelection(categoryPosition);
                }
            }
        }

        //Check Arguments
        if (getArguments() != null) {
            String category = getArguments().getString(ARG_CATEGORY);
            if (category != null) {
                int categoryPosition = getCategoryPosition(category);
                if (categoryPosition != -1) {
                    categorySpinner.setSelection(categoryPosition);
                }
            }
        }

    }

    //Get Position of Category
    private int getCategoryPosition(String category) {
        String[] categories = {"All", "Shelter", "Apparel", "Furniture", "Backpack", "Drinkware", "Kitchen", "Lighting", "Other"};
        for (int i = 0; i < categories.length; i++) {
            if (categories[i].equals(category)) {
                return i;
            }
        }
        return -1;
    }

    //Search Firestore Products
    private void getFirestoreProducts() {
        firestore.collection("product")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<Product> newProductList = new ArrayList<>();
                    for (QueryDocumentSnapshot document : queryDocumentSnapshots) {
                        Product product = document.toObject(Product.class);
                        String productId = document.getId();
                        newProductList.add(product);

                        firestore.collection("product").document(productId)
                                .collection("review")
                                .get()
                                .addOnSuccessListener(reviewSnapshots -> {
                                    float totalRating = 0;
                                    int reviewCount = reviewSnapshots.size();

                                    for (QueryDocumentSnapshot reviewDoc : reviewSnapshots) {
                                        if (reviewDoc.contains("reviewCount")) {
                                            String reviewCountStr = reviewDoc.getString("reviewCount");
                                            try {
                                                if (reviewCountStr != null && !reviewCountStr.isEmpty()) {
                                                    totalRating += Float.parseFloat(reviewCountStr);
                                                }
                                            } catch (NumberFormatException e) {
                                                Log.e("EcoCamp", "Error parsing reviewCount");
                                            }
                                        }
                                    }

                                    //Calculate Average Rating
                                    float avgRating = reviewCount > 0 ? totalRating / reviewCount : 0;

                                    //Convert to String for Store Product Object
                                    product.setProductRating(String.valueOf(avgRating));

                                    //Notify Adapter of Change
                                    int position = newProductList.indexOf(product);
                                    if (position >= 0) {
                                        productListAdapter.notifyItemChanged(position);
                                    }
                                })
                                .addOnFailureListener(e -> Log.e("EcoCamp", "Error loading reviews", e));
                    }
                    originalProductList = newProductList;
                    productListAdapter.updateProducts(originalProductList);

                    if (getArguments() != null) {
                        String category = getArguments().getString(ARG_CATEGORY);
                        if (category != null) {
                            productListAdapter.filterByCategory(category, currentSearchQuery);
                        }
                    }
                })
                .addOnFailureListener(e -> Log.i("EcoCamp","Error loading products"));
    }

    //Setup Spinners
    private void setupCategorySpinner(){

        String[] category = {"All","Shelter", "Apparel","Furniture","Backpack","Drinkware","Kitchen","Lighting","Other"};

        ArrayAdapter<String> categoryArrayAdapter = new ArrayAdapter<> (requireContext(), R.layout.custom_spinner_item, category);
        categoryArrayAdapter.setDropDownViewResource(R.layout.custom_spinner_menu);
        categorySpinner.setAdapter(categoryArrayAdapter);

    }

    private void setupSortingSpinner(){

        String[] sorting = {"Default Sorting","Price Low to High","Price High to Low"};

        ArrayAdapter<String> sortingArrayAdapter = new ArrayAdapter<> (requireContext(), R.layout.custom_spinner_item, sorting);
        sortingArrayAdapter.setDropDownViewResource(R.layout.custom_spinner_menu);
        sortingSpinner.setAdapter(sortingArrayAdapter);

    }
}

