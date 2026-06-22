package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LeadEntity
import com.example.ui.MarketingViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * A highly immersive, responsive, and beautifully validated Lead Capture Form
 * that seamlessly synchronizes with the local state Room Database via the [MarketingViewModel].
 */
@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun LeadCaptureFormComponent(
    viewModel: MarketingViewModel,
    modifier: Modifier = Modifier,
    onSuccess: () -> Unit = {}
) {
    val coroutineScope = rememberCoroutineScope()
    val statusMessage by viewModel.whatsappStatusMessage.collectAsState()

    // Form Field States
    var nameInput by remember { mutableStateOf("") }
    var emailInput by remember { mutableStateOf("") }
    var phoneInput by remember { mutableStateOf("") }
    var channelSelected by remember { mutableStateOf("WhatsApp") }
    var notesInput by remember { mutableStateOf("") }

    // Validation States (Client-Side)
    var isSubmittedOnce by remember { mutableStateOf(false) }

    val isNameValid = nameInput.trim().length >= 2
    val emailRegex = "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}\$".toRegex()
    val isEmailValid = emailInput.trim().matches(emailRegex)
    val isPhoneValid = phoneInput.trim().length >= 8 && phoneInput.trim().all { it.isDigit() || it == '+' || it == ' ' || it == '-' }

    val isFormValid = isNameValid && isEmailValid && isPhoneValid

    // Interactive Demo Sample Generators
    val sampleLeads = listOf(
        Triple("Elon Musk", "elon@tesla.com", "+14155551234"),
        Triple("Sarah Connor", "sarah@cyberdyne.io", "+12065559821"),
        Triple("Sundeep K.", "sundeep@google.com", "+919876543210")
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("lead_capture_form_card"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSlateCard),
        border = BorderStroke(1.dp, BorderDark)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Elegant Visual Header with Gradient Accents
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CyberPurple, CyberTeal)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "CRM Icon",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Lead Capture CRM Tool",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextLight
                    )
                    Text(
                        text = "Real-Time Local State Sync & AI Quality Assessment",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            HorizontalDivider(color = BorderDark.copy(alpha = 0.5f), thickness = 1.dp)

            // Sandbox Pre-fills Row to let users instantly interact and test
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "Sandbox Quick-Fill Presets",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    maxItemsInEachRow = 3,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    sampleLeads.forEach { (name, email, phone) ->
                        Box(
                            modifier = Modifier
                                .clickable {
                                    nameInput = name
                                    emailInput = email
                                    phoneInput = phone
                                    isSubmittedOnce = false
                                }
                                .background(PolishLightPurp, RoundedCornerShape(16.dp))
                                .border(1.dp, BorderDark.copy(alpha = 0.7f), RoundedCornerShape(16.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                .testTag("sample_preset_$name")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = null,
                                    tint = CyberPurple,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = name.split(" ").first(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CyberPurple
                                )
                            }
                        }
                    }
                }
            }

            // NAME INPUT
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Full Name",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                        color = TextLight,
                        modifier = Modifier.weight(1f)
                    )
                    if (isSubmittedOnce && !isNameValid) {
                        Text(
                            text = "Name is too short",
                            color = AlertOrange,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                OutlinedTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    placeholder = { Text("Enter client's full name", color = TextMuted) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("capture_name_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = if (isSubmittedOnce && !isNameValid) AlertOrange else CyberPurple,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )
            }

            // EMAIL & PHONE ROW
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Email Column
                Column(
                    modifier = Modifier.weight(1.1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Email Address",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            modifier = Modifier.weight(1f)
                        )
                        if (emailInput.isNotBlank() && isEmailValid) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Valid email",
                                tint = SuccessGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        } else if (isSubmittedOnce && !isEmailValid) {
                            Text(
                                text = "Invalid",
                                color = AlertOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        placeholder = { Text("name@domain.com", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("capture_email_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isSubmittedOnce && !isEmailValid) AlertOrange else CyberPurple,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        )
                    )
                }

                // Phone Column
                Column(
                    modifier = Modifier.weight(0.9f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "WhatsApp / Phone",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold,
                            color = TextLight,
                            modifier = Modifier.weight(1f)
                        )
                        if (phoneInput.isNotBlank() && isPhoneValid) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = "Valid phone",
                                tint = SuccessGreen,
                                modifier = Modifier.size(14.dp)
                            )
                        } else if (isSubmittedOnce && !isPhoneValid) {
                            Text(
                                text = "Invalid",
                                color = AlertOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    OutlinedTextField(
                        value = phoneInput,
                        onValueChange = { phoneInput = it },
                        placeholder = { Text("Numbers only", color = TextMuted) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("capture_phone_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isSubmittedOnce && !isPhoneValid) AlertOrange else CyberPurple,
                            unfocusedBorderColor = BorderDark,
                            focusedTextColor = TextLight,
                            unfocusedTextColor = TextLight
                        ),
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        )
                    )
                }
            }

            // CHANNEL PREFERENCE (WhatsApp vs. Email Tabs)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Interactive Follow-Up Channel",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PolishLightPurp, RoundedCornerShape(12.dp))
                        .border(1.dp, BorderDark.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    val channels = listOf("WhatsApp", "Email")
                    channels.forEach { ch ->
                        val isSel = channelSelected == ch
                        val activeColor = if (ch == "WhatsApp") CyberPurple else CyberTeal
                        
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { channelSelected = ch }
                                .background(
                                    color = if (isSel) activeColor else Color.Transparent,
                                    shape = RoundedCornerShape(8.dp)
                                )
                                .padding(vertical = 10.dp)
                                .testTag("channel_tab_$ch"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = if (ch == "WhatsApp") Icons.Default.Phone else Icons.Default.Email,
                                    contentDescription = null,
                                    tint = if (isSel) Color.White else TextMuted,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = ch,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (isSel) Color.White else TextMuted
                                )
                            }
                        }
                    }
                }
            }

            // ENGAGEMENT BEHAVIOR / NOTES FIELD
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Engagement Behavior & Custom Notes",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = TextLight
                )
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    placeholder = { Text("E.g. Inquired about high-ticket video creation packages during live webinar.", color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(84.dp)
                        .testTag("capture_notes_input"),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CyberPurple,
                        unfocusedBorderColor = BorderDark,
                        focusedTextColor = TextLight,
                        unfocusedTextColor = TextLight
                    ),
                    shape = RoundedCornerShape(12.dp),
                    maxLines = 4,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )
            }

            // SUBMISSION ENGINE
            Button(
                onClick = {
                    isSubmittedOnce = true
                    if (isFormValid) {
                        viewModel.submitLead(
                            name = nameInput.trim(),
                            email = emailInput.trim(),
                            phone = phoneInput.trim(),
                            channel = channelSelected,
                            notes = notesInput.trim().ifBlank { "ManuallyCaptured" }
                        ) {
                            // Reset local fields upon complete
                            nameInput = ""
                            emailInput = ""
                            phoneInput = ""
                            notesInput = ""
                            isSubmittedOnce = false
                            onSuccess()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("capture_submit_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isFormValid) CyberPurple else CyberPurple.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Capture CRM",
                    tint = Color.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Secure Capture & Fire Automations",
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }

            // AUTOMATED PIPELINE FEEDBACK BOX
            AnimatedVisibility(
                visible = statusMessage.isNotEmpty(),
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(PolishLavContainer, RoundedCornerShape(12.dp))
                        .border(1.dp, CyberPurple.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .testTag("automation_feedback_indicator")
                ) {
                    Row(
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = "automation progress",
                            tint = PolishAccentTextDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "AUTOMATION PIPELINE ACTIVE",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = PolishAccentTextDark,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = PolishAccentTextDark.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }
        }
    }
}
