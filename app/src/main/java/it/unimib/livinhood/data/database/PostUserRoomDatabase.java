package it.unimib.livinhood.data.database;

import static it.unimib.livinhood.util.Constants.DATABASE_VERSION;
import static it.unimib.livinhood.util.Constants.NEWS_DATABASE_NAME;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import it.unimib.livinhood.model.Post;
import it.unimib.livinhood.model.post_user.PostUser;

@Database(entities = {PostUser.class}, version = DATABASE_VERSION)
public abstract class PostUserRoomDatabase extends RoomDatabase {
    public abstract PostUserDao postUserDao();

    private static volatile PostUserRoomDatabase INSTANCEUSER;
    private static final int NUMBER_OF_THREADS = Runtime.getRuntime().availableProcessors();
    public static final ExecutorService databaseWriteExecutor =
            Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    public static PostUserRoomDatabase getDatabase(final Context context) {
        if (INSTANCEUSER == null) {
            synchronized (PostUserRoomDatabase.class) {
                if (INSTANCEUSER == null) {
                    INSTANCEUSER = Room.databaseBuilder(context.getApplicationContext(),
                            PostUserRoomDatabase.class, NEWS_DATABASE_NAME).build();
                }
            }
        }
        return INSTANCEUSER;
    }
}
