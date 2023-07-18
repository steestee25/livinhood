package it.unimib.livinhood.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import it.unimib.livinhood.model.Post;

/**
 * Data Access Object (DAO) that provides methods that can be used to query,
 * update, insert, and delete data in the database.
 * https://developer.android.com/training/data-storage/room/accessing-data
 */
@Dao
public interface PostDao {
    @Query("SELECT * FROM post ORDER BY published_at DESC")
    List<Post> getAll();

    @Query("SELECT * FROM post WHERE id = :id")
    Post getPost(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertPostList(List<Post> postList);

    @Insert
    void insertAll(Post... post);

    @Delete
    void delete(Post post);

    @Delete
    void deleteAllWithoutQuery(Post... post);

    @Query("DELETE FROM post")
    int deleteAll();
}
