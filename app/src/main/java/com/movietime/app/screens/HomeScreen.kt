package com.movietime.app.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.movietime.app.R
import com.movietime.app.components.MovieTimeLogo
import com.movietime.app.data.model.Movie
import com.movietime.app.data.model.Series
import com.movietime.app.navigation.AppScreens
import com.movietime.app.ui.home.HomeViewModel
import com.movietime.app.utils.StorageUtils

// Home dashboard, matching the new mockup: a header with the MovieTime
// logo, a bell and an avatar; a light-blue "پیشنهاد امروز" card with the
// newest movie; then horizontally scrolling "ترند این هفته" and
// "فیلم‌های اکشن" poster rows. All data is real (see HomeViewModel).
// The movies grid itself is untouched and stays the فیلم‌ها tab.
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    navController: NavController? = null
) {
    val suggestion = viewModel.suggestion
    val dailySuggestions = viewModel.dailySuggestions
    val trendingMovies = viewModel.trendingMovies
    val actionMovies = viewModel.actionMovies
    val newSeries = viewModel.newSeries
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage

    val trendingTitle = stringResource(R.string.trending_this_week)
    val actionTitle = stringResource(R.string.action_movies)
    val newSeriesTitle = stringResource(R.string.new_series)
    val searchHint = stringResource(R.string.search_hint_home)

    when {
        isLoading && suggestion == null && trendingMovies.isEmpty() && actionMovies.isEmpty() && newSeries.isEmpty() -> {
            LoadingScreen()
        }
        errorMessage != null && suggestion == null && trendingMovies.isEmpty() && actionMovies.isEmpty() && newSeries.isEmpty() -> {
            ErrorScreen(
                errorMessage = errorMessage,
                onRetry = { viewModel.retry() }
            )
        }
        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                item {
                    HomeHeader(navController = navController)
                }

                // Search bar, like the mockup: tapping it opens the
                // search tab. It only looks like a text field; typing
                // happens on the search screen itself.
                item {
                    HomeSearchBar(
                        hint = searchHint,
                        onClick = {
                            navController?.navigate(AppScreens.Search.route) {
                                launchSingleTop = true
                            }
                        }
                    )
                }

                // Featured carousel (پیشنهاد ویژه): the 5 daily suggestions,
                // auto-scrolling, right at the top of the home page so users
                // see it first.
                if (dailySuggestions.isNotEmpty()) {
                    item {
                        FeaturedCarousel(
                            movies = dailySuggestions,
                            navController = navController
                        )
                    }
                }

                if (suggestion != null) {
                    item {
                        SuggestionCard(movie = suggestion, navController = navController)
                    }
                }

                if (trendingMovies.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = trendingTitle,
                            onViewAll = {
                                navController?.navigate(AppScreens.Movies.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    item {
                        PosterRow(movies = trendingMovies, navController = navController)
                    }
                }

                if (actionMovies.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = actionTitle,
                            onViewAll = {
                                navController?.navigate(AppScreens.Movies.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    item {
                        PosterRow(movies = actionMovies, navController = navController)
                    }
                }

                if (newSeries.isNotEmpty()) {
                    item {
                        SectionHeader(
                            title = newSeriesTitle,
                            onViewAll = {
                                navController?.navigate(AppScreens.Series.route) {
                                    launchSingleTop = true
                                }
                            }
                        )
                    }
                    item {
                        SeriesPosterRow(series = newSeries, navController = navController)
                    }
                }

                // Bottom breathing room above the bottom navigation.
                item {
                    Spacer(modifier = Modifier.height(4.dp))
                }
            }
        }
    }
}

// Search bar on top of the home screen, like the mockup: a light
// surfaceVariant field with a search icon and a hint. It is a button
// in practice — tapping it opens the search tab.
@Composable
private fun HomeSearchBar(hint: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = hint,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Header: the MovieTime logo mark + bold primary "مووی‌تایم" on the
// right (row start in RTL); avatar circle on the left (row end), which
// opens Settings. There are no notifications in the app (no push
// service), so there is no bell here.
@Composable
private fun HomeHeader(navController: NavController?) {
    val appName = stringResource(R.string.app_name)
    val settingsLabel = stringResource(R.string.settings)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MovieTimeLogo(
                size = 40.dp,
                cornerRadius = 10.dp
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = appName,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.primary
            )
        }

        // Avatar on the left (row end in RTL); opens Settings.
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { navController?.navigate(AppScreens.Settings.route) },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = settingsLabel,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(26.dp)
            )
        }
    }
}

// "پیشنهاد امروز": light-blue card (primary at 10% alpha) with the
// newest movie — text on the right, poster on the visual left, and a
// "ویژه" badge on the poster. Tapping opens the movie's detail screen.
@Composable
private fun SuggestionCard(movie: Movie, navController: NavController?) {
    val context = LocalContext.current
    val newLabel = stringResource(R.string.badge_new)
    val ratingLabel = stringResource(R.string.rating)
    val suggestionTitle = stringResource(R.string.suggestion_today)
    val newMovieText = stringResource(R.string.new_movie, movie.title)
    val ratingText = "${stringResource(R.string.rating)} " +
        "${String.format("%.1f", movie.imdb)} • ${movie.year}"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                StorageUtils.saveMovieToFile(context, movie)
                navController?.navigate("single_movie/${movie.id}")
            },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Text on the right (row start in RTL).
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = suggestionTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = newMovieText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = ratingLabel,
                        tint = Color.Yellow,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = ratingText,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Poster on the visual left (row end in RTL).
            Box(
                modifier = Modifier
                    .width(120.dp)
                    .height(170.dp)
            ) {
                Image(
                    painter = rememberAsyncImagePainter(
                        ImageRequest.Builder(LocalContext.current)
                            .data(movie.cover.ifEmpty { movie.image })
                            .crossfade(true)
                            .build()
                    ),
                    contentDescription = movie.title,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
                // "ویژه" badge at the poster's visual top-left corner
                // (TopEnd in RTL).
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(horizontal = 8.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = newLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// Section title on the right, blue "مشاهده همه" link on the left.
@Composable
private fun SectionHeader(title: String, onViewAll: () -> Unit) {
    val viewAllLabel = stringResource(R.string.view_all)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
        Row(
            modifier = Modifier.clickable { onViewAll() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = viewAllLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Icon(
                imageVector = Icons.Default.ChevronLeft,
                contentDescription = viewAllLabel,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

// Horizontally scrolling poster row, like the mockup's trending and
// action sections.
@Composable
private fun PosterRow(movies: List<Movie>, navController: NavController?) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(movies, key = { movie -> movie.id }) { movie ->
            HomePosterCard(movie = movie, navController = navController)
        }
    }
}

// Horizontally scrolling poster row for series, like the movie rows.
@Composable
private fun SeriesPosterRow(series: List<Series>, navController: NavController?) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .height(210.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(series, key = { item -> item.id }) { item ->
            HomeSeriesPosterCard(series = item, navController = navController)
        }
    }
}

// One series poster card: same look as the movie poster card (dark
// rating badge at the visual top-left corner, title at the bottom over
// a dark gradient). Tapping opens the series' detail screen.
@Composable
private fun HomeSeriesPosterCard(series: Series, navController: NavController?) {
    val context = LocalContext.current
    val ratingLabel = stringResource(R.string.rating)

    Box(
        modifier = Modifier
            .width(140.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                StorageUtils.saveSeriesToFile(context, series)
                navController?.navigate("single_series/${series.id}")
            }
    ) {
        Image(
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(series.image)
                    .crossfade(true)
                    .build()
            ),
            contentDescription = series.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark gradient so the title stays readable.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // Rating badge: dark pill with a star, at the visual top-left
        // corner of the poster (TopEnd in RTL), like the mockup.
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            shape = RoundedCornerShape(50.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black.copy(alpha = 0.7f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = ratingLabel,
                    tint = Color.Yellow,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", series.imdb),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Text(
            text = series.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}
@Composable
private fun HomePosterCard(movie: Movie, navController: NavController?) {
    val context = LocalContext.current
    val ratingLabel = stringResource(R.string.rating)

    Box(
        modifier = Modifier
            .width(140.dp)
            .height(210.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable {
                StorageUtils.saveMovieToFile(context, movie)
                navController?.navigate("single_movie/${movie.id}")
            }
    ) {
        Image(
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(movie.image)
                    .crossfade(true)
                    .build()
            ),
            contentDescription = movie.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Dark gradient so the title stays readable.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.75f)
                        )
                    )
                )
        )

        // Rating badge: dark pill with a star, at the visual top-left
        // corner of the poster (TopEnd in RTL), like the mockup.
        Card(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp),
            shape = RoundedCornerShape(50.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.Black.copy(alpha = 0.7f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = ratingLabel,
                    tint = Color.Yellow,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", movie.imdb),
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Text(
            text = movie.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = Color.White,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}
