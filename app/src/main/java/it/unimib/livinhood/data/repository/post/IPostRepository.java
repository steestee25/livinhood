package it.unimib.livinhood.data.repository.post;

import it.unimib.livinhood.model.Post;

/**
 * Interface for Repositories that manage Post objects.
 * Implemented by PostMockRepository
 */
public interface IPostRepository {

    enum JsonParserType {
        JSON_READER,
        JSON_OBJECT_ARRAY,
        GSON,
        JSON_ERROR
    };

    void fetchPost(String country, int page, long lastUpdate);

    void updatePost(Post post);

    void getFavoritePost();

    void deleteFavoritePost();
}
