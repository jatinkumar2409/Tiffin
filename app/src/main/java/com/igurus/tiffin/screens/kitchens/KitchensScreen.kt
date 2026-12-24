package com.igurus.tiffin.screens.kitchens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.igurus.tiffin.models.DailyMenu
import com.igurus.tiffin.models.Kitchen
import com.igurus.tiffin.ui.theme.NonVegIndicatorRed
import com.igurus.tiffin.ui.theme.RatingGold
import com.igurus.tiffin.ui.theme.TiffinTheme
import com.igurus.tiffin.ui.theme.VegIndicatorGreen
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import org.koin.compose.viewmodel.koinViewModel

/**
 * Stateful route connecting [KitchensViewModel] to [KitchensScreen].
 */
@Composable
fun KitchensRoute(
    onKitchenClick: (Kitchen) -> Unit = {},
    onSignInClick: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: KitchensViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isLoggedIn by viewModel.isLoggedIn.collectAsStateWithLifecycle()

    KitchensScreen(
        uiState = uiState,
        isLoggedIn = isLoggedIn,
        onKitchenClick = onKitchenClick,
        onSignInClick = onSignInClick,
        onSignOutClick = viewModel::signOut,
        onRetry = viewModel::retry,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onVegOnlyChange = viewModel::onVegOnlyChange,
        onClearFilters = viewModel::clearFilters,
        modifier = modifier
    )
}

/**
 * Stateless Kitchens list screen handling Loading, Error, and Success (including empty) states.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchensScreen(
    uiState: KitchensUiState,
    onKitchenClick: (Kitchen) -> Unit,
    onRetry: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onVegOnlyChange: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    modifier: Modifier = Modifier,
    isLoggedIn: Boolean = false,
    onSignInClick: () -> Unit = {},
    onSignOutClick: () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Kitchens near you",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        if (uiState is KitchensUiState.Success) {
                            val label = if (uiState.hasActiveFilters) {
                                "${uiState.kitchens.size} of ${uiState.totalCount} home kitchens"
                            } else {
                                "${uiState.totalCount} home kitchens"
                            }
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    TextButton(
                        onClick = if (isLoggedIn) onSignOutClick else onSignInClick
                    ) {
                        Text(
                            text = if (isLoggedIn) "Sign Out" else "Sign In",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isLoggedIn) {
                                MaterialTheme.colorScheme.error
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState) {
                KitchensUiState.Loading -> {
                    KitchensLoadingContent()
                }

                is KitchensUiState.Error -> {
                    KitchensErrorContent(
                        message = uiState.message,
                        onRetry = onRetry
                    )
                }

                is KitchensUiState.Success -> {
                    KitchensSuccessContent(
                        uiState = uiState,
                        onKitchenClick = onKitchenClick,
                        onSearchQueryChange = onSearchQueryChange,
                        onVegOnlyChange = onVegOnlyChange,
                        onClearFilters = onClearFilters,
                        onRetry = onRetry
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchensLoadingContent(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Loading kitchens near you…",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Fetching today's menus and ratings",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun KitchensErrorContent(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.errorContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                ErrorExclamationIcon(
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(30.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Couldn't load kitchens",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        Button(onClick = onRetry) {
            Text(text = "Retry")
        }
    }
}

@Composable
private fun KitchensSuccessContent(
    uiState: KitchensUiState.Success,
    onKitchenClick: (Kitchen) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onVegOnlyChange: (Boolean) -> Unit,
    onClearFilters: () -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Search & Filter header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = {
                    Text(
                        text = "Search kitchen or cuisine",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                },
                leadingIcon = {
                    SearchMagnifierIcon(
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        TextButton(onClick = { onSearchQueryChange("") }) {
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                )
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = uiState.vegOnly,
                    onClick = { onVegOnlyChange(!uiState.vegOnly) },
                    label = { Text(text = "Pure Veg") },
                    leadingIcon = {
                        DietaryIndicator(isVeg = true, size = 14.dp)
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                )

                if (uiState.hasActiveFilters) {
                    TextButton(onClick = onClearFilters) {
                        Text(text = "Reset filters")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        if (uiState.isEmpty) {
            KitchensEmptyContent(
                hasActiveFilters = uiState.hasActiveFilters,
                onClearFilters = onClearFilters,
                onReload = onRetry
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                items(
                    items = uiState.kitchens,
                    key = { it.id }
                ) { kitchen ->
                    KitchenCard(
                        kitchen = kitchen,
                        onClick = { onKitchenClick(kitchen) }
                    )
                }
            }
        }
    }
}

@Composable
private fun KitchensEmptyContent(
    hasActiveFilters: Boolean,
    onClearFilters: () -> Unit,
    onReload: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Surface(
            modifier = Modifier.size(64.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                SearchMagnifierIcon(
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = if (hasActiveFilters) "No matching kitchens" else "No kitchens available",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onBackground
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (hasActiveFilters) {
                "Try clearing your search or veg filter to see all kitchens."
            } else {
                "We couldn't find any kitchens right now."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(20.dp))
        if (hasActiveFilters) {
            OutlinedButton(onClick = onClearFilters) {
                Text(text = "Reset filters")
            }
        } else {
            Button(onClick = onReload) {
                Text(text = "Reload")
            }
        }
    }
}

@Composable
private fun KitchenCard(
    kitchen: Kitchen,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(kitchen.kitchenImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "${kitchen.name} kitchen photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Rating badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        StarIcon(
                            tint = RatingGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = kitchen.rating.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Veg / Non-Veg badge
                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DietaryIndicator(isVeg = kitchen.isVeg, size = 12.dp)
                        Text(
                            text = if (kitchen.isVeg) "Veg" else "Non-Veg",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (kitchen.isVeg) VegIndicatorGreen else NonVegIndicatorRed
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kitchen.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = kitchen.cuisine,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.End
                    ) {
                        Text(
                            text = "₹${kitchen.pricePerTiffin}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "per tiffin",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DietaryIndicator(
    isVeg: Boolean,
    size: Dp,
    modifier: Modifier = Modifier
) {
    val accent = if (isVeg) VegIndicatorGreen else NonVegIndicatorRed
    val label = if (isVeg) "Vegetarian" else "Non-vegetarian"
    Box(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = label }
            .border(width = 1.5.dp, color = accent, shape = RoundedCornerShape(3.dp)),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(size * 0.48f)
                .background(color = accent, shape = CircleShape)
        )
    }
}

@Composable
private fun StarIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val outerRadius = size.minDimension / 2f
        val innerRadius = outerRadius * 0.45f
        val path = Path()
        for (i in 0 until 10) {
            val radius = if (i % 2 == 0) outerRadius else innerRadius
            val angle = (i * 36.0 - 90.0) * PI / 180.0
            val x = center.x + (radius * cos(angle)).toFloat()
            val y = center.y + (radius * sin(angle)).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        drawPath(path = path, color = tint)
    }
}

@Composable
private fun SearchMagnifierIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.13f
        val circleRadius = size.minDimension * 0.34f
        val circleCenter = Offset(size.width * 0.42f, size.height * 0.42f)
        drawCircle(
            color = tint,
            radius = circleRadius,
            center = circleCenter,
            style = Stroke(width = strokeWidth)
        )
        drawLine(
            color = tint,
            start = Offset(circleCenter.x + circleRadius * 0.72f, circleCenter.y + circleRadius * 0.72f),
            end = Offset(size.width * 0.9f, size.height * 0.9f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
    }
}

@Composable
private fun ErrorExclamationIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.12f
        drawLine(
            color = tint,
            start = Offset(size.width / 2f, size.height * 0.2f),
            end = Offset(size.width / 2f, size.height * 0.62f),
            strokeWidth = strokeWidth,
            cap = StrokeCap.Round
        )
        drawCircle(
            color = tint,
            radius = strokeWidth * 0.6f,
            center = Offset(size.width / 2f, size.height * 0.8f)
        )
    }
}

private val previewKitchens = listOf(
    Kitchen(
        id = "kitchen_1",
        name = "Annapurna Home Kitchen",
        cuisine = "North Indian",
        pricePerTiffin = 120,
        isVeg = true,
        rating = 4.8,
        kitchenImageUrl = "",
        cuisineImageUrl = "",
        weeklyMenu = listOf(
            DailyMenu("Monday", "Dal Tadka, Jeera Rice, 4 Phulkas", "Paneer Butter Masala, 3 Rotis", "")
        )
    ),
    Kitchen(
        id = "kitchen_2",
        name = "Spice Route Meals",
        cuisine = "Mughlai & Tandoor",
        pricePerTiffin = 160,
        isVeg = false,
        rating = 4.6,
        kitchenImageUrl = "",
        cuisineImageUrl = "",
        weeklyMenu = listOf(
            DailyMenu("Monday", "Chicken Curry, Rice, 3 Rotis", "Egg Biryani, Raita", "")
        )
    )
)

@Preview(name = "Kitchens Success (Light)", showBackground = true)
@Composable
private fun KitchensSuccessLightPreview() {
    TiffinTheme(darkTheme = false) {
        KitchensScreen(
            uiState = KitchensUiState.Success(kitchens = previewKitchens),
            onKitchenClick = {},
            onRetry = {},
            onSearchQueryChange = {},
            onVegOnlyChange = {},
            onClearFilters = {}
        )
    }
}

@Preview(name = "Kitchens Success (Dark)", showBackground = true)
@Composable
private fun KitchensSuccessDarkPreview() {
    TiffinTheme(darkTheme = true) {
        KitchensScreen(
            uiState = KitchensUiState.Success(kitchens = previewKitchens),
            isLoggedIn = true,
            onKitchenClick = {},
            onRetry = {},
            onSearchQueryChange = {},
            onVegOnlyChange = {},
            onClearFilters = {}
        )
    }
}

@Preview(name = "Kitchens Loading", showBackground = true)
@Composable
private fun KitchensLoadingPreview() {
    TiffinTheme(darkTheme = false) {
        KitchensScreen(
            uiState = KitchensUiState.Loading,
            onKitchenClick = {},
            onRetry = {},
            onSearchQueryChange = {},
            onVegOnlyChange = {},
            onClearFilters = {}
        )
    }
}

@Preview(name = "Kitchens Error", showBackground = true)
@Composable
private fun KitchensErrorPreview() {
    TiffinTheme(darkTheme = false) {
        KitchensScreen(
            uiState = KitchensUiState.Error("Failed to parse kitchens.json"),
            onKitchenClick = {},
            onRetry = {},
            onSearchQueryChange = {},
            onVegOnlyChange = {},
            onClearFilters = {}
        )
    }
}

@Preview(name = "Kitchens Empty Filtered", showBackground = true)
@Composable
private fun KitchensEmptyPreview() {
    TiffinTheme(darkTheme = false) {
        KitchensScreen(
            uiState = KitchensUiState.Success(
                kitchens = emptyList(),
                totalCount = 12,
                searchQuery = "Sushi",
                vegOnly = true
            ),
            onKitchenClick = {},
            onRetry = {},
            onSearchQueryChange = {},
            onVegOnlyChange = {},
            onClearFilters = {}
        )
    }
}
