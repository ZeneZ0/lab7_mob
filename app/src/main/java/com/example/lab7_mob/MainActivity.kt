package com.example.lab7_mob

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.lab7_mob.database.DatabaseHelper
import com.example.lab7_mob.model.ContentType
import com.example.lab7_mob.model.MovieItem
import com.example.lab7_mob.model.WatchStatus

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MovieAppTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MovieAppWithDatabase()
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieAppWithDatabase() {
    val context = LocalContext.current
    val databaseHelper = remember { DatabaseHelper(context) }

    var movieTitle by remember { mutableStateOf("") }
    var selectedType by remember { mutableStateOf(ContentType.MOVIE) }
    var selectedStatus by remember { mutableStateOf(WatchStatus.WANT_TO_WATCH) }
    var showStatistics by remember { mutableStateOf(false) }

    // Загружаем фильмы из базы данных
    val movies = remember { mutableStateListOf<MovieItem>() }

    LaunchedEffect(Unit) {
        loadMoviesFromDatabase(databaseHelper, movies)
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Мои фильмы и сериалы",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    IconButton(onClick = { showStatistics = true }) {
                        Icon(Icons.Default.Info, contentDescription = "Статистика")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            // Поле ввода для названия
            OutlinedTextField(
                value = movieTitle,
                onValueChange = { movieTitle = it },
                label = { Text("Введите название фильма или сериала") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // RadioButton для выбора типа контента
            Text("Тип контента:", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedType == ContentType.MOVIE,
                        onClick = { selectedType = ContentType.MOVIE }
                    )
                    Text("Фильм", modifier = Modifier.padding(start = 4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedType == ContentType.SERIES,
                        onClick = { selectedType = ContentType.SERIES }
                    )
                    Text("Сериал", modifier = Modifier.padding(start = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // RadioButton для статуса просмотра
            Text("Статус просмотра:", style = MaterialTheme.typography.bodyMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedStatus == WatchStatus.WANT_TO_WATCH,
                        onClick = { selectedStatus = WatchStatus.WANT_TO_WATCH }
                    )
                    Text("Хочу посмотреть", modifier = Modifier.padding(start = 4.dp))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(
                        selected = selectedStatus == WatchStatus.WATCHED,
                        onClick = { selectedStatus = WatchStatus.WATCHED }
                    )
                    Text("Просмотрено", modifier = Modifier.padding(start = 4.dp))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Кнопка добавления
            Button(
                onClick = {
                    if (movieTitle.isNotBlank()) {
                        val newMovie = MovieItem(
                            id = 0,
                            title = movieTitle,
                            type = selectedType,
                            status = selectedStatus
                        )

                        val newId = databaseHelper.addMovie(newMovie).toInt()
                        if (newId != -1) {
                            movies.add(newMovie.copy(id = newId))
                            movieTitle = ""
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = movieTitle.isNotBlank()
            ) {
                Text("Добавить в список")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Список фильмов/сериалов
            Text(
                "Мой список (${movies.size}):",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            if (movies.isEmpty()) {
                Text(
                    "Список пустой. Добавьте первый фильм или сериал!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    items(
                        items = movies,
                        key = { it.id }
                    ) { movie ->
                        MovieItemCardWithDB(
                            movie = movie,
                            databaseHelper = databaseHelper,
                            onRemove = {
                                databaseHelper.deleteMovie(movie.id)
                                movies.remove(movie)
                            },
                            onStatusChange = { newStatus ->
                                databaseHelper.updateMovie(movie.copy(status = newStatus))
                                val index = movies.indexOf(movie)
                                movies[index] = movie.copy(status = newStatus)
                            }
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }

    // Диалог статистики
    if (showStatistics) {
        AlertDialog(
            onDismissRequest = { showStatistics = false },
            title = { Text("Статистика") },
            text = {
                val stats = databaseHelper.getStatistics()
                Column {
                    Text("Всего фильмов/сериалов: ${stats["totalMovies"] ?: 0}")
                    Text("Просмотрено: ${stats["watched"] ?: 0}")
                    Text("Хочу посмотреть: ${stats["wantToWatch"] ?: 0}")
                    Text("Всего отзывов: ${stats["totalReviews"] ?: 0}")
                }
            },
            confirmButton = {
                TextButton(onClick = { showStatistics = false }) {
                    Text("OK")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovieItemCardWithDB(
    movie: MovieItem,
    databaseHelper: DatabaseHelper,
    onRemove: () -> Unit,
    onStatusChange: (WatchStatus) -> Unit
) {
    var showReviewDialog by remember { mutableStateOf(false) }
    var rating by remember { mutableStateOf(0) }
    var reviewText by remember { mutableStateOf("") }

    Card(
        onClick = { showReviewDialog = true },
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = when (movie.status) {
                WatchStatus.WANT_TO_WATCH -> MaterialTheme.colorScheme.secondaryContainer
                WatchStatus.WATCHED -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
            }
        )
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    movie.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )

                if (movie.rating > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = "Рейтинг",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            "${movie.rating}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row {
                Text(
                    when (movie.type) {
                        ContentType.MOVIE -> "ФИЛЬМ"
                        ContentType.SERIES -> "СЕРИАЛ"
                        else -> "НЕИЗВЕСТНО"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(end = 8.dp)
                )

                Text(
                    when (movie.status) {
                        WatchStatus.WANT_TO_WATCH -> "Хочу посмотреть"
                        WatchStatus.WATCHED -> "Просмотрено"
                        else -> "НЕИЗВЕСТНО"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = when (movie.status) {
                        WatchStatus.WANT_TO_WATCH -> MaterialTheme.colorScheme.secondary
                        WatchStatus.WATCHED -> MaterialTheme.colorScheme.primary
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                IconButton(
                    onClick = {
                        onStatusChange(
                            if (movie.status == WatchStatus.WANT_TO_WATCH)
                                WatchStatus.WATCHED
                            else
                                WatchStatus.WANT_TO_WATCH
                        )
                    },
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Изменить статус",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = onRemove,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Удалить",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("Оставить отзыв") },
            text = {
                Column {
                    Text("Рейтинг (0-10):", modifier = Modifier.padding(bottom = 4.dp))

                    Row {
                        for (i in 1..10) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .padding(2.dp)
                            ) {
                                TextButton(
                                    onClick = { rating = i },
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    Text(
                                        "$i",
                                        color = if (rating == i) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        label = { Text("Текст отзыва") },
                        modifier = Modifier.fillMaxWidth(),
                        maxLines = 3
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (rating > 0) {
                            databaseHelper.addReview(movie.id, rating, reviewText)
                            showReviewDialog = false
                            reviewText = ""
                            rating = 0
                        }
                    },
                    enabled = rating > 0
                ) {
                    Text("Сохранить")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }
}

private fun loadMoviesFromDatabase(databaseHelper: DatabaseHelper, movies: MutableList<MovieItem>) {
    val dbMovies = databaseHelper.getAllMovies()
    movies.clear()
    movies.addAll(dbMovies)
}

@Composable
fun MovieAppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(content = content)
}

@Preview(showBackground = true)
@Composable
fun MovieAppWithDatabasePreview() {
    MovieAppTheme {
        MovieAppWithDatabase()
    }
}