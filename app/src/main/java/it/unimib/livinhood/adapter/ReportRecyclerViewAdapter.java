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
import it.unimib.livinhood.model.report.Report;

/**
 * Custom adapter that extends RecyclerView.Adapter to show an ArrayList of Report
 * with a RecyclerView.
 */
public class ReportRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int REPORT_VIEW_TYPE = 0;
    private static final int LOADING_VIEW_TYPE = 1;

    /**
     * Interface to associate a click listener with
     * a RecyclerView item.
     */
    public interface OnItemClickListener {
        void onReportItemClick(Report report);
        void onFavoriteButtonPressed(int position);
    }

    private final List<Report> reportList;
    private final Application application;
    private final OnItemClickListener onItemClickListener;

    public ReportRecyclerViewAdapter(List<Report> reportList, Application application,
                                     OnItemClickListener onItemClickListener) {
        this.reportList = reportList;
        this.application = application;
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (reportList.get(position) == null) {
            return LOADING_VIEW_TYPE;
        } else {
            return REPORT_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create a new view, which defines the UI of the list item
        View view = null;

        if (viewType == REPORT_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_list_item, parent, false);
            return new ReportViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.post_loading_item, parent, false);
            return new LoadingReportViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof ReportViewHolder) {
            ((ReportViewHolder) holder).bind(reportList.get(position));
        } else if (holder instanceof LoadingReportViewHolder) {
            ((LoadingReportViewHolder) holder).activate();
        }
    }

    @Override
    public int getItemCount() {
        if (reportList != null) {
            return reportList.size();
        }
        return 0;
    }

    /**
     * Custom ViewHolder to bind data to the RecyclerView items.
     */
    public class ReportViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        private final TextView textViewAuthorUsername;
        private final TextView textViewTitle;
        private final Chip textViewDate;
        private final ImageView imageViewPostCoverImage;
        //private final ImageView imageViewFavoritePost;

        public ReportViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewAuthorUsername = itemView.findViewById(R.id.textview_author_username);
            textViewTitle = itemView.findViewById(R.id.textview_title);
            textViewDate = itemView.findViewById(R.id.chip_date);
            imageViewPostCoverImage = itemView.findViewById(R.id.imageview_post_cover_image);
            //imageViewFavoritePost = itemView.findViewById(R.id.imageview_favorite_post);
            itemView.setOnClickListener(this);
            //imageViewFavoritePost.setOnClickListener(this);
        }

        public void bind(Report report) {
            textViewAuthorUsername.setText(report.getAuthorUsername());
            textViewTitle.setText(report.getTitle());
            textViewDate.setText(report.getDate());
            setImageViewFavoritePost(reportList.get(getAdapterPosition()).isFavorite());
            Glide.with(application)
                    .load(report.getUrlToImage())
                    .placeholder(R.drawable.ic_baseline_cloud_download_24)
                    .into(imageViewPostCoverImage);
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.imageview_favorite_post) {
                setImageViewFavoritePost(!reportList.get(getAdapterPosition()).isFavorite());
                onItemClickListener.onFavoriteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onReportItemClick(reportList.get(getAdapterPosition()));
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

    public static class LoadingReportViewHolder extends RecyclerView.ViewHolder {
        private final ProgressBar progressBar;

        LoadingReportViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressbar_loading_news);
        }

        public void activate() {
            progressBar.setIndeterminate(true);
        }
    }
}
