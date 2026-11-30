package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.AccountTier
import com.example.model.Country
import com.example.ui.components.BaghlanBrandMark
import com.example.ui.components.BaghlanLogoVariant
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    currentLanguage: AppLanguage,
    existingUsernames: Set<String> = emptySet(),
    onSelectLanguage: (AppLanguage) -> Unit,
    onAuthSuccess: (name: String?, phone: String, tier: AccountTier?) -> Unit,
    onRegisterSuccess: (
        fullName: String,
        phone: String,
        username: String,
        password: String,
        purchasePin: String,
        country: Country,
        tier: AccountTier,
        language: AppLanguage,
        referralCode: String,
        profilePhotoPath: String
    ) -> Unit = { fullName, phone, _, _, _, _, tier, _, _, _ ->
        onAuthSuccess(fullName, phone, tier)
    },
    onOpenAdmin: () -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current
    var authSheetMode by remember { mutableStateOf<AuthSheetMode?>(null) }
    var showRegisterWizard by remember { mutableStateOf(false) }

    if (showRegisterWizard) {
        RegisterScreen(
            currentLanguage = currentLanguage,
            existingUsernames = existingUsernames,
            onSelectLanguage = onSelectLanguage,
            onBackToAuth = { showRegisterWizard = false },
            onSwitchToLogin = {
                showRegisterWizard = false
                authSheetMode = AuthSheetMode.LOGIN
            },
            onCompleteRegistration = { fullName, phone, username, password, purchasePin, country, tier, language, referralCode, photoPath ->
                showRegisterWizard = false
                onRegisterSuccess(
                    fullName,
                    phone,
                    username,
                    password,
                    purchasePin,
                    country,
                    tier,
                    language,
                    referralCode,
                    photoPath
                )
            }
        )
        return
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        EmeraldDark,
                        EmeraldPrimary,
                        MaterialTheme.colorScheme.background
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top subtle trust pill
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color.White.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, GoldSecondary.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.VerifiedUser,
                        contentDescription = strings.appName,
                        tint = GoldSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "AFN • IRT • TRY • USD • USDT",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Center Brand Logo + Slogan
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .padding(vertical = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    shape = RoundedCornerShape(30.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(2.dp, GoldSecondary.copy(alpha = 0.72f))
                ) {
                    Box(
                        modifier = Modifier.padding(10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BaghlanBrandMark(
                            variant = BaghlanLogoVariant.SQUARE,
                            size = 104.dp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = strings.appName,
                    style = MaterialTheme.typography.displayLarge,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = strings.slogan,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }

            // Action Card + Bottom Language Selector
            Column(
                modifier = Modifier.widthIn(max = 480.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = { authSheetMode = AuthSheetMode.LOGIN },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("login_phone_button"),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhoneAndroid,
                                contentDescription = strings.loginWithPhone,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.loginWithPhone,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { showRegisterWizard = true },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("register_button"),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, ext.gold)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PersonAdd,
                                contentDescription = strings.register,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = strings.register,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        TextButton(
                            onClick = onOpenAdmin,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_open_admin_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.AdminPanelSettings,
                                contentDescription = "پنل مدیریت بغلان پی",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "ورود به پنل مدیریت (Admin Panel)",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Language selector at bottom
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = strings.languageSetting,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = strings.languageSetting,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        val selected = lang == currentLanguage
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(14.dp))
                                .testTag("auth_lang_${lang.code}")
                                .clickable { onSelectLanguage(lang) },
                            shape = RoundedCornerShape(14.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (selected) MaterialTheme.colorScheme.primary else ext.cardBorder
                            )
                        ) {
                            Text(
                                text = lang.nativeName,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    // Interactive Phone + OTP Sheet
    val mode = authSheetMode
    if (mode != null) {
        var phone by remember { mutableStateOf("+93 799 123 456") }
        var fullName by remember { mutableStateOf("") }
        var selectedTier by remember { mutableStateOf(AccountTier.AGENT) }
        var stepOtp by remember { mutableStateOf(false) }
        var otp by remember { mutableStateOf("") }
        var errorText by remember { mutableStateOf<String?>(null) }

        ModalBottomSheet(
            onDismissRequest = { authSheetMode = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp)
                    .padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = if (stepOtp) strings.enterOtpTitle
                    else if (mode == AuthSheetMode.LOGIN) strings.loginWithPhone
                    else strings.register,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )

                if (!stepOtp) {
                    if (mode == AuthSheetMode.REGISTER) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = {
                                fullName = it
                                errorText = null
                            },
                            label = { Text(strings.fullNameHint) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("auth_name_input"),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp)
                        )
                        Text(
                            text = strings.accountTierLabel,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AccountTier.entries.forEach { tier ->
                                FilterChip(
                                    selected = selectedTier == tier,
                                    onClick = { selectedTier = tier },
                                    label = { Text(tier.label(strings)) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = phone,
                        onValueChange = {
                            phone = it
                            errorText = null
                        },
                        label = { Text(strings.phoneHint) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_phone_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp)
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.errorSoft
                        )
                    }

                    Button(
                        onClick = {
                            if (phone.trim().length < 7) {
                                errorText = strings.phoneHint
                            } else if (mode == AuthSheetMode.REGISTER && fullName.isBlank()) {
                                errorText = strings.fullNameHint
                            } else {
                                stepOtp = true
                                errorText = null
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("auth_continue_otp_button"),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(strings.confirm, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Text(
                        text = phone,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    AssistChip(
                        onClick = { otp = "1234" },
                        modifier = Modifier.testTag("fill_demo_otp_chip"),
                        label = { Text(strings.demoOtpNote) }
                    )
                    OutlinedTextField(
                        value = otp,
                        onValueChange = {
                            if (it.length <= 4) {
                                otp = it
                                errorText = null
                            }
                        },
                        label = { Text(strings.otpHint) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_otp_input"),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp)
                    )
                    if (errorText != null) {
                        Text(
                            text = errorText!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.errorSoft
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = { stepOtp = false },
                            modifier = Modifier.height(50.dp)
                        ) {
                            Text(strings.back)
                        }
                        Button(
                            onClick = {
                                if (otp.length < 4) {
                                    errorText = strings.otpHint
                                } else {
                                    authSheetMode = null
                                    onAuthSuccess(
                                        if (mode == AuthSheetMode.REGISTER) fullName else null,
                                        phone,
                                        if (mode == AuthSheetMode.REGISTER) selectedTier else null
                                    )
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("auth_verify_button"),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text(strings.verifyAndEnter, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

private enum class AuthSheetMode { LOGIN, REGISTER }
