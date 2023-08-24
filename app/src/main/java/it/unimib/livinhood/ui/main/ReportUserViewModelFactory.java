package it.unimib.livinhood.ui.main;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.livinhood.data.repository.report_user.IReportUserRepositoryWithLiveData;

/**
 * Custom ViewModelProvider to be able to have a custom constructor
 * for the ReportUserViewModel class.
 */
public class ReportUserViewModelFactory implements ViewModelProvider.Factory {

    private final IReportUserRepositoryWithLiveData iReportUserRepositoryWithLiveData;

    public ReportUserViewModelFactory(IReportUserRepositoryWithLiveData iReportUserRepositoryWithLiveData) {
        this.iReportUserRepositoryWithLiveData = iReportUserRepositoryWithLiveData;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ReportUserViewModel(iReportUserRepositoryWithLiveData);
    }
}
