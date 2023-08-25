package it.unimib.livinhood.adapter;

import android.app.Application;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;

import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;

public class PointOfInterestRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int POINTOFINTEREST_VIEW_TYPE = 0;
    private static final int LOADING_VIEW_TYPE = 1;

    public interface OnItemClickListener {
        void onPointOfInterestItemClick(PointOfInterest pointOfInterest);
        void onFavoriteButtonPressed(int position);
    }

    private final List<PointOfInterest> pointOfInterestList;
    private final Application application;
    private final OnItemClickListener onItemClickListener;
    private final int columns = 3;

    public PointOfInterestRecyclerViewAdapter(List<PointOfInterest> pointOfInterestList, Application application,
                                              OnItemClickListener onItemClickListener) {
        this.pointOfInterestList = pointOfInterestList;
        this.application = application;
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (pointOfInterestList.get(position) == null) {
            return LOADING_VIEW_TYPE;
        } else {
            return POINTOFINTEREST_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;

        if (viewType == POINTOFINTEREST_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.fragment_my_grid_item_point_of_interest, parent, false);
            return new PointOfInterestViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_loading_item, parent, false);
            return new PostRecyclerViewAdapter.LoadingPostViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PointOfInterestViewHolder) {
            ((PointOfInterestViewHolder) holder).bind(pointOfInterestList.get(position));
        } else if (holder instanceof LoadingPointOfInterestViewHolder) {
            ((LoadingPointOfInterestViewHolder) holder).activate();
        }
    }

    @Override
    public int getItemCount() {
        if (pointOfInterestList != null) {
            return pointOfInterestList.size();
        }
        return 0;
    }

    public class PointOfInterestViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView textViewAuthor;
        private final TextView textViewTitle;
        private final Chip textViewDate;
        private final ImageView imageViewPointOfInterestCoverImage;

        public PointOfInterestViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAuthor = itemView.findViewById(R.id.textview_author_username);
            textViewTitle = itemView.findViewById(R.id.textview_point_of_interest);
            textViewDate = itemView.findViewById(R.id.chip_date);
            imageViewPointOfInterestCoverImage = itemView.findViewById(R.id.imageview_point_of_interest);
            itemView.setOnClickListener(this);
        }

        public void bind(PointOfInterest pointOfInterest) {
//            textViewAuthor.setText(post.getAuthor());
            textViewTitle.setText(pointOfInterest.getName());
//            setImageViewFavoritePost(postList.get(getAdapterPosition()).isFavorite());
            Glide.with(application)
                    .load(pointOfInterest.getUrlToImage())
                    .placeholder(R.drawable.ic_baseline_cloud_download_24)
                    .into(imageViewPointOfInterestCoverImage);
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.imageview_favorite_post) {
                setImageViewFavoritePost(!pointOfInterestList.get(getAdapterPosition()).isFavorite());
                onItemClickListener.onFavoriteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onPointOfInterestItemClick(pointOfInterestList.get(getAdapterPosition()));
            }
        }

        private void setImageViewFavoritePost(boolean isFavorite) {
            if (isFavorite) {
                /*imageViewFavoritePost.setImageDrawable(
                        AppCompatResources.getDrawable(application,
                                R.drawable.ic_baseline_favorite_24));*/
            } else {
                /*imageViewFavoritePost.setImageDrawable(
                        AppCompatResources.getDrawable(application,
                                R.drawable.ic_baseline_favorite_border_24));*/
            }
        }
    }

    public static class LoadingPointOfInterestViewHolder extends RecyclerView.ViewHolder {
        private final ProgressBar progressBar;

        LoadingPointOfInterestViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressbar_loading_news);
        }

        public void activate() {
            progressBar.setIndeterminate(true);
        }
    }
}
