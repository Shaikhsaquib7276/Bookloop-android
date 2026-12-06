package com.bookloop.app.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bookloop.app.BuildConfig
import com.bookloop.app.data.ApiClient
import com.bookloop.app.data.SessionStore
import com.bookloop.app.data.UserDto
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.gson.JsonObject
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

private fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

private fun configuredFirebase(context: Context): FirebaseAuth? {
    if (BuildConfig.FIREBASE_ANDROID_API_KEY.isBlank() || BuildConfig.FIREBASE_ANDROID_APP_ID.isBlank() ||
        BuildConfig.FIREBASE_PROJECT_ID.isBlank() || BuildConfig.FIREBASE_ANDROID_API_KEY.startsWith("YOUR_") ||
        BuildConfig.FIREBASE_ANDROID_APP_ID.startsWith("YOUR_")) return null
    val app = FirebaseApp.getApps(context).firstOrNull { it.name == FirebaseApp.DEFAULT_APP_NAME } ?: FirebaseApp.initializeApp(
        context.applicationContext,
        FirebaseOptions.Builder().setApiKey(BuildConfig.FIREBASE_ANDROID_API_KEY)
            .setApplicationId(BuildConfig.FIREBASE_ANDROID_APP_ID)
            .setProjectId(BuildConfig.FIREBASE_PROJECT_ID)
            .setGcmSenderId(BuildConfig.FIREBASE_SENDER_ID).build()
    )
    return FirebaseAuth.getInstance(app)
}

@Composable
fun RegisterScreen(modifier: Modifier, onRegistered: (UserDto) -> Unit, onBack: () -> Unit) {
    val context = LocalContext.current
    val auth = remember(context) { runCatching { configuredFirebase(context) }.getOrNull() }
    val api = remember(context) { ApiClient.create(context.applicationContext) }
    val scope = rememberCoroutineScope()
    var phone by remember { mutableStateOf("+91") }
    var code by remember { mutableStateOf("") }
    var verificationId by remember { mutableStateOf<String?>(null) }
    var token by remember { mutableStateOf<String?>(null) }
    var verifiedPhone by remember { mutableStateOf("") }
    var verifying by remember { mutableStateOf(false) }
    var submitting by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var accountType by remember { mutableStateOf("student") }
    var college by remember { mutableStateOf("") }
    var degree by remember { mutableStateOf("") }
    var course by remember { mutableStateOf("") }
    var academicYear by remember { mutableStateOf("") }
    var year by remember { mutableStateOf("") }
    var semester by remember { mutableStateOf("") }
    var shopName by remember { mutableStateOf("") }
    var shopAddress by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf("") }
    var longitude by remember { mutableStateOf("") }

    fun authenticate(credential: PhoneAuthCredential) {
        val firebase = auth ?: return
        verifying = true
        firebase.signInWithCredential(credential).addOnCompleteListener { result ->
            if (!result.isSuccessful) {
                verifying = false
                message = "Verification failed. Check your code and try again."
            } else {
                val current = result.result?.user
                if (current == null) { verifying = false; message = "Phone verification failed."; return@addOnCompleteListener }
                current.getIdToken(true).addOnCompleteListener { response ->
                    verifying = false
                    if (response.isSuccessful && !response.result?.token.isNullOrBlank()) {
                        token = response.result?.token
                        verifiedPhone = current.phoneNumber ?: phone.trim()
                        message = "Phone verified. Complete your account."
                    } else message = "Unable to obtain verification token. Try again."
                }
            }
        }
    }

    Column(modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        TextButton(onClick = onBack) { Text("← Sign in") }
        Text("Create BookLoop account", fontSize = 24.sp, fontWeight = FontWeight.Bold)
        if (auth == null) {
            Text("Firebase Android phone authentication is not configured. Fill the Firebase client settings in local.properties and rebuild. No OTP will be simulated.")
        }
        OutlinedTextField(phone, { phone = it }, Modifier.fillMaxWidth(), enabled = !verifying && verificationId == null && token == null, label = { Text("Phone with country code") }, singleLine = true)
        Text("Firebase may send an SMS to verify your number; standard SMS charges may apply.", style = MaterialTheme.typography.bodySmall)
        if (token == null && verificationId == null) Button(enabled = auth != null && !verifying && phone.startsWith("+") && phone.length >= 10, onClick = {
            val firebase = auth
            val activity = context.findActivity()
            if (firebase == null || activity == null) { message = "Phone verification is unavailable."; return@Button }
            verifying = true
            try {
                firebase.signOut()
                PhoneAuthProvider.verifyPhoneNumber(PhoneAuthOptions.newBuilder(firebase)
                    .setPhoneNumber(phone.trim()).setTimeout(60L, TimeUnit.SECONDS).setActivity(activity)
                    .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                        override fun onVerificationCompleted(credential: PhoneAuthCredential) { authenticate(credential) }
                        override fun onVerificationFailed(e: FirebaseException) { verifying = false; message = e.localizedMessage ?: "Unable to send verification code" }
                        override fun onCodeSent(id: String, resendToken: PhoneAuthProvider.ForceResendingToken) {
                            verificationId = id; verifying = false; message = "Enter the SMS verification code."
                        }
                        override fun onCodeAutoRetrievalTimeOut(id: String) { verifying = false }
                    }).build())
            } catch (e: Exception) { verifying = false; message = e.message ?: "Unable to start OTP" }
        }) { Text(if (verifying) "Sending…" else "Send OTP") }
        if (verificationId != null && token == null) {
            OutlinedTextField(code, { code = it.take(6) }, Modifier.fillMaxWidth(), label = { Text("6-digit OTP") }, singleLine = true)
            Button(enabled = !verifying && code.length == 6 && code.all { it.isDigit() }, onClick = {
                verificationId?.let { authenticate(PhoneAuthProvider.getCredential(it, code)) }
            }) { Text("Verify OTP") }
            TextButton(enabled = !verifying, onClick = { verificationId = null; code = ""; message = "" }) { Text("Change number / retry") }
        }
        if (token != null) Text("Verified: " + verifiedPhone, color = MaterialTheme.colorScheme.primary)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = accountType == "student", onClick = { accountType = "student" }, label = { Text("Student") })
            FilterChip(selected = accountType == "shop", onClick = { accountType = "shop" }, label = { Text("Book shop") })
        }
        OutlinedTextField(username, { username = it }, Modifier.fillMaxWidth(), label = { Text("Username") }, singleLine = true)
        OutlinedTextField(email, { email = it }, Modifier.fillMaxWidth(), label = { Text("Email") }, singleLine = true)
        OutlinedTextField(password, { password = it }, Modifier.fillMaxWidth(), label = { Text("Password (6+ characters)") }, visualTransformation = PasswordVisualTransformation(), singleLine = true)
        OutlinedTextField(city, { city = it }, Modifier.fillMaxWidth(), label = { Text("City") }, singleLine = true)
        if (accountType == "student") {
            OutlinedTextField(college, { college = it }, Modifier.fillMaxWidth(), label = { Text("College") })
            OutlinedTextField(degree, { degree = it }, Modifier.fillMaxWidth(), label = { Text("Degree") })
            OutlinedTextField(course, { course = it }, Modifier.fillMaxWidth(), label = { Text("Course") })
            OutlinedTextField(academicYear, { academicYear = it }, Modifier.fillMaxWidth(), label = { Text("Academic year") })
            OutlinedTextField(year, { year = it }, Modifier.fillMaxWidth(), label = { Text("Year number") })
            OutlinedTextField(semester, { semester = it }, Modifier.fillMaxWidth(), label = { Text("Semester") })
        } else {
            OutlinedTextField(shopName, { shopName = it }, Modifier.fillMaxWidth(), label = { Text("Shop name") })
            OutlinedTextField(shopAddress, { shopAddress = it }, Modifier.fillMaxWidth(), label = { Text("Shop address") })
            DeviceLocationButton { lat, lng -> latitude = lat.toString(); longitude = lng.toString() }
            OutlinedTextField(latitude, { latitude = it }, Modifier.fillMaxWidth(), label = { Text("Shop latitude") })
            OutlinedTextField(longitude, { longitude = it }, Modifier.fillMaxWidth(), label = { Text("Shop longitude") })
        }
        val validProfile = if (accountType == "student") college.trim().length >= 2 && degree.trim().length >= 2 &&
            course.trim().length >= 2 && academicYear.isNotBlank() && year.toIntOrNull()?.let { it in 1..10 } == true && semester.toIntOrNull()?.let { it in 1..20 } == true
            else shopName.isNotBlank() && shopAddress.isNotBlank() && latitude.toDoubleOrNull()?.let { it in -90.0..90.0 } == true && longitude.toDoubleOrNull()?.let { it in -180.0..180.0 } == true
        Button(modifier = Modifier.fillMaxWidth(), enabled = !submitting && token != null && username.trim().length in 3..20 && email.contains("@") && password.length >= 6 && validProfile, onClick = {
            val idToken = token ?: return@Button
            val request = JsonObject().apply {
                addProperty("username", username.trim()); addProperty("email", email.trim()); addProperty("password", password)
                addProperty("phone", verifiedPhone); addProperty("idToken", idToken); addProperty("city", city.trim()); addProperty("accountType", accountType)
                if (accountType == "student") {
                    addProperty("college", college.trim()); addProperty("degree", degree.trim()); addProperty("course", course.trim())
                    addProperty("academicYear", academicYear.trim()); addProperty("year", year.toInt()); addProperty("semester", semester.toInt())
                } else {
                    addProperty("shopName", shopName.trim()); addProperty("shopAddress", shopAddress.trim())
                    addProperty("shopLatitude", latitude.toDouble()); addProperty("shopLongitude", longitude.toDouble())
                }
            }
            scope.launch {
                submitting = true
                try {
                    val result = api.register(request)
                    check(result.success) { result.message ?: "Registration failed" }
                    val payload = result.data ?: error("Account response missing")
                    SessionStore(context.applicationContext).save(payload)
                    auth?.signOut()
                    onRegistered(payload.user)
                } catch (e: kotlinx.coroutines.CancellationException) { throw e }
                catch (e: Exception) { message = e.message ?: "Registration failed" }
                finally { submitting = false }
            }
        }) { Text(if (submitting) "Creating account…" else "Create account") }
        if (message.isNotBlank()) Text(message)
        Spacer(Modifier.height(16.dp))
    }
}
