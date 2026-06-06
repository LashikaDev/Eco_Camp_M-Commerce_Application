package lk.ecocamping.ecocamp.adapter;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;

import java.util.List;

import lk.ecocamping.ecocamp.CampDetailsActivity;
import lk.ecocamping.ecocamp.R;
import lk.ecocamping.ecocamp.models.Campsite;

public class CampsiteViewAdapter extends RecyclerView.Adapter<CampsiteViewAdapter.CampsiteViewHolder> {

    private Context context;
    private List<Campsite> campsiteList;

    public CampsiteViewAdapter(Context context, List<Campsite> campsiteList) {
        this.campsiteList = campsiteList;
        this.context = context;
    }

    public static class CampsiteViewHolder extends RecyclerView.ViewHolder {

        Button campsiteContactButton, campsiteViewButton;
        TextView campsiteName, campsiteDescription;
        ImageView campsiteImage;
        RatingBar campsiteRating;

        public CampsiteViewHolder(@NonNull View itemView) {
            super(itemView);
            campsiteName = itemView.findViewById(R.id.campsiteNameText1);
            campsiteDescription = itemView.findViewById(R.id.campsiteDetailsText1);
            campsiteImage = itemView.findViewById(R.id.campsiteImageView);
            campsiteRating = itemView.findViewById(R.id.campsiteRatingBar);
            campsiteViewButton = itemView.findViewById(R.id.campsiteViewButton);
            campsiteContactButton = itemView.findViewById(R.id.campsiteContactButton);
        }
    }

    @NonNull
    @Override
    public CampsiteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_campsite, parent, false);
        return new CampsiteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CampsiteViewHolder holder, int position) {
        Campsite campsite = campsiteList.get(position);
        holder.campsiteName.setText(campsite.getCampsiteName());
        holder.campsiteDescription.setText(campsite.getCampsiteDescription());
        holder.campsiteRating.setRating(Float.parseFloat(campsite.getCampsiteReview()));

        Glide.with(holder.itemView.getContext())
                .load("https://firebasestorage.googleapis.com/v0/b/ecocamp-9d963.firebasestorage.app/o/"+campsite.getCampsiteImageUrl()+"?alt=media")
                .placeholder(R.drawable.image_icon_camp)
                .into(holder.campsiteImage);

        holder.campsiteContactButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                Uri uri = Uri.parse("tel:" + campsite.getCampsiteContact());
                intent.setData(uri);
                context.startActivity(intent);
            }
        });

        holder.campsiteViewButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent campsiteIntent = new Intent(context, CampDetailsActivity.class);
                campsiteIntent.putExtra("campsiteUrl",campsite.getCampsiteWebUrl());
                context.startActivity(campsiteIntent);
            }
        });

    }

    //Search Filter
    public void filterList(List<Campsite> filteredList) {
        campsiteList = filteredList;
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return campsiteList.size();
    }
}
