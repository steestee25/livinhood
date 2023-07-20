package it.unimib.livinhood.data.database;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post_user.PostUser;

/**
 * Data Access Object (DAO) that provides methods that can be used to query,
 * update, insert, and delete data in the database.
 * https://developer.android.com/training/data-storage/room/accessing-data
 */
@Dao
public interface PointOfInterestDao {
    @Query("SELECT * FROM pointOfInterest ORDER BY creationDate DESC")
    List<PointOfInterest> getAll();

    @Query("SELECT * FROM pointOfInterest WHERE id = :id")
    PointOfInterest getPointOfInterest(long id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    List<Long> insertPointOfInterestList(List<PointOfInterest> pointOfInterestList);

    @Insert
    void insertAll(PointOfInterest... pointOfInterest);

    @Query("DELETE FROM pointOfInterest")
    int deleteAll();
}

