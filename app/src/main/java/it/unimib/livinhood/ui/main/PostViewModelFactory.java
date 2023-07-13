package it.unimib.livinhood.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;

/**
 * Custom ViewModelProvider to be able to have a custom constructor
 * for the PostViewModel class.
 */
public class PostViewModelFactory implements ViewModelProvider.Factory {

    private final IPostRepositoryWithLiveData iPostRepositoryWithLiveData;

    public PostViewModelFactory(IPostRepositoryWithLiveData iPostRepositoryWithLiveData) {
        this.iPostRepositoryWithLiveData = iPostRepositoryWithLiveData;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new PostViewModel(iPostRepositoryWithLiveData);
    }
}
