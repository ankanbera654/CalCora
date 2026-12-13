package com.example.ui.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AngleMode
import com.example.data.HistoryEntity
import com.example.data.UserSettings
import com.example.domain.NumberFormatter
import com.example.ui.components.FeedbackHelper
import com.example.ui.theme.JetBrainsMonoFontFamily
import kotlinx.coroutines.launch

@Composable
fun CalculatorScreen(
  stateHolder: CalculatorStateHolder,
  settings: UserSettings,
  recentHistory: List<HistoryEntity>,
  onToggleAngleMode: (AngleMode) -> Unit,
  onCommitHistory: (expression: String, result: String, category: String) -> Unit,
  onOpenHistory: () -> Unit,
) {
  val uiState by stateHolder.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val haptic = LocalHapticFeedback.current
  val view = LocalView.current

  val visibleRecentHistory = remember(recentHistory, uiState.clearedUpToHistoryId) {
    recentHistory.filter { it.id > uiState.clearedUpToHistoryId }
  }
  val latestHistoryId = remember(recentHistory) {
    recentHistory.maxOfOrNull { it.id } ?: 0L
  }

  LaunchedEffect(settings.angleMode, settings.decimalPrecision, settings.useGroupingSeparator) {
    stateHolder.refreshPreview(settings)
  }

  val feedback = {
    FeedbackHelper.triggerButtonFeedback(settings.hapticFeedback, settings.soundEffects, haptic, view)
  }

  BoxWithConstraints(
    modifier = Modifier
      .fillMaxSize()
      .background(MaterialTheme.colorScheme.background)
      .padding(horizontal = 12.dp, vertical = 8.dp),
  ) {
    val isWide = maxWidth >= 640.dp || maxHeight < 520.dp

    Column(modifier = Modifier.fillMaxSize()) {
      // Top Toolbar: Normal / Scientific Switch + DEG/RAD + Copy/Share/History
      CalculatorTopBar(
        isScientific = uiState.isScientific,
        angleMode = settings.angleMode,
        canCopyOrShare = uiState.livePreview.isNotEmpty() || uiState.expression.isNotEmpty(),
        onModeChange = { sci ->
          feedback()
          stateHolder.setScientificMode(sci)
        },
        onToggleAngle = {
          feedback()
          onToggleAngleMode(if (settings.angleMode == AngleMode.DEG) AngleMode.RAD else AngleMode.DEG)
        },
        onCopy = {
          feedback()
          val text = uiState.livePreview.ifEmpty { uiState.expression }
          if (text.isNotEmpty()) FeedbackHelper.copyToClipboard(context, "Result", text)
        },
        onShare = {
          feedback()
          val result = uiState.livePreview.ifEmpty { uiState.expression }
          if (result.isNotEmpty()) {
            val shareBody = if (uiState.expression.isNotEmpty() && uiState.livePreview.isNotEmpty() && !uiState.justEvaluated) {
              "${uiState.expression} = ${uiState.livePreview}"
            } else {
              result
            }
            FeedbackHelper.shareText(context, "Calculation Result", shareBody)
          }
        },
        onOpenHistory = {
          feedback()
          onOpenHistory()
        },
      )

      Spacer(modifier = Modifier.height(6.dp))

      if (isWide) {
        // Landscape / Tablet Layout: Display on top, Scientific + Basic side-by-side
        CalculatorDisplay(
          uiState = uiState,
          settings = settings,
          recentHistory = visibleRecentHistory,
          onSelectRecent = { item ->
            feedback()
            stateHolder.loadExpression(item.expression, settings)
          },
          onBackspace = {
            feedback()
            stateHolder.backspace(settings)
          },
          modifier = Modifier
            .fillMaxWidth()
            .weight(0.32f),
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .weight(0.68f),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          if (uiState.isScientific) {
            ScientificKeypad(
              isSecondPage = uiState.isSecondPage,
              onToggleSecond = { feedback(); stateHolder.toggleSecondPage() },
              onToken = { tok -> feedback(); stateHolder.appendFunctionOrToken(tok, settings) },
              onOp = { op -> feedback(); stateHolder.appendOperator(op, settings) },
              modifier = Modifier
                .weight(1.1f)
                .fillMaxHeight(),
            )
          }
          Column(
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            MemoryBar(
              hasMemory = uiState.hasMemory,
              memoryDisplay = if (uiState.hasMemory) NumberFormatter.format(uiState.memoryValue, settings.decimalPrecision, settings.useGroupingSeparator) else null,
              onMc = { feedback(); stateHolder.memoryClear() },
              onMr = { feedback(); stateHolder.memoryRecall(settings) },
              onMPlus = { feedback(); stateHolder.memoryAdd(settings) },
              onMMinus = { feedback(); stateHolder.memorySubtract(settings) },
            )
            StandardKeypad(
              onDigitOrDot = { d -> feedback(); stateHolder.appendDigitOrDot(d, settings) },
              onOperator = { op -> feedback(); stateHolder.appendOperator(op, settings) },
              onClear = { feedback(); stateHolder.clearAll(latestHistoryId) },
              onBackspace = { feedback(); stateHolder.backspace(settings) },
              onBrackets = { feedback(); stateHolder.appendSmartParenthesis(settings) },
              onPercent = { feedback(); stateHolder.appendFunctionOrToken("%", settings) },
              onPlusMinus = { feedback(); stateHolder.togglePlusMinus(settings) },
              onEquals = {
                feedback()
                stateHolder.evaluateAndCommit(settings, onCommitHistory)
              },
              modifier = Modifier.weight(1f),
            )
          }
        }
      } else {
        // Portrait Layout
        CalculatorDisplay(
          uiState = uiState,
          settings = settings,
          recentHistory = visibleRecentHistory,
          onSelectRecent = { item ->
            feedback()
            stateHolder.loadExpression(item.expression, settings)
          },
          onBackspace = {
            feedback()
            stateHolder.backspace(settings)
          },
          modifier = Modifier
            .fillMaxWidth()
            .weight(if (uiState.isScientific) 0.27f else 0.34f),
        )

        Spacer(modifier = Modifier.height(8.dp))

        MemoryBar(
          hasMemory = uiState.hasMemory,
          memoryDisplay = if (uiState.hasMemory) NumberFormatter.format(uiState.memoryValue, settings.decimalPrecision, settings.useGroupingSeparator) else null,
          onMc = { feedback(); stateHolder.memoryClear() },
          onMr = { feedback(); stateHolder.memoryRecall(settings) },
          onMPlus = { feedback(); stateHolder.memoryAdd(settings) },
          onMMinus = { feedback(); stateHolder.memorySubtract(settings) },
        )

        Spacer(modifier = Modifier.height(6.dp))

        AnimatedVisibility(visible = uiState.isScientific) {
          ScientificKeypad(
            isSecondPage = uiState.isSecondPage,
            onToggleSecond = { feedback(); stateHolder.toggleSecondPage() },
            onToken = { tok -> feedback(); stateHolder.appendFunctionOrToken(tok, settings) },
            onOp = { op -> feedback(); stateHolder.appendOperator(op, settings) },
            modifier = Modifier
              .fillMaxWidth()
              .height(176.dp)
              .padding(bottom = 8.dp),
          )
        }

        StandardKeypad(
          onDigitOrDot = { d -> feedback(); stateHolder.appendDigitOrDot(d, settings) },
          onOperator = { op -> feedback(); stateHolder.appendOperator(op, settings) },
          onClear = { feedback(); stateHolder.clearAll(latestHistoryId) },
          onBackspace = { feedback(); stateHolder.backspace(settings) },
          onBrackets = { feedback(); stateHolder.appendSmartParenthesis(settings) },
          onPercent = { feedback(); stateHolder.appendFunctionOrToken("%", settings) },
          onPlusMinus = { feedback(); stateHolder.togglePlusMinus(settings) },
          onEquals = {
            feedback()
            stateHolder.evaluateAndCommit(settings, onCommitHistory)
          },
          modifier = Modifier
            .fillMaxWidth()
            .weight(if (uiState.isScientific) 0.45f else 0.66f),
        )
      }
    }
  }
}

@Composable
private fun CalculatorTopBar(
  isScientific: Boolean,
  angleMode: AngleMode,
  canCopyOrShare: Boolean,
  onModeChange: (Boolean) -> Unit,
  onToggleAngle: () -> Unit,
  onCopy: () -> Unit,
  onShare: () -> Unit,
  onOpenHistory: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.testTag("calc_mode_switch")) {
      SegmentedButton(
        selected = !isScientific,
        onClick = { onModeChange(false) },
        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
        modifier = Modifier.testTag("mode_normal_btn"),
      ) {
        Text("Normal", style = MaterialTheme.typography.labelMedium, maxLines = 1)
      }
      SegmentedButton(
        selected = isScientific,
        onClick = { onModeChange(true) },
        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
        modifier = Modifier.testTag("mode_scientific_btn"),
      ) {
        Text("Scientific", style = MaterialTheme.typography.labelMedium, maxLines = 1)
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically) {
      if (isScientific) {
        FilledTonalButton(
          onClick = onToggleAngle,
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
          modifier = Modifier
            .height(34.dp)
            .testTag("angle_mode_button"),
        ) {
          Text(angleMode.label, style = MaterialTheme.typography.labelMedium)
        }
        Spacer(modifier = Modifier.width(4.dp))
      }
      IconButton(
        onClick = onCopy,
        enabled = canCopyOrShare,
        modifier = Modifier.size(40.dp).testTag("copy_result_btn"),
      ) {
        Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy result", modifier = Modifier.size(20.dp))
      }
      IconButton(
        onClick = onShare,
        enabled = canCopyOrShare,
        modifier = Modifier.size(40.dp).testTag("share_result_btn"),
      ) {
        Icon(Icons.Rounded.Share, contentDescription = "Share result", modifier = Modifier.size(20.dp))
      }
      IconButton(
        onClick = onOpenHistory,
        modifier = Modifier.size(40.dp).testTag("open_history_btn"),
      ) {
        Icon(Icons.Rounded.History, contentDescription = "Calculation history", modifier = Modifier.size(20.dp))
      }
    }
  }
}

@Composable
private fun CalculatorDisplay(
  uiState: CalculatorUiState,
  settings: UserSettings,
  recentHistory: List<HistoryEntity>,
  onSelectRecent: (HistoryEntity) -> Unit,
  onBackspace: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val exprScroll = rememberScrollState()
  val resultScroll = rememberScrollState()
  val resultScale = remember { Animatable(1f) }
  val resultOffsetY = remember { Animatable(0f) }
  val resultAlpha = remember { Animatable(1f) }

  LaunchedEffect(uiState.expression) {
    exprScroll.animateScrollTo(exprScroll.maxValue)
  }

  LaunchedEffect(uiState.evaluationTrigger) {
    if (uiState.justEvaluated && uiState.evaluationTrigger > 0) {
      resultScale.snapTo(0.75f)
      resultOffsetY.snapTo(24f)
      resultAlpha.snapTo(0.2f)
      launch {
        resultScale.animateTo(
          targetValue = 1f,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
        )
      }
      launch {
        resultOffsetY.animateTo(
          targetValue = 0f,
          animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow,
          ),
        )
      }
      launch {
        resultAlpha.animateTo(
          targetValue = 1f,
          animationSpec = spring(stiffness = Spring.StiffnessMedium),
        )
      }
      resultScroll.animateScrollTo(resultScroll.maxValue)
    }
  }

  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(20.dp),
    color = MaterialTheme.colorScheme.surface,
    tonalElevation = 2.dp,
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 18.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.SpaceBetween,
    ) {
      // Compact inline recent chip strip
      if (recentHistory.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          recentHistory.take(4).forEach { item ->
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = MaterialTheme.colorScheme.surfaceVariant,
              modifier = Modifier.clickable { onSelectRecent(item) },
            ) {
              Text(
                text = "${item.expression} = ${item.result}",
                style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
        }
      } else {
        Text(
          text = if (uiState.isScientific) "Scientific (${settings.angleMode.label})" else "Standard Calculator",
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
      ) {
        if (uiState.justEvaluated) {
          // After pressing =, show the original expression subtly on top (no duplicate white result)
          if (uiState.evaluatedExpression.isNotEmpty()) {
            Box(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(exprScroll),
              contentAlignment = Alignment.CenterEnd,
            ) {
              Text(
                text = uiState.evaluatedExpression,
                style = MaterialTheme.typography.titleMedium.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = 18.sp,
                ),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("calculator_expression_display"),
              )
            }
            Spacer(modifier = Modifier.height(4.dp))
          }

          // Pop-up animated colored final result only
          val resText = uiState.livePreview
          val resFontSize = when {
            resText.length > 18 -> 26.sp
            resText.length > 12 -> 34.sp
            else -> 42.sp
          }
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(resultScroll),
            contentAlignment = Alignment.CenterEnd,
          ) {
            Text(
              text = resText,
              style = MaterialTheme.typography.displayLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = resFontSize,
                lineHeight = resFontSize * 1.15f,
              ),
              color = MaterialTheme.colorScheme.primary,
              maxLines = 1,
              textAlign = TextAlign.End,
              modifier = Modifier
                .graphicsLayer {
                  scaleX = resultScale.value
                  scaleY = resultScale.value
                  translationY = resultOffsetY.value
                  alpha = resultAlpha.value
                  transformOrigin = TransformOrigin(1f, 0.5f)
                }
                .testTag("calculator_preview_display"),
            )
          }
        } else {
          // Live typing mode: Expression + Backspace button, and subtle preview below
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Box(
              modifier = Modifier
                .weight(1f)
                .horizontalScroll(exprScroll),
              contentAlignment = Alignment.CenterEnd,
            ) {
              val exprText = uiState.expression.ifEmpty { "0" }
              val fontSize = when {
                exprText.length > 22 -> 24.sp
                exprText.length > 14 -> 30.sp
                else -> 38.sp
              }
              Text(
                text = exprText,
                style = MaterialTheme.typography.displayLarge.copy(
                  fontFamily = JetBrainsMonoFontFamily,
                  fontSize = fontSize,
                  lineHeight = fontSize * 1.2f,
                ),
                color = if (uiState.expression.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                textAlign = TextAlign.End,
                modifier = Modifier.testTag("calculator_expression_display"),
              )
            }
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
              onClick = onBackspace,
              enabled = uiState.expression.isNotEmpty(),
              modifier = Modifier
                .size(48.dp)
                .testTag("calc_key_backspace"),
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Rounded.Backspace,
                contentDescription = "Delete character",
                tint = if (uiState.expression.isNotEmpty()) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
              )
            }
          }

          Spacer(modifier = Modifier.height(4.dp))

          if (uiState.errorMessage != null) {
            Text(
              text = uiState.errorMessage,
              style = MaterialTheme.typography.titleMedium,
              color = MaterialTheme.colorScheme.error,
              maxLines = 1,
              modifier = Modifier.testTag("calculator_error_display"),
            )
          } else {
            Text(
              text = if (uiState.livePreview.isNotEmpty()) "= ${uiState.livePreview}" else "",
              style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 22.sp,
              ),
              color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.testTag("calculator_preview_display"),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun MemoryBar(
  hasMemory: Boolean,
  memoryDisplay: String?,
  onMc: () -> Unit,
  onMr: () -> Unit,
  onMPlus: () -> Unit,
  onMMinus: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.spacedBy(6.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    listOf(
      Triple("MC", hasMemory, onMc),
      Triple("MR", hasMemory, onMr),
      Triple("M+", true, onMPlus),
      Triple("M−", true, onMMinus),
    ).forEach { (label, enabled, action) ->
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (enabled) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        modifier = Modifier
          .weight(1f)
          .height(34.dp)
          .clip(RoundedCornerShape(10.dp))
          .clickable(enabled = enabled, onClick = action)
          .testTag("mem_${label.lowercase()}"),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (enabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
          )
        }
      }
    }
    if (memoryDisplay != null) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
      ) {
        Text(
          text = "M: $memoryDisplay",
          style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
          color = MaterialTheme.colorScheme.onPrimaryContainer,
          maxLines = 1,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
private fun ScientificKeypad(
  isSecondPage: Boolean,
  onToggleSecond: () -> Unit,
  onToken: (String) -> Unit,
  onOp: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  val rows = if (!isSecondPage) {
    listOf(
      listOf("2nd" to "2nd", "sin" to "sin(", "cos" to "cos(", "tan" to "tan(", "π" to "π"),
      listOf("xʸ" to "^", "log" to "log(", "ln" to "ln(", "√" to "√(", "e" to "e"),
      listOf("x²" to "²", "x³" to "³", "n!" to "!", "mod" to "mod", "1/x" to "1/("),
    )
  } else {
    listOf(
      listOf("2nd" to "2nd", "sin⁻¹" to "sin⁻¹(", "cos⁻¹" to "cos⁻¹(", "tan⁻¹" to "tan⁻¹(", "sinh" to "sinh("),
      listOf("cosh" to "cosh(", "tanh" to "tanh(", "10ˣ" to "10^(", "eˣ" to "e^(", "∛" to "∛("),
      listOf("sinh⁻¹" to "sinh⁻¹(", "cosh⁻¹" to "cosh⁻¹(", "tanh⁻¹" to "tanh⁻¹(", "|x|" to "abs(", "exp" to "exp("),
    )
  }

  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(6.dp),
  ) {
    rows.forEach { row ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        row.forEach { (label, token) ->
          val isHighlight = label == "2nd" && isSecondPage
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isHighlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .clip(RoundedCornerShape(12.dp))
              .clickable {
                when (token) {
                  "2nd" -> onToggleSecond()
                  "^", "mod" -> onOp(token)
                  else -> onToken(token)
                }
              }
              .testTag("sci_$label"),
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                color = if (isHighlight) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun StandardKeypad(
  onDigitOrDot: (String) -> Unit,
  onOperator: (String) -> Unit,
  onClear: () -> Unit,
  onBackspace: () -> Unit,
  onBrackets: () -> Unit,
  onPercent: () -> Unit,
  onPlusMinus: () -> Unit,
  onEquals: () -> Unit,
  modifier: Modifier = Modifier,
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(8.dp),
  ) {
    val rows = listOf(
      listOf("AC", "( )", "%", "÷"),
      listOf("7", "8", "9", "×"),
      listOf("4", "5", "6", "−"),
      listOf("1", "2", "3", "+"),
      listOf("+/−", "0", ".", "="),
    )
    rows.forEach { row ->
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        row.forEach { key ->
          val isEquals = key == "="
          val isOperator = key in setOf("÷", "×", "−", "+")
          val isAction = key in setOf("AC", "( )", "%")
          val bgColor = when {
            isEquals -> MaterialTheme.colorScheme.primary
            isOperator -> MaterialTheme.colorScheme.primaryContainer
            isAction -> MaterialTheme.colorScheme.surfaceContainerHigh
            else -> MaterialTheme.colorScheme.surface
          }
          val fgColor = when {
            isEquals -> MaterialTheme.colorScheme.onPrimary
            isOperator -> MaterialTheme.colorScheme.onPrimaryContainer
            key == "AC" -> MaterialTheme.colorScheme.error
            else -> MaterialTheme.colorScheme.onSurface
          }

          CalcKeyButton(
            label = key,
            bgColor = bgColor,
            fgColor = fgColor,
            modifier = Modifier
              .weight(1f)
              .fillMaxHeight()
              .testTag("calc_key_$key"),
            onClick = {
              when (key) {
                "AC" -> onClear()
                "( )" -> onBrackets()
                "%" -> onPercent()
                "÷", "×", "−", "+" -> onOperator(key)
                "+/−" -> onPlusMinus()
                "=" -> onEquals()
                else -> onDigitOrDot(key)
              }
            },
          )
        }
      }
    }
  }
}

@Composable
private fun CalcKeyButton(
  label: String,
  bgColor: Color,
  fgColor: Color,
  modifier: Modifier = Modifier,
  onClick: () -> Unit,
) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = bgColor,
    tonalElevation = 1.dp,
    modifier = modifier
      .clip(RoundedCornerShape(16.dp))
      .clickable(onClick = onClick),
  ) {
    Box(contentAlignment = Alignment.Center) {
      Text(
        text = label,
        style = MaterialTheme.typography.titleLarge.copy(
          fontFamily = JetBrainsMonoFontFamily,
          fontWeight = FontWeight.SemiBold,
          fontSize = if (label.length > 2) 18.sp else 22.sp,
        ),
        color = fgColor,
        maxLines = 1,
      )
    }
  }
}
