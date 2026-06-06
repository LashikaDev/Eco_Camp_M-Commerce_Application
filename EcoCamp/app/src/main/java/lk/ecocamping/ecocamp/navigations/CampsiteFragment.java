package lk.ecocamping.ecocamp.navigations;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.adapter.CampsiteViewAdapter;
import lk.ecocamping.ecocamp.models.Campsite;

public class CampsiteFragment extends Fragment {

    private List<Campsite> filteredCampsiteList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_campsite, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        RecyclerView recyclerView = view.findViewById(R.id.campsiteRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        List<Campsite> campsiteList = new ArrayList<>();
        filteredCampsiteList = new ArrayList<>();
        CampsiteViewAdapter adapter = new CampsiteViewAdapter(requireContext(), campsiteList);

        recyclerView.setAdapter(adapter);

        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        firestore
                .collection("campsite")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        campsiteList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            Campsite campsite = document.toObject(Campsite.class);
                            campsiteList.add(campsite);
                        }
                        adapter.notifyDataSetChanged();
                    }
                });


        //Search Bar
        EditText searchView = view.findViewById(R.id.campsiteSearchView);
        searchView.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            }

            @Override
            public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
                String query = charSequence.toString().toLowerCase();
                filteredCampsiteList.clear();

                if (query.isEmpty()) {
                    filteredCampsiteList.addAll(campsiteList);
                } else {
                    for (Campsite campsite : campsiteList) {
                        if (campsite.getCampsiteName().toLowerCase().contains(query.toLowerCase()) ||
                                campsite.getCampsiteDescription().toLowerCase().contains(query.toLowerCase())) {
                            filteredCampsiteList.add(campsite);
                        }
                    }
                }
                adapter.filterList(filteredCampsiteList);
            }

            @Override
            public void afterTextChanged(Editable editable) {

            }
        });
    }
}