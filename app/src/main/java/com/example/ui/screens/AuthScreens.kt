package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MarkEmailRead
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Redeem
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.UserEntity
import com.example.ui.components.GoldAccentButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PurpleGradientButton
import com.example.ui.components.SawanBackground
import com.example.ui.components.SawanTopBar
import com.example.ui.theme.BorderNavy
import com.example.ui.theme.BrightGold
import com.example.ui.theme.CardNavy
import com.example.ui.theme.DeepPurpleContainer
import com.example.ui.theme.EmeraldVerified
import com.example.ui.theme.LuxuryGold
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.RoyalPurple
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    loggedInUid: String?,
    onNavigateWelcome: () -> Unit,
    onNavigateHome: () -> Unit
) {
    val scale = remember { Animatable(0.84f) }
    val alpha = remember { Animatable(0f) }

    LaunchedEffect(loggedInUid) {
        scale.animateTo(1f, tween(650))
        alpha.animateTo(1f, tween(500))
        delay(950)
        if (loggedInUid != null) onNavigateHome() else onNavigateWelcome()
    }

    SawanBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_brand_emblem_1797417336658),
                contentDescription = "Sawan Social Boost Logo",
                modifier = Modifier
                    .size(128.dp)
                    .scale(scale.value)
                    .clip(CircleShape)
                    .border(2.dp, LuxuryGold, CircleShape),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.height(24.dp))
            Text(
                text = "SAWAN SOCIAL BOOST",
                style = MaterialTheme.typography.headlineLarge,
                color = BrightGold,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alpha.value)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "GROW TOGETHER, PROMOTE TOGETHER.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
                modifier = Modifier.alpha(alpha.value)
            )
        }
    }
}

@Composable
fun WelcomeScreen(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    onAdminLoginClick: () -> Unit,
    onViewTerms: () -> Unit,
    onViewPrivacy: () -> Unit
) {
    SawanBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .border(1.dp, LuxuryGold.copy(alpha = 0.45f), RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_banner_1797417337579),
                    contentDescription = "Sawan Social Boost Banner",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Black.copy(alpha = 0.25f), Color.Black.copy(alpha = 0.85f))
                            )
                        )
                        .padding(20.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.img_brand_emblem_1797417336658),
                            contentDescription = "Brand Emblem",
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .border(1.5.dp, LuxuryGold, CircleShape),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "SAWAN SOCIAL BOOST",
                                style = MaterialTheme.typography.headlineMedium,
                                color = BrightGold
                            )
                            Text(
                                text = "GROW TOGETHER, PROMOTE TOGETHER.",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }

            LuxuryCard(borderColor = RoyalPurple.copy(alpha = 0.6f)) {
                Text(
                    text = "Genuine Creator Growth & Referral Network",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
                Spacer(Modifier.height(10.dp))
                val highlights = listOf(
                    Icons.Default.RocketLaunch to "Promote public Instagram, YouTube, Facebook, TikTok & Telegram profiles.",
                    Icons.Default.Redeem to "Exclusive Team Codes: SAWAN2027, ALOK2027, VEER2027 & GOLU2027.",
                    Icons.Default.Security to "100% genuine voluntary sharing & collaboration. Zero bots or fake engagement."
                )
                highlights.forEach { (icon, copy) ->
                    Row(
                        modifier = Modifier.padding(vertical = 5.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(icon, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(10.dp))
                        Text(copy, style = MaterialTheme.typography.bodyMedium, color = MutedSlate)
                    }
                }
            }

            GoldAccentButton(
                text = "Create Creator Account",
                onClick = onRegisterClick,
                modifier = Modifier.testTag("welcome_register_button")
            )

            PurpleGradientButton(
                text = "Sign In to My Account",
                onClick = onLoginClick,
                modifier = Modifier.testTag("welcome_login_button")
            )

            OutlinedButton(
                onClick = onAdminLoginClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("welcome_admin_button"),
                border = BorderStroke(1.dp, BorderNavy),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = BrightGold, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Admin Portal Login", color = BrightGold)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(onClick = onViewTerms) {
                    Text("Terms & Conditions", color = MutedSlate)
                }
                TextButton(onClick = onViewPrivacy) {
                    Text("Privacy Policy", color = MutedSlate)
                }
            }
        }
    }
}

@Composable
fun RegisterScreen(
    isBusy: Boolean,
    onBack: () -> Unit,
    onRegister: (fullName: String, email: String, password: String, referralCode: String) -> Unit,
    onGoLogin: () -> Unit,
    onOpenTerms: () -> Unit
) {
    var fullName by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var referralCode by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var acceptedTerms by rememberSaveable { mutableStateOf(true) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Create Account", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    "Join Sawan Social Boost",
                    style = MaterialTheme.typography.headlineMedium,
                    color = BrightGold
                )
                Text(
                    "A unique referral code will be generated for your account automatically.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate
                )

                OutlinedTextField(
                    value = fullName,
                    onValueChange = { fullName = it; localError = null },
                    label = { Text("Full Name") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_name_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null },
                    label = { Text("Password (8+ characters)") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password visibility"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_password_input")
                )

                OutlinedTextField(
                    value = referralCode,
                    onValueChange = { referralCode = it.uppercase(); localError = null },
                    label = { Text("Referral Code (Optional)") },
                    placeholder = { Text("e.g. SAWAN2027, ALOK2027, VEER2027, GOLU2027") },
                    leadingIcon = { Icon(Icons.Default.Redeem, contentDescription = null, tint = BrightGold) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("register_referral_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = acceptedTerms,
                        onCheckedChange = { acceptedTerms = it },
                        colors = CheckboxDefaults.colors(checkedColor = RoyalPurple)
                    )
                    Text(
                        "I agree to genuine promotion rules (no bots/fake likes) and Terms.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onOpenTerms) {
                        Text("Read", color = BrightGold)
                    }
                }

                if (localError != null) {
                    Text(localError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
                }

                GoldAccentButton(
                    text = if (isBusy) "Creating Account..." else "Register & Generate Code",
                    enabled = !isBusy,
                    onClick = {
                        if (!acceptedTerms) {
                            localError = "Please accept the genuine promotion policy and Terms."
                        } else {
                            onRegister(fullName, email, password, referralCode)
                        }
                    },
                    modifier = Modifier.testTag("register_submit_button")
                )

                TextButton(
                    onClick = onGoLogin,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Already have an account? Sign In", color = BrightGold)
                }
            }
        }
    }
}

@Composable
fun LoginScreen(
    isBusy: Boolean,
    onBack: () -> Unit,
    onLogin: (email: String, password: String) -> Unit,
    onForgotPassword: () -> Unit,
    onRegister: () -> Unit,
    onAdminLogin: () -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Sign In", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text("Welcome Back", style = MaterialTheme.typography.headlineLarge, color = BrightGold)
                Text("Sign in with your creator email and password.", style = MaterialTheme.typography.bodyMedium, color = MutedSlate)

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Address") },
                    leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_email_input")
                )

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Password") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = "Toggle password"
                            )
                        }
                    },
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("login_password_input")
                )

                TextButton(
                    onClick = onForgotPassword,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Forgot Password?", color = BrightGold)
                }

                PurpleGradientButton(
                    text = if (isBusy) "Signing In..." else "Sign In",
                    enabled = !isBusy,
                    onClick = { onLogin(email, password) },
                    modifier = Modifier.testTag("login_submit_button")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = onRegister) {
                        Text("Create Account", color = BrightGold)
                    }
                    TextButton(onClick = onAdminLogin) {
                        Text("Admin Login", color = MutedSlate)
                    }
                }
            }
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    isBusy: Boolean,
    onBack: () -> Unit,
    onRequestCode: (email: String, onSent: (String) -> Unit) -> Unit,
    onResetPassword: (email: String, code: String, newPassword: String) -> Unit
) {
    var email by rememberSaveable { mutableStateOf("") }
    var codeInput by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    var stepTwo by rememberSaveable { mutableStateOf(false) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Password Recovery", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                LuxuryCard(borderColor = RoyalPurple.copy(alpha = 0.5f)) {
                    Text(
                        if (!stepTwo) "Step 1: Request Reset Code" else "Step 2: Set New Password",
                        style = MaterialTheme.typography.titleLarge,
                        color = BrightGold
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (!stepTwo) {
                            "Enter your registered email to generate a 6-digit recovery code."
                        } else {
                            "Enter the 6-digit reset code and choose a strong new password (8+ chars)."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedSlate
                    )
                }

                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Registered Email") },
                    enabled = !stepTwo,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (!stepTwo) {
                    GoldAccentButton(
                        text = if (isBusy) "Sending..." else "Send Recovery Code",
                        enabled = !isBusy,
                        onClick = {
                            onRequestCode(email) { generated ->
                                codeInput = generated
                                stepTwo = true
                            }
                        }
                    )
                } else {
                    OutlinedTextField(
                        value = codeInput,
                        onValueChange = { codeInput = it },
                        label = { Text("6-Digit Reset Code") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = { newPassword = it },
                        label = { Text("New Password (8+ chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    PurpleGradientButton(
                        text = if (isBusy) "Updating..." else "Reset Password",
                        enabled = !isBusy,
                        onClick = { onResetPassword(email, codeInput, newPassword) }
                    )
                }
            }
        }
    }
}

@Composable
fun EmailVerificationScreen(
    user: UserEntity?,
    isBusy: Boolean,
    onBack: () -> Unit,
    onVerify: (String) -> Unit,
    onResend: () -> Unit
) {
    var code by rememberSaveable { mutableStateOf("") }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = { SawanTopBar("Email Verification", onBack = onBack) }
    ) { padding ->
        SawanBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                LuxuryCard(
                    borderColor = if (user?.emailVerified == true) EmeraldVerified else LuxuryGold
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            if (user?.emailVerified == true) Icons.Default.CheckCircle else Icons.Default.MarkEmailRead,
                            contentDescription = null,
                            tint = if (user?.emailVerified == true) EmeraldVerified else BrightGold,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                if (user?.emailVerified == true) "Email Verified!" else "Verify Your Email",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                user?.email ?: "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MutedSlate
                            )
                        }
                    }
                    if (user?.emailVerified == false && user.verificationCode.isNotBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Surface(
                            color = DeepPurpleContainer,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoyalPurple)
                        ) {
                            Text(
                                "Local verification code: ${user.verificationCode}",
                                style = MaterialTheme.typography.labelLarge,
                                color = BrightGold,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }
                }

                if (user?.emailVerified == false) {
                    OutlinedTextField(
                        value = code,
                        onValueChange = { code = it },
                        label = { Text("Enter 6-digit Verification Code") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("verify_email_code_input")
                    )

                    GoldAccentButton(
                        text = if (isBusy) "Verifying..." else "Verify Email & Unlock Rewards",
                        enabled = !isBusy,
                        onClick = { onVerify(code) },
                        modifier = Modifier.testTag("verify_email_submit_button")
                    )

                    OutlinedButton(
                        onClick = onResend,
                        enabled = !isBusy,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text("Resend Verification Code", color = BrightGold)
                    }
                }
            }
        }
    }
}
