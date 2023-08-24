package it.unimib.livinhood.data.repository.report_user;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;

public interface IReportUserRepositoryWithLiveData {

    MutableLiveData<Result> fetchReportUser(String user, int page, long lastUpdate);

}
