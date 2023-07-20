package it.unimib.livinhood.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.livinhood.data.repository.point_of_interest.IPointOfInterestRepositoryWithLiveData;
import it.unimib.livinhood.data.repository.post_user.IPostUserRepositoryWithLiveData;

/**
 * Custom ViewModelProvider to be able to have a custom constructor
 * for the PostViewModel class.
 */
public class PointOfInterestViewModelFactory implements ViewModelProvider.Factory {

    private final IPointOfInterestRepositoryWithLiveData iPointOfInterestRepositoryWithLiveData;

    public PointOfInterestViewModelFactory(IPointOfInterestRepositoryWithLiveData iPointOfInterestRepositoryWithLiveData) {
        this.iPointOfInterestRepositoryWithLiveData = iPointOfInterestRepositoryWithLiveData;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new PointOfInterestViewModel(iPointOfInterestRepositoryWithLiveData);
    }
}
