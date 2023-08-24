package it.unimib.livinhood.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import it.unimib.livinhood.model.report_user.ReportUser;

/**
 * Data Access Object (DAO) that provides methods that can be used to query,
 * update, insert, and delete data in the database.
 * https://developer.android.com/training/data-storage/room/accessing-data
 */
@Dao
public interface ReportUserDao {
    @Query("SELECT * FROM reportUser ORDER BY published_at DESC")
    List<ReportUser> getAll();

    @Query("SELECT * FROM reportUser WHERE id = :id")
    ReportUser getReportUser(long id);

    @Query("SELECT * FROM reportUser WHERE is_favorite = 1 ORDER BY published_at DESC")
    List<ReportUser> getFavoriteReportUser();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertReportUserList(List<ReportUser> reportList);

    @Insert
    void insertAll(ReportUser... report);

    // se ritorna 1 è corretto perchè stavo aggiornando singola notizia
    // se 0 c'è stato un problema
    @Update
    int updateSingleFavoriteReportUser(ReportUser report);

    @Update
    int updateListFavoriteReportUser(List<ReportUser> report);

    @Delete
    void delete(ReportUser report);

    @Delete
    void deleteAllWithoutQuery(ReportUser... report);

    @Query("DELETE FROM reportUser")
    int deleteAll();
}

