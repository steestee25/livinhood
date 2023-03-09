package it.unimib.livinhood.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import it.unimib.livinhood.R;
import it.unimib.livinhood.model.News;

/**
 * Custom adapter that extends RecyclerView.Adapter to show an ArrayList of News
 * with a RecyclerView.
 */
public class NewsRecyclerViewAdapter extends
        RecyclerView.Adapter<NewsRecyclerViewAdapter.NewViewHolder> {

    /**
     * Interface to associate a click listener with
     * a RecyclerView item.
     */
    public interface OnItemClickListener {
        // definisco i metodi da imlpementare
        // ed elementi da passare
        void onNewsItemClick(News news);

        void onDeleteButtonPressed(int position);
    }

    private final List<News> newsList;
    private final OnItemClickListener onItemClickListener;

    // nel costruttore specifico l'elemento di tipo interfaccia "OnItemClickListener"
    public NewsRecyclerViewAdapter(List<News> newsList, OnItemClickListener onItemClickListener) {
        this.newsList = newsList;
        this.onItemClickListener = onItemClickListener;
    }

    @NonNull
    @Override
    public NewViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).
                inflate(R.layout.news_list_item, parent, false);

        return new NewViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NewViewHolder holder, int position) {
        holder.bind(newsList.get(position));
    }

    @Override
    public int getItemCount() {
        if (newsList != null) {
            return newsList.size();
        }
        return 0;
    }

    /**
     * Custom ViewHolder to bind data to the RecyclerView items.
     */
    // classe che gestisce il singolo elemento della RecyclerView e che implementa l'interfaccia
    public class NewViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private final TextView textviewAuthor;
        private final TextView textViewTitle;
        private final TextView textviewDate;
        private final TextView textviewTime;
        private final ImageView imageViewNewsCoverImage;

        public NewViewHolder(@NonNull View itemView) {
            super(itemView);
            textviewAuthor = itemView.findViewById(R.id.textview_author);
            textViewTitle = itemView.findViewById(R.id.textview_title);
            textviewDate = itemView.findViewById(R.id.textview_date);
            textviewTime = itemView.findViewById(R.id.textview_time);
            imageViewNewsCoverImage = itemView.findViewById(R.id.imageview_news_cover_image);
//            Button buttonDelete = itemView.findViewById(R.id.button_delete);

            // IMPORTANTE
            // settare il listener NEL COSTRUTTORE
            // così da non crearne uno nuovo ogni volta che viene chiamato bind 
            // per aggiornare i dati
            itemView.setOnClickListener(this);
//            buttonDelete.setOnClickListener(this);
        }

        // quando poi vengono caricate nuove news, non vengono creati nuovi NewsViewHolder 
        // ma vengono riciclati ed daggiornati con le informazioni definite nel metodo bind
        // (chiamato in automatica dalla onBindViewHolder)

        public void bind(News news) {
            textviewAuthor.setText(news.getAuthor());
            textViewTitle.setText(news.getTitle());
            textviewDate.setText(news.getDate().substring(0, news.getDate().indexOf("T")));
            textviewTime.setText(news.getDate().substring(news.getDate().indexOf("T")+1, news.getDate().lastIndexOf(":")));
        }

        @Override
        public void onClick(View v) {
            if (v.getId() == R.id.button_delete) {
                newsList.remove(getAdapterPosition());
                // Call this method to refresh the UI after the deletion of an item
                // and update the content of RecyclerView
                notifyItemRemoved(getAdapterPosition());
                onItemClickListener.onDeleteButtonPressed(getAdapterPosition());
            } else {
                onItemClickListener.onNewsItemClick(newsList.get(getAdapterPosition()));
            }
        }
    }
}
