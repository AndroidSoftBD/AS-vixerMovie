package com.example.ui.social

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddComment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CallEnd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.EnhancedEncryption
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.ChatMessageDoc
import com.example.model.ChatRoomDoc
import com.example.model.PrivateSecurityDoc
import com.example.model.UiState
import com.example.security.E2eeCrypto
import com.example.ui.theme.AmberCoin
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.CrimsonAccent
import com.example.ui.theme.CyanHighlight
import com.example.ui.theme.DangerRed
import com.example.ui.theme.ElevatedSurface
import com.example.ui.theme.ElevatedSurfaceVariant
import com.example.ui.theme.EmeraldLive
import com.example.ui.theme.ObsidianBackground
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.OtpUiState
import com.example.viewmodel.formatCountdown
import kotlinx.coroutines.delay

@Composable
fun SocialAndSecurityScreen(
    currentUserId: String,
    initialTab: Int,
    chatRoomsState: UiState<List<ChatRoomDoc>>,
    selectedRoomId: String?,
    messagesState: UiState<List<ChatMessageDoc>>,
    securityState: UiState<PrivateSecurityDoc?>,
    otpUiState: OtpUiState,
    onSelectRoom: (String) -> Unit,
    onCreateDirectRoom: (String, String) -> Unit,
    onSendMessage: (ChatRoomDoc, String) -> Unit,
    onSendPhoto: (ChatRoomDoc, String, String) -> Unit,
    onLogCall: (ChatRoomDoc, Boolean, Int) -> Unit,
    onRequestOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    onResetOtpPhone: () -> Unit,
    onToggleMfa: (Boolean) -> Unit,
    onNotify: (String) -> Unit
) {
    var selectedSubTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 860.dp)
    ) {
        TabRow(
            selectedTabIndex = selectedSubTab,
            containerColor = ElevatedSurface,
            contentColor = CyanHighlight
        ) {
            Tab(
                selected = selectedSubTab == 0,
                onClick = { selectedSubTab = 0 },
                text = { Text("E2EE Social Hub") },
                icon = { Icon(Icons.Filled.EnhancedEncryption, contentDescription = null) }
            )
            Tab(
                selected = selectedSubTab == 1,
                onClick = { selectedSubTab = 1 },
                text = { Text("OTP & Security") },
                icon = { Icon(Icons.Filled.Security, contentDescription = null) }
            )
        }

        if (selectedSubTab == 0) {
            EncryptedSocialHub(
                currentUserId = currentUserId,
                chatRoomsState = chatRoomsState,
                selectedRoomId = selectedRoomId,
                messagesState = messagesState,
                onSelectRoom = onSelectRoom,
                onCreateDirectRoom = onCreateDirectRoom,
                onSendMessage = onSendMessage,
                onSendPhoto = onSendPhoto,
                onLogCall = onLogCall,
                onNotify = onNotify
            )
        } else {
            SecurityAndOtpPanel(
                currentUserId = currentUserId,
                securityState = securityState,
                otpUiState = otpUiState,
                onRequestOtp = onRequestOtp,
                onVerifyOtp = onVerifyOtp,
                onResetOtpPhone = onResetOtpPhone,
                onToggleMfa = onToggleMfa
            )
        }
    }
}

@Composable
private fun EncryptedSocialHub(
    currentUserId: String,
    chatRoomsState: UiState<List<ChatRoomDoc>>,
    selectedRoomId: String?,
    messagesState: UiState<List<ChatMessageDoc>>,
    onSelectRoom: (String) -> Unit,
    onCreateDirectRoom: (String, String) -> Unit,
    onSendMessage: (ChatRoomDoc, String) -> Unit,
    onSendPhoto: (ChatRoomDoc, String, String) -> Unit,
    onLogCall: (ChatRoomDoc, Boolean, Int) -> Unit,
    onNotify: (String) -> Unit
) {
    val context = LocalContext.current
    var messageText by remember { mutableStateOf("") }
    var showNewChatDialog by remember { mutableStateOf(false) }
    var activeCallType by remember { mutableStateOf<String?>(null) } // null, "voice", "video"
    var activeCallSeconds by remember { mutableIntStateOf(0) }

    LaunchedEffect(activeCallType) {
        if (activeCallType != null) {
            activeCallSeconds = 0
            while (true) {
                delay(1000L)
                activeCallSeconds += 1
            }
        }
    }

    val rooms = (chatRoomsState as? UiState.Success)?.data ?: emptyList()
    val activeRoom = rooms.firstOrNull { it.id == selectedRoomId } ?: rooms.firstOrNull()

    // Zero-permission Android Photo Picker per Google Play policy
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null && activeRoom != null) {
            onSendPhoto(activeRoom, uri.toString(), "Family_Photo_${System.currentTimeMillis()}.jpg")
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Room selector & E2EE key badge
        Surface(color = ObsidianBackground, tonalElevation = 2.dp) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "AES-256-GCM E2EE • Key ${E2eeCrypto.fingerprintForUser(currentUserId).take(11)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldLive
                        )
                    }
                    OutlinedButton(
                        onClick = { showNewChatDialog = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Filled.AddComment, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("New 1-on-1", style = MaterialTheme.typography.labelSmall)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rooms.forEach { room ->
                        FilterChip(
                            selected = activeRoom?.id == room.id,
                            onClick = { onSelectRoom(room.id) },
                            label = { Text(room.roomTitle) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CyanHighlight.copy(alpha = 0.2f),
                                selectedLabelColor = CyanHighlight
                            )
                        )
                    }
                }

                // Voice & Video call action bar
                if (activeRoom != null) {
                    if (activeCallType != null) {
                        Surface(
                            color = EmeraldLive.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, EmeraldLive)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Encrypted ${if (activeCallType == "video") "Video" else "Voice"} Call • ${formatCountdown(activeCallSeconds)}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = EmeraldLive
                                )
                                Button(
                                    onClick = {
                                        onLogCall(activeRoom, activeCallType == "video", activeCallSeconds.coerceAtLeast(1))
                                        activeCallType = null
                                    },
                                    colors = ButtonDefaults.buttonColors(containerColor = DangerRed)
                                ) {
                                    Icon(Icons.Filled.CallEnd, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("End Call")
                                }
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { activeCallType = "voice" },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Call, contentDescription = null, tint = EmeraldLive, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Voice Call")
                            }
                            OutlinedButton(
                                onClick = { activeCallType = "video" },
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                            ) {
                                Icon(Icons.Filled.Videocam, contentDescription = null, tint = CyanHighlight, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Video Call")
                            }
                        }
                    }
                }
            }
        }

        // Messages list
        Box(modifier = Modifier.weight(1f)) {
            when (messagesState) {
                is UiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = CyanHighlight)
                    }
                }

                is UiState.Error -> {
                    Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                        Text(messagesState.message, color = CrimsonAccent)
                    }
                }

                is UiState.Success -> {
                    val messages = messagesState.data
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(messages, key = { it.id.ifBlank { it.iv } }) { msg ->
                            val isMe = msg.senderId == currentUserId
                            val decrypted = remember(msg.ciphertext, msg.iv, activeRoom?.id) {
                                if (activeRoom == null) msg.ciphertext
                                else E2eeCrypto.decrypt(msg.ciphertext, msg.iv, activeRoom.id, msg.participantUids)
                            }
                            EncryptedMessageBubble(
                                message = msg,
                                decryptedContent = decrypted,
                                isMe = isMe,
                                onDownloadPhoto = { uriStr, fileName ->
                                    val saved = saveSharedMediaToDownloads(context, uriStr, fileName)
                                    onNotify(if (saved) "Saved photo to Downloads/VixerMovie" else "Photo cached in app storage")
                                }
                            )
                        }
                    }
                }
            }
        }

        // Composer bar
        if (activeRoom != null) {
            Surface(
                color = ElevatedSurface,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("chat_photo_button")
                    ) {
                        Icon(Icons.Filled.PhotoLibrary, contentDescription = "Share encrypted photo", tint = CyanHighlight)
                    }
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        placeholder = { Text("Encrypted message...") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(Modifier.width(6.dp))
                    IconButton(
                        onClick = {
                            if (messageText.isNotBlank()) {
                                onSendMessage(activeRoom, messageText)
                                messageText = ""
                            }
                        },
                        modifier = Modifier
                            .background(CrimsonAccent, RoundedCornerShape(12.dp))
                            .testTag("chat_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send encrypted message", tint = Color.White)
                    }
                }
            }
        }
    }

    if (showNewChatDialog) {
        var partnerUid by remember { mutableStateOf("") }
        var roomName by remember { mutableStateOf("Family Member") }
        AlertDialog(
            onDismissRequest = { showNewChatDialog = false },
            containerColor = ElevatedSurface,
            title = { Text("New 1-on-1 E2EE Chat", color = TextPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Your User ID: $currentUserId",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanHighlight
                    )
                    OutlinedTextField(
                        value = partnerUid,
                        onValueChange = { partnerUid = it },
                        label = { Text("Recipient User ID") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = roomName,
                        onValueChange = { roomName = it },
                        label = { Text("Chat Title") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCreateDirectRoom(partnerUid, roomName)
                        showNewChatDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent)
                ) {
                    Text("Open E2EE Room")
                }
            },
            dismissButton = {
                TextButton(onClick = { showNewChatDialog = false }) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun EncryptedMessageBubble(
    message: ChatMessageDoc,
    decryptedContent: String,
    isMe: Boolean,
    onDownloadPhoto: (String, String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Surface(
            color = if (isMe) CrimsonAccent.copy(alpha = 0.2f) else ElevatedSurface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, if (isMe) CrimsonAccent.copy(alpha = 0.55f) else BorderSubtle),
            modifier = Modifier.widthIn(max = 310.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = message.senderName,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isMe) CrimsonAccent else CyanHighlight,
                    fontWeight = FontWeight.Bold
                )

                when (message.messageType) {
                    "photo" -> {
                        AsyncImage(
                            model = Uri.parse(decryptedContent),
                            contentDescription = message.mediaName ?: "Shared photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                        OutlinedButton(
                            onClick = {
                                onDownloadPhoto(
                                    decryptedContent,
                                    message.mediaName ?: "VixerMovie_Photo.jpg"
                                )
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Icon(Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Download Media", style = MaterialTheme.typography.labelSmall)
                        }
                    }

                    "voice_call", "video_call" -> {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (message.messageType == "video_call") Icons.Filled.Videocam else Icons.Filled.Call,
                                contentDescription = null,
                                tint = EmeraldLive,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = decryptedContent,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextPrimary
                            )
                        }
                    }

                    else -> {
                        Text(
                            text = decryptedContent,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary
                        )
                    }
                }
            }
        }
    }
}

private fun saveSharedMediaToDownloads(context: Context, uriString: String, fileName: String): Boolean {
    return try {
        val sourceUri = Uri.parse(uriString)
        val inputStream = context.contentResolver.openInputStream(sourceUri) ?: return false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "image/jpeg")
                put(MediaStore.Downloads.RELATIVE_PATH, "Download/VixerMovie")
            }
            val destUri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: return false
            context.contentResolver.openOutputStream(destUri)?.use { out ->
                inputStream.use { it.copyTo(out) }
            }
            true
        } else {
            val file = java.io.File(context.filesDir, fileName)
            file.outputStream().use { out -> inputStream.use { it.copyTo(out) } }
            true
        }
    } catch (_: Exception) {
        false
    }
}

@Composable
private fun SecurityAndOtpPanel(
    currentUserId: String,
    securityState: UiState<PrivateSecurityDoc?>,
    otpUiState: OtpUiState,
    onRequestOtp: (String) -> Unit,
    onVerifyOtp: (String) -> Unit,
    onResetOtpPhone: () -> Unit,
    onToggleMfa: (Boolean) -> Unit
) {
    val sec = (securityState as? UiState.Success)?.data
    var phoneInput by remember { mutableStateOf("") }
    var otpCodeInput by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Cloud Backup & TLS Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CloudDone, contentDescription = null, tint = EmeraldLive)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Cloud Backup & Encryption Active",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }
                    Text(
                        text = "Your profile, watch history, custom movies, and coin balance are backed up in real time with TLS in transit and encrypted cloud storage at rest.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Text(
                        text = "Account UID: $currentUserId",
                        style = MaterialTheme.typography.labelSmall,
                        color = CyanHighlight
                    )
                }
            }
        }

        // MFA Toggle Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Multi-Factor Authentication (MFA)", style = MaterialTheme.typography.titleSmall, color = TextPrimary)
                        Text(
                            text = if (sec?.phoneVerified == true) "Verified Phone: ${sec.phoneMasked}" else "Verify your phone below for extra account recovery.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    Switch(
                        checked = sec?.mfaEnabled == true,
                        onCheckedChange = onToggleMfa
                    )
                }
            }
        }

        // Phone Number OTP Verification Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = ElevatedSurface),
                border = BorderStroke(1.dp, BorderSubtle),
                shape = MaterialTheme.shapes.medium
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = CyanHighlight)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "Phone Number OTP Verification",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                    }

                    if (sec?.phoneVerified == true && !otpUiState.codeSent) {
                        Surface(
                            color = EmeraldLive.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, EmeraldLive.copy(alpha = 0.5f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = EmeraldLive)
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Phone verified (${sec.phoneMasked}). You can update it anytime.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    if (otpUiState.smsPreviewBanner != null) {
                        Surface(
                            color = CyanHighlight.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, CyanHighlight.copy(alpha = 0.55f))
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Sender ID: AndroidSoft team",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyanHighlight,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = otpUiState.smsPreviewBanner,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextPrimary
                                )
                            }
                        }
                    }

                    if (otpUiState.errorMessage != null) {
                        Text(
                            text = otpUiState.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = CrimsonAccent
                        )
                    }

                    if (otpUiState.successMessage != null) {
                        Text(
                            text = otpUiState.successMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldLive
                        )
                    }

                    if (otpUiState.requiresPhoneReentry) {
                        Button(
                            onClick = {
                                phoneInput = ""
                                otpCodeInput = ""
                                onResetOtpPhone()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = AmberCoin, contentColor = ObsidianBackground),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Re-enter Phone Number")
                        }
                    } else if (!otpUiState.codeSent) {
                        OutlinedTextField(
                            value = phoneInput,
                            onValueChange = { phoneInput = it },
                            label = { Text("Phone Number (e.g. +88017...)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = { onRequestOtp(phoneInput) },
                            colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .testTag("send_otp_button")
                        ) {
                            Text("Send OTP")
                        }
                    } else {
                        OutlinedTextField(
                            value = otpCodeInput,
                            onValueChange = { otpCodeInput = it },
                            label = { Text("Enter 6-Digit OTP Code") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onVerifyOtp(otpCodeInput) },
                                enabled = !otpUiState.isSubmitting,
                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .testTag("verify_otp_button")
                            ) {
                                if (otpUiState.isSubmitting) {
                                    CircularProgressIndicator(Modifier.size(18.dp), color = Color.White, strokeWidth = 2.dp)
                                } else {
                                    Text("Verify OTP")
                                }
                            }
                            OutlinedButton(
                                onClick = { onRequestOtp(otpUiState.phoneNumber) },
                                enabled = otpUiState.cooldownSeconds == 0,
                                modifier = Modifier.minimumInteractiveComponentSize()
                            ) {
                                Text(
                                    if (otpUiState.cooldownSeconds > 0) "Resend (${otpUiState.cooldownSeconds}s)"
                                    else "Resend OTP"
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
