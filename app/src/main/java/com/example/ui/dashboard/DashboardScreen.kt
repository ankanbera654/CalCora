package com.example.ui.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.UserSettings
import com.example.ui.navigation.ToolCatalog
import com.example.ui.navigation.ToolItem

private data class MainSectionTile(
  val toolId: String,
  val title: String,
  val subtitle: String,
  val icon: ImageVector,
)

@Composable
fun DashboardScreen(
  settings: UserSettings,
  historyCount: Int,
  onOpenTool: (String) -> Unit,
  onToggleFavorite: (String) -> Unit,
  onTogglePin: (String) -> Unit,
  onOpenSettings: () -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }

  val mainSections = remember(historyCount) {
    listOf(
      MainSectionTile("normal_calc", "Normal Calculator", "Arithmetic, %, memory", Icons.Rounded.Calculate),
      MainSectionTile("scientific_calc", "Scientific Calculator", "Trig, log, powers, roots", Icons.Rounded.Science),
      MainSectionTile("unit_converter", "Unit Converter", "16 measurement categories", Icons.Rounded.Straighten),
      MainSectionTile("bmi", "Health Calculator", "BMI, BMR, calories, water", Icons.Rounded.MonitorHeart),
      MainSectionTile("date_diff", "Date Calculator", "Age, diff, countdown, workdays", Icons.Rounded.CalendarMonth),
      MainSectionTile("emi", "Financial Calculator", "EMI, interest, GST, tip, savings", Icons.Rounded.AccountBalance),
      MainSectionTile("math_percentage", "Mathematics Tools", "Primes, LCM/GCD, bases, fractions", Icons.Rounded.Functions),
      MainSectionTile("history", "Calculation History", "$historyCount saved calculations", Icons.Rounded.History),
    )
  }

  val pinnedTools = remember(settings.pinnedToolIds) {
    settings.pinnedToolIds.mapNotNull { ToolCatalog.findById(it) }
  }
  val favoriteTools = remember(settings.favoriteToolIds) {
    settings.favoriteToolIds.mapNotNull { ToolCatalog.findById(it) }
  }
  val recentTools = remember(settings.recentToolIds) {
    settings.recentToolIds.mapNotNull { ToolCatalog.findById(it) }
  }
  val searchResults = remember(searchQuery) {
    if (searchQuery.isBlank()) emptyList() else ToolCatalog.search(searchQuery)
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    contentAlignment = Alignment.TopCenter,
  ) {
    val isWide = maxWidth >= 600.dp
    val columns = if (maxWidth >= 900.dp) 4 else 2

    LazyColumn(
      modifier = Modifier
        .widthIn(max = 960.dp)
        .fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      // Minimal Top Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column {
            Text(
              text = "CalCora",
              style = MaterialTheme.typography.headlineLarge,
              color = MaterialTheme.colorScheme.onBackground,
            )
            Text(
              text = "All-in-one everyday calculator",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          IconButton(
            onClick = onOpenSettings,
            modifier = Modifier.testTag("dashboard_settings_btn"),
          ) {
            Icon(Icons.Rounded.Settings, contentDescription = "Settings")
          }
        }
      }

      // Search Bar
      item {
        OutlinedTextField(
          value = searchQuery,
          onValueChange = { searchQuery = it },
          placeholder = { Text("Search any calculator or converter...") },
          leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
          trailingIcon = {
            if (searchQuery.isNotEmpty()) {
              IconButton(onClick = { searchQuery = "" }) {
                Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
              }
            }
          },
          singleLine = true,
          shape = RoundedCornerShape(16.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_search_input"),
        )
      }

      if (searchQuery.isNotBlank()) {
        if (searchResults.isEmpty()) {
          item {
            Surface(
              shape = RoundedCornerShape(16.dp),
              color = MaterialTheme.colorScheme.surface,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = "No tools matching \"$searchQuery\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(20.dp),
              )
            }
          }
        } else {
          items(searchResults, key = { it.id }) { tool ->
            SearchResultRow(
              tool = tool,
              isFavorite = tool.id in settings.favoriteToolIds,
              isPinned = tool.id in settings.pinnedToolIds,
              onClick = { onOpenTool(tool.id) },
              onToggleFavorite = { onToggleFavorite(tool.id) },
              onTogglePin = { onTogglePin(tool.id) },
            )
          }
        }
      } else {
        // Pinned Quick-Access Shortcuts
        if (pinnedTools.isNotEmpty()) {
          item {
            SectionHeader("Quick Shortcuts")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              pinnedTools.forEach { tool ->
                ShortcutChipCard(tool = tool, onClick = { onOpenTool(tool.id) })
              }
            }
          }
        }

        // Main 8 Dashboard Sections
        item {
          SectionHeader("Calculators & Tools")
          Spacer(modifier = Modifier.height(10.dp))
          val rows = mainSections.chunked(columns)
          Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            rows.forEach { rowItems ->
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                rowItems.forEach { tile ->
                  MainSectionCard(
                    tile = tile,
                    onClick = { onOpenTool(tile.toolId) },
                    modifier = Modifier.weight(1f),
                  )
                }
                repeat(columns - rowItems.size) {
                  Spacer(modifier = Modifier.weight(1f))
                }
              }
            }
          }
        }

        // Recently Used
        if (recentTools.isNotEmpty()) {
          item {
            SectionHeader("Recently Used")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              recentTools.forEach { tool ->
                CompactToolPill(tool = tool, onClick = { onOpenTool(tool.id) })
              }
            }
          }
        }

        // Favorite Tools
        if (favoriteTools.isNotEmpty()) {
          item {
            SectionHeader("Favorites")
            Spacer(modifier = Modifier.height(8.dp))
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              favoriteTools.forEach { tool ->
                CompactToolPill(tool = tool, onClick = { onOpenTool(tool.id) })
              }
            }
          }
        }
      }

      item { Spacer(modifier = Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun SectionHeader(title: String) {
  Text(
    text = title,
    style = MaterialTheme.typography.titleMedium,
    color = MaterialTheme.colorScheme.onBackground,
  )
}

@Composable
private fun ShortcutChipCard(tool: ToolItem, onClick: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.primaryContainer,
    modifier = Modifier
      .clip(RoundedCornerShape(14.dp))
      .clickable(onClick = onClick)
      .testTag("shortcut_${tool.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = tool.icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = tool.title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun MainSectionCard(
  tile: MainSectionTile,
  onClick: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .clip(RoundedCornerShape(18.dp))
      .clickable(onClick = onClick)
      .testTag("section_${tile.toolId}"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Box(
        modifier = Modifier
          .size(40.dp)
          .clip(CircleShape)
          .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
      ) {
        Icon(
          imageVector = tile.icon,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onPrimaryContainer,
          modifier = Modifier.size(22.dp),
        )
      }
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = tile.title,
          style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = tile.subtitle,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }
  }
}

@Composable
private fun CompactToolPill(tool: ToolItem, onClick: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier
      .clip(RoundedCornerShape(12.dp))
      .clickable(onClick = onClick),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = tool.icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(16.dp),
      )
      Spacer(modifier = Modifier.width(6.dp))
      Text(
        text = tool.title,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun SearchResultRow(
  tool: ToolItem,
  isFavorite: Boolean,
  isPinned: Boolean,
  onClick: () -> Unit,
  onToggleFavorite: () -> Unit,
  onTogglePin: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 1.dp,
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick)
      .testTag("search_result_${tool.id}"),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Icon(
        imageVector = tool.icon,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
        modifier = Modifier.size(24.dp),
      )
      Spacer(modifier = Modifier.width(12.dp))
      Column(modifier = Modifier.weight(1f)) {
        Text(tool.title, style = MaterialTheme.typography.titleSmall)
        Text(
          "${tool.category.title} • ${tool.subtitle}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      IconButton(onClick = onTogglePin) {
        Icon(
          imageVector = Icons.Rounded.PushPin,
          contentDescription = if (isPinned) "Unpin shortcut" else "Pin shortcut",
          tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          modifier = Modifier.size(20.dp),
        )
      }
      IconButton(onClick = onToggleFavorite) {
        Icon(
          imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
          contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
          tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.size(20.dp),
        )
      }
    }
  }
}
