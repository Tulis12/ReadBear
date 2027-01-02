package dev.tulis.readbear.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import dev.tulis.readbear.db.converters.InstantConverter
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.books.BookDao
import dev.tulis.readbear.db.entities.comics.Comic
import dev.tulis.readbear.db.entities.comics.ComicDao
import dev.tulis.readbear.db.entities.comics.pages.ComicPage
import dev.tulis.readbear.db.entities.comics.pages.ComicPageDao
import dev.tulis.readbear.db.entities.epubs.Epub
import dev.tulis.readbear.db.entities.epubs.EpubDao
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolder
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderDao
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItem
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItemDao
import dev.tulis.readbear.db.entities.pdfs.Pdf
import dev.tulis.readbear.db.entities.pdfs.PdfDao
import dev.tulis.readbear.db.entities.snippets.Snippet
import dev.tulis.readbear.db.entities.snippets.SnippetDao


@Database(
    entities = [
        Book::class,
        Comic::class, ComicPage::class,
        Pdf::class,
        Epub::class,
        Snippet::class,
        BookFolder::class, BookFolderItem::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(InstantConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun bookDao(): BookDao

    abstract fun comicDao(): ComicDao
    abstract fun comicPageDao(): ComicPageDao

    abstract fun pdfDao(): PdfDao

    abstract fun epubDao(): EpubDao

    abstract fun snippetDao(): SnippetDao

    abstract fun bookFolderDao(): BookFolderDao
    abstract fun bookFolderItemDao(): BookFolderItemDao
}