package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun ToolScreenContainer(
  title: String,
  onBack: (() -> Unit)? = null,
  isFavorite: Boolean? = null,
  onToggleFavorite: (() -> Unit)? = null,
  isPinned: Boolean? = null,
  onTogglePin: (() -> Unit)? = null,
  content: @Composable ColumnScope.() -> Unit,
) {
  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background),
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      if (onBack != null) {
        IconButton(onClick = onBack, modifier = Modifier.testTag("tool_back_btn")) {
          Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back")
        }
      }
      Text(
        text = title,
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onBackground,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
          .weight(1f)
          .padding(horizontal = if (onBack == null) 4.dp else 0.dp),
      )
      if (isPinned != null && onTogglePin != null) {
        IconButton(onClick = onTogglePin) {
          Icon(
            imageVector = if (isPinned) Icons.Rounded.PushPin else Icons.Rounded.BookmarkBorder,
            contentDescription = if (isPinned) "Unpin shortcut" else "Pin shortcut",
            tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
      if (isFavorite != null && onToggleFavorite != null) {
        IconButton(onClick = onToggleFavorite) {
          Icon(
            imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
            contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
            tint = if (isFavorite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }

    Box(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState()),
      contentAlignment = Alignment.TopCenter,
    ) {
      Column(
        modifier = Modifier
          .widthIn(max = 760.dp)
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
      )
    }
  }
}

@Composable
fun <T> ToolSelectorChips(
  items: List<T>,
  selected: T,
  labelOf: (T) -> String,
  onSelect: (T) -> Unit,
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    items.forEach { item ->
      FilterChip(
        selected = item == selected,
        onClick = { onSelect(item) },
        label = { Text(labelOf(item), maxLines = 1) },
      )
    }
  }
}

@Composable
fun NumericInputField(
  value: String,
  onValueChange: (String) -> Unit,
  label: String,
  suffix: String? = null,
  modifier: Modifier = Modifier,
  allowNegative: Boolean = false,
  isInteger: Boolean = false,
  testTagName: String = "",
) {
  OutlinedTextField(
    value = value,
    onValueChange = { raw ->
      val filtered = buildString {
        var dotSeen = false
        raw.forEachIndexed { idx, c ->
          when {
            c.isDigit() -> append(c)
            c == '.' && !isInteger && !dotSeen -> {
              dotSeen = true
              append(c)
            }
            c == '-' && allowNegative && idx == 0 -> append(c)
          }
        }
      }
      onValueChange(filtered)
    },
    label = { Text(label) },
    suffix = suffix?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
    singleLine = true,
    keyboardOptions = KeyboardOptions(
      keyboardType = if (isInteger) KeyboardType.Number else KeyboardType.Decimal
    ),
    shape = RoundedCornerShape(14.dp),
    modifier = modifier
      .fillMaxWidth()
      .then(if (testTagName.isNotEmpty()) Modifier.testTag(testTagName) else Modifier),
  )
}

@Composable
fun ResultHighlightCard(
  title: String,
  primaryValue: String,
  subtitle: String? = null,
  onSaveToHistory: (() -> Unit)? = null,
  rows: List<Pair<String, String>> = emptyList(),
) {
  val context = LocalContext.current
  Card(
    modifier = Modifier.fillMaxWidth(),
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.labelLarge,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Row {
          if (onSaveToHistory != null) {
            IconButton(onClick = onSaveToHistory, modifier = Modifier.size(36.dp)) {
              Icon(Icons.Rounded.Bookmark, contentDescription = "Save to history", modifier = Modifier.size(18.dp))
            }
          }
          IconButton(
            onClick = { FeedbackHelper.copyToClipboard(context, title, primaryValue) },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", modifier = Modifier.size(18.dp))
          }
          IconButton(
            onClick = {
              val body = buildString {
                append("$title: $primaryValue")
                if (!subtitle.isNullOrBlank()) append("\n$subtitle")
                rows.forEach { (k, v) -> append("\n$k: $v") }
              }
              FeedbackHelper.shareText(context, title, body)
            },
            modifier = Modifier.size(36.dp),
          ) {
            Icon(Icons.Rounded.Share, contentDescription = "Share result", modifier = Modifier.size(18.dp))
          }
        }
      }

      Text(
        text = primaryValue,
        style = MaterialTheme.typography.displayMedium.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
        ),
        color = MaterialTheme.colorScheme.primary,
      )

      if (!subtitle.isNullOrBlank()) {
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (rows.isNotEmpty()) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        rows.forEach { (k, v) ->
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(k, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
              v,
              style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
              color = MaterialTheme.colorScheme.onSurface,
            )
          }
        }
      }
    }
  }
}

@Composable
fun DisclaimerBanner(text: String) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = MaterialTheme.colorScheme.surfaceVariant,
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(12.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Rounded.Info,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.size(18.dp),
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
