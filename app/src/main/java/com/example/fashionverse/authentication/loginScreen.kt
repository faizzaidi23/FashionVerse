package com.example.fashionverse.authentication

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.fashionverse.R
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth

@Composable
fun LoginScreen(
    viewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory()),
    onRegisterClick: () -> Unit
) {
    val context = LocalContext.current
    val googleSignInClient = remember {
        GoogleSignIn.getClient(
            context,
            GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(context.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
        )
    }
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            account?.idToken?.let { token ->
                viewModel.loginWithGoogle(token)
            }
        } catch (e: ApiException) {
            e.printStackTrace()
        }
    }

    val authState by viewModel.authState.collectAsState()

    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }

    var resetEmailSent by remember{mutableStateOf(false)}
    var cooldownSeconds by remember{mutableStateOf(0)}

    LaunchedEffect(resetEmailSent) {
        if(resetEmailSent){
            cooldownSeconds=60
            while(cooldownSeconds>0){
                kotlinx.coroutines.delay(1000)
                cooldownSeconds--
            }
            resetEmailSent=false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F5F5))
            .padding(horizontal = 34.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {

        Text(
            text = "Fashion",
            fontSize = 36.sp,
            fontFamily = FontFamily.Serif,
            letterSpacing = 2.sp,
            color = Color.Black
        )
        Text(
            text = "Verse",
            fontSize = 36.sp,
            fontFamily = FontFamily.Serif,
            letterSpacing = 2.sp,
            color = Color.Black,
            modifier = Modifier.offset(y = (-6).dp)
        )

        Spacer(Modifier.height(8.dp))

        Text(
            text = "Sign in to your account",
            fontSize = 11.sp,
            color = Color(0xFF666666),
            letterSpacing = 0.5.sp
        )

        Spacer(Modifier.height(40.dp))

        OutlinedTextField(
            value = email,
            onValueChange = {
                email = it
                errorMessage = ""
            },
            label = { Text("EMAIL", fontSize = 11.sp, letterSpacing = 1.sp) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
            isError = errorMessage.isNotEmpty() || authState is AuthState.Error,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color(0xFFCCCCCC),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFF666666),
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                errorBorderColor = Color.Black,
                errorCursorColor = Color.Black,
                errorTextColor = Color.Black,
                errorLabelColor = Color.Black,
                errorPlaceholderColor = Color.Black
            )
        )

        Spacer(Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = {
                password = it
                errorMessage = ""
            },
            label = { Text("PASSWORD", fontSize = 11.sp, letterSpacing = 1.sp) },
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            singleLine = true,
            isError = errorMessage.isNotEmpty() || authState is AuthState.Error,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(4.dp),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = if (passwordVisible) "Hide password" else "Show password",
                        tint = Color(0xFF666666)
                    )
                }
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Color.Black,
                unfocusedBorderColor = Color(0xFFCCCCCC),
                focusedLabelColor = Color.Black,
                unfocusedLabelColor = Color(0xFF666666),
                cursorColor = Color.Black,
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                errorBorderColor = Color.Black,
                errorCursorColor = Color.Black,
                errorTextColor = Color.Black,
                errorLabelColor = Color.Black,
                errorPlaceholderColor = Color.Black
            )
        )

        if (errorMessage.isNotEmpty()) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = errorMessage,
                color = Color(0xFFDD2222),
                fontSize = 12.sp,
                letterSpacing = 0.3.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (authState is AuthState.Error) {
            Spacer(Modifier.height(8.dp))
            Text(
                text = (authState as AuthState.Error).message,
                color = Color(0xFFDD2222),
                fontSize = 12.sp,
                letterSpacing = 0.3.sp,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(Modifier.height(32.dp))

        if (authState is AuthState.Loading) {
            CircularProgressIndicator(
                color = Color.Black,
                strokeWidth = 2.dp
            )
        } else {
            Button(
                onClick = {
                    when {
                        email.isBlank() -> errorMessage = "Email cannot be empty"
                        password.isBlank() -> errorMessage = "Password cannot be empty"
                        !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() ->
                            errorMessage = "Please enter a valid email address"
                        else -> viewModel.login(email, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            ) {
                Text(
                    text = "LOGIN",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    letterSpacing = 2.sp
                )
            }

            Spacer(Modifier.height(12.dp))

            OutlinedButton(
                onClick = {
                    googleSignInClient.signOut().addOnCompleteListener {
                        launcher.launch(googleSignInClient.signInIntent)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(4.dp),
                border = BorderStroke(1.dp, Color(0xFFCCCCCC))
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_google),
                    contentDescription = "Google",
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "CONTINUE WITH GOOGLE",
                    fontSize = 13.sp,
                    color = Color.Black,
                    letterSpacing = 1.sp
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        TextButton(
            onClick={
                if(resetEmailSent)return@TextButton
                if(email.isBlank()){
                    errorMessage="Enter your email first"
                }else if(!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()){
                    errorMessage="Enter a valid Email"
                }else{
                    FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                    resetEmailSent=true
                    errorMessage="Password reset email sent to $email"

                }
            },
            enabled=!resetEmailSent
        ) {
            Text(
                text = if (resetEmailSent) "Resend in ${cooldownSeconds}s" else "FORGOT PASSWORD?",
                fontSize = 11.sp,
                color = if (resetEmailSent) Color(0xFF999999) else Color(0xFF666666),
                letterSpacing = 1.sp
            )
        }

        TextButton(onClick = onRegisterClick) {
            Text(
                text = "NEW HERE?  CREATE AN ACCOUNT",
                fontSize = 11.sp,
                color = Color(0xFF666666),
                letterSpacing = 1.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}