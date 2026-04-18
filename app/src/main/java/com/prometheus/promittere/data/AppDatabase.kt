package com.prometheus.promittere.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TaskEntity::class, 
        DailyCompletionEntity::class, 
        TaskEventEntity::class,
        TagEntity::class,
        TaskTagCrossRef::class
    ],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun dailyCompletionDao(): DailyCompletionDao
    abstract fun taskEventDao(): TaskEventDao

    companion object {
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tasks_new` (
                        `id` TEXT NOT NULL, 
                        `title` TEXT NOT NULL, 
                        `status` TEXT NOT NULL, 
                        `parentId` TEXT, 
                        `createdAt` INTEGER NOT NULL, 
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    INSERT INTO `tasks_new` (`id`, `title`, `status`, `parentId`, `createdAt`)
                    SELECT `id`, `title`, 
                           CASE WHEN `isCompleted` != 0 THEN 'Completed' ELSE 'Backlog' END, 
                           `parentId`, `createdAt` 
                    FROM `tasks`
                    """.trimIndent()
                )

                db.execSQL("DROP TABLE `tasks`")
                db.execSQL("ALTER TABLE `tasks_new` RENAME TO `tasks`")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `tags` (
                        `id` TEXT NOT NULL, 
                        `name` TEXT NOT NULL, 
                        `colorCode` TEXT NOT NULL, 
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `task_tag_cross_ref` (
                        `taskId` TEXT NOT NULL, 
                        `tagId` TEXT NOT NULL, 
                        PRIMARY KEY(`taskId`, `tagId`)
                    )
                    """.trimIndent()
                )
                
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_task_tag_cross_ref_tagId` ON `task_tag_cross_ref` (`tagId`)")
            }
        }
    }
}
