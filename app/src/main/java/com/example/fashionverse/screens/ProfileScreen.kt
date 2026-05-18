package com.example.fashionverse.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.fashionverse.Sections.BottomBar
import com.example.fashionverse.Sections.HomeScreenHeaderSection
import com.example.fashionverse.authentication.AuthState
import com.example.fashionverse.authentication.AuthViewModel
import com.example.fashionverse.authentication.AuthViewModelFactory
import com.example.fashionverse.notifications.NotificationsViewModel
import com.example.fashionverse.profile.ProfileViewModel
import com.example.fashionverse.sellerPart.SellerViewModel
import com.example.fashionverse.ui.theme.homeScreenHeader
import com.example.fashionverse.ui.theme.productFont
import kotlinx.coroutines.launch

@Composable
fun ProfileScreen(
    navController: NavController,
    authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory()),
    profileViewModel: ProfileViewModel = viewModel(),
    sellerViewModel: SellerViewModel = viewModel(),
    notificationsViewModel: NotificationsViewModel = viewModel()
) {
    val authState by authViewModel.authState.collectAsState()
    val isSeller by sellerViewModel.isSeller
    val unreadCount by notificationsViewModel.unreadCount.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        sellerViewModel.checkIfSeller()
        notificationsViewModel.fetchUnreadCount()
    }

    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            val userId = (authState as AuthState.Authenticated).userId
            profileViewModel.loadProfile(userId)
        }
    }

    var nameInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var addressInput by remember { mutableStateOf("") }

    LaunchedEffect(profileViewModel.userProfile) {
        nameInput = profileViewModel.userProfile.name
        phoneInput = profileViewModel.userProfile.phone
        addressInput = profileViewModel.userProfile.address
    }

    val snackBarHostState = remember { SnackbarHostState() }

    LaunchedEffect(profileViewModel.successMessage) {
        profileViewModel.successMessage?.let {
            snackBarHostState.showSnackbar(it)
            profileViewModel.clearMessage()
        }
    }

    LaunchedEffect(profileViewModel.errorMessage) {
        profileViewModel.errorMessage?.let {
            snackBarHostState.showSnackbar(it)
            profileViewModel.clearMessage()
        }
    }

    // gallery launcher — picks a single image
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            profileViewModel.uploadAndSaveProfilePhoto(context, it)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 30.dp),
        containerColor = homeScreenHeader,
        topBar = { HomeScreenHeaderSection() },
        bottomBar = { BottomBar(navController = navController, cartCount = 0) },
        snackbarHost = {
            SnackbarHost(hostState = snackBarHostState) { snackBarData ->
                Snackbar(
                    snackbarData = snackBarData,
                    containerColor = Color.Black,
                    contentColor = Color.White
                )
            }
        }
    ) { internalPadding ->

        when {
            profileViewModel.isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = Color.Black)
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(internalPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Spacer(modifier = Modifier.height(8.dp))

                            // profile photo with camera icon overlay
                            Box(
                                modifier = Modifier
                                    .size(90.dp)
                                    .clickable { galleryLauncher.launch("image/*") },
                                contentAlignment = Alignment.Center
                            ) {
                                if (profileViewModel.userProfile.profileImageUrl.isNotEmpty()) {
                                    // show uploaded photo
                                    AsyncImage(
                                        model = profileViewModel.userProfile.profileImageUrl,
                                        contentDescription = "Profile Photo",
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, Color(0xFFCCCCCC), CircleShape),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    // show default icon
                                    Box(
                                        modifier = Modifier
                                            .size(90.dp)
                                            .clip(CircleShape)
                                            .border(1.dp, Color(0xFFCCCCCC), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = "Profile Avatar",
                                            modifier = Modifier.size(48.dp),
                                            tint = Color(0xFF999999)
                                        )
                                    }
                                }

                                // uploading indicator OR camera icon
                                if (profileViewModel.isUploadingPhoto) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(24.dp),
                                        color = Color.Black,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    // small camera badge at bottom-right
                                    Surface(
                                        modifier = Modifier
                                            .size(26.dp)
                                            .align(Alignment.BottomEnd),
                                        shape = CircleShape,
                                        color = Color.Black
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.CameraAlt,
                                                contentDescription = "Change Photo",
                                                tint = Color.White,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            val email = if (authState is AuthState.Authenticated) {
                                (authState as AuthState.Authenticated).email ?: ""
                            } else ""

                            Text(
                                text = email,
                                fontSize = 14.sp,
                                color = Color.Gray,
                                letterSpacing = 0.3.sp
                            )
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Text(
                                    text = "PERSONAL INFO",
                                    fontSize = 12.sp,
                                    letterSpacing = 1.sp,
                                    color = Color.Gray,
                                    fontWeight = FontWeight.Medium
                                )

                                OutlinedTextField(
                                    value = nameInput,
                                    onValueChange = { nameInput = it },
                                    label = { Text("Full Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Black,
                                        unfocusedBorderColor = Color(0xFFCCCCCC),
                                        cursorColor = Color.Black,
                                        unfocusedLabelColor = Color.Black,
                                        focusedLabelColor = Color.Black,
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black
                                    )
                                )

                                OutlinedTextField(
                                    value = phoneInput,
                                    onValueChange = { newValue ->
                                        // Only allow digits, max 10 digits
                                        if (newValue.all { it.isDigit() } && newValue.length <= 10) {
                                            phoneInput = newValue
                                        }
                                    },
                                    label = { Text("Phone Number (10 digits)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Black,
                                        unfocusedBorderColor = Color(0xFFCCCCCC),
                                        cursorColor = Color.Black,
                                        unfocusedLabelColor = Color.Black,
                                        focusedLabelColor = Color.Black,
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black
                                    )
                                )

                                OutlinedTextField(
                                    value = addressInput,
                                    onValueChange = { addressInput = it },
                                    label = { Text("Address") },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    minLines = 2,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Black,
                                        unfocusedBorderColor = Color(0xFFCCCCCC),
                                        cursorColor = Color.Black,
                                        unfocusedLabelColor = Color.Black,
                                        focusedLabelColor = Color.Black,
                                        focusedTextColor = Color.Black,
                                        unfocusedTextColor = Color.Black
                                    )
                                )

                                Button(
                                    onClick = {
                                        when {
                                            nameInput.isBlank() -> {
                                                scope.launch {
                                                    snackBarHostState.showSnackbar("Name cannot be empty")
                                                }
                                            }
                                            phoneInput.isBlank() -> {
                                                scope.launch {
                                                    snackBarHostState.showSnackbar("Phone number cannot be empty")
                                                }
                                            }
                                            phoneInput.length != 10 || !phoneInput.all { it.isDigit() } -> {
                                                scope.launch {
                                                    snackBarHostState.showSnackbar("Enter a valid 10 digit phone number")
                                                }
                                            }
                                            addressInput.isBlank() -> {
                                                scope.launch {
                                                    snackBarHostState.showSnackbar("Address cannot be empty")
                                                }
                                            }
                                            else -> {
                                                profileViewModel.saveProfile(
                                                    name = nameInput,
                                                    phone = phoneInput,
                                                    address = addressInput
                                                )
                                            }
                                        }
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(52.dp),
                                    shape = RoundedCornerShape(28.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color.Black,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "SAVE PROFILE",
                                        fontSize = 14.sp,
                                        letterSpacing = 1.sp
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {

                                ProfileActionRow(
                                    icon = Icons.Default.ShoppingBag,
                                    label = "My Orders",
                                    onClick = { navController.navigate("orderScreen") }
                                )

                                HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)

                                ProfileActionRow(
                                    icon = Icons.Default.FavoriteBorder,
                                    label = "Wishlist",
                                    onClick = { navController.navigate("wishList") }
                                )

                                HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)

                                ProfileActionRow(
                                    icon = Icons.Default.Notifications,
                                    label = "Notifications",
                                    onClick = { navController.navigate("notifications") },
                                    badgeCount = unreadCount
                                )

                                if (isSeller) {
                                    HorizontalDivider(color = Color(0xFFF0F0F0), thickness = 1.dp)
                                    ProfileActionRow(
                                        icon = Icons.Default.ShoppingBag,
                                        label = "Seller Dashboard",
                                        onClick = { navController.navigate("sellerDashboard") }
                                    )
                                }
                            }
                        }
                    }

                    item {
                        Button(
                            onClick = {
                                authViewModel.logout()
                                navController.navigate("login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                            shape = RoundedCornerShape(28.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Black,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = "LOGOUT",
                                fontSize = 14.sp,
                                letterSpacing = 1.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileActionRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    badgeCount: Int = 0
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(22.dp),
                tint = productFont
            )
            Text(
                text = label,
                fontSize = 15.sp,
                color = productFont
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (badgeCount > 0) {
                Surface(
                    modifier = Modifier.size(20.dp),
                    shape = CircleShape,
                    color = Color(0xFFDD2222)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = badgeCount.toString(),
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Text(
                text = "→",
                fontSize = 16.sp,
                color = Color.Gray
            )
        }
    }
}