package com.example.lab7_mob.database

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.lab7_mob.model.ContentType
import com.example.lab7_mob.model.MovieItem
import com.example.lab7_mob.model.WatchStatus

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "MoviesDatabase.db"
        private const val DATABASE_VERSION = 1

        const val TABLE_MOVIES = "movies"
        const val COLUMN_ID = "id"
        const val COLUMN_TITLE = "title"
        const val COLUMN_TYPE = "type"
        const val COLUMN_STATUS = "status"
        const val COLUMN_GENRE = "genre"
        const val COLUMN_YEAR = "year"
        const val COLUMN_DURATION = "duration"
        const val COLUMN_ADDED_DATE = "added_date"

        const val TABLE_REVIEWS = "reviews"
        const val COLUMN_REVIEW_ID = "review_id"
        const val COLUMN_MOVIE_ID = "movie_id"
        const val COLUMN_RATING = "rating"
        const val COLUMN_REVIEW_TEXT = "review_text"
        const val COLUMN_REVIEW_DATE = "review_date"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createMoviesTable = """
            CREATE TABLE $TABLE_MOVIES (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_TITLE TEXT NOT NULL,
                $COLUMN_TYPE TEXT NOT NULL,
                $COLUMN_STATUS TEXT NOT NULL,
                $COLUMN_GENRE TEXT,
                $COLUMN_YEAR INTEGER,
                $COLUMN_DURATION INTEGER,
                $COLUMN_ADDED_DATE INTEGER NOT NULL
            )
        """.trimIndent()

        val createReviewsTable = """
            CREATE TABLE $TABLE_REVIEWS (
                $COLUMN_REVIEW_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_MOVIE_ID INTEGER NOT NULL,
                $COLUMN_RATING INTEGER CHECK($COLUMN_RATING >= 0 AND $COLUMN_RATING <= 10),
                $COLUMN_REVIEW_TEXT TEXT,
                $COLUMN_REVIEW_DATE INTEGER NOT NULL,
                FOREIGN KEY ($COLUMN_MOVIE_ID) REFERENCES $TABLE_MOVIES($COLUMN_ID) ON DELETE CASCADE
            )
        """.trimIndent()

        db.execSQL(createMoviesTable)
        db.execSQL(createReviewsTable)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_REVIEWS")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_MOVIES")
        onCreate(db)
    }

    fun addMovie(movie: MovieItem): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, movie.title)
            put(COLUMN_TYPE, movie.type.name)
            put(COLUMN_STATUS, movie.status.name)
            put(COLUMN_GENRE, movie.genre)
            put(COLUMN_YEAR, movie.year)
            put(COLUMN_DURATION, movie.duration)
            put(COLUMN_ADDED_DATE, System.currentTimeMillis())
        }
        val id = db.insert(TABLE_MOVIES, null, values)
        db.close()
        return id
    }

    fun getAllMovies(): List<MovieItem> {
        val movies = mutableListOf<MovieItem>()
        val db = readableDatabase
        val cursor = db.query(
            TABLE_MOVIES,
            null,
            null,
            null,
            null,
            null,
            "$COLUMN_ADDED_DATE DESC"
        )

        if (cursor.moveToFirst()) {
            do {
                val movie = cursorToMovie(cursor)
                movies.add(movie)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return movies
    }

    fun getMovieById(id: Int): MovieItem? {
        val db = readableDatabase
        val cursor = db.query(
            TABLE_MOVIES,
            null,
            "$COLUMN_ID = ?",
            arrayOf(id.toString()),
            null,
            null,
            null
        )

        return if (cursor.moveToFirst()) {
            val movie = cursorToMovie(cursor)
            cursor.close()
            db.close()
            movie
        } else {
            cursor.close()
            db.close()
            null
        }
    }

    fun updateMovie(movie: MovieItem): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TITLE, movie.title)
            put(COLUMN_TYPE, movie.type.name)
            put(COLUMN_STATUS, movie.status.name)
            put(COLUMN_GENRE, movie.genre)
            put(COLUMN_YEAR, movie.year)
            put(COLUMN_DURATION, movie.duration)
        }

        val rowsAffected = db.update(
            TABLE_MOVIES,
            values,
            "$COLUMN_ID = ?",
            arrayOf(movie.id.toString())
        )
        db.close()
        return rowsAffected
    }

    fun deleteMovie(id: Int): Int {
        val db = writableDatabase
        val rowsDeleted = db.delete(
            TABLE_MOVIES,
            "$COLUMN_ID = ?",
            arrayOf(id.toString())
        )
        db.close()
        return rowsDeleted
    }

    fun addReview(movieId: Int, rating: Int, reviewText: String): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_MOVIE_ID, movieId)
            put(COLUMN_RATING, rating)
            put(COLUMN_REVIEW_TEXT, reviewText)
            put(COLUMN_REVIEW_DATE, System.currentTimeMillis())
        }
        val id = db.insert(TABLE_REVIEWS, null, values)
        db.close()
        return id
    }

    fun getReviewsForMovie(movieId: Int): Cursor {
        val db = readableDatabase
        return db.query(
            TABLE_REVIEWS,
            null,
            "$COLUMN_MOVIE_ID = ?",
            arrayOf(movieId.toString()),
            null,
            null,
            "$COLUMN_REVIEW_DATE DESC"
        )
    }

    fun updateReview(reviewId: Int, rating: Int, reviewText: String): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_RATING, rating)
            put(COLUMN_REVIEW_TEXT, reviewText)
            put(COLUMN_REVIEW_DATE, System.currentTimeMillis())
        }

        val rowsAffected = db.update(
            TABLE_REVIEWS,
            values,
            "$COLUMN_REVIEW_ID = ?",
            arrayOf(reviewId.toString())
        )
        db.close()
        return rowsAffected
    }

    fun deleteReview(reviewId: Int): Int {
        val db = writableDatabase
        val rowsDeleted = db.delete(
            TABLE_REVIEWS,
            "$COLUMN_REVIEW_ID = ?",
            arrayOf(reviewId.toString())
        )
        db.close()
        return rowsDeleted
    }

    fun getAverageRating(movieId: Int): Float {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT AVG($COLUMN_RATING) as avg_rating FROM $TABLE_REVIEWS WHERE $COLUMN_MOVIE_ID = ?",
            arrayOf(movieId.toString())
        )

        return if (cursor.moveToFirst()) {
            val avg = cursor.getFloat(cursor.getColumnIndexOrThrow("avg_rating"))
            cursor.close()
            db.close()
            avg
        } else {
            cursor.close()
            db.close()
            0f
        }
    }

    private fun cursorToMovie(cursor: Cursor): MovieItem {
        val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID))
        val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE))
        val type = ContentType.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)))
        val status = WatchStatus.valueOf(cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_STATUS)))
        val genre = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_GENRE))
        val year = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_YEAR))
        val duration = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION))

        return MovieItem(
            id = id,
            title = title,
            type = type,
            status = status,
            genre = genre,
            year = year,
            duration = duration
        ).apply {
            val avgRating = getAverageRating(id)
            this.rating = avgRating.toInt()
        }
    }

    fun getStatistics(): Map<String, Int> {
        val stats = mutableMapOf<String, Int>()
        val db = readableDatabase

        val cursorTotal = db.rawQuery("SELECT COUNT(*) as total FROM $TABLE_MOVIES", null)
        if (cursorTotal.moveToFirst()) {
            stats["totalMovies"] = cursorTotal.getInt(0)
        }
        cursorTotal.close()

        val cursorWatched = db.rawQuery(
            "SELECT COUNT(*) as watched FROM $TABLE_MOVIES WHERE $COLUMN_STATUS = ?",
            arrayOf(WatchStatus.WATCHED.name)
        )
        if (cursorWatched.moveToFirst()) {
            stats["watched"] = cursorWatched.getInt(0)
        }
        cursorWatched.close()

        val cursorWantToWatch = db.rawQuery(
            "SELECT COUNT(*) as want_to_watch FROM $TABLE_MOVIES WHERE $COLUMN_STATUS = ?",
            arrayOf(WatchStatus.WANT_TO_WATCH.name)
        )
        if (cursorWantToWatch.moveToFirst()) {
            stats["wantToWatch"] = cursorWantToWatch.getInt(0)
        }
        cursorWantToWatch.close()

        val cursorReviews = db.rawQuery("SELECT COUNT(*) as reviews FROM $TABLE_REVIEWS", null)
        if (cursorReviews.moveToFirst()) {
            stats["totalReviews"] = cursorReviews.getInt(0)
        }
        cursorReviews.close()

        db.close()
        return stats
    }
}