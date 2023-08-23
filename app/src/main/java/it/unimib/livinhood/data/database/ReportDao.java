package it.unimib.livinhood.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

import it.unimib.livinhood.model.report.Report;

/**
 * Data Access Object (DAO) that provides methods that can be used to query,
 * update, insert, and delete data in the database.
 * https://developer.android.com/training/data-storage/room/accessing-data
 */
@Dao
public interface ReportDao {
    @Query("SELECT * FROM report ORDER BY published_at DESC")
    List<Report> getAll();

    @Query("SELECT * FROM report WHERE id = :id")
    Report getReport(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertReportList(List<Report> reportList);

    @Insert
    void insertAll(Report... report);

    @Delete
    void delete(Report report);

    @Delete
    void deleteAllWithoutQuery(Report... report);

    @Query("DELETE FROM report")
    int deleteAll();
}
