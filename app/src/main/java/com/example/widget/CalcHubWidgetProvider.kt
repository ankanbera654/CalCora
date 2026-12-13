package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.domain.EvalResult
import com.example.domain.ExpressionEvaluator
import com.example.domain.NumberFormatter

class CalcHubWidgetProvider : AppWidgetProvider() {

  override fun onUpdate(
    context: Context,
    appWidgetManager: AppWidgetManager,
    appWidgetIds: IntArray,
  ) {
    for (id in appWidgetIds) {
      updateWidget(context, appWidgetManager, id)
    }
  }

  override fun onReceive(context: Context, intent: Intent) {
    super.onReceive(context, intent)
    if (intent.action == ACTION_WIDGET_KEY) {
      val key = intent.getStringExtra(EXTRA_KEY) ?: return
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      var expr = prefs.getString(KEY_EXPRESSION, "").orEmpty()
      expr = when (key) {
        "AC" -> ""
        "BACK" -> if (expr.isNotEmpty()) expr.dropLast(1) else ""
        "=" -> {
          when (val res = ExpressionEvaluator.evaluate(expr)) {
            is EvalResult.Success -> NumberFormatter.formatPlain(res.value, 6)
            is EvalResult.Error -> "Error"
            EvalResult.Empty -> expr
          }
        }
        else -> {
          if (expr == "Error") key else expr + key
        }
      }
      prefs.edit().putString(KEY_EXPRESSION, expr).apply()

      val manager = AppWidgetManager.getInstance(context)
      val ids = manager.getAppWidgetIds(ComponentName(context, CalcHubWidgetProvider::class.java))
      for (id in ids) {
        updateWidget(context, manager, id)
      }
    }
  }

  companion object {
    private const val ACTION_WIDGET_KEY = "com.example.widget.ACTION_WIDGET_KEY"
    private const val EXTRA_KEY = "extra_key"
    private const val PREFS_NAME = "calchub_widget_prefs"
    private const val KEY_EXPRESSION = "widget_expression"

    fun updateWidget(
      context: Context,
      appWidgetManager: AppWidgetManager,
      appWidgetId: Int,
    ) {
      val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
      val expr = prefs.getString(KEY_EXPRESSION, "").orEmpty()
      val views = RemoteViews(context.packageName, R.layout.widget_quick_calc)
      views.setTextViewText(R.id.widget_display, expr.ifEmpty { "0" })

      val openIntent = Intent(context, MainActivity::class.java)
      val openPending = PendingIntent.getActivity(
        context,
        0,
        openIntent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
      views.setOnClickPendingIntent(R.id.widget_open_app, openPending)

      val keyBindings = listOf(
        R.id.w_btn_ac to "AC",
        R.id.w_btn_back to "BACK",
        R.id.w_btn_div to "÷",
        R.id.w_btn_mul to "×",
        R.id.w_btn_sub to "−",
        R.id.w_btn_add to "+",
        R.id.w_btn_pct to "%",
        R.id.w_btn_eq to "=",
        R.id.w_btn_dot to ".",
        R.id.w_btn_0 to "0",
        R.id.w_btn_1 to "1",
        R.id.w_btn_2 to "2",
        R.id.w_btn_3 to "3",
        R.id.w_btn_4 to "4",
        R.id.w_btn_5 to "5",
        R.id.w_btn_6 to "6",
        R.id.w_btn_7 to "7",
        R.id.w_btn_8 to "8",
        R.id.w_btn_9 to "9",
      )

      keyBindings.forEachIndexed { reqCode, (viewId, keyVal) ->
        val keyIntent = Intent(context, CalcHubWidgetProvider::class.java).apply {
          action = ACTION_WIDGET_KEY
          putExtra(EXTRA_KEY, keyVal)
        }
        val pi = PendingIntent.getBroadcast(
          context,
          100 + reqCode,
          keyIntent,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        views.setOnClickPendingIntent(viewId, pi)
      }

      appWidgetManager.updateAppWidget(appWidgetId, views)
    }
  }
}
