package com.eyagassab.lumina.data;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

@Database(entities = {Concept.class}, version = 2, exportSchema = false)
public abstract class LuminaDatabase extends RoomDatabase {

    public static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("ALTER TABLE concepts ADD COLUMN isBookmarked INTEGER NOT NULL DEFAULT 0");
        }
    };

    private static volatile LuminaDatabase instance;

    public abstract ConceptDao conceptDao();

    public static LuminaDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (LuminaDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(
                                    context.getApplicationContext(),
                                    LuminaDatabase.class,
                                    "lumina_database"
                            )
                            .addMigrations(MIGRATION_1_2)
                            // Dev uniquement : recrée la base si un autre changement de schéma survient.
                            .fallbackToDestructiveMigration()
                            .build();
                }
            }
        }
        return instance;
    }
}