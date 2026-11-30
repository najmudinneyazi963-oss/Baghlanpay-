package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.localization.AppLanguage
import com.example.localization.LocalAppStrings
import com.example.model.AccountTier
import com.example.model.Country
import com.example.model.PasswordStrength
import com.example.model.RegistrationValidator
import com.example.model.UsernameCheckResult
import com.example.model.normalizeNumericInput
import com.example.ui.components.SlipImageImportResult
import com.example.ui.components.importSlipImageFromUri
import com.example.ui.components.loadSampledSlipBitmap
import com.example.ui.theme.EmeraldDark
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.GoldSecondary
import com.example.ui.theme.LocalBaghlanColors
import kotlinx.coroutines.delay

@Composable
fun RegisterScreen(
    currentLanguage: AppLanguage,
    existingUsernames: Set<String>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBackToAuth: () -> Unit,
    onSwitchToLogin: () -> Unit,
    onCompleteRegistration: (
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
    ) -> Unit
) {
    val strings = LocalAppStrings.current
    val ext = LocalBaghlanColors.current
    val context = LocalContext.current

    var currentStep by remember { mutableIntStateOf(1) }

    // Step 1 State
    var fullName by remember { mutableStateOf("") }
    var fullNameTouched by remember { mutableStateOf(false) }

    var selectedCountry by remember { mutableStateOf(Country.IRAN) }
    var dialCode by remember { mutableStateOf(Country.IRAN.dialCode) }
    var phoneInput by remember { mutableStateOf("") }
    var phoneTouched by remember { mutableStateOf(false) }

    var username by remember { mutableStateOf("") }
    var usernameTouched by remember { mutableStateOf(false) }
    var isCheckingUsername by remember { mutableStateOf(false) }
    var usernameCheckResult by remember { mutableStateOf<UsernameCheckResult>(UsernameCheckResult.Idle) }

    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var passwordTouched by remember { mutableStateOf(false) }

    var confirmPassword by remember { mutableStateOf("") }
    var confirmVisible by remember { mutableStateOf(false) }
    var confirmTouched by remember { mutableStateOf(false) }

    var purchasePin by remember { mutableStateOf("") }
    var purchasePinVisible by remember { mutableStateOf(false) }
    var pinTouched by remember { mutableStateOf(false) }

    var acceptedTerms by remember { mutableStateOf(false) }
    var termsTouched by remember { mutableStateOf(false) }
    var showTermsDialog by remember { mutableStateOf(false) }

    // Step 2 State (SMS OTP)
    var smsCode by remember { mutableStateOf("") }
    var smsError by remember { mutableStateOf<String?>(null) }
    var resendSeconds by remember { mutableIntStateOf(60) }
    var resendSeed by remember { mutableIntStateOf(0) }

    // Step 3 State (Optional Profile Completion)
    var profilePhotoPath by remember { mutableStateOf("") }
    var photoError by remember { mutableStateOf<String?>(null) }
    var referralCode by remember { mutableStateOf("") }
    var selectedTier by remember { mutableStateOf(AccountTier.STANDARD) }

    // Real-time debounced username availability check
    LaunchedEffect(username, existingUsernames) {
        val trimmed = username.trim()
        if (trimmed.isEmpty()) {
            isCheckingUsername = false
            usernameCheckResult = UsernameCheckResult.Idle
            return@LaunchedEffect
        }
        isCheckingUsername = true
        delay(220)
        usernameCheckResult = RegistrationValidator.validateUsername(trimmed, existingUsernames)
        isCheckingUsername = false
    }

    // Step 2 Countdown Timer
    LaunchedEffect(currentStep, resendSeed) {
        if (currentStep == 2) {
            resendSeconds = 60
            while (resendSeconds > 0) {
                delay(1000)
                resendSeconds--
            }
        }
    }

    BackHandler {
        when (currentStep) {
            3 -> currentStep = 2
            2 -> currentStep = 1
            else -> onBackToAuth()
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            when (val res = importSlipImageFromUri(context, uri)) {
                is SlipImageImportResult.Success -> {
                    profilePhotoPath = res.localPath
                    photoError = null
                }
                is SlipImageImportResult.Error -> {
                    photoError = res.messageFa
                }
            }
        }
    }

    val passwordStrength = remember(password) {
        RegistrationValidator.evaluatePasswordStrength(password)
    }

    val fullNameError = if (fullNameTouched && fullName.trim().length < 3) {
        "نام و نام خانوادگی حداقل ۳ کاراکتر باشد"
    } else null

    val phoneError = if (phoneTouched && !RegistrationValidator.validatePhoneForDialCode(dialCode, phoneInput)) {
        when (dialCode) {
            "+98" -> "شماره معتبر ایران وارد کنید (مثال: 9121234567)"
            "+93" -> "شماره معتبر افغانستان وارد کنید (مثال: 799123456)"
            "+90" -> "شماره معتبر ترکیه وارد کنید (مثال: 5351234567)"
            else -> "شماره تماس معتبر وارد کنید"
        }
    } else null

    val usernameError = if (usernameTouched) {
        when (usernameCheckResult) {
            UsernameCheckResult.Idle -> "نام کاربری را وارد کنید"
            UsernameCheckResult.InvalidFormat -> "۳ تا ۲۴ کاراکتر انگلیسی، عدد یا _ (شروع با حرف)"
            UsernameCheckResult.Taken -> "این نام کاربری قبلاً انتخاب شده است"
            UsernameCheckResult.Available -> null
        }
    } else {
        when (usernameCheckResult) {
            UsernameCheckResult.InvalidFormat -> "۳ تا ۲۴ کاراکتر انگلیسی، عدد یا _ (شروع با حرف)"
            UsernameCheckResult.Taken -> "این نام کاربری قبلاً انتخاب شده است"
            else -> null
        }
    }

    val passwordError = if (passwordTouched) {
        when {
            password.length < 6 -> "رمز عبور حداقل باید ۶ کاراکتر باشد"
            passwordStrength == PasswordStrength.WEAK -> "رمز عبور ضعیف است؛ از عدد یا حروف بزرگ استفاده کنید"
            else -> null
        }
    } else null

    val confirmError = if (confirmTouched && confirmPassword != password) {
        "رمز عبور و تکرار آن یکسان نیستند"
    } else null

    val pinError = if (pinTouched && !RegistrationValidator.validatePurchasePin(purchasePin)) {
        "پین خرید باید دقیقاً ۴ رقم باشد"
    } else null

    val termsError = if (termsTouched && !acceptedTerms) {
        "برای ادامه، پذیرش قوانین و حریم خصوصی الزامی است"
    } else null

    fun validateAndProceedStep1() {
        fullNameTouched = true
        phoneTouched = true
        usernameTouched = true
        passwordTouched = true
        confirmTouched = true
        pinTouched = true
        termsTouched = true

        val resolvedUsername = RegistrationValidator.validateUsername(username, existingUsernames)
        usernameCheckResult = resolvedUsername
        isCheckingUsername = false

        val validName = fullName.trim().length >= 3
        val validPhone = RegistrationValidator.validatePhoneForDialCode(dialCode, phoneInput)
        val validUsername = resolvedUsername == UsernameCheckResult.Available
        val validPassword = password.length >= 6 && passwordStrength != PasswordStrength.WEAK
        val validConfirm = confirmPassword == password && confirmPassword.isNotEmpty()
        val validPin = RegistrationValidator.validatePurchasePin(purchasePin)

        if (validName && validPhone && validUsername && validPassword && validConfirm && validPin && acceptedTerms) {
            smsCode = ""
            smsError = null
            resendSeed++
            currentStep = 2
        }
    }

    fun finishRegistration(skipOptional: Boolean) {
        val formattedPhone = RegistrationValidator.formatFullPhone(dialCode, phoneInput)
        val normalizedPin = normalizeNumericInput(purchasePin).filter { it.isDigit() }.take(4)
        onCompleteRegistration(
            fullName.trim(),
            formattedPhone,
            username.trim().lowercase(),
            password,
            normalizedPin,
            selectedCountry,
            if (skipOptional) AccountTier.STANDARD else selectedTier,
            currentLanguage,
            if (skipOptional) "" else referralCode.trim(),
            if (skipOptional) "" else profilePhotoPath
        )
    }

    val targetProgress = when (currentStep) {
        1 -> 0.33f
        2 -> 0.67f
        else -> 1.0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = targetProgress,
        animationSpec = tween(300),
        label = "reg_progress"
    )
    val percentLabel = when (currentStep) {
        1 -> "۳۳٪"
        2 -> "۶۷٪"
        else -> "۱۰۰٪"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 580.dp)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top Gradient Header with Logo + Progress
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(EmeraldDark, EmeraldPrimary)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                when (currentStep) {
                                    3 -> currentStep = 2
                                    2 -> currentStep = 1
                                    else -> onBackToAuth()
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("reg_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = strings.back,
                                tint = Color.White
                            )
                        }

                        Row(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_baghlan_logo),
                                contentDescription = strings.appName,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, GoldSecondary, CircleShape),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "ایجاد حساب کاربری",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.appName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldSecondary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.size(48.dp))
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val stepTitle = when (currentStep) {
                                1 -> "اطلاعات پایه، رمز و پین"
                                2 -> "تأیید شماره موبایل"
                                else -> "تکمیل پروفایل (اختیاری)"
                            }
                            Text(
                                text = "مرحله ${RegistrationValidator.toPersianDigits(currentStep.toString())} از ۳ • $stepTitle",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = percentLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = GoldSecondary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LinearProgressIndicator(
                            progress = { animatedProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = GoldSecondary,
                            trackColor = Color.White.copy(alpha = 0.22f)
                        )
                    }
                }
            }

            // Step Content
            AnimatedContent(
                targetState = currentStep,
                label = "register_step_content",
                modifier = Modifier.weight(1f)
            ) { step ->
                when (step) {
                    1 -> RegisterStepOneContent(
                        fullName = fullName,
                        onFullNameChange = { fullName = it; fullNameTouched = true },
                        fullNameError = fullNameError,
                        dialCode = dialCode,
                        onSelectDialCode = { dialCode = it },
                        phoneInput = phoneInput,
                        onPhoneChange = { phoneInput = it; phoneTouched = true },
                        phoneError = phoneError,
                        username = username,
                        onUsernameChange = { username = it.replace(" ", ""); usernameTouched = true },
                        isCheckingUsername = isCheckingUsername,
                        usernameCheckResult = usernameCheckResult,
                        usernameError = usernameError,
                        password = password,
                        onPasswordChange = { password = it; passwordTouched = true },
                        passwordVisible = passwordVisible,
                        onTogglePasswordVisible = { passwordVisible = !passwordVisible },
                        passwordStrength = passwordStrength,
                        passwordError = passwordError,
                        confirmPassword = confirmPassword,
                        onConfirmPasswordChange = { confirmPassword = it; confirmTouched = true },
                        confirmVisible = confirmVisible,
                        onToggleConfirmVisible = { confirmVisible = !confirmVisible },
                        confirmError = confirmError,
                        purchasePin = purchasePin,
                        onPurchasePinChange = { raw ->
                            val digits = normalizeNumericInput(raw).filter { it.isDigit() }.take(4)
                            purchasePin = digits
                            if (digits.length == 4) pinTouched = true
                        },
                        purchasePinVisible = purchasePinVisible,
                        onTogglePinVisible = { purchasePinVisible = !purchasePinVisible },
                        pinError = pinError,
                        selectedCountry = selectedCountry,
                        onSelectCountry = { country ->
                            selectedCountry = country
                            dialCode = country.dialCode
                        },
                        acceptedTerms = acceptedTerms,
                        onToggleTerms = { acceptedTerms = it; termsTouched = true },
                        termsError = termsError,
                        onShowTermsDialog = { showTermsDialog = true },
                        onContinue = ::validateAndProceedStep1,
                        onSwitchToLogin = onSwitchToLogin
                    )

                    2 -> RegisterStepTwoOtpContent(
                        formattedPhone = RegistrationValidator.formatFullPhone(dialCode, phoneInput),
                        smsCode = smsCode,
                        onSmsCodeChange = { raw ->
                            smsCode = normalizeNumericInput(raw).filter { it.isDigit() }.take(6)
                            smsError = null
                        },
                        smsError = smsError,
                        resendSeconds = resendSeconds,
                        onResend = { resendSeed++ },
                        onEditPhone = { currentStep = 1 },
                        onVerify = {
                            if (smsCode.length < 6) {
                                smsError = "کد تأیید ۶ رقمی را کامل وارد کنید"
                            } else {
                                smsError = null
                                currentStep = 3
                            }
                        }
                    )

                    else -> RegisterStepThreeOptionalContent(
                        profilePhotoPath = profilePhotoPath,
                        photoError = photoError,
                        onPickPhoto = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        onRemovePhoto = { profilePhotoPath = ""; photoError = null },
                        currentLanguage = currentLanguage,
                        onSelectLanguage = onSelectLanguage,
                        referralCode = referralCode,
                        onReferralChange = { referralCode = it },
                        selectedTier = selectedTier,
                        onSelectTier = { selectedTier = it },
                        onComplete = { finishRegistration(skipOptional = false) },
                        onSkip = { finishRegistration(skipOptional = true) }
                    )
                }
            }
        }
    }

    if (showTermsDialog) {
        AlertDialog(
            onDismissRequest = { showTermsDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.VerifiedUser,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text("قوانین و حریم خصوصی بغلان پی", fontWeight = FontWeight.Bold)
            },
            text = {
                Text(
                    "۱. اطلاعات هویتی، شماره تماس و رمز عبور شما به صورت رمزگذاری‌شده ذخیره می‌شود.\n" +
                        "۲. پین خرید ۴ رقمی برای تأیید حواله‌ها و خرید خدمات دیجیتال استفاده می‌گردد.\n" +
                        "۳. مسئولیت صحت مشخصات گیرنده در حواله‌های ارزی بر عهده فرستنده است.\n" +
                        "۴. بغلان پی اطلاعات کاربران را در اختیار اشخاص ثالث قرار نمی‌دهد.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(onClick = {
                    acceptedTerms = true
                    termsTouched = true
                    showTermsDialog = false
                }) {
                    Text("موافقم")
                }
            },
            dismissButton = {
                TextButton(onClick = { showTermsDialog = false }) {
                    Text("بستن")
                }
            }
        )
    }
}

@Composable
private fun RegisterStepOneContent(
    fullName: String,
    onFullNameChange: (String) -> Unit,
    fullNameError: String?,
    dialCode: String,
    onSelectDialCode: (String) -> Unit,
    phoneInput: String,
    onPhoneChange: (String) -> Unit,
    phoneError: String?,
    username: String,
    onUsernameChange: (String) -> Unit,
    isCheckingUsername: Boolean,
    usernameCheckResult: UsernameCheckResult,
    usernameError: String?,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onTogglePasswordVisible: () -> Unit,
    passwordStrength: PasswordStrength,
    passwordError: String?,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    confirmVisible: Boolean,
    onToggleConfirmVisible: () -> Unit,
    confirmError: String?,
    purchasePin: String,
    onPurchasePinChange: (String) -> Unit,
    purchasePinVisible: Boolean,
    onTogglePinVisible: () -> Unit,
    pinError: String?,
    selectedCountry: Country,
    onSelectCountry: (Country) -> Unit,
    acceptedTerms: Boolean,
    onToggleTerms: (Boolean) -> Unit,
    termsError: String?,
    onShowTermsDialog: () -> Unit,
    onContinue: () -> Unit,
    onSwitchToLogin: () -> Unit
) {
    val ext = LocalBaghlanColors.current
    val currentLang = LocalAppStrings.current
    var showDialDropdown by remember { mutableStateOf(false) }
    var showCountryDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Full Name
        FieldSectionLabel("نام و نام خانوادگی")
        OutlinedTextField(
            value = fullName,
            onValueChange = onFullNameChange,
            placeholder = { Text("مثلاً: احمد محمدی") },
            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
            isError = fullNameError != null,
            supportingText = fullNameError?.let { err -> { Text(err) } },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_fullname_input"),
            shape = RoundedCornerShape(14.dp)
        )

        // 2. Phone Number with Dial Code Selector
        FieldSectionLabel("شماره تماس")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box {
                OutlinedButton(
                    onClick = { showDialDropdown = true },
                    modifier = Modifier
                        .height(56.dp)
                        .testTag("reg_dial_code_button"),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    val flag = Country.entries.firstOrNull { it.dialCode == dialCode }?.flag ?: "🌐"
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        Text(
                            text = "$flag $dialCode",
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
                DropdownMenu(
                    expanded = showDialDropdown,
                    onDismissRequest = { showDialDropdown = false }
                ) {
                    Country.entries.forEach { country ->
                        DropdownMenuItem(
                            text = {
                                Text("${country.flag}  ${country.dialCode}  (${country.shortName(AppLanguage.PERSIAN)})")
                            },
                            onClick = {
                                onSelectDialCode(country.dialCode)
                                onSelectCountry(country)
                                showDialDropdown = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = phoneInput,
                onValueChange = onPhoneChange,
                placeholder = {
                    val sample = when (dialCode) {
                        "+98" -> "9121234567"
                        "+93" -> "799123456"
                        else -> "5351234567"
                    }
                    Text(sample)
                },
                isError = phoneError != null,
                supportingText = phoneError?.let { err -> { Text(err) } },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                modifier = Modifier
                    .weight(1f)
                    .testTag("reg_phone_input"),
                shape = RoundedCornerShape(14.dp)
            )
        }

        // 3. Username + Live Availability Check
        FieldSectionLabel("نام کاربری")
        OutlinedTextField(
            value = username,
            onValueChange = onUsernameChange,
            placeholder = { Text("ahmad_mohammadi") },
            leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = null) },
            trailingIcon = {
                when {
                    isCheckingUsername -> CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                    usernameCheckResult == UsernameCheckResult.Available -> Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "در دسترس",
                        tint = ext.success
                    )
                    usernameError != null -> Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "خطا",
                        tint = ext.errorSoft
                    )
                }
            },
            isError = usernameError != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Ascii),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_username_input"),
            shape = RoundedCornerShape(14.dp)
        )
        when {
            isCheckingUsername -> {
                Text(
                    text = "در حال بررسی در دسترس بودن نام کاربری...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            usernameCheckResult == UsernameCheckResult.Available -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = ext.success,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "✓ نام کاربری در دسترس است",
                        style = MaterialTheme.typography.bodySmall,
                        color = ext.success,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("reg_username_available_label")
                    )
                }
            }
            usernameError != null -> {
                Text(
                    text = usernameError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.errorSoft
                )
            }
        }

        // 4. Password + Visibility Toggle + Strength Meter
        FieldSectionLabel("رمز عبور")
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            placeholder = { Text("حداقل ۸ کاراکتر شامل عدد و حروف") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = onTogglePasswordVisible) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (passwordVisible) "مخفی کردن رمز" else "نمایش رمز"
                    )
                }
            },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = passwordError != null,
            supportingText = passwordError?.let { err -> { Text(err) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_password_input"),
            shape = RoundedCornerShape(14.dp)
        )

        if (passwordStrength != PasswordStrength.EMPTY) {
            val strengthColor = when (passwordStrength) {
                PasswordStrength.WEAK -> ext.errorSoft
                PasswordStrength.MEDIUM -> Color(0xFFD97706)
                PasswordStrength.STRONG -> ext.success
                PasswordStrength.EMPTY -> Color.Transparent
            }
            val barProgress by animateFloatAsState(
                targetValue = passwordStrength.progress,
                animationSpec = tween(250),
                label = "password_strength_bar"
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "قدرت رمز عبور:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = passwordStrength.labelFa,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = strengthColor,
                        modifier = Modifier.testTag("reg_password_strength_label")
                    )
                }
                LinearProgressIndicator(
                    progress = { barProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(3.dp)),
                    color = strengthColor,
                    trackColor = ext.cardBorder
                )
            }
        }

        // 5. Confirm Password
        FieldSectionLabel("تکرار رمز عبور")
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            placeholder = { Text("رمز عبور را مجدداً وارد کنید") },
            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
            trailingIcon = {
                IconButton(onClick = onToggleConfirmVisible) {
                    Icon(
                        imageVector = if (confirmVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = if (confirmVisible) "مخفی کردن رمز" else "نمایش رمز"
                    )
                }
            },
            visualTransformation = if (confirmVisible) VisualTransformation.None else PasswordVisualTransformation(),
            isError = confirmError != null,
            supportingText = confirmError?.let { err -> { Text(err) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_confirm_password_input"),
            shape = RoundedCornerShape(14.dp)
        )

        // 6. Purchase PIN (4 separate digit boxes)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            FieldSectionLabel("پین خرید (۴ رقم)")
            TextButton(onClick = onTogglePinVisible) {
                Icon(
                    imageVector = if (purchasePinVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = if (purchasePinVisible) "مخفی" else "نمایش",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }

        FourDigitPinBoxes(
            pin = purchasePin,
            onPinChange = onPurchasePinChange,
            visible = purchasePinVisible,
            isError = pinError != null,
            testTag = "reg_purchase_pin_input"
        )
        Text(
            text = pinError ?: "این پین برای تأیید تراکنش‌هاست",
            style = MaterialTheme.typography.bodySmall,
            color = if (pinError != null) ext.errorSoft else MaterialTheme.colorScheme.onSurfaceVariant
        )

        // 7. Country of Residence (syncs Dial Code + Default Wallet Currency)
        FieldSectionLabel("کشور محل سکونت")
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedButton(
                onClick = { showCountryDropdown = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .testTag("reg_country_dropdown"),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Public,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${selectedCountry.flag}  ${selectedCountry.shortName(AppLanguage.PERSIAN)}",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = "ارز پیش‌فرض: ${selectedCountry.defaultCurrency.code}",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            DropdownMenu(
                expanded = showCountryDropdown,
                onDismissRequest = { showCountryDropdown = false }
            ) {
                Country.entries.forEach { country ->
                    DropdownMenuItem(
                        text = {
                            Text("${country.flag}  ${country.shortName(AppLanguage.PERSIAN)} (${country.dialCode} • ${country.defaultCurrency.code})")
                        },
                        onClick = {
                            onSelectCountry(country)
                            showCountryDropdown = false
                        }
                    )
                }
            }
        }

        // 8. Terms & Privacy Checkbox
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleTerms(!acceptedTerms) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = acceptedTerms,
                    onCheckedChange = onToggleTerms,
                    modifier = Modifier.testTag("reg_terms_checkbox"),
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primary)
                )
                Text(
                    text = "با ",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "قوانین و حریم خصوصی",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold,
                    textDecoration = TextDecoration.Underline,
                    modifier = Modifier.clickable { onShowTermsDialog() }
                )
                Text(
                    text = " بغلان پی موافقم",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            if (termsError != null) {
                Text(
                    text = termsError,
                    style = MaterialTheme.typography.bodySmall,
                    color = ext.errorSoft
                )
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        // 9. Continue Button
        Button(
            onClick = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("reg_step1_continue_button"),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(
                text = "ادامه و دریافت کد",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        // 10. Switch to Login
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "قبلاً حساب دارید؟",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            TextButton(
                onClick = onSwitchToLogin,
                modifier = Modifier.testTag("reg_switch_to_login_button")
            ) {
                Text(
                    text = currentLang.loginWithPhone.takeIf { it.length <= 12 } ?: "ورود",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
    }
}

@Composable
private fun FourDigitPinBoxes(
    pin: String,
    onPinChange: (String) -> Unit,
    visible: Boolean,
    isError: Boolean,
    testTag: String
) {
    val ext = LocalBaghlanColors.current
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally)
            ) {
                for (index in 0 until 4) {
                    val ch = pin.getOrNull(index)
                    val isActive = pin.length == index
                    val borderColor = when {
                        isError -> ext.errorSoft
                        isActive -> MaterialTheme.colorScheme.primary
                        ch != null -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                        else -> ext.cardBorder
                    }
                    Box(
                        modifier = Modifier
                            .size(width = 62.dp, height = 56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .border(
                                width = if (isActive) 2.dp else 1.2.dp,
                                color = borderColor,
                                shape = RoundedCornerShape(14.dp)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        val displayChar = when {
                            ch == null -> ""
                            visible -> RegistrationValidator.toPersianDigits(ch.toString())
                            else -> "●"
                        }
                        Text(
                            text = displayChar,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            BasicTextField(
                value = pin,
                onValueChange = onPinChange,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .alpha(0.01f)
                    .testTag(testTag)
            )
        }
    }
}

@Composable
private fun RegisterStepTwoOtpContent(
    formattedPhone: String,
    smsCode: String,
    onSmsCodeChange: (String) -> Unit,
    smsError: String?,
    resendSeconds: Int,
    onResend: () -> Unit,
    onEditPhone: () -> Unit,
    onVerify: () -> Unit
) {
    val ext = LocalBaghlanColors.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 22.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Surface(
            modifier = Modifier.size(72.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Default.Sms,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "تأیید شماره موبایل",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "کد ۶ رقمی پیامکی به شماره زیر ارسال شد:",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Text(
                    text = formattedPhone,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            TextButton(onClick = onEditPhone) {
                Text("ویرایش شماره تماس")
            }
        }

        AssistChip(
            onClick = { onSmsCodeChange("123456") },
            modifier = Modifier.testTag("reg_fill_demo_otp_chip"),
            label = { Text("درج کد آزمایشی: ۱۲۳۴۵۶") }
        )

        // 6-digit SMS Code Boxes
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally)
                ) {
                    for (index in 0 until 6) {
                        val ch = smsCode.getOrNull(index)
                        val isActive = smsCode.length == index
                        Box(
                            modifier = Modifier
                                .size(width = 46.dp, height = 54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surface)
                                .border(
                                    width = if (isActive) 2.dp else 1.2.dp,
                                    color = when {
                                        smsError != null -> ext.errorSoft
                                        isActive -> MaterialTheme.colorScheme.primary
                                        ch != null -> MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
                                        else -> ext.cardBorder
                                    },
                                    shape = RoundedCornerShape(12.dp)
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = ch?.let { RegistrationValidator.toPersianDigits(it.toString()) } ?: "",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                BasicTextField(
                    value = smsCode,
                    onValueChange = onSmsCodeChange,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .alpha(0.01f)
                        .testTag("reg_otp_input")
                )
            }
        }

        if (smsError != null) {
            Text(
                text = smsError,
                style = MaterialTheme.typography.bodySmall,
                color = ext.errorSoft
            )
        }

        if (resendSeconds > 0) {
            Text(
                text = "ارسال مجدد کد تا ${RegistrationValidator.toPersianDigits(resendSeconds.toString())} ثانیه دیگر",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            TextButton(onClick = onResend) {
                Text("ارسال مجدد کد پیامکی", fontWeight = FontWeight.Bold)
            }
        }

        Button(
            onClick = onVerify,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("reg_verify_phone_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "تأیید شماره",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun RegisterStepThreeOptionalContent(
    profilePhotoPath: String,
    photoError: String?,
    onPickPhoto: () -> Unit,
    onRemovePhoto: () -> Unit,
    currentLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    referralCode: String,
    onReferralChange: (String) -> Unit,
    selectedTier: AccountTier,
    onSelectTier: (AccountTier) -> Unit,
    onComplete: () -> Unit,
    onSkip: () -> Unit
) {
    val ext = LocalBaghlanColors.current
    val strings = LocalAppStrings.current
    val bitmap = remember(profilePhotoPath) {
        if (profilePhotoPath.isNotBlank()) loadSampledSlipBitmap(profilePhotoPath, 320) else null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Photo Picker Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .border(2.dp, GoldSecondary, CircleShape)
                        .clickable { onPickPhoto() },
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "عکس پروفایل",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "عکس پروفایل",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(44.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "عکس پروفایل (اختیاری)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onPickPhoto,
                            modifier = Modifier.testTag("reg_pick_photo_button"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (bitmap == null) "انتخاب عکس" else "تغییر عکس")
                        }
                        if (bitmap != null) {
                            IconButton(onClick = onRemovePhoto) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "حذف عکس",
                                    tint = ext.errorSoft
                                )
                            }
                        }
                    }
                    if (photoError != null) {
                        Text(
                            text = photoError,
                            style = MaterialTheme.typography.bodySmall,
                            color = ext.errorSoft
                        )
                    }
                }
            }
        }

        // Preferred Language Selector
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, ext.cardBorder)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Language,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "زبان ترجیحی اپلیکیشن",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AppLanguage.entries.forEach { lang ->
                        FilterChip(
                            selected = lang == currentLanguage,
                            onClick = { onSelectLanguage(lang) },
                            label = { Text(lang.nativeName) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }
        }

        // Optional Referral Code
        FieldSectionLabel("کد معرف / دعوتنامه (اختیاری)")
        OutlinedTextField(
            value = referralCode,
            onValueChange = onReferralChange,
            placeholder = { Text("مثلاً: BGL-2026") },
            leadingIcon = { Icon(Icons.Default.CardGiftcard, contentDescription = null) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("reg_referral_input"),
            shape = RoundedCornerShape(14.dp)
        )

        // Account Tier Selection
        FieldSectionLabel("نوع حساب کاربری")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AccountTier.entries.forEach { tier ->
                val selected = selectedTier == tier
                Surface(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("reg_tier_${tier.name}")
                        .clickable { onSelectTier(tier) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.2.dp,
                        if (selected) MaterialTheme.colorScheme.primary else ext.cardBorder
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = tier.label(strings),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when (tier) {
                                AccountTier.STANDARD -> "کارمزد ۱.۲٪"
                                AccountTier.AGENT -> "پورسانت ۳٪"
                                AccountTier.GOLD -> "کارمزد ۰.۸٪"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (selected) GoldSecondary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        Button(
            onClick = onComplete,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("reg_finish_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "تکمیل ثبت‌نام و ورود",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        }

        OutlinedButton(
            onClick = onSkip,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("reg_skip_finish_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = "رد شدن و ورود به حساب",
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun FieldSectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface
    )
}
