package com.example.ui.history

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.HistoryEntity
import com.example.ui.components.FeedbackHelper
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HistoryScreen(
  history: List<HistoryEntity>,
  onToggleFavorite: (Long, Boolean) -> Unit,
  onDelete: (Long) -> Unit,
  onClearAll: () -> Unit,
  onUseExpression: (String) -> Unit,
) {
  var searchQuery by remember { mutableStateOf("") }
  var favoritesOnly by remember { mutableStateOf(false) }
  var showClearConfirm by remember { mutableStateOf(false) }
  val context = LocalContext.current

  val filtered = remember(history, searchQuery, favoritesOnly) {
    history.filter { item ->
      val matchesFav = !favoritesOnly || item.isFavorite
      val q = searchQuery.trim().lowercase()
      val matchesSearch = q.isEmpty() ||
        item.expression.lowercase().contains(q) ||
        item.result.lowercase().contains(q) ||
        item.category.lowercase().contains(q)
      matchesFav && matchesSearch
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 800.dp)
        .fillMaxSize()
        .padding(horizontal = 16.dp, vertical = 10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = "Calculation History",
          style = MaterialTheme.typography.headlineMedium,
          color = MaterialTheme.colorScheme.onBackground,
        )
        if (history.isNotEmpty()) {
          IconButton(
            onClick = { showClearConfirm = true },
            modifier = Modifier.testTag("history_clear_all_btn"),
          ) {
            Icon(Icons.Rounded.DeleteSweep, contentDescription = "Clear all history", tint = MaterialTheme.colorScheme.error)
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))

      OutlinedTextField(
        value = searchQuery,
        onValueChange = { searchQuery = it },
        placeholder = { Text("Search expressions or results...") },
        leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
        trailingIcon = {
          if (searchQuery.isNotEmpty()) {
            IconButton(onClick = { searchQuery = "" }) {
              Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(8.dp))

      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
          selected = !favoritesOnly,
          onClick = { favoritesOnly = false },
          label = { Text("All (${history.size})") },
        )
        FilterChip(
          selected = favoritesOnly,
          onClick = { favoritesOnly = true },
          label = { Text("Favorites (${history.count { it.isFavorite }})") },
        )
      }

      Spacer(modifier = Modifier.height(8.dp))

      if (filtered.isEmpty()) {
        Box(
          modifier = Modifier.fillMaxSize(),
          contentAlignment = Alignment.Center,
        ) {
          Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
              imageVector = Icons.Rounded.History,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
              modifier = Modifier.size(56.dp),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
              text = if (favoritesOnly) "No favorite calculations yet" else "No calculation history yet",
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
              text = "Completed calculations appear here automatically.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      } else {
        LazyColumn(
          contentPadding = PaddingValues(bottom = 16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          items(filtered, key = { it.id }) { item ->
            HistoryItemCard(
              item = item,
              onUse = { onUseExpression(item.expression) },
              onCopy = { FeedbackHelper.copyToClipboard(context, "Result", item.result) },
              onShare = { FeedbackHelper.shareText(context, "Calculation", "${item.expression} = ${item.result}") },
              onToggleFavorite = { onToggleFavorite(item.id, item.isFavorite) },
              onDelete = { onDelete(item.id) },
            )
          }
        }
      }
    }
  }

  if (showClearConfirm) {
    AlertDialog(
      onDismissRequest = { showClearConfirm = false },
      title = { Text("Clear all history?") },
      text = { Text("This will permanently remove all saved calculation records.") },
      confirmButton = {
        TextButton(
          onClick = {
            onClearAll()
            showClearConfirm = false
          }
        ) { Text("Clear All", color = MaterialTheme.colorScheme.error) }
      },
      dismissButton = {
        TextButton(onClick = { showClearConfirm = false }) { Text("Cancel") }
      },
    )
  }
}

@Composable
private fun HistoryItemCard(
  item: HistoryEntity,
  onUse: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onToggleFavorite: () -> Unit,
  onDelete: () -> Unit,
) {
  val dateStr = remember(item.timestamp) {
    SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(item.timestamp))
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onUse),
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.surfaceVariant,
        ) {
          Text(
            text = item.category,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
          )
        }
        Text(
          text = dateStr,
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Spacer(modifier = Modifier.height(6.dp))

      Text(
        text = item.expression,
        style = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      Text(
        text = "= ${item.result}",
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
        ),
        color = MaterialTheme.colorScheme.primary,
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
      ) {
        IconButton(onClick = onToggleFavorite, modifier = Modifier.size(38.dp)) {
          Icon(
            imageVector = if (item.isFavorite) Icons.Rounded.Star else Icons.Rounded.StarBorder,
            contentDescription = "Favorite calculation",
            tint = if (item.isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
          )
        }
        IconButton(onClick = onCopy, modifier = Modifier.size(38.dp)) {
          Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onShare, modifier = Modifier.size(38.dp)) {
          Icon(Icons.Rounded.Share, contentDescription = "Share result", modifier = Modifier.size(18.dp))
        }
        IconButton(onClick = onDelete, modifier = Modifier.size(38.dp)) {
          Icon(Icons.Rounded.Delete, contentDescription = "Delete record", modifier = Modifier.size(18.dp))
        }
      }
    }
  }
}
