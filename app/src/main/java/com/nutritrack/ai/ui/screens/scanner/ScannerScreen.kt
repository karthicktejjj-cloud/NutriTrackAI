@file:OptIn(ExperimentalLayoutApi::class)

package com.nutritrack.ai.ui.screens.scanner

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestaurantMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nutritrack.ai.domain.MealType
import com.nutritrack.ai.ml.FoodPrediction
import com.nutritrack.ai.ui.AppViewModelProvider
import com.nutritrack.ai.ui.components.AppCard
import com.nutritrack.ai.ui.components.ChoiceChip
import com.nutritrack.ai.ui.components.MacroProgressBar
import com.nutritrack.ai.ui.components.SectionHeader
import com.nutritrack.ai.ui.components.TopScrim
import com.nutritrack.ai.ui.theme.NutriTheme
import com.nutritrack.ai.ui.theme.nutriScreenBackgroundBrush
import java.io.File
import java.util.Locale

// The photo frame, camera preview and on-image overlays stay dark in both themes so the viewfinder
// and captured photo are never washed out by the Ivory Minimal light palette.
private val ScanFrameBackground = Color(0xFF0B0B09)
private val ScanFrameBorder = Color(0xFF3B372D)
private val ScanOverlayScrim = Color(0xB3000000)
private val ScanOn = Color(0xFFF7F4EC)
private val ScanOnVariant = Color(0xFFB8B1A3)
private val ScanAccent = Color(0xFFC6A36A)
private val ScanOnAccent = Color(0xFF201910)
private val ScanPositive = Color(0xFF9DC58F)
private val ScanError = Color(0xFFE88F82)

/**
 * Food photo scanner. Real CameraX capture and gallery pick, processed by the bundled on-device
 * TFLite classifier. The model only suggests dish names with its actual confidence scores; the
 * user always chooses the final food and enters the weight in grams on the next screens.
 */
@Composable
fun ScannerScreen(
    onOpenFood: (MealType, String) -> Unit,
    viewModel: ScannerViewModel = viewModel(factory = AppViewModelProvider.scannerFactory()),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors

    var hasPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED,
        )
    }
    var permissionRequested by rememberSaveable { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        hasPermission = granted
        permissionRequested = true
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) viewModel.analyzeUri(uri)
    }

    // Re-check on resume so granting the permission from system settings takes effect immediately.
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasPermission = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Box(modifier = Modifier.fillMaxSize().background(nutriScreenBackgroundBrush())) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 28.dp),
        ) {
            Text(text = "Scanner", style = MaterialTheme.typography.headlineMedium, color = scheme.onSurface)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Snap or pick a photo of your dish. A real on-device model suggests possible matches — you confirm the food and enter the weight.",
                style = MaterialTheme.typography.bodyMedium,
                color = scheme.onSurfaceVariant,
            )

            Spacer(modifier = Modifier.height(14.dp))
            ModelBanner(available = state.modelAvailable, modelName = state.modelName)

            Spacer(modifier = Modifier.height(14.dp))
            MealPicker(selected = state.meal, onSelected = viewModel::onMealSelected)

            Spacer(modifier = Modifier.height(14.dp))
            PhotoFrame(
                state = state,
                hasPermission = hasPermission,
                permissionRequested = permissionRequested,
                cameraError = cameraError,
                onRequestPermission = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                onOpenSettings = { openAppSettings(context) },
                onPhotoCaptured = { path ->
                    cameraError = null
                    viewModel.analyzeFile(path)
                },
                onCameraError = { message ->
                    cameraError = message
                },
            )

            Spacer(modifier = Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, extended.strongBorder),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = scheme.surface,
                        contentColor = scheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PhotoLibrary,
                        contentDescription = null,
                        tint = extended.accentText,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Choose from gallery",
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (state.preview != null) {
                    OutlinedButton(
                        onClick = viewModel::clearPhoto,
                        modifier = Modifier.height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, extended.strongBorder),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = scheme.surface,
                            contentColor = scheme.onSurface,
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            tint = extended.accentText,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "Retake", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            if (state.preview != null) {
                Spacer(modifier = Modifier.height(18.dp))
                ResultsSection(
                    state = state,
                    onRetry = viewModel::retry,
                    onPick = { label -> onOpenFood(state.meal, label) },
                )
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = { onOpenFood(state.meal, "") },
                modifier = Modifier.fillMaxWidth().height(54.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = scheme.primary,
                    contentColor = scheme.onPrimary,
                ),
            ) {
                Icon(imageVector = Icons.Rounded.RestaurantMenu, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Confirm food manually",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Nothing is logged automatically. Photos are analysed on this device and never uploaded; the model cannot estimate how much food weighs.",
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
        TopScrim(modifier = Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun ModelBanner(available: Boolean, modelName: String) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val accent = if (available) extended.positive else scheme.error
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = if (available) extended.positiveContainer else scheme.errorContainer.copy(alpha = 0.55f),
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
        tonalElevation = 0.dp,
    ) {
        Row(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = if (available) Icons.Rounded.CameraAlt else Icons.Rounded.Info,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = if (available) "On-device AI ready · $modelName" else "On-device model unavailable",
                    style = MaterialTheme.typography.titleSmall,
                    color = accent,
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = if (available) {
                        "It suggests possible dish names with real confidence scores. It does not detect portions or guarantee the dish."
                    } else {
                        "The bundled classifier couldn't be loaded on this device, so no automatic matches will be shown. Manual search and custom foods still work."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun MealPicker(selected: MealType, onSelected: (MealType) -> Unit) {
    Column {
        Text(
            text = "ADD TO",
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            MealType.entries.forEach { meal ->
                ChoiceChip(label = meal.title, selected = meal == selected, onClick = { onSelected(meal) })
            }
        }
    }
}

@Composable
private fun PhotoFrame(
    state: ScannerUiState,
    hasPermission: Boolean,
    permissionRequested: Boolean,
    cameraError: String?,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
    onPhotoCaptured: (String) -> Unit,
    onCameraError: (String) -> Unit,
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val frameHeight = minOf(maxWidth * 4f / 3f, 370.dp)
        val frameWidth = frameHeight * 3f / 4f
        Surface(
            modifier = Modifier.align(Alignment.Center).size(width = frameWidth, height = frameHeight),
            shape = RoundedCornerShape(28.dp),
            color = ScanFrameBackground,
            contentColor = ScanOn,
            border = BorderStroke(1.dp, ScanFrameBorder),
            tonalElevation = 0.dp,
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val preview = state.preview
                when {
                    preview != null -> {
                        val imageBitmap = remember(preview) { preview.asImageBitmap() }
                        Image(
                            bitmap = imageBitmap,
                            contentDescription = "Photo being analysed",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize(),
                        )
                        if (state.isAnalyzing) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(ScanOverlayScrim),
                                contentAlignment = Alignment.Center,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(color = ScanAccent, strokeWidth = 3.dp)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Running the on-device model…",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ScanOn,
                                    )
                                }
                            }
                        } else {
                            Surface(
                                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                                shape = CircleShape,
                                color = ScanOverlayScrim,
                                contentColor = ScanOn,
                            ) {
                                Text(
                                    text = "Your photo · processed on this device",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                )
                            }
                        }
                    }

                    !state.modelAvailable -> {
                        FrameMessage(
                            icon = Icons.Rounded.NoPhotography,
                            title = "Scanner AI unavailable",
                            message = "Use the gallery or the manual button below to log your food.",
                        )
                    }

                    !hasPermission -> {
                        CameraPermissionPrompt(
                            permissionRequested = permissionRequested,
                            onRequestPermission = onRequestPermission,
                            onOpenSettings = onOpenSettings,
                        )
                    }

                    cameraError != null -> {
                        FrameMessage(
                            icon = Icons.Rounded.NoPhotography,
                            title = cameraError,
                            message = "You can still choose a photo from the gallery or confirm the food manually.",
                        )
                    }

                    else -> {
                        LiveCameraView(
                            modifier = Modifier.fillMaxSize(),
                            onCaptured = onPhotoCaptured,
                            onError = onCameraError,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FrameMessage(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    message: String,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(imageVector = icon, contentDescription = null, tint = ScanAccent, modifier = Modifier.size(34.dp))
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = ScanOn,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = ScanOnVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun LiveCameraView(
    modifier: Modifier = Modifier,
    onCaptured: (String) -> Unit,
    onError: (String) -> Unit,
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val imageCapture = remember {
        ImageCapture.Builder()
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .build()
    }
    var isCapturing by remember { mutableStateOf(false) }

    DisposableEffect(lifecycleOwner, hasCameraPermission(context)) {
        val future = ProcessCameraProvider.getInstance(context)
        var boundProvider: ProcessCameraProvider? = null
        future.addListener(
            {
                try {
                    val provider = future.get()
                    boundProvider = provider
                    val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                    val selector = CameraSelector.Builder()
                        .requireLensFacing(CameraSelector.LENS_FACING_BACK)
                        .build()
                    provider.unbindAll()
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, imageCapture)
                } catch (e: Exception) {
                    onError("Live camera preview isn't available on this device.")
                }
            },
            ContextCompat.getMainExecutor(context),
        )
        onDispose {
            runCatching { boundProvider?.unbindAll() }
        }
    }

    Box(modifier = modifier) {
        AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
        ViewfinderCorners(modifier = Modifier.fillMaxSize().padding(20.dp))

        Surface(
            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            shape = CircleShape,
            color = ScanOverlayScrim,
            contentColor = ScanOn,
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(6.dp).background(ScanPositive, CircleShape))
                Spacer(modifier = Modifier.width(5.dp))
                Text(text = "Live preview", style = MaterialTheme.typography.labelSmall)
            }
        }

        // Shutter button
        Surface(
            onClick = {
                if (isCapturing) return@Surface
                isCapturing = true
                val photoFile = File(context.cacheDir, "scan_${System.currentTimeMillis()}.jpg")
                val options = ImageCapture.OutputFileOptions.Builder(photoFile).build()
                imageCapture.takePicture(
                    options,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            isCapturing = false
                            onCaptured(photoFile.absolutePath)
                        }

                        override fun onError(exception: ImageCaptureException) {
                            isCapturing = false
                            onError("The photo couldn't be taken. Please try again.")
                        }
                    },
                )
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 18.dp)
                .size(64.dp),
            shape = CircleShape,
            color = ScanAccent,
            contentColor = ScanOnAccent,
            border = BorderStroke(3.dp, ScanOn.copy(alpha = 0.85f)),
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isCapturing) {
                    CircularProgressIndicator(color = ScanOnAccent, strokeWidth = 2.5.dp, modifier = Modifier.size(24.dp))
                } else {
                    Icon(
                        imageVector = Icons.Rounded.CameraAlt,
                        contentDescription = "Take photo and identify",
                        modifier = Modifier.size(28.dp),
                    )
                }
            }
        }
        Surface(
            modifier = Modifier.align(Alignment.BottomEnd).padding(end = 14.dp, bottom = 46.dp),
            shape = RoundedCornerShape(12.dp),
            color = ScanOverlayScrim,
            contentColor = ScanOn,
        ) {
            Text(
                text = "Tap to capture",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun CameraPermissionPrompt(
    permissionRequested: Boolean,
    onRequestPermission: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(22.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.size(54.dp).background(ScanAccent.copy(alpha = 0.16f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Rounded.CameraAlt,
                contentDescription = null,
                tint = ScanAccent,
                modifier = Modifier.size(26.dp),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (permissionRequested) "Camera access is off" else "Camera access needed",
            style = MaterialTheme.typography.titleMedium,
            color = ScanOn,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = if (permissionRequested) {
                "Turn the camera on in system settings, or use the gallery and manual buttons below."
            } else {
                "Allow camera access to snap a food photo. Photos stay on this device."
            },
            style = MaterialTheme.typography.bodySmall,
            color = ScanOnVariant,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = onRequestPermission,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ScanAccent, contentColor = ScanOnAccent),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
        ) {
            Text(
                text = if (permissionRequested) "Try again" else "Allow camera",
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
            )
        }
        if (permissionRequested) {
            TextButton(onClick = onOpenSettings) {
                Text(text = "Open system settings", color = ScanAccent)
            }
        }
    }
}

@Composable
private fun ResultsSection(
    state: ScannerUiState,
    onRetry: () -> Unit,
    onPick: (String) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        when {
            state.isAnalyzing -> Unit

            state.error != null -> {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = scheme.errorContainer.copy(alpha = 0.6f),
                    contentColor = scheme.onSurface,
                    border = BorderStroke(1.dp, scheme.error.copy(alpha = 0.3f)),
                    tonalElevation = 0.dp,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Couldn't analyse this photo", style = MaterialTheme.typography.titleSmall, color = scheme.error)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = state.error, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onRetry,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, scheme.error.copy(alpha = 0.45f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = scheme.error),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                        ) {
                            Icon(imageVector = Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Try again", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }

            state.analyzedOnce && state.predictions.isEmpty() -> {
                AppCard(modifier = Modifier.fillMaxWidth(), color = scheme.surfaceContainerHigh) {
                    Text(
                        text = "No confident match",
                        style = MaterialTheme.typography.titleSmall,
                        color = scheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "The model ran on this photo, but none of its dish classes scored high enough to suggest. Food recognition is limited and can miss homemade or mixed dishes — search or confirm the food manually below.",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurfaceVariant,
                    )
                }
            }

            state.predictions.isNotEmpty() -> {
                SectionHeader(
                    title = "Possible matches",
                    trailing = {
                        Text(
                            text = "on-device",
                            style = MaterialTheme.typography.labelMedium,
                            color = extended.accentText,
                        )
                    },
                )
                Text(
                    text = "The model's top guesses with its actual confidence scores. Pick the dish that matches your photo — or search manually if none does.",
                    style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant,
                )
                if (state.lowConfidence) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        color = extended.warningContainer,
                        contentColor = scheme.onSurface,
                        border = BorderStroke(1.dp, extended.warning.copy(alpha = 0.32f)),
                        tonalElevation = 0.dp,
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Icon(imageVector = Icons.Rounded.Info, contentDescription = null, tint = extended.warning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Low confidence — the model isn't sure what this dish is. Double-check the match, or search for the food yourself.",
                                style = MaterialTheme.typography.bodySmall,
                                color = scheme.onSurfaceVariant,
                            )
                        }
                    }
                }
                state.predictions.forEachIndexed { index, prediction ->
                    PredictionRow(
                        rank = index + 1,
                        prediction = prediction,
                        onClick = { onPick(prediction.label) },
                    )
                }
                Text(
                    text = "Scores are the model's own output probabilities. A photo cannot tell how many grams you ate — that comes next.",
                    style = MaterialTheme.typography.labelSmall,
                    color = scheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PredictionRow(rank: Int, prediction: FoodPrediction, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val extended = NutriTheme.colors
    val accent = if (rank == 1) extended.accentText else extended.positive
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClickLabel = "Choose ${prediction.label}", onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = scheme.surfaceContainer,
        contentColor = scheme.onSurface,
        border = BorderStroke(1.dp, extended.border),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = if (extended.isDark) 0.18f else 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum",
                    ),
                    color = accent,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = prediction.label,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = scheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                MacroProgressBar(
                    progress = prediction.confidence,
                    color = accent,
                    height = 5.dp,
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = String.format(Locale.US, "%.1f%%", prediction.confidence * 100f),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontFeatureSettings = "tnum",
                ),
                color = accent,
            )
        }
    }
}

@Composable
private fun ViewfinderCorners(modifier: Modifier = Modifier) {
    val cornerColor = ScanAccent
    Canvas(modifier = modifier) {
        val corner = size.minDimension * 0.12f
        val stroke = 3.dp.toPx()
        val color = cornerColor
        val left = 0f
        val top = 0f
        val right = size.width
        val bottom = size.height
        drawLine(color, Offset(left, top + corner), Offset(left, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(left, top), Offset(left + corner, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(right - corner, top), Offset(right, top), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(right, top), Offset(right, top + corner), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(left, bottom - corner), Offset(left, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(left, bottom), Offset(left + corner, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(right - corner, bottom), Offset(right, bottom), strokeWidth = stroke, cap = StrokeCap.Round)
        drawLine(color, Offset(right, bottom), Offset(right, bottom - corner), strokeWidth = stroke, cap = StrokeCap.Round)
    }
}

private fun hasCameraPermission(context: Context): Boolean =
    ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED

private fun openAppSettings(context: Context) {
    val intent = Intent(
        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
        Uri.fromParts("package", context.packageName, null),
    ).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    runCatching { context.startActivity(intent) }
}
