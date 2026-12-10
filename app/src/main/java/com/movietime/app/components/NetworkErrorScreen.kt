package com.movietime.app.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.movietime.app.R
import com.movietime.app.utils.NetworkUtils

/**
 * One shared, designed error page for every tab (Movies, Series, Anime,
 * Country). When the device is offline — or the failure looks like a
 * network problem (no host, connection refused, timeout, ...) — it shows
 * the offline graphic: a large soft-blue rounded container with a
 * CloudOff vector icon, a Persian title and subtitle, and a prominent
 * retry button. Any other failure keeps the previous behaviour: the
 * tab's own title plus the raw error message, in the same layout.
 *
 * Loading states are untouched: callers only show this when loading has
 * finished and the list is still empty.
 */
@Composable
fun NetworkErrorScreen(
    errorMessage: String?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    @StringRes titleRes: Int = R.string.failed_load_movies
) {
    val context = LocalContext.current
    val retryLabel = stringResource(R.string.retry)
    val offlineTitle = stringResource(R.string.no_connection_title)
    val offlineMessage = stringResource(R.string.no_connection_message)
    val genericTitle = stringResource(titleRes)

    // Re-checked whenever a new error arrives: offline when there is no
    // active network, or when the failure message itself is network-like
    // (server unreachable, DNS failure, timeout, ...).
    val isOffline = remember(errorMessage) {
        !NetworkUtils.isNetworkAvailable(context) ||
            NetworkUtils.isNetworkFailure(errorMessage)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
    ) {
        // Big graphic: soft-blue rounded container with a vector icon.
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isOffline) Icons.Default.CloudOff else Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(48.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isOffline) offlineTitle else genericTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (isOffline) offlineMessage else (errorMessage ?: genericTitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(onClick = onRetry) {
            Icon(
                imageVector = Icons.Default.Refresh,
                contentDescription = retryLabel,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(retryLabel)
        }
    }
}
