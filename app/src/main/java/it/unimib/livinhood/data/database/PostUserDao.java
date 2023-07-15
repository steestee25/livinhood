package it.unimib.livinhood.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import it.unimib.livinhood.model.post_user.PostUser;

/**
 * Data Access Object (DAO) that provides methods that can be used to query,
 * update, insert, and delete data in the database.
 * https://developer.android.com/training/data-storage/room/accessing-data
 */
@Dao
public interface PostUserDao {
    @Query("SELECT * FROM postUser ORDER BY published_at DESC")
    List<PostUser> getAll();

    @Query("SELECT * FROM postUser WHERE id = :id")
    PostUser getPost(long id);

    @Query("SELECT * FROM postUser WHERE is_favorite = 1 ORDER BY published_at DESC")
    List<PostUser> getFavoritePost();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertPostList(List<PostUser> postList);

    @Insert
    void insertAll(PostUser... post);

    // se ritorna 1 è corretto perchè stavo aggiornando singola notizia
    // se 0 c'è stato un problema
    @Update
    int updateSingleFavoritePost(PostUser post);

    // sto aggiornando più di una notizia, mi aspetto valore = a dimensione lista che sto modficiando
    @Update
    int updateListFavoritePost(List<PostUser> post);

    @Delete
    void delete(PostUser post);

    @Delete
    void deleteAllWithoutQuery(PostUser... post);

    @Query("DELETE FROM postUser")
    int deleteAll();

    @Query("DELETE FROM postUser WHERE is_favorite = 0")
    void deleteNotFavoritePost();
}

