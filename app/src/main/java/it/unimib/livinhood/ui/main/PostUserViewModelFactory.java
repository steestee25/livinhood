package it.unimib.livinhood.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.livinhood.data.repository.post.IPostRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;

/**
 * Custom ViewModelProvider to be able to have a custom constructor
 * for the PostViewModel class.
 */
public class PostUserViewModelFactory implements ViewModelProvider.Factory {

    private final IPostUserRepositoryWithLiveData iPostUserRepositoryWithLiveData;

    public PostUserViewModelFactory(IPostUserRepositoryWithLiveData iPostUserRepositoryWithLiveData) {
        this.iPostUserRepositoryWithLiveData = iPostUserRepositoryWithLiveData;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new PostUserViewModel(iPostUserRepositoryWithLiveData);
    }
}
