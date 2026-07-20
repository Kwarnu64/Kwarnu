package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.UUID

@Database(entities = [NoteEntity::class, FolderEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun folderDao(): FolderDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "notes_database"
                )
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        scope.launch(Dispatchers.IO) {
                            val database = getDatabase(context, scope)
                            val folderDao = database.folderDao()
                            val noteDao = database.noteDao()

                            val quickNotesId = UUID.randomUUID().toString()
                            val personalId = UUID.randomUUID().toString()
                            val workId = UUID.randomUUID().toString()

                            val folders = listOf(
                                FolderEntity(id = quickNotesId, name = "Quick Notes", iconName = "bolt"),
                                FolderEntity(id = personalId, name = "Personal", iconName = "person"),
                                FolderEntity(id = workId, name = "Work", iconName = "work")
                            )
                            folderDao.insertAllFolders(folders)

                            val sampleNote1 = NoteEntity(
                                title = "Welcome to iOS Notes!",
                                content = """Welcome to iOS Notes for Android!

This application is designed with a premium iOS Note app styling, offering offline editing and real-time GitHub Gist cloud synchronization.

Key Features:
• 🎨 Custom Premium Themes: Toggle between Warm Paper, Slate Graphite, Midnight Blue, and Forest Moss schemes.
• 🗂 Folders and Categories: Organize your thoughts in custom folders.
• 📌 Pinning: Swipe or select notes to pin them to the top of the list.
• ⚡ Offline Editing: Edit freely without internet. Your changes are auto-saved locally.
• ☁️ Cloud Sync: Put your GitHub Personal Access Token in the Sync settings, and your entire notes library will sync in real-time to a private Gist!

Feel free to delete this note and create your own!""",
                                folderId = quickNotesId
                            )

                            val sampleNote2 = NoteEntity(
                                title = "Personal Ideas List",
                                content = """My Creative Ideas:
1. Design a premium handwriting note-taking app.
2. Read more books in the evening instead of scrolling social media.
3. Plan weekend hiking trip in the mountains.""",
                                folderId = personalId
                            )

                            noteDao.insertNote(sampleNote1)
                            noteDao.insertNote(sampleNote2)
                        }
                    }
                })
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
