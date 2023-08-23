package it.unimib.livinhood.ui.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import it.unimib.livinhood.data.repository.report.IReportRepositoryWithLiveData;
import it.unimib.livinhood.ui.main.PostViewModel;

/**
 * Custom ViewModelProvider to be able to have a custom constructor
 * for the PostViewModel class.
 */
public class ReportViewModelFactory implements ViewModelProvider.Factory {

    private final IReportRepositoryWithLiveData iReportRepositoryWithLiveData;

    public ReportViewModelFactory(IReportRepositoryWithLiveData iReportRepositoryWithLiveData) {
        this.iReportRepositoryWithLiveData = iReportRepositoryWithLiveData;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        return (T) new ReportViewModel(iReportRepositoryWithLiveData);
    }
}
