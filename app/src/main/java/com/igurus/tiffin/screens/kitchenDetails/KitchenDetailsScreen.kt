package com.igurus.tiffin.screens.kitchenDetails

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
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
import org.koin.core.parameter.parametersOf

/**
 * Stateful route connecting [KitchenDetailsViewModel] to [KitchenDetailsScreen].
 */
@Composable
fun KitchenDetailsRoute(
    kitchenId: String,
    onBackClick: () -> Unit,
    onNavigateToAuth: () -> Unit = {},
    onNavigateToPaywall: () -> Unit = {},
    onNavigateToBookSlot: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: KitchenDetailsViewModel = koinViewModel(
        key = kitchenId,
        parameters = { parametersOf(kitchenId) }
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val destination by viewModel.bookSlotDestination.collectAsStateWithLifecycle()

    LaunchedEffect(destination) {
        when (destination) {
            BookSlotDestination.Auth -> {
                onNavigateToAuth()
                viewModel.consumeBookSlotDestination()
            }

            BookSlotDestination.Paywall -> {
                onNavigateToPaywall()
                viewModel.consumeBookSlotDestination()
            }

            BookSlotDestination.BookSlot -> {
                onNavigateToBookSlot()
                viewModel.consumeBookSlotDestination()
            }

            null -> Unit
        }
    }

    KitchenDetailsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onBookSlotClick = { viewModel.onBookSlotRequested() },
        onRetry = viewModel::retry,
        modifier = modifier
    )
}

/**
 * Stateless Kitchen Details screen displaying the kitchen summary,
 * its 7-day weekly menu, and a sticky Book Slot button.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitchenDetailsScreen(
    uiState: KitchenDetailsUiState,
    onBackClick: () -> Unit,
    onBookSlotClick: (Kitchen) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    val titleText = when (uiState) {
                        is KitchenDetailsUiState.Success -> uiState.kitchen.name
                        else -> "Kitchen details"
                    }
                    Text(
                        text = titleText,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        BackArrowIcon(
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            )
        },
        bottomBar = {
            if (uiState is KitchenDetailsUiState.Success) {
                BookSlotBottomBar(
                    pricePerTiffin = uiState.kitchen.pricePerTiffin,
                    onBookSlotClick = { onBookSlotClick(uiState.kitchen) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState) {
                KitchenDetailsUiState.Loading -> {
                    KitchenDetailsLoadingContent()
                }

                is KitchenDetailsUiState.Error -> {
                    KitchenDetailsErrorContent(
                        message = uiState.message,
                        onRetry = onRetry
                    )
                }

                is KitchenDetailsUiState.Success -> {
                    KitchenDetailsSuccessContent(kitchen = uiState.kitchen)
                }
            }
        }
    }
}

@Composable
private fun KitchenDetailsLoadingContent(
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
            text = "Loading weekly menu…",
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
    }
}

@Composable
private fun KitchenDetailsErrorContent(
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
            text = "Couldn't load kitchen details",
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
private fun KitchenDetailsSuccessContent(
    kitchen: Kitchen,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "kitchen_header") {
            KitchenSummaryCard(kitchen = kitchen)
        }

        item(key = "weekly_menu_header") {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 2.dp)
            ) {
                Text(
                    text = "Weekly Menu",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Lunch and dinner for all ${kitchen.weeklyMenu.size} days",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        items(
            items = kitchen.weeklyMenu,
            key = { it.day }
        ) { dailyMenu ->
            DailyMenuCard(dailyMenu = dailyMenu)
        }
    }
}

@Composable
private fun KitchenSummaryCard(
    kitchen: Kitchen,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(kitchen.kitchenImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "${kitchen.name} photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        DietaryIndicator(isVeg = kitchen.isVeg, size = 12.dp)
                        Text(
                            text = if (kitchen.isVeg) "Pure Veg" else "Non-Veg",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (kitchen.isVeg) VegIndicatorGreen else NonVegIndicatorRed
                        )
                    }
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = kitchen.name,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = kitchen.cuisine,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    InfoPill(text = "₹${kitchen.pricePerTiffin} / tiffin")
                    InfoPill(text = "${kitchen.weeklyMenu.size}-day menu")
                }
            }
        }
    }
}

@Composable
private fun InfoPill(
    text: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
    }
}

@Composable
private fun DailyMenuCard(
    dailyMenu: DailyMenu,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = dailyMenu.day,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(dailyMenu.dishImageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = "${dailyMenu.day} dish photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            MealRow(
                mealLabel = "LUNCH",
                description = dailyMenu.lunch,
                accentColor = MaterialTheme.colorScheme.primary
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 10.dp),
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )

            MealRow(
                mealLabel = "DINNER",
                description = dailyMenu.dinner,
                accentColor = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

@Composable
private fun MealRow(
    mealLabel: String,
    description: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(8.dp)
                .background(color = accentColor, shape = CircleShape)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = mealLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun BookSlotBottomBar(
    pricePerTiffin: Int,
    onBookSlotClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 0.dp
    ) {
        Column {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "₹$pricePerTiffin",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "per tiffin",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Button(
                    onClick = onBookSlotClick,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 32.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = "Book Slot",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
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
private fun BackArrowIcon(
    tint: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val strokeWidth = size.minDimension * 0.11f
        val midY = size.height / 2f
        val chevron = Path().apply {
            moveTo(size.width * 0.45f, size.height * 0.22f)
            lineTo(size.width * 0.18f, midY)
            lineTo(size.width * 0.45f, size.height * 0.78f)
        }
        drawPath(
            path = chevron,
            color = tint,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawLine(
            color = tint,
            start = Offset(size.width * 0.22f, midY),
            end = Offset(size.width * 0.85f, midY),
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

private val previewKitchen = Kitchen(
    id = "kitchen_1",
    name = "Annapurna Home Kitchen",
    cuisine = "North Indian",
    pricePerTiffin = 120,
    isVeg = true,
    rating = 4.8,
    kitchenImageUrl = "",
    cuisineImageUrl = "",
    weeklyMenu = listOf(
        DailyMenu(
            day = "Monday",
            lunch = "Dal Tadka, Jeera Rice, 4 Phulkas, Aloo Gobhi, Boondi Raita",
            dinner = "Paneer Butter Masala, 3 Tandoori Rotis, Green Salad",
            dishImageUrl = ""
        ),
        DailyMenu(
            day = "Tuesday",
            lunch = "Rajma Masala, Steamed Rice, 4 Rotis, Bhindi Fry",
            dinner = "Mix Veg Korma, 3 Laccha Parathas, Mint Chutney",
            dishImageUrl = ""
        ),
        DailyMenu(
            day = "Wednesday",
            lunch = "Kadhi Pakora, Jeera Rice, 4 Phulkas, Jeera Aloo",
            dinner = "Matar Paneer, 3 Tawa Parathas, Onion Salad",
            dishImageUrl = ""
        )
    )
)

@Preview(name = "Kitchen Details Success (Light)", showBackground = true)
@Composable
private fun KitchenDetailsLightPreview() {
    TiffinTheme(darkTheme = false) {
        KitchenDetailsScreen(
            uiState = KitchenDetailsUiState.Success(previewKitchen),
            onBackClick = {},
            onBookSlotClick = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Kitchen Details Success (Dark)", showBackground = true)
@Composable
private fun KitchenDetailsDarkPreview() {
    TiffinTheme(darkTheme = true) {
        KitchenDetailsScreen(
            uiState = KitchenDetailsUiState.Success(previewKitchen),
            onBackClick = {},
            onBookSlotClick = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Kitchen Details Loading", showBackground = true)
@Composable
private fun KitchenDetailsLoadingPreview() {
    TiffinTheme(darkTheme = false) {
        KitchenDetailsScreen(
            uiState = KitchenDetailsUiState.Loading,
            onBackClick = {},
            onBookSlotClick = {},
            onRetry = {}
        )
    }
}

@Preview(name = "Kitchen Details Error", showBackground = true)
@Composable
private fun KitchenDetailsErrorPreview() {
    TiffinTheme(darkTheme = false) {
        KitchenDetailsScreen(
            uiState = KitchenDetailsUiState.Error("Kitchen not found."),
            onBackClick = {},
            onBookSlotClick = {},
            onRetry = {}
        )
    }
}
