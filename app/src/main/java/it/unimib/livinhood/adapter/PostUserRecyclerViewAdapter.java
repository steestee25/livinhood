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
import it.unimib.livinhood.model.post_user.PostUser;

public class PostUserRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int POST_VIEW_TYPE = 0;
    private static final int LOADING_VIEW_TYPE = 1;

    public interface OnItemClickListener {
        void onPostItemClick(PostUser post);
        void onFavoriteButtonPressed(int position);
    }

    private final List<PostUser> userPostList;
    private final Application application;
    private final OnItemClickListener onItemClickListener;
    private final int columns = 3;

    public PostUserRecyclerViewAdapter(List<PostUser> userPostList, Application application,
                                       OnItemClickListener onItemClickListener) {
        this.userPostList = userPostList;
        this.application = application;
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (userPostList.get(position) == null) {
            return LOADING_VIEW_TYPE;
        } else {
            return POST_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;

        if (viewType == POST_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.fragment_my_grid_item, parent, false);
            return new PostViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_loading_item, parent, false);
            return new PostRecyclerViewAdapter.LoadingPostViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof PostViewHolder) {
            ((PostViewHolder) holder).bind(userPostList.get(position));
        } else if (holder instanceof LoadingPostViewHolder) {
            ((LoadingPostViewHolder) holder).activate();
        }
    }

    @Override
    public int getItemCount() {
        if (userPostList != null) {
            return userPostList.size();
        }
        return 0;
    }

    public class PostViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView textViewAuthor;
        private final TextView textViewTitle;
        private final Chip textViewDate;
        private final ImageView imageViewPostCoverImage;

        public PostViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAuthor = itemView.findViewById(R.id.textview_author_username);
            textViewTitle = itemView.findViewById(R.id.textview_title);
            textViewDate = itemView.findViewById(R.id.chip_date);
            imageViewPostCoverImage = itemView.findViewById(R.id.imageview_user_post);
            itemView.setOnClickListener(this);
        }

        public void bind(PostUser post) {
//            textViewAuthor.setText(post.getAuthor());
//            textViewTitle.setText(post.getTitle());
//            setImageViewFavoritePost(postList.get(getAdapterPosition()).isFavorite());
            Glide.with(application)
                    .load(post.getUrlToImage())
                    .placeholder(R.drawable.ic_baseline_cloud_download_24)
                    .into(imageViewPostCoverImage);
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.imageview_favorite_post) {
                setImageViewFavoritePost(!userPostList.get(getAdapterPosition()).isFavorite());
                onItemClickListener.onFavoriteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onPostItemClick(userPostList.get(getAdapterPosition()));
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
