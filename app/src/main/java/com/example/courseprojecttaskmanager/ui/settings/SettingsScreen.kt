package com.example.courseprojecttaskmanager.ui.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.courseprojecttaskmanager.data.model.User
import com.example.courseprojecttaskmanager.data.repository.AppThemeMode
import com.example.courseprojecttaskmanager.notification.NotificationHelper

@Composable
fun SettingsScreen(
    user: User,
    currentThemeMode: AppThemeMode,
    isNotificationsEnabled: Boolean,
    onThemeModeChanged: (AppThemeMode) -> Unit,
    onNotificationsToggled: (Boolean) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted ->
            if (isGranted) {
                NotificationHelper.showNotification(
                    context = context,
                    title = "🔔 Проверка уведомлений",
                    message = "Уведомления работают отлично!",
                    notificationId = 9999
                )
                Toast.makeText(context, "Уведомление отправлено!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "Разрешите отправку уведомлений в настройках!", Toast.LENGTH_LONG).show()
            }
        }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // --- ВЕРХНИЙ БАР ---
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Назад к задачам",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "НАСТРОЙКИ",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- КАРТОЧКА 1: ТЕМА ОФОРМЛЕНИЯ ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Тема оформления",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(10.dp))

                ThemeOptionRow(
                    title = "☀️ Светлая тема",
                    selected = currentThemeMode == AppThemeMode.LIGHT,
                    onClick = { onThemeModeChanged(AppThemeMode.LIGHT) }
                )

                ThemeOptionRow(
                    title = "🌙 Тёмная тема",
                    selected = currentThemeMode == AppThemeMode.DARK,
                    onClick = { onThemeModeChanged(AppThemeMode.DARK) }
                )

                ThemeOptionRow(
                    title = "📱 Как в системе",
                    selected = currentThemeMode == AppThemeMode.SYSTEM,
                    onClick = { onThemeModeChanged(AppThemeMode.SYSTEM) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- КАРТОЧКА 2: НАПОМИНАНИЯ И УВЕДОМЛЕНИЯ ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Уведомления и напоминания",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Локальные напоминания",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "Получать уведомления о запланированных задачах",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Switch(
                        checked = isNotificationsEnabled,
                        onCheckedChange = onNotificationsToggled
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            val hasPermission = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) == PackageManager.PERMISSION_GRANTED

                            if (!hasPermission) {
                                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                NotificationHelper.showNotification(
                                    context = context,
                                    title = "🔔 Проверка уведомлений",
                                    message = "Уведомления работают отлично!",
                                    notificationId = 9999
                                )
                                Toast.makeText(context, "Уведомление отправлено!", Toast.LENGTH_SHORT).show()
                            }
                        } else {
                            NotificationHelper.showNotification(
                                context = context,
                                title = "🔔 Проверка уведомлений",
                                message = "Уведомления работают отлично!",
                                notificationId = 9999
                            )
                            Toast.makeText(context, "Уведомление отправлено!", Toast.LENGTH_SHORT).show()
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Проверить уведомление")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- КАРТОЧКА 3: ИНФОРМАЦИЯ О ПРОФИЛЕ И ПРИЛОЖЕНИИ ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Text(
                    text = "Информация",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Аккаунт: ${user.name.ifBlank { user.email }}",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "Email: ${user.email}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "FLiJTaskManager v1.0 (MVP)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun ThemeOptionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun SettingsScreenPreview() {
    val dummyUser = User(email = "test@example.com", name = "Тестовый Пользователь")
    com.example.courseprojecttaskmanager.ui.theme.CourseProjecttaskManagerTheme {
        SettingsScreen(
            user = dummyUser,
            currentThemeMode = AppThemeMode.SYSTEM,
            isNotificationsEnabled = true,
            onThemeModeChanged = {},
            onNotificationsToggled = {},
            onBack = {}
        )
    }
}
