package com.mangareader.app.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ComicEntity::class,
        CollectionEntity::class,
        CollectionComicCrossRef::class,
        BookmarkEntity::class,
    ],
    version = 2,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun comicDao(): ComicDao
    abstract fun collectionDao(): CollectionDao
    abstract fun bookmarkDao(): BookmarkDao
}

/** Versão 2: série e número do ComicInfo.xml. Quem já tem biblioteca não perde nada. */
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE comics ADD COLUMN series TEXT")
        db.execSQL("ALTER TABLE comics ADD COLUMN number TEXT")
    }
}
