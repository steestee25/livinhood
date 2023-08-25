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
import it.unimib.livinhood.model.report_user.ReportUser;

public class ReportUserRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int REPORT_VIEW_TYPE = 0;
    private static final int LOADING_VIEW_TYPE = 1;

    public interface OnItemClickListener {
        void onReportUserItemClick(ReportUser reportUser);
        void onFavoriteButtonPressed(int position);
    }

    private final List<ReportUser> reportUserList;
    private final Application application;
    private final OnItemClickListener onItemClickListener;
    private final int columns = 3;

    public ReportUserRecyclerViewAdapter(List<ReportUser> reportUserList, Application application,
                                         OnItemClickListener onItemClickListener) {
        this.reportUserList = reportUserList;
        this.application = application;
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (reportUserList.get(position) == null) {
            return LOADING_VIEW_TYPE;
        } else {
            return REPORT_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = null;

        if (viewType == REPORT_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.fragment_my_grid_item, parent, false);
            return new ReportUserViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_loading_item, parent, false);
            return new ReportUserRecyclerViewAdapter.LoadingReportUserViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ReportUserViewHolder) {
            ((ReportUserViewHolder) holder).bind(reportUserList.get(position));
        } else if (holder instanceof LoadingReportUserViewHolder) {
            ((LoadingReportUserViewHolder) holder).activate();
        }
    }

    @Override
    public int getItemCount() {
        if (reportUserList != null) {
            return reportUserList.size();
        }
        return 0;
    }

    public class ReportUserViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final TextView textViewAuthor;
        private final TextView textViewTitle;
        private final Chip textViewDate;
        private final ImageView imageViewReportCoverImage;

        public ReportUserViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAuthor = itemView.findViewById(R.id.textview_author_username);
            textViewTitle = itemView.findViewById(R.id.textview_title);
            textViewDate = itemView.findViewById(R.id.chip_date);
            imageViewReportCoverImage = itemView.findViewById(R.id.imageview_user_post);
            itemView.setOnClickListener(this);
        }

        public void bind(ReportUser post) {
//            textViewAuthor.setText(post.getAuthor());
//            textViewTitle.setText(post.getTitle());
//            setImageViewFavoritePost(postList.get(getAdapterPosition()).isFavorite());
            Glide.with(application)
                    .load(post.getUrlToImage())
                    .placeholder(R.drawable.ic_baseline_cloud_download_24)
                    .into(imageViewReportCoverImage);
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.imageview_favorite_post) {
                setImageViewFavoritePost(!reportUserList.get(getAdapterPosition()).isFavorite());
                onItemClickListener.onFavoriteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onReportUserItemClick(reportUserList.get(getAdapterPosition()));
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

    public static class LoadingReportUserViewHolder extends RecyclerView.ViewHolder {
        private final ProgressBar progressBar;

        LoadingReportUserViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressbar_loading_news);
        }

        public void activate() {
            progressBar.setIndeterminate(true);
        }
    }
}
