package com.LvKNnT.thecodecup.ui.screens

import android.app.Activity
import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.LvKNnT.thecodecup.LocaleManager
import com.LvKNnT.thecodecup.R
import com.LvKNnT.thecodecup.data.model.ThemeMode
import com.LvKNnT.thecodecup.ui.theme.CoffeeAccent
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavy
import com.LvKNnT.thecodecup.ui.theme.CoffeeNavyText
import com.LvKNnT.thecodecup.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: AppViewModel,
    onBack: () -> Unit,
    onMessage: (String) -> Unit = {}
) {
    val profile by viewModel.profile.collectAsState()
    val preferences by viewModel.preferences.collectAsState()
    val context = LocalContext.current
    val savedMessage = stringResource(R.string.profile_updated)

    val pickImage = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            // Keep read access to the picked photo across process death.
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            viewModel.updateProfile(profile.copy(avatarUri = uri.toString()))
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets(0),
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.profile)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(painterResource(R.drawable.ic_arrow_left), contentDescription = stringResource(R.string.back))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            Box(modifier = Modifier.align(Alignment.CenterHorizontally)) {
                Box(
                    modifier = Modifier
                        .size(84.dp)
                        .clip(CircleShape)
                        .background(CoffeeNavy)
                        .clickable {
                            pickImage.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    if (profile.avatarUri != null) {
                        AsyncImage(
                            model = profile.avatarUri,
                            contentDescription = stringResource(R.string.change_photo),
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(84.dp).clip(CircleShape)
                        )
                    } else {
                        Text(
                            text = profile.name.take(1).uppercase().ifEmpty { "?" },
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(CoffeeNavy),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.PhotoCamera,
                        contentDescription = stringResource(R.string.change_photo),
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(top = 24.dp)) {
                EditableField(
                    label = stringResource(R.string.full_name),
                    value = profile.name,
                    singleLine = true,
                    icon = { Icon(Icons.Filled.Person, contentDescription = null, tint = CoffeeAccent, modifier = Modifier.size(20.dp)) },
                    onConfirm = {
                        viewModel.updateProfile(profile.copy(name = it))
                        onMessage(savedMessage)
                    }
                )
                HorizontalDivider()
                EditableField(
                    label = stringResource(R.string.phone_number),
                    value = profile.phone,
                    singleLine = true,
                    icon = { Icon(painterResource(R.drawable.ic_message), contentDescription = null, tint = CoffeeAccent, modifier = Modifier.size(20.dp)) },
                    onConfirm = {
                        viewModel.updateProfile(profile.copy(phone = it))
                        onMessage(savedMessage)
                    }
                )
                HorizontalDivider()
                EditableField(
                    label = stringResource(R.string.email),
                    value = profile.email,
                    singleLine = true,
                    icon = { Icon(Icons.Filled.Email, contentDescription = null, tint = CoffeeAccent, modifier = Modifier.size(20.dp)) },
                    onConfirm = {
                        viewModel.updateProfile(profile.copy(email = it))
                        onMessage(savedMessage)
                    }
                )
                HorizontalDivider()
                EditableField(
                    label = stringResource(R.string.address),
                    value = profile.address,
                    singleLine = false,
                    icon = { Icon(painterResource(R.drawable.ic_location), contentDescription = null, tint = CoffeeAccent, modifier = Modifier.size(20.dp)) },
                    onConfirm = {
                        viewModel.updateProfile(profile.copy(address = it))
                        onMessage(savedMessage)
                    }
                )
                HorizontalDivider()
            }

            Text(
                stringResource(R.string.appearance),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp)
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DarkMode, contentDescription = null, tint = CoffeeAccent)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 14.dp)
                ) {
                    ThemeMode.entries.forEach { mode ->
                        FilterChip(
                            selected = preferences.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            label = { Text(stringResource(mode.labelRes())) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CoffeeNavy.copy(alpha = 0.14f),
                                selectedLabelColor = CoffeeNavy
                            )
                        )
                    }
                }
            }

            Text(
                stringResource(R.string.language),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(top = 28.dp, bottom = 12.dp)
            )
            val currentLang = LocalConfiguration.current.locales[0].language
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Language, contentDescription = null, tint = CoffeeAccent)
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(start = 14.dp)
                ) {
                    LanguageChip(stringResource(R.string.lang_english), currentLang != LocaleManager.VI) {
                        applyLanguage(context, LocaleManager.EN)
                    }
                    LanguageChip(stringResource(R.string.lang_vietnamese), currentLang == LocaleManager.VI) {
                        applyLanguage(context, LocaleManager.VI)
                    }
                }
            }
        }
    }
}

private fun ThemeMode.labelRes(): Int = when (this) {
    ThemeMode.SYSTEM -> R.string.theme_system
    ThemeMode.LIGHT -> R.string.theme_light
    ThemeMode.DARK -> R.string.theme_dark
}

private fun applyLanguage(context: android.content.Context, lang: String) {
    if (LocaleManager.getLanguage(context) == lang) return
    LocaleManager.setLanguage(context, lang)
    (context as? Activity)?.recreate()
}

@Composable
private fun LanguageChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = CoffeeNavy.copy(alpha = 0.14f),
            selectedLabelColor = CoffeeNavy
        )
    )
}

@Composable
private fun EditableField(
    label: String,
    value: String,
    singleLine: Boolean,
    icon: @Composable () -> Unit,
    onConfirm: (String) -> Unit
) {
    var editing by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable(editing) { mutableStateOf(value) }

    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(CoffeeNavy.copy(alpha = 0.08f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }
        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            if (editing) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = singleLine
                )
            } else {
                Text(value, style = MaterialTheme.typography.bodyLarge, color = CoffeeNavyText)
            }
        }
        IconButton(onClick = {
            if (editing) onConfirm(draft)
            editing = !editing
        }) {
            if (editing) {
                Icon(Icons.Filled.Check, contentDescription = stringResource(R.string.save), tint = CoffeeAccent)
            } else {
                Icon(painterResource(R.drawable.ic_edit), contentDescription = stringResource(R.string.edit), tint = CoffeeAccent)
            }
        }
    }
}
