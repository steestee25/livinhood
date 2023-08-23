package it.unimib.livinhood.data.repository.report;

/**
 * Interface for Repositories that manage Post objects.
 * Implemented by PostMockRepository
 */
public interface IReportRepository {

    enum JsonParserType {
        JSON_READER,
        JSON_OBJECT_ARRAY,
        GSON,
        JSON_ERROR
    };

    void fetchPost(String country, int page, long lastUpdate);

}
