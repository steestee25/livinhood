package it.unimib.livinhood.data.repository.report;

import androidx.lifecycle.MutableLiveData;

import it.unimib.livinhood.model.Result;

public interface IReportRepositoryWithLiveData {

    MutableLiveData<Result> fetchReport(String topic, int page, long lastUpdate, String lat, String lon);

    void fetchReport(String topic, int page, String lat, String lon);

    MutableLiveData<Result> getAllReport();

    MutableLiveData<Result> getDiscoverReport(String latitude, String longitude);

    MutableLiveData<Result> fetchReportUseLocation(Double lat, Double lon);
}
