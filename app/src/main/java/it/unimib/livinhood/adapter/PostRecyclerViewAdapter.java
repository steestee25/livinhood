package it.unimib.livinhood.adapter;

import android.app.Application;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.material.chip.Chip;

import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.ui.main.DiscoverFragment;

/**
 * Custom adapter that extends RecyclerView.Adapter to show an ArrayList of Post
 * with a RecyclerView.
 */
public class PostRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int POST_VIEW_TYPE = 0;
    private static final int LOADING_VIEW_TYPE = 1;

    /**
     * Interface to associate a click listener with
     * a RecyclerView item.
     */
    public interface OnItemClickListener {
        void onPostItemClick(Post post);
        void onFavoriteButtonPressed(int position);
    }

    private final List<Post> postList;
    private final Application application;
    private final OnItemClickListener onItemClickListener;

    public PostRecyclerViewAdapter(List<Post> postList, Application application,
                                   OnItemClickListener onItemClickListener) {
        this.postList = postList;
        this.application = application;
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (postList.get(position) == null) {
            return LOADING_VIEW_TYPE;
        } else {
            return POST_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create a new view, which defines the UI of the list item
        View view = null;

        if (viewType == POST_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_list_item, parent, false);
            return new PostViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_loading_item, parent, false);
            return new LoadingPostViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PostViewHolder) {
            ((PostViewHolder) holder).bind(postList.get(position));
        } else if (holder instanceof LoadingPostViewHolder) {
            ((LoadingPostViewHolder) holder).activate();
        }
    }

    @Override
    public int getItemCount() {
        if (postList != null) {
            return postList.size();
        }
        return 0;
    }

    /**
     * Custom ViewHolder to bind data to the RecyclerView items.
     */
    public class PostViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        private final TextView textViewAuthorUsername;
        private final TextView textViewTitle;
        private final Chip textViewDate;
        private final ImageView imageViewPostCoverImage;
        private final ImageView imageViewFavoritePost;

        private final String TAG = PostViewHolder.class.getSimpleName();

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAuthorUsername = itemView.findViewById(R.id.textview_author_username);
            textViewTitle = itemView.findViewById(R.id.textview_title);
            textViewDate = itemView.findViewById(R.id.chip_date);
            imageViewPostCoverImage = itemView.findViewById(R.id.imageview_post_cover_image);
            imageViewFavoritePost = itemView.findViewById(R.id.imageview_favorite_post);
            itemView.setOnClickListener(this);
            //imageViewFavoritePost.setOnClickListener(this);
        }

        public void bind(Post post) {
            textViewAuthorUsername.setText(post.getAuthorUsername());
            textViewTitle.setText(post.getTitle());
            textViewDate.setText(post.getDate());
            setImageViewFavoritePost(postList.get(getAdapterPosition()).isFavorite());
            Glide.with(application)
                    .load(post.getUrlToImage())
                    .placeholder(R.drawable.ic_baseline_cloud_download_24)
                    .into(imageViewPostCoverImage);
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.imageview_favorite_post) {
                setImageViewFavoritePost(!postList.get(getAdapterPosition()).isFavorite());
                onItemClickListener.onFavoriteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onPostItemClick(postList.get(getAdapterPosition()));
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

    public static class LoadingPostViewHolder extends RecyclerView.ViewHolder {
        private final ProgressBar progressBar;

        LoadingPostViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressbar_loading_news);
        }

        public void activate() {
            progressBar.setIndeterminate(true);
        }
    }
}
