package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.credentials.CredentialManager
import com.example.core.onGoogleSignInClicked
import com.example.ui.components.TaskyarCalloutCard
import com.example.ui.components.TaskyarPrimaryButton
import com.example.ui.components.TaskyarSecondaryButton
import com.example.ui.components.TaskyarTextField
import com.example.ui.components.WorkiBrandMark
import com.example.ui.components.WorkiListRowCard
import com.example.ui.theme.TaskyarSpace
import com.example.ui.theme.TaskyarTheme

/**
 * Exact visual implementation of PDF Pages 1 (Light) & 19 (Dark):
 * - Deep plum rounded document badge
 * - Bold plum headline + calm subtitle
 * - Rounded mobile hint input ("شمارهٔ موبایل" / "...۰۹")
 * - "با ورکی" section with 3 floating white/dark-plum feature row cards
 * - Docked stacked plum primary button (real Google Sign-In) + soft blush secondary button
 */
@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    onOpenRules: () -> Unit = {}
) {
    val c = TaskyarTheme.colors
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var phoneHint by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = TaskyarSpace.xl, vertical = 22.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Top plum document icon badge (matches pp. 1 & 19)
            WorkiBrandMark(size = 54.dp)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "کار بسپار، از همان حساب درآمد داشته باش",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 26.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = c.plumHeadline
                )
                Text(
                    text = "نتیجه، زمان و مبلغ از اول روشن است",
                    style = MaterialTheme.typography.bodyLarge,
                    color = c.textMuted
                )
            }

            TaskyarTextField(
                value = phoneHint,
                onValueChange = { phoneHint = it },
                label = "شمارهٔ موبایل",
                placeholder = "...۰۹",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                testTag = "auth_phone_input"
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "با ورکی",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = c.plumHeadline
                )

                WorkiListRowCard(
                    title = "توافق روشن",
                    subtitle = "نتیجه، مهلت و مبلغ پیش از شروع",
                    icon = Icons.Outlined.Shield,
                    onClick = onOpenRules
                )
                WorkiListRowCard(
                    title = "دو نقش، یک حساب",
                    subtitle = "هم بسپار، هم کار بگیر",
                    icon = Icons.Outlined.PersonOutline,
                    onClick = onOpenRules
                )
                WorkiListRowCard(
                    title = "پیگیری پول",
                    subtitle = "وضعیت هر واریز جدا دیده می‌شود",
                    icon = Icons.Outlined.Payments,
                    onClick = onOpenRules
                )
            }

            if (!errorMessage.isNullOrBlank()) {
                TaskyarCalloutCard(
                    title = "خطا در ورود",
                    body = errorMessage.orEmpty(),
                    isDanger = true
                )
            }

            Spacer(Modifier.height(4.dp))
        }

        // Stacked bottom pill CTAs matching pp. 1 & 19
        Column(
            modifier = Modifier
                .widthIn(max = 500.dp)
                .fillMaxWidth()
                .padding(horizontal = TaskyarSpace.xl, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            TaskyarPrimaryButton(
                text = "ورود با حساب گوگل",
                isLoading = isLoading,
                testTag = "google_sign_in_button",
                onClick = {
                    errorMessage = null
                    isLoading = true
                    onGoogleSignInClicked(
                        context = context,
                        credentialManager = credentialManager,
                        onAuthSuccess = {
                            isLoading = false
                            onAuthSuccess()
                        },
                        onAuthError = { msg ->
                            isLoading = false
                            errorMessage = msg
                        },
                        scope = scope,
                        onAuthCancelled = { isLoading = false }
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )
            TaskyarSecondaryButton(
                text = "قواعد استفاده",
                height = 54.dp,
                onClick = onOpenRules,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
