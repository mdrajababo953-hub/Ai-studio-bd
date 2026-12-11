package com.example.ui

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Matrix
import android.graphics.Shader
import android.graphics.SweepGradient
import android.net.Uri
import android.os.Bundle
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.network.RailwayApiClient
import com.example.ui.theme.CyberViolet
import com.example.ui.theme.DeepGoldSurface
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ImperialGoldBright
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.NeonEmerald
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.OnRoyalGold
import com.example.ui.theme.RoyalGold
import com.example.ui.theme.SignalAmber
import com.example.ui.theme.SignalCrimson

private fun readClipboardText(context: Context): String {
  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return ""
  val item = cm.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0) ?: return ""
  return item.coerceToText(context)?.toString()?.trim().orEmpty()
}

private fun copyErrorToClipboard(context: Context, message: String) {
  val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
  cm.setPrimaryClip(ClipData.newPlainText("Railway Error", message))
}

private fun launchUrlInChrome(context: Context, url: String): Boolean {
  val cleanUrl = url.trim()
  if (cleanUrl.isBlank()) return false
  val parsedUri = runCatching { Uri.parse(cleanUrl) }.getOrNull() ?: return false
  val chromePackages = listOf(
    "com.android.chrome",
    "com.chrome.beta",
    "com.chrome.dev",
    "com.sec.android.app.sbrowser",
  )
  val pm = context.packageManager
  fun buildCustomTabIntent(pkg: String?): Intent {
    val customTabExtras = Bundle().apply {
      putBinder("android.support.customtabs.extra.SESSION", null)
      putInt("android.support.customtabs.extra.TOOLBAR_COLOR", 0xFF0A101E.toInt())
      putInt("android.support.customtabs.extra.TITLE_VISIBILITY", 1)
      putBoolean("android.support.customtabs.extra.SHARE_MENU_ITEM", true)
    }
    return Intent(Intent.ACTION_VIEW, parsedUri).apply {
      putExtras(customTabExtras)
      if (!pkg.isNullOrBlank()) {
        setPackage(pkg)
      }
      if (context !is Activity) {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
      }
    }
  }
  for (pkg in chromePackages) {
    val intent = buildCustomTabIntent(pkg)
    val resolved = runCatching { pm.resolveActivity(intent, 0) }.getOrNull()
    if (resolved != null) {
      if (runCatching { context.startActivity(intent) }.isSuccess) return true
    }
  }
  if (runCatching { context.startActivity(buildCustomTabIntent(null)) }.isSuccess) return true
  val plainIntent = Intent(Intent.ACTION_VIEW, parsedUri).apply {
    if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
  }
  return runCatching {
    context.startActivity(plainIntent)
    true
  }.getOrElse {
    Toast.makeText(context, "Please install Chrome or a browser to open link.", Toast.LENGTH_SHORT).show()
    false
  }
}

@Composable
internal fun RailwayApiGateOverlay(
  ui: RailwayUiSnapshot,
  isAdmin: Boolean,
  neonEdgeBrush: Brush,
  rgbSweepBrush: Brush,
  rgbAngle: Float,
  onTokenChange: (String) -> Unit,
  onRunnerOverrideChange: (String) -> Unit,
  onToggleRunnerOverrideField: () -> Unit,
  onVerifyClick: () -> Unit,
  onCreateApiClick: () -> Unit,
  onAdminClick: () -> Unit,
  onAdminSkipGateClick: () -> Unit,
) {
  BackHandler(enabled = true) {}
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  var showTokenText by remember { mutableStateOf(false) }

  DisposableEffect(lifecycleOwner, context) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME && !ui.busy && ui.tokenInput.isBlank()) {
        val clip = readClipboardText(context)
        if (isLikelyCapturedApiToken(clip)) {
          onTokenChange(clip)
        }
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose {
      lifecycleOwner.lifecycle.removeObserver(observer)
    }
  }

  val animatedRgbBorderBrush = remember(rgbAngle) {
    val palette = intArrayOf(
      SignalCrimson.toArgb(),
      SignalAmber.toArgb(),
      NeonEmerald.toArgb(),
      ElectricCyan.toArgb(),
      CyberViolet.toArgb(),
      NeonMagenta.toArgb(),
      SignalCrimson.toArgb(),
    )
    object : ShaderBrush() {
      override fun createShader(size: Size): Shader {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val sweep = SweepGradient(cx, cy, palette, null)
        sweep.setLocalMatrix(Matrix().apply { setRotate(rgbAngle, cx, cy) })
        return sweep
      }
    }
  }
  var emblemTapCount by remember { mutableIntStateOf(0) }
  var lastEmblemTapMs by remember { mutableLongStateOf(0L) }
  val emblemInteraction = remember { MutableInteractionSource() }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF050812),
            Color(0xFF070C1A),
            Color(0xFF04060D),
          ),
        ),
      )
      .background(
        Brush.radialGradient(
          colors = listOf(ElectricCyan.copy(alpha = 0.14f), Color.Transparent),
          center = Offset(180f, 180f),
          radius = 900f,
        ),
      )
      .background(
        Brush.radialGradient(
          colors = listOf(CyberViolet.copy(alpha = 0.14f), Color.Transparent),
          center = Offset(900f, 1500f),
          radius = 980f,
        ),
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .imePadding()
      .testTag("railway_api_gate_overlay"),
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 20.dp, vertical = 12.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.Center,
    ) {
      // Top strip: Brand Pill (Admin button stays hidden; unlock via 5-tap emblem)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 390.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Surface(
          color = ElectricCyan.copy(alpha = 0.12f),
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.45f)),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = AppIcons.CloudDone,
              contentDescription = null,
              tint = ElectricCyan,
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = stringResource(R.string.app_name),
              style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.6.sp,
              ),
              color = Color(0xFFF1F5F9),
            )
          }
        }

        if (isAdmin) {
          Surface(
            onClick = onAdminSkipGateClick,
            shape = RoundedCornerShape(999.dp),
            color = RoyalGold.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.7f)),
            modifier = Modifier.testTag("gate_admin_terminal_button"),
          ) {
            Text(
              text = "Terminal",
              style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
              color = ImperialGoldBright,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            )
          }
        }
      }

      Spacer(modifier = Modifier.height(14.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 390.dp)
          .drawBehind {
            val r = 22.dp.toPx()
            drawRoundRect(
              brush = animatedRgbBorderBrush,
              cornerRadius = CornerRadius(r, r),
              style = Stroke(width = 10.dp.toPx()),
              alpha = 0.22f,
            )
            drawRoundRect(
              brush = animatedRgbBorderBrush,
              cornerRadius = CornerRadius(r, r),
              style = Stroke(width = 4.5.dp.toPx()),
              alpha = 0.48f,
            )
          },
      ) {
        Surface(
          color = Color(0xFF0A101E),
          shape = RoundedCornerShape(22.dp),
          border = BorderStroke(2.dp, animatedRgbBorderBrush),
          shadowElevation = 22.dp,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(
                Brush.verticalGradient(
                  colors = listOf(
                    ElectricCyan.copy(alpha = 0.08f),
                    Color.Transparent,
                    CyberViolet.copy(alpha = 0.07f),
                  ),
                ),
              )
              .padding(horizontal = 16.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(9.dp),
          ) {
            Surface(
              color = RoyalGold.copy(alpha = 0.14f),
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(1.dp, RoyalGold.copy(alpha = 0.55f)),
            ) {
              Text(
                text = stringResource(R.string.railway_gate_badge),
                style = MaterialTheme.typography.labelSmall.copy(
                  fontSize = 9.5.sp,
                  fontWeight = FontWeight.ExtraBold,
                  letterSpacing = 0.9.sp,
                ),
                color = ImperialGoldBright,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
              )
            }

            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier
                .size(86.dp)
                .clickable(
                  interactionSource = emblemInteraction,
                  indication = null,
                ) {
                  val nowElapsed = SystemClock.elapsedRealtime()
                  emblemTapCount = if (nowElapsed - lastEmblemTapMs <= 1800L) emblemTapCount + 1 else 1
                  lastEmblemTapMs = nowElapsed
                  if (emblemTapCount >= 5) {
                    emblemTapCount = 0
                    lastEmblemTapMs = 0L
                    onAdminClick()
                  }
                }
                .testTag("gate_logo_secret_trigger")
                .drawBehind {
                  val r = size.minDimension / 2f - 3.dp.toPx()
                  rotate(degrees = rgbAngle, pivot = center) {
                    drawCircle(
                      brush = rgbSweepBrush,
                      radius = r,
                      style = Stroke(width = 3.dp.toPx()),
                      alpha = 0.78f,
                    )
                  }
                },
            ) {
              Image(
                painter = painterResource(R.drawable.img_a9x_emblem),
                contentDescription = "ARIYAN GLORY PRO Emblem",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                  .size(74.dp)
                  .clip(CircleShape)
                  .border(1.3.dp, ElectricCyan.copy(alpha = 0.6f), CircleShape),
              )
            }

            Text(
              text = stringResource(R.string.railway_gate_title),
              style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
              ),
              color = Color(0xFFF8FAFC),
              textAlign = TextAlign.Center,
            )

            Text(
              text = stringResource(R.string.railway_gate_subtitle),
              style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp, lineHeight = 16.sp),
              color = Color(0xFFB6C4DB),
              textAlign = TextAlign.Center,
            )

          OutlinedTextField(
            value = ui.tokenInput,
            onValueChange = onTokenChange,
            singleLine = true,
            enabled = !ui.busy,
            label = { Text(stringResource(R.string.railway_token_label), fontSize = 12.sp) },
            placeholder = {
              Text(
                stringResource(R.string.railway_token_hint),
                fontSize = 11.5.sp,
                color = Color(0xFF64748B),
              )
            },
            leadingIcon = {
              Icon(
                imageVector = AppIcons.Key,
                contentDescription = null,
                tint = ElectricCyan,
                modifier = Modifier.size(18.dp),
              )
            },
            trailingIcon = {
              Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                  onClick = {
                    val clip = readClipboardText(context)
                    if (clip.isNotBlank()) onTokenChange(clip)
                  },
                  modifier = Modifier.testTag("railway_gate_paste_button"),
                ) {
                  Icon(
                    imageVector = AppIcons.ContentPaste,
                    contentDescription = stringResource(R.string.cd_paste_token),
                    tint = NeonEmerald,
                    modifier = Modifier.size(18.dp),
                  )
                }
                IconButton(onClick = { showTokenText = !showTokenText }) {
                  Icon(
                    imageVector = if (showTokenText) AppIcons.VisibilityOff else AppIcons.Visibility,
                    contentDescription = "Toggle token visibility",
                    tint = Color(0xFF94A3B8),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            },
            visualTransformation = if (showTokenText) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
              keyboardType = KeyboardType.Ascii,
              imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { onVerifyClick() }),
            textStyle = TextStyle(
              fontFamily = JetBrainsMonoFamily,
              fontSize = 12.5.sp,
              color = Color(0xFFF8FAFC),
            ),
            colors = OutlinedTextFieldDefaults.colors(
              focusedBorderColor = ElectricCyan,
              unfocusedBorderColor = ElectricCyan.copy(alpha = 0.42f),
              focusedLabelColor = ElectricCyan,
              unfocusedLabelColor = Color(0xFF94A3B8),
            ),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("railway_token_input"),
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
          ) {
            TextButton(
              onClick = onToggleRunnerOverrideField,
              contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
              modifier = Modifier.testTag("railway_toggle_runner_url_btn"),
            ) {
              Text(
                text = if (ui.showRunnerOverrideField) {
                  "Hide Custom Server URL"
                } else {
                  "Custom .up.railway.app URL (Optional)"
                },
                style = MaterialTheme.typography.labelSmall,
                color = ElectricCyan,
              )
            }
          }

          AnimatedVisibility(visible = ui.showRunnerOverrideField) {
            OutlinedTextField(
              value = ui.runnerOverrideInput,
              onValueChange = onRunnerOverrideChange,
              singleLine = true,
              enabled = !ui.busy,
              label = { Text("Railway Runner Service URL", fontSize = 11.5.sp) },
              placeholder = {
                Text(
                  "https://your-service.up.railway.app",
                  fontSize = 11.sp,
                  color = Color(0xFF64748B),
                )
              },
              leadingIcon = {
                Icon(
                  imageVector = AppIcons.Link,
                  contentDescription = null,
                  tint = RoyalGold,
                  modifier = Modifier.size(18.dp),
                )
              },
              keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Uri,
                imeAction = ImeAction.Done,
              ),
              textStyle = TextStyle(
                fontFamily = JetBrainsMonoFamily,
                fontSize = 12.sp,
                color = Color(0xFFF8FAFC),
              ),
              colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RoyalGold,
                unfocusedBorderColor = RoyalGold.copy(alpha = 0.4f),
                focusedLabelColor = RoyalGold,
                unfocusedLabelColor = Color(0xFF94A3B8),
              ),
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("railway_runner_url_input"),
            )
          }

          AnimatedVisibility(visible = !ui.error.isNullOrBlank()) {
            var copiedError by remember(ui.error) { mutableStateOf(false) }
            Surface(
              color = SignalCrimson.copy(alpha = 0.14f),
              shape = RoundedCornerShape(12.dp),
              border = BorderStroke(1.dp, SignalCrimson.copy(alpha = 0.55f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(start = 12.dp, top = 6.dp, bottom = 6.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector = AppIcons.ErrorOutline,
                  contentDescription = null,
                  tint = SignalCrimson,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = ui.error.orEmpty(),
                  style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                  color = Color(0xFFFECDD3),
                  modifier = Modifier.weight(1f),
                )
                IconButton(
                  onClick = {
                    val errText = ui.error.orEmpty()
                    if (errText.isNotBlank()) {
                      copyErrorToClipboard(context, errText)
                      copiedError = true
                      Toast.makeText(context, "Error copied", Toast.LENGTH_SHORT).show()
                    }
                  },
                  modifier = Modifier
                    .size(48.dp)
                    .testTag("railway_copy_error_button"),
                ) {
                  Icon(
                    imageVector = if (copiedError) Icons.Default.Check else AppIcons.ContentCopy,
                    contentDescription = "Copy error message",
                    tint = if (copiedError) NeonEmerald else Color(0xFFFECDD3),
                    modifier = Modifier.size(18.dp),
                  )
                }
              }
            }
          }

          Button(
            onClick = onVerifyClick,
            enabled = !ui.busy,
            shape = RoundedCornerShape(999.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = ElectricCyan,
              contentColor = Color(0xFF03131A),
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(50.dp)
              .testTag("railway_verify_button"),
          ) {
            if (ui.busy) {
              CircularProgressIndicator(
                modifier = Modifier.size(18.dp),
                strokeWidth = 2.2.dp,
                color = Color(0xFF03131A),
              )
              Spacer(modifier = Modifier.width(8.dp))
            } else {
              Icon(
                imageVector = AppIcons.VerifiedUser,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
              text = stringResource(R.string.railway_verify_button),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
          }

          OutlinedButton(
            onClick = {
              launchUrlInChrome(context, RailwayApiClient.getLoginUrl(context))
              onCreateApiClick()
            },
            enabled = !ui.busy,
            shape = RoundedCornerShape(999.dp),
            border = BorderStroke(1.4.dp, RoyalGold.copy(alpha = 0.8f)),
            colors = ButtonDefaults.outlinedButtonColors(
              containerColor = RoyalGold.copy(alpha = 0.12f),
              contentColor = ImperialGoldBright,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(48.dp)
              .testTag("railway_create_api_button"),
          ) {
            Icon(
              imageVector = AppIcons.Public,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = stringResource(R.string.railway_create_api_button),
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            )
          }

            Surface(
              color = Color(0xFF0D1526),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(0.9.dp, Color(0xFF1E293B)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Column(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
              ) {
                Text(
                  text = "Quick Chrome Setup Guide:",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                  color = ImperialGoldBright,
                )
                Text(
                  text = "1. Tap \"Create API (Chrome)\" -> select your Gmail directly in Chrome (no password needed).\n2. Tap \"Open Tokens\" -> create & copy your API token in Chrome.\n3. Return to this app — token auto-detects from clipboard & verifies!",
                  style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp, lineHeight = 14.5.sp),
                  color = Color(0xFF94A3B8),
                )
              }
            }
          }
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
    }
  }
}

private val TOKEN_CANDIDATE_REGEX = Regex(
  """^(?:rw_[A-Za-z0-9._-]{16,128}|[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}|rwt_[A-Za-z0-9._-]{16,128})$""",
)

private fun isLikelyCapturedApiToken(raw: String): Boolean {
  val clean = raw.trim()
  if (clean.contains("://") || clean.contains(" ") || clean.contains("\n")) return false
  return TOKEN_CANDIDATE_REGEX.matches(clean) ||
    (RailwayApiClient.isTokenFormatPlausible(clean) && clean.length in 24..140 && !clean.contains("."))
}

@Composable
internal fun RailwayOnboardingWebViewOverlay(
  ui: RailwayUiSnapshot,
  onTokenChange: (String) -> Unit,
  onToggleInlineApiBar: (Boolean) -> Unit,
  onSubmitTokenFromWebView: (String) -> Unit,
  onClose: () -> Unit,
) {
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current
  val loginUrl = remember(context) { RailwayApiClient.getLoginUrl(context) }
  val tokensUrl = remember(context) { RailwayApiClient.getTokensUrl(context) }
  var chromeStep by remember { mutableIntStateOf(1) }
  var statusBanner by remember { mutableStateOf("") }
  var lastSubmittedToken by remember { mutableStateOf("") }

  val handleCapturedToken: (String, Boolean) -> Unit = remember(onTokenChange, onSubmitTokenFromWebView) {
    { token, autoVerify ->
      val clean = token.trim()
      if (clean.isNotBlank() && isLikelyCapturedApiToken(clean)) {
        onTokenChange(clean)
        onToggleInlineApiBar(true)
        chromeStep = 3
        if (autoVerify && clean != lastSubmittedToken) {
          lastSubmittedToken = clean
          statusBanner = "API token detected from Chrome — verifying server…"
          onSubmitTokenFromWebView(clean)
        } else {
          statusBanner = "API token ready — tap Verify & Setup Server."
        }
      }
    }
  }

  BackHandler { onClose() }

  DisposableEffect(context, lifecycleOwner) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
    val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
      val clip = readClipboardText(context)
      if (isLikelyCapturedApiToken(clip)) {
        handleCapturedToken(clip, true)
      }
    }
    val lifecycleObserver = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        val clip = readClipboardText(context)
        if (isLikelyCapturedApiToken(clip)) {
          handleCapturedToken(clip, clip != lastSubmittedToken)
        } else if (chromeStep == 1) {
          chromeStep = 2
          statusBanner = "Signed in with Gmail in Chrome? Tap \"Open Tokens\" below to create & copy your API key."
        }
      }
    }
    runCatching { cm?.addPrimaryClipChangedListener(clipListener) }
    lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
    onDispose {
      runCatching { cm?.removePrimaryClipChangedListener(clipListener) }
      lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .background(
        Brush.verticalGradient(
          colors = listOf(
            Color(0xFF050812),
            Color(0xFF070E1E),
            Color(0xFF04070E),
          ),
        ),
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .imePadding()
      .testTag("railway_webview_overlay"),
  ) {
    // Top Header Bar
    Surface(
      color = Color(0xFF0B1222),
      border = BorderStroke(1.dp, ElectricCyan.copy(alpha = 0.35f)),
      shadowElevation = 8.dp,
      modifier = Modifier.fillMaxWidth(),
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        IconButton(
          onClick = onClose,
          modifier = Modifier
            .size(48.dp)
            .testTag("railway_webview_close_button"),
        ) {
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = stringResource(R.string.cd_railway_webview_close),
            tint = Color(0xFFF8FAFC),
          )
        }

        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(R.string.railway_webview_title),
            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
            color = Color(0xFFF8FAFC),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text = "Genuine Chrome Session · Zero Google Alerts",
            fontFamily = JetBrainsMonoFamily,
            fontSize = 10.sp,
            color = NeonEmerald,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        Button(
          onClick = {
            chromeStep = 2
            launchUrlInChrome(context, tokensUrl)
            statusBanner = "Opened API Tokens page in Chrome — create token, copy it, and return here."
          },
          shape = RoundedCornerShape(999.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = RoyalGold,
            contentColor = OnRoyalGold,
          ),
          modifier = Modifier
            .height(48.dp)
            .testTag("railway_account_created_button"),
        ) {
          Text(
            text = stringResource(R.string.railway_account_created_btn),
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
            ),
            maxLines = 1,
          )
        }

        Button(
          onClick = {
            val clip = readClipboardText(context)
            if (isLikelyCapturedApiToken(clip) && ui.tokenInput.isBlank()) {
              onTokenChange(clip)
            }
            onToggleInlineApiBar(!ui.showInlineApiBarInWebView)
          },
          shape = RoundedCornerShape(999.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (ui.showInlineApiBarInWebView) NeonEmerald else ElectricCyan,
            contentColor = Color(0xFF03131A),
          ),
          modifier = Modifier
            .height(48.dp)
            .testTag("railway_your_api_button"),
        ) {
          Icon(
            imageVector = AppIcons.Key,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = stringResource(R.string.railway_your_api_btn),
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 11.sp,
              fontWeight = FontWeight.ExtraBold,
            ),
            maxLines = 1,
          )
        }
      }
    }

    // Companion Body
    Column(
      modifier = Modifier
        .weight(1f)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = 18.dp, vertical = 18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Surface(
        color = Color(0xFF0A1222),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.2.dp, ElectricCyan.copy(alpha = 0.45f)),
        shadowElevation = 14.dp,
        modifier = Modifier
          .fillMaxWidth()
          .widthIn(max = 460.dp),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Surface(
              color = NeonEmerald.copy(alpha = 0.16f),
              shape = CircleShape,
              border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
            ) {
              Icon(
                imageVector = AppIcons.Public,
                contentDescription = null,
                tint = NeonEmerald,
                modifier = Modifier.padding(8.dp).size(20.dp),
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Chrome Direct Gmail Sign-In",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = Color(0xFFF8FAFC),
              )
              Text(
                text = "No embedded WebView, no password prompts — pick your Gmail directly in Chrome.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF94A3B8),
              )
            }
          }

          if (statusBanner.isNotBlank()) {
            Surface(
              color = NeonEmerald.copy(alpha = 0.12f),
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.45f)),
              modifier = Modifier.fillMaxWidth(),
            ) {
              Text(
                text = statusBanner,
                style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
                color = NeonEmerald,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
              )
            }
          }

          // Step 1: Login via Chrome
          Button(
            onClick = {
              chromeStep = 1
              launchUrlInChrome(context, loginUrl)
              statusBanner = "Opened Railway in Chrome — tap Continue with Google and select your Gmail."
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (chromeStep == 1) NeonEmerald else Color(0xFF102A24),
              contentColor = if (chromeStep == 1) Color(0xFF03170E) else NeonEmerald,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("railway_pick_gmail_button"),
          ) {
            Icon(
              imageVector = AppIcons.Public,
              contentDescription = stringResource(R.string.cd_railway_pick_gmail),
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "1. ${stringResource(R.string.railway_pick_gmail_btn)}",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          // Step 2: Open API Tokens page directly in Chrome
          Button(
            onClick = {
              chromeStep = 2
              launchUrlInChrome(context, tokensUrl)
              statusBanner = "Create a New Token in Chrome, copy it, then switch back to this screen."
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
              containerColor = if (chromeStep >= 2) RoyalGold else Color(0xFF211A0A),
              contentColor = if (chromeStep >= 2) OnRoyalGold else ImperialGoldBright,
            ),
            modifier = Modifier
              .fillMaxWidth()
              .height(52.dp)
              .testTag("railway_open_tokens_chrome_button"),
          ) {
            Icon(
              imageVector = AppIcons.Key,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
              text = "2. Open Railway Tokens in Chrome",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }

          Text(
            text = stringResource(R.string.railway_auto_capturing_hint),
            style = MaterialTheme.typography.labelSmall.copy(lineHeight = 16.sp),
            color = Color(0xFF94A3B8),
          )
        }
      }

      // Step 3: Paste & Verify Token Card
      AnimatedVisibility(
        visible = ui.showInlineApiBarInWebView || chromeStep >= 2 || ui.tokenInput.isNotBlank(),
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
      ) {
        Surface(
          color = Color(0xFF0A1222),
          shape = RoundedCornerShape(20.dp),
          border = BorderStroke(1.2.dp, NeonEmerald.copy(alpha = 0.5f)),
          shadowElevation = 14.dp,
          modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 460.dp),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Text(
              text = "3. Paste & Verify Railway API Token",
              style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              color = ElectricCyan,
            )

            Row(
              modifier = Modifier.fillMaxWidth(),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedTextField(
                value = ui.tokenInput,
                onValueChange = onTokenChange,
                singleLine = true,
                label = { Text(stringResource(R.string.railway_token_label), fontSize = 11.5.sp) },
                placeholder = { Text(stringResource(R.string.railway_token_hint), fontSize = 11.5.sp) },
                trailingIcon = {
                  IconButton(
                    onClick = {
                      val clip = readClipboardText(context)
                      if (clip.isNotBlank()) {
                        onTokenChange(clip)
                        statusBanner = "Token pasted from clipboard."
                      }
                    },
                    modifier = Modifier
                      .size(48.dp)
                      .testTag("railway_webview_paste_button"),
                  ) {
                    Icon(
                      imageVector = AppIcons.ContentPaste,
                      contentDescription = stringResource(R.string.cd_paste_token),
                      tint = NeonEmerald,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                },
                keyboardOptions = KeyboardOptions(
                  keyboardType = KeyboardType.Ascii,
                  imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(onDone = { onSubmitTokenFromWebView(ui.tokenInput) }),
                textStyle = TextStyle(
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 12.5.sp,
                  color = Color(0xFFF8FAFC),
                ),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedBorderColor = NeonEmerald,
                  unfocusedBorderColor = ElectricCyan.copy(alpha = 0.45f),
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("railway_webview_token_input"),
              )
            }

            AnimatedVisibility(visible = !ui.error.isNullOrBlank()) {
              Text(
                text = ui.error.orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = SignalCrimson,
              )
            }

            Button(
              onClick = { onSubmitTokenFromWebView(ui.tokenInput) },
              enabled = !ui.busy,
              shape = RoundedCornerShape(999.dp),
              colors = ButtonDefaults.buttonColors(
                containerColor = NeonEmerald,
                contentColor = Color(0xFF03170E),
              ),
              modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("railway_webview_submit_btn"),
            ) {
              Icon(
                imageVector = Icons.Default.Check,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text(
                text = "Verify & Setup Server",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
              )
            }
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun RailwayProvisioningOverlay(
  ui: RailwayUiSnapshot,
  neonEdgeBrush: Brush,
  rgbSweepBrush: Brush,
  rgbAngle: Float,
  onCancelSetup: () -> Unit,
) {
  BackHandler(enabled = true) {}

  val animatedProgress by animateFloatAsState(
    targetValue = ui.setupProgress.coerceIn(0.05f, 1f),
    animationSpec = tween(durationMillis = 420, easing = FastOutSlowInEasing),
    label = "railwayProvisioningProgress",
  )
  val pct = (animatedProgress * 100f).toInt().coerceIn(0, 100)

  val pulseTransition = rememberInfiniteTransition(label = "cloudBootPulse")
  val haloAlpha by pulseTransition.animateFloat(
    initialValue = 0.25f,
    targetValue = 0.72f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200, easing = LinearEasing),
      repeatMode = RepeatMode.Reverse,
    ),
    label = "haloAlpha",
  )

  val step1Done = animatedProgress >= 0.24f
  val step2Done = animatedProgress >= 0.34f
  val step3Done = animatedProgress >= 0.99f

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(Color(0xF0040710))
      .background(
        Brush.radialGradient(
          colors = listOf(
            ElectricCyan.copy(alpha = 0.22f * haloAlpha),
            CyberViolet.copy(alpha = 0.14f),
            Color.Transparent,
          ),
          radius = 960f,
        ),
      )
      .windowInsetsPadding(WindowInsets.safeDrawing)
      .clickable(enabled = true, onClick = {})
      .padding(horizontal = 20.dp, vertical = 20.dp)
      .testTag("railway_provisioning_overlay"),
    contentAlignment = Alignment.Center,
  ) {
    Surface(
      color = Color(0xFF0A101E),
      shape = RoundedCornerShape(24.dp),
      border = BorderStroke(1.8.dp, neonEdgeBrush),
      shadowElevation = 24.dp,
      modifier = Modifier
        .fillMaxWidth()
        .widthIn(max = 430.dp),
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(
            Brush.verticalGradient(
              colors = listOf(
                ElectricCyan.copy(alpha = 0.12f),
                Color.Transparent,
                DeepGoldSurface.copy(alpha = 0.18f),
              ),
            ),
          )
          .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Surface(
          color = NeonEmerald.copy(alpha = 0.15f),
          shape = RoundedCornerShape(999.dp),
          border = BorderStroke(1.dp, NeonEmerald.copy(alpha = 0.55f)),
        ) {
          Text(
            text = "RAILWAY CLOUD PROVISIONING",
            style = MaterialTheme.typography.labelSmall.copy(
              fontSize = 10.sp,
              fontWeight = FontWeight.ExtraBold,
              letterSpacing = 1.sp,
            ),
            color = NeonEmerald,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
          )
        }

        Box(
          contentAlignment = Alignment.Center,
          modifier = Modifier
            .size(118.dp)
            .drawBehind {
              val outerR = size.minDimension / 2f - 3.dp.toPx()
              rotate(degrees = rgbAngle, pivot = center) {
                drawCircle(
                  brush = rgbSweepBrush,
                  radius = outerR,
                  style = Stroke(width = 4.5.dp.toPx(), cap = StrokeCap.Round),
                  alpha = 0.85f,
                )
              }
            },
        ) {
          Image(
            painter = painterResource(R.drawable.img_a9x_emblem),
            contentDescription = "Cloud Engine Shield",
            contentScale = ContentScale.Crop,
            modifier = Modifier
              .size(100.dp)
              .clip(CircleShape)
              .border(1.5.dp, RoyalGold.copy(alpha = 0.7f), CircleShape),
          )
        }

        Text(
          text = stringResource(R.string.railway_setup_title),
          style = MaterialTheme.typography.titleMedium.copy(
            fontSize = 18.sp,
            fontWeight = FontWeight.ExtraBold,
          ),
          color = Color(0xFFF8FAFC),
          textAlign = TextAlign.Center,
        )

        Text(
          text = if (ui.accountLabel.isNotBlank()) {
            "Linked Account: ${ui.accountLabel}"
          } else {
            stringResource(R.string.railway_setup_subtitle)
          },
          style = MaterialTheme.typography.bodySmall.copy(lineHeight = 17.sp),
          color = Color(0xFFB6C4DB),
          textAlign = TextAlign.Center,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
          ProvisionStepRow(label = "Authenticate Railway API Token", done = step1Done, active = !step1Done)
          ProvisionStepRow(label = "Link Cloud Runner Service", done = step2Done, active = step1Done && !step2Done)
          ProvisionStepRow(label = "Setup Cloud Python Modules & .A9X Shield", done = step3Done, active = step2Done && !step3Done)
        }

        Column(
          modifier = Modifier.fillMaxWidth(),
          verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = ui.setupMessage.ifBlank { "Configuring cloud environment…" },
              fontFamily = JetBrainsMonoFamily,
              fontSize = 10.5.sp,
              color = ElectricCyan,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              color = NeonEmerald.copy(alpha = 0.16f),
              shape = RoundedCornerShape(999.dp),
              border = BorderStroke(0.9.dp, NeonEmerald.copy(alpha = 0.6f)),
            ) {
              Text(
                text = "$pct%",
                fontFamily = JetBrainsMonoFamily,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = NeonEmerald,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
              )
            }
          }

          LinearProgressIndicator(
            progress = { animatedProgress },
            color = NeonEmerald,
            trackColor = ElectricCyan.copy(alpha = 0.16f),
            modifier = Modifier
              .fillMaxWidth()
              .height(7.dp)
              .clip(RoundedCornerShape(999.dp)),
          )
        }

        if (ui.installedPackages.isNotEmpty()) {
          FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            ui.installedPackages.takeLast(8).forEach { pkg ->
              Surface(
                color = ElectricCyan.copy(alpha = 0.11f),
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(0.8.dp, ElectricCyan.copy(alpha = 0.42f)),
              ) {
                Text(
                  text = pkg,
                  fontFamily = JetBrainsMonoFamily,
                  fontSize = 9.5.sp,
                  color = ElectricCyan,
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                )
              }
            }
          }
        }

        if (!step3Done) {
          TextButton(
            onClick = onCancelSetup,
            modifier = Modifier.testTag("railway_cancel_setup_button"),
          ) {
            Text(
              text = "Cancel Setup",
              style = MaterialTheme.typography.labelMedium,
              color = SignalAmber,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProvisionStepRow(
  label: String,
  done: Boolean,
  active: Boolean,
) {
  val accent = when {
    done -> NeonEmerald
    active -> ElectricCyan
    else -> Color(0xFF475569)
  }
  Surface(
    color = accent.copy(alpha = if (done || active) 0.10f else 0.04f),
    shape = RoundedCornerShape(10.dp),
    border = BorderStroke(0.9.dp, accent.copy(alpha = if (done || active) 0.48f else 0.2f)),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      if (done) {
        Icon(
          imageVector = Icons.Default.Check,
          contentDescription = null,
          tint = NeonEmerald,
          modifier = Modifier.size(15.dp),
        )
      } else if (active) {
        CircularProgressIndicator(
          modifier = Modifier.size(14.dp),
          strokeWidth = 1.8.dp,
          color = ElectricCyan,
        )
      } else {
        Icon(
          imageVector = Icons.Default.Lock,
          contentDescription = null,
          tint = Color(0xFF475569),
          modifier = Modifier.size(14.dp),
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall.copy(
          fontWeight = if (done || active) FontWeight.Bold else FontWeight.Medium,
        ),
        color = if (done || active) Color(0xFFF1F5F9) else Color(0xFF64748B),
      )
    }
  }
}
