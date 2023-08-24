package it.unimib.livinhood.data.database;

import static it.unimib.livinhood.util.Constants.DATABASE_VERSION;
import static it.unimib.livinhood.util.Constants.POST_DATABASE_NAME;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.point_of_interest.PointOfInterest;
import it.unimib.livinhood.model.post_user.PostUser;
import it.unimib.livinhood.model.report.Report;
import it.unimib.livinhood.model.report_user.ReportUser;

/**
 * Main access point for the underlying connection to the local database.
 * https://developer.android.com/reference/kotlin/androidx/room/Database
 */
@Database(entities = {Post.class, PostUser.class, PointOfInterest.class, Report.class, ReportUser.class}, version = DATABASE_VERSION)
public abstract class PostRoomDatabase extends RoomDatabase {

    public abstract PostDao postDao();
    public abstract PostUserDao postUserDao();
    public abstract PointOfInterestDao pointOfInterestDao();
    public abstract ReportDao reportDao();
    public abstract ReportUserDao reportUserDao();

    private static volatile PostRoomDatabase INSTANCE;
    private static final int NUMBER_OF_THREADS = Runtime.getRuntime().availableProcessors();
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static PostRoomDatabase getDatabase(Context context) {
        if (INSTANCE == null) {
            INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            PostRoomDatabase.class, POST_DATABASE_NAME)
                    .build();
        }
        return INSTANCE;
    }

}