package it.unimib.livinhood.ui.main;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridView;
import android.widget.ImageView;

import androidx.fragment.app.Fragment;

import java.util.ArrayList;

import it.unimib.livinhood.R;

public class VideoFragment extends Fragment {

    private GridView gridView;
    private ArrayList<Integer> imageList;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_my, container, false);

        gridView = view.findViewById(R.id.gridView);
        imageList = new ArrayList<>();
        // Aggiungi le immagini alla lista
        imageList.add(R.drawable.bi1);
        imageList.add(R.drawable.bi2);
        imageList.add(R.drawable.bi3);
        imageList.add(R.drawable.bi4);
        imageList.add(R.drawable.bi5);
        imageList.add(R.drawable.bi6);
        // Aggiungi altre immagini

        ImageAdapter adapter = new ImageAdapter(requireContext(), imageList);
        gridView.setAdapter(adapter);

        return view;
    }

    private class ImageAdapter extends BaseAdapter {
        private Context context;
        private ArrayList<Integer> images;

        public ImageAdapter(Context context, ArrayList<Integer> images) {
            this.context = context;
            this.images = images;
        }

        @Override
        public int getCount() {
            return images.size();
        }

        @Override
        public Object getItem(int position) {
            return images.get(position);
        }

        @Override
        public long getItemId(int position) {
            return position;
        }

        @Override
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = LayoutInflater.from(context).inflate(R.layout.fragment_my_grid_item, parent, false);
            }

            ImageView imageView = convertView.findViewById(R.id.imageView);
            imageView.setImageResource(images.get(position));

            return convertView;
        }
    }
}
