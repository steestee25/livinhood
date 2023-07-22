package it.unimib.livinhood.adapter;

import android.app.Application;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.model.weather.Weather;

/**
 * Custom adapter that extends RecyclerView.Adapter to show an ArrayList of Weather
 * with a RecyclerView.
 */
public class WeatherRecyclerViewAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int WEATHER_VIEW_TYPE = 0;
    private static final int LOADING_VIEW_TYPE = 1;

    /**
     * Interface to associate a click listener with
     * a RecyclerView item.
     */
    public interface OnItemClickListener {
        void onWeatherItemClick(Weather weather);
        void onFavoriteButtonPressed(int position);
    }

    private final List<Weather> weatherList;
    private final Application application;
    private final OnItemClickListener onItemClickListener;

    public WeatherRecyclerViewAdapter(List<Weather> weatherList, Application application,
                                      OnItemClickListener onItemClickListener) {
        this.weatherList = weatherList;
        this.application = application;
        this.onItemClickListener = onItemClickListener;
    }

    @Override
    public int getItemViewType(int position) {
        if (weatherList.get(position) == null) {
            return LOADING_VIEW_TYPE;
        } else {
            return WEATHER_VIEW_TYPE;
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Create a new view, which defines the UI of the list item
        View view = null;

        if (viewType == WEATHER_VIEW_TYPE) {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.weather_list_item, parent, false);
            return new WeatherViewHolder(view);
        } else {
            view = LayoutInflater.from(parent.getContext()).
                    inflate(R.layout.news_loading_item, parent, false);
            return new LoadingWeatherViewHolder(view);
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof WeatherViewHolder) {
            ((WeatherViewHolder) holder).bind(weatherList.get(position));
        } else if (holder instanceof LoadingWeatherViewHolder) {
            ((LoadingWeatherViewHolder) holder).activate();
        }
    }

    @Override
    public int getItemCount() {
        if (weatherList != null) {
            return weatherList.size();
        }
        return 0;
    }

    /**
     * Custom ViewHolder to bind data to the RecyclerView items.
     */
    public class WeatherViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener{
        private final TextView textViewDate;
        private final TextView textViewTempMax;
        private final TextView textViewTempMin;
//        private final ImageView imageViewNewsCoverImage;
        //private final ImageView imageViewFavoriteNews;

        public WeatherViewHolder(@NonNull View itemView) {
            super(itemView);
            textViewDate = itemView.findViewById(R.id.textview_weather_date);
            textViewTempMax = itemView.findViewById(R.id.textview_temp_max);
            textViewTempMin = itemView.findViewById(R.id.textview_temp_min);
//            imageViewNewsCoverImage = itemView.findViewById(R.id.imageview_post_cover_image);
            //imageViewFavoriteNews = itemView.findViewById(R.id.imageview_favorite_news);
            itemView.setOnClickListener(this);
            //imageViewFavoriteNews.setOnClickListener(this);
        }

        public void bind(Weather weather) {
            textViewDate.setText(weather.getDate());
            textViewTempMax.setText(weather.getTempMax()+"°");
            textViewTempMin.setText(weather.getTempMin()+"°");

            /*setImageViewFavoriteNews(weatherList.get(getAdapterPosition()).isFavorite());
            Glide.with(application)
                    .load(weather.getUrlToImage())
                    .placeholder(R.drawable.ic_baseline_cloud_download_24)
                    .into(imageViewNewsCoverImage);*/
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.imageview_favorite_post) {
//                setImageViewFavoriteNews(!weatherList.get(getAdapterPosition()).isFavorite());
                onItemClickListener.onFavoriteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onWeatherItemClick(weatherList.get(getAdapterPosition()));
            }
        }

        private void setImageViewFavoriteNews(boolean isFavorite) {
            if (isFavorite) {
                /*imageViewFavoriteNews.setImageDrawable(
                        AppCompatResources.getDrawable(application,
                                R.drawable.ic_baseline_favorite_24));*/
            } else {
                /*imageViewFavoriteNews.setImageDrawable(
                        AppCompatResources.getDrawable(application,
                                R.drawable.ic_baseline_favorite_border_24));*/
            }
        }
    }

    public static class LoadingWeatherViewHolder extends RecyclerView.ViewHolder {
        private final ProgressBar progressBar;

        LoadingWeatherViewHolder(View view) {
            super(view);
            progressBar = view.findViewById(R.id.progressbar_loading_news);
        }

        public void activate() {
            progressBar.setIndeterminate(true);
        }
    }
}
