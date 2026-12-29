package dev.tulis.readbear.routes.menu

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.icu.text.Collator
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.provider.OpenableColumns
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.sqlite.db.SimpleSQLiteQuery
import dagger.hilt.android.lifecycle.HiltViewModel
import dev.tulis.readbear.db.entities.books.Book
import dev.tulis.readbear.db.entities.books.BookRepository
import dev.tulis.readbear.db.entities.comics.Comic
import dev.tulis.readbear.db.entities.comics.ComicDao
import dev.tulis.readbear.db.entities.comics.bookmarks.ComicBookmark
import dev.tulis.readbear.db.entities.comics.bookmarks.ComicBookmarkDao
import dev.tulis.readbear.db.entities.comics.pages.ComicPage
import dev.tulis.readbear.db.entities.comics.pages.ComicPageDao
import dev.tulis.readbear.db.entities.epubs.Epub
import dev.tulis.readbear.db.entities.epubs.EpubDao
import dev.tulis.readbear.db.entities.epubs.bookmarks.EpubBookmark
import dev.tulis.readbear.db.entities.epubs.bookmarks.EpubBookmarkDao
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolder
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderDao
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItem
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItemDao
import dev.tulis.readbear.db.entities.folders.bookFolder.BookFolderItemType
import dev.tulis.readbear.db.entities.pdfs.Pdf
import dev.tulis.readbear.db.entities.pdfs.PdfDao
import dev.tulis.readbear.db.entities.pdfs.bookmarks.PdfBookmark
import dev.tulis.readbear.db.entities.pdfs.bookmarks.PdfBookmarkDao
import dev.tulis.readbear.renderEpubCover
import dev.tulis.readbear.routes.menu.library.actions.SortingOption
import dev.tulis.readbear.routes.menu.library.actions.SortingType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import nl.siegmann.epublib.epub.EpubReader
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.IOException
import java.util.Locale.getDefault
import java.util.UUID
import java.util.zip.ZipFile
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor (
    private val bookRepository: BookRepository,
    private val comicDao: ComicDao,
    private val comicPageDao: ComicPageDao,
    private val comicBookmarkDao: ComicBookmarkDao,
    private val pdfDao: PdfDao,
    private val pdfBookmarkDao: PdfBookmarkDao,
    private val epubDao: EpubDao,
    private val epubBookmarkDao: EpubBookmarkDao,
    private val bookFolderItemDao: BookFolderItemDao,
    private val bookFolderDao: BookFolderDao,
    val booksDir: File
) : ViewModel() {

    val imageExtensions = arrayOf(
        "jpg", "jpeg", "png",
        "webp", "avif", "heic",
        "heif", "jxl", "gif",
        "bmp", "tiff", "tif"
    )

    val books = bookRepository.books
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(),
            null
        )


    fun getItemsWithParentId(
        parentId: Long?
    ): Flow<List<BookFolderItem>> {
        return bookFolderItemDao.getAllWithParentId(parentId)
    }

    fun getItemsWithParentId(
        parentId: Long?,
        sortingType: SortingType,
        sortingOption: SortingOption
    ): Flow<List<BookFolderItem>> {
        val sortingOrder = if(sortingOption == SortingOption.DESCENDING) {
            "DESC"
        } else "ASC"

        if(sortingType == SortingType.CUSTOM) {
            return bookFolderItemDao.getAllWithParentId(parentId)
        }

        val sortColumn = when(sortingType) {
            SortingType.READING_TIME -> "readingTime"
            SortingType.TITLE -> "title"
            SortingType.AUTHOR -> "author"
            SortingType.READING_PROGRESS -> "progress / CAST(book.totalProgress AS REAL)"
            SortingType.LAST_READ -> "lastReadAt"
            SortingType.LAST_ADDED -> "createdAt"
        }

        val query = SimpleSQLiteQuery(
            """
                SELECT *
                FROM BookFolderItem AS item
                LEFT JOIN Book AS book ON
                    item.type = 'Book' AND item.id = book.folderItemId
                WHERE item.parentId IS :parentId
                ORDER BY
                    CASE WHEN item.type = 'Folder' THEN 1 ELSE 0 END ASC,
                    (book.$sortColumn) COLLATE NOCASE $sortingOrder
            """.trimIndent(),
            arrayOf(parentId)
        )

        return bookFolderItemDao.getAllWithParentId(query)
    }

    fun getBookById(bookId: Long): Flow<Book?> {
        return bookRepository.getBookFlow(bookId)
    }

    suspend fun getPdfByBookId(bookId: Long): Pdf {
        return pdfDao.getPdfByBookId(bookId)
    }

    suspend fun getEpubByBookId(bookId: Long): Epub {
        return epubDao.getEpubByBookId(bookId)
    }

    suspend fun getComicByBookId(bookId: Long): Comic {
        return comicDao.getComicByBookId(bookId)
    }

    suspend fun getBook(bookId: Long): Book {
        return bookRepository.getBook(bookId)
    }

    fun getBookFlow(bookId: Long): Flow<Book?> {
        return bookRepository.getBookFlow(bookId)
    }

    suspend fun addBook(book: Book): Long {
        return bookRepository.addBook(book)
    }

    fun updateBook(book: Book) {
        viewModelScope.launch {
            bookRepository.updateBook(book)
        }
    }

    suspend fun updateBookCover(id: Long, cover: String): Int {
        return bookRepository.updateCover(id, cover)
    }

    suspend fun createComicBookmark(comicId: Long) {
        val bookmark = ComicBookmark(comicId = comicId)
        comicBookmarkDao.insert(bookmark)
    }

    suspend fun createPdfBookmark(pdfId: Long) {
        val bookmark = PdfBookmark(pdfId = pdfId)
        pdfBookmarkDao.insert(bookmark)
    }

    suspend fun createEpubBookmark(epubId: Long) {
        val bookmark = EpubBookmark(epubId = epubId)
        epubBookmarkDao.insert(bookmark)
    }

    suspend fun createEpubIndex(
        book: Book
    ) = withContext(Dispatchers.IO) {
        val bookDir = booksDir.resolve(book.path)

        val epub = Epub(bookId = book.id)
        epub.id = epubDao.insert(epub)

        renderEpubCover = book

        val reader = EpubReader()

        val input = FileInputStream(bookDir.resolve("book.epub"))
        val bookEpub = reader.readEpub(input)

        println(bookEpub.title) // TODO() METADATA
        println(bookEpub.metadata.authors)


        val spine = bookEpub.spine

        bookEpub.title?.let {
            if(it.isEmpty()) return@let
            book.title = it
        }

        bookEpub.metadata.authors?.let {
            if(it.isEmpty()) return@let
            book.author = it.joinToString(", ")
        }

        book.totalProgress = spine.spineReferences.count()
        updateBook(book)

        createEpubBookmark(epub.id)
    }

    suspend fun createPdfIndex(
        book: Book
    ) = withContext(Dispatchers.IO) {
        val bookDir = booksDir.resolve(book.path)

        val pdf = Pdf(bookId = book.id)
        pdf.id = pdfDao.insert(pdf)

        val cover = "cover_${UUID.randomUUID()}.png"

        val fileDescriptor = ParcelFileDescriptor.open(
            bookDir.resolve("book.pdf"),
            ParcelFileDescriptor.MODE_READ_ONLY
        )

        val renderer = PdfRenderer(fileDescriptor)

        val page = renderer.openPage(0)
        val bitmap = createBitmap(page.width * 2, page.height * 2)
        bitmap.eraseColor(Color.WHITE)

        page.render(
            bitmap,
            null,
            null,
            PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY
        )

        FileOutputStream(bookDir.resolve(cover)).use { out ->
            bitmap.compress(
                Bitmap.CompressFormat.JPEG,
                95,
                out
            )
        }

        page.close()
        renderer.close()
        fileDescriptor.close()

        val doc = io.github.yuroyami.kitepdf.PdfDocument.open(bookDir.resolve("book.pdf").readBytes())
        val docInfo = doc.info

        docInfo.title?.let {
            if(it.isEmpty()) return@let
            book.title = it
        }

        docInfo.author?.let {
            if(it.isEmpty()) return@let
            book.author = it
        }

        docInfo.subject?.let {
            if(it.isEmpty()) return@let
            book.summary = it
        }

        docInfo.keywords?.let {
            if(it.isEmpty()) return@let
            pdf.keywords = it
        }

//        docInfo.creationDate?. TODO() date

        book.cover = cover
        book.totalProgress = doc.pages.count()
        updateBook(book)

        createPdfBookmark(pdf.id)
    }

    suspend fun createComicIndex(
        book: Book
    ) = withContext(Dispatchers.IO) {
        val files = mutableListOf<String>()
        val bookDir = booksDir.resolve(book.path)

        ZipFile(
            bookDir.resolve("book.cbz")
        ).use { zip ->
            zip.entries().asSequence().forEach { entry ->
                if (!entry.isDirectory) {
                    files.add(entry.name)
                }
            }

            val collator = Collator.getInstance()

            files.sortWith { a, b ->
                collator.compare(a, b)
            }

            var i = 0
            val comic = Comic(bookId = book.id)
            val comicId = comicDao.insert(comic)

            for(file in files) {
                val extension = file.substringAfterLast('.', "")
                val isImage = imageExtensions.any {
                    extension.equals(it, ignoreCase = true)
                }

                if(!isImage) continue
                i++

                val options = BitmapFactory.Options().apply {
                    inJustDecodeBounds = true
                }

                zip.getInputStream(zip.getEntry(file)).use { input ->
                    BitmapFactory.decodeStream(input, null, options)
                }

                val width = options.outWidth
                val height = options.outHeight

                comicPageDao.insert(
                    ComicPage(
                        comicId = comicId,
                        panelNumber = i,
                        path = file,
                        width = width,
                        height = height
                    )
                )
            }

            comic.id = comicId
            comic.panels = i
            comicDao.update(comic)

            val coverFileName = files.first()
            val coverExtension = coverFileName.substringAfterLast('.', "")
            val cover = "cover_${UUID.randomUUID()}.${coverExtension}"
            val coverFile = bookDir.resolve(cover)

            val isImage = imageExtensions.any {
                coverExtension.equals(it, ignoreCase = true)
            }

            if(!isImage) return@use

            val entry = zip.getEntry(coverFileName) ?: return@use

            zip.getInputStream(entry).use { input ->
                coverFile.outputStream().use { outputStream ->
                    input.copyTo(outputStream)
                }
            }

            createComicBookmark(comic.id)

            book.cover = cover
            book.totalProgress = i
            updateBook(book)
        }
    }

    fun getFileName(context: Context, uri: Uri): String {
        var name = "unknown"

        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                name = cursor.getString(0)
            }
        }

        return name
    }

    fun copyFileToAppStorage(
        context: Context,
        uri: Uri,
        bookDir: File,
        onFinishCbz: (String) -> Unit,
        onFinishPdf: (String) -> Unit,
        onFinishEpub: (String) -> Unit,
        onThrow: (Throwable?) -> Unit
    ) {
        val supportedFormats = arrayOf("cbz", "epub", "pdf")

        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                val filename = getFileName(context, uri)
                val extension = filename.substringAfterLast('.', "").lowercase(getDefault())

                if(!supportedFormats.contains(extension)) {
                    onThrow(UnsupportedFormatException())
                    return@withContext
                }

                val target = File(bookDir, "book.${extension}")

                context.contentResolver.openInputStream(uri)?.use { input ->
                    FileOutputStream(target).use { output ->
                        try {
                            input.copyTo(output)
                        } catch (e: IOException) {
                            target.delete()
                            bookDir.deleteRecursively()

                            onThrow(e.cause)
                            return@withContext
                        }
                    }
                }

                when(extension) {
                    "cbz" -> {
                        onFinishCbz(filename)
                    }

                    "pdf" -> {
                        onFinishPdf(filename)
                    }

                    "epub" -> {
                        onFinishEpub(filename)
                    }
                }
            }
        }
    }

    fun removeItems(selectedItems: List<BookFolderItem>) {
        viewModelScope.launch {
            selectedItems.toList().forEach {
                if(it.type == BookFolderItemType.Book) {
                    val book = bookRepository.getBookByItemIdSuspend(it.id)
                    booksDir.resolve(book.path).deleteRecursively()
                }

                bookFolderItemDao.delete(it)
            }
        }
    }

    fun updateComic(comic: Comic) {
        viewModelScope.launch {
            comicDao.update(comic)
        }
    }

    fun updatePdf(pdf: Pdf) {
        viewModelScope.launch {
            pdfDao.update(pdf)
        }
    }

    fun updateEpub(epub: Epub) {
        viewModelScope.launch {
            epubDao.update(epub)
        }
    }

    suspend fun addBookFolderItem(bookFolderItemType: BookFolderItemType, parentId: Long? = null): Long {
        val index = getMaxPositionIndex() ?: -1
        val item = BookFolderItem(parentId = parentId, positionIndex = index + 1, type = bookFolderItemType)

        return bookFolderItemDao.insert(item)
    }

    suspend fun getMaxPositionIndex(): Long? {
        return bookFolderItemDao.getMaxPositionIndex()
    }

    fun getBookByItemId(itemId: Long): Flow<Book?> {
        return bookRepository.getBookByItemId(itemId)
    }

    fun getFolderByItemId(itemId: Long): Flow<BookFolder?> {
        return bookFolderDao.getFolderByItemId(itemId)
    }

    suspend fun getFolderByItemIdSuspend(itemId: Long): BookFolder? {
        return bookFolderDao.getFolderByItemIdSuspend(itemId)
    }

    fun createFolder(bookFolder: BookFolder) {
        viewModelScope.launch {
            bookFolderDao.insert(bookFolder)
        }
    }

    suspend fun createBookFolderItem(bookFolderItem: BookFolderItem): Long {
        return bookFolderItemDao.insert(bookFolderItem)
    }

    fun getFolderById(currentParentId: Long): Flow<BookFolder?> {
        return bookFolderDao.get(currentParentId)
    }

    fun savePositions(items: List<BookFolderItem>) {
        viewModelScope.launch {
            bookFolderItemDao.bulkUpdate(items)
        }
    }

    fun updateItem(bookFolderItem: BookFolderItem) {
        viewModelScope.launch {
            bookFolderItemDao.update(bookFolderItem)
        }
    }
}

class UnsupportedFormatException(
    message: String = "Unsupported file format"
) : Exception(message)