package com.movietime.app.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.DragInteraction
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.navigation.NavController
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.movietime.app.R
import com.movietime.app.data.model.Genre
import com.movietime.app.data.model.Movie
import com.movietime.app.data.model.Series
import com.movietime.app.utils.StorageUtils
import kotlinx.coroutines.delay

// One featured item: a movie or a series. The featured carousel mixes
// both — only movies and series, nothing else.
sealed interface FeaturedItem {
    val title: String
    val cover: String
    val image: String
    val year: Int
    val imdb: Double
    val genres: List<Genre>

    data class FeaturedMovie(val movie: Movie) : FeaturedItem {
        override val title get() = movie.title
        override val cover get() = movie.cover
        override val image get() = movie.image
        override val year get() = movie.year
        override val imdb get() = movie.imdb
        override val genres get() = movie.genres
    }

    data class FeaturedSeries(val series: Series) : FeaturedItem {
        override val title get() = series.title
        override val cover get() = series.cover
        override val image get() = series.image
        override val year get() = series.year
        override val imdb get() = series.imdb
        override val genres get() = series.genres
    }
}

// Auto-scrolling featured carousel: 5 daily suggestions — the newest and
// best-rated movies and series, picked fresh every day. Advances every
// 4 seconds; auto-advance pauses while the user is dragging
// (DragInteraction) and resumes when the drag ends. Page dots below show
// the current page. Tapping a page or its play button opens that title's
// detail screen. Shows nothing when there are no items.
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun FeaturedCarousel(
    items: List<FeaturedItem>,
    navController: NavController? = null
) {
    if (items.isEmpty()) return

    val pagerState = rememberPagerState(pageCount = { items.size })
    var userInteracting by remember { mutableStateOf(false) }

    // Track real user drags only: programmatic auto-scrolls do not emit
    // DragInteraction, so the auto-advance below is never cancelled by
    // its own animation.
    LaunchedEffect(pagerState) {
        pagerState.interactionSource.interactions.collect { interaction ->
            when (interaction) {
                is DragInteraction.Start -> userInteracting = true
                is DragInteraction.Stop -> userInteracting = false
                is DragInteraction.Cancel -> userInteracting = false
            }
        }
    }

    // Auto-advance loop keyed ONLY on userInteracting and list size — never
    // on currentPage: keying on currentPage cancelled animateScrollToPage
    // mid-flight (currentPage flips halfway through the animation), which
    // left the pager stuck between two pages.
    LaunchedEffect(userInteracting, items.size) {
        if (items.size <= 1) return@LaunchedEffect
        while (true) {
            delay(4000)
            if (!userInteracting) {
                val nextPage = (pagerState.currentPage + 1) % items.size
                pagerState.animateScrollToPage(nextPage)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(420.dp)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            FeaturedHero(
                item = items[page],
                navController = navController
            )
        }

        // Page indicator dots
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(items.size) { index ->
                Box(
                    modifier = Modifier
                        .size(
                            width = if (index == pagerState.currentPage) 18.dp else 8.dp,
                            height = 8.dp
                        )
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (index == pagerState.currentPage) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                Color.White.copy(alpha = 0.5f)
                            }
                        )
                )
            }
        }
    }
}

// Dark cinematic hero banner: large cover image, gradient into the page
// background, title, year + rating, and the MovieTime logo mark as the
// play button. One page of the featured carousel.
@Composable
fun FeaturedHero(
    item: FeaturedItem,
    navController: NavController? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val playLabel = stringResource(R.string.play)
    val featuredLabel = stringResource(R.string.featured)
    val newLabel = stringResource(R.string.badge_new)
    val ratingLabel = stringResource(R.string.rating)

    // Open the right detail screen for the item's kind.
    val openDetail: () -> Unit = {
        when (item) {
            is FeaturedItem.FeaturedMovie -> {
                StorageUtils.saveMovieToFile(context, item.movie)
                navController?.navigate("single_movie/${item.movie.id}")
            }
            is FeaturedItem.FeaturedSeries -> {
                StorageUtils.saveSeriesToFile(context, item.series)
                navController?.navigate("single_series/${item.series.id}")
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(420.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable { openDetail() }
    ) {
        androidx.compose.foundation.Image(
            painter = rememberAsyncImagePainter(
                ImageRequest.Builder(LocalContext.current)
                    .data(item.cover.ifEmpty { item.image })
                    .crossfade(true)
                    .build()
            ),
            contentDescription = item.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Gradient: transparent at the top, page background at the bottom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.35f),
                            MaterialTheme.colorScheme.background
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp)
        ) {
            // "New" badge (blue pill, like the mockup) next to the
            // featured label.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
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
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = featuredLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = item.title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = Color.White
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = item.year.toString(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = ratingLabel,
                    tint = Color.Yellow,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = String.format("%.1f", item.imdb),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Medium
                )
                if (item.genres.isNotEmpty()) {
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = item.genres.joinToString(", ") { it.title },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Play affordance: the MovieTime logo mark (red rounded square
            // with a white play arrow) plus the play label, not a bare
            // triangle button.
            Row(
                modifier = Modifier.clickable { openDetail() },
                verticalAlignment = Alignment.CenterVertically
            ) {
                MovieTimeLogo(
                    size = 44.dp,
                    cornerRadius = 12.dp,
                    contentDescription = playLabel
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = playLabel,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
        }
    }
}
