package com.example.kavach.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.kavach.ui.components.shared.KavachDialog
import com.example.kavach.ui.components.shared.KavachIconBox
import com.example.kavach.ui.components.shared.KavachPrimaryButton
import com.example.kavach.ui.components.shared.KavachSecondaryButton
import com.example.kavach.ui.theme.KavachGreen
import com.example.kavach.ui.theme.KavachPurple
import kotlin.random.Random

private val charPool = ('a'..'z') + ('A'..'Z') + ('0'..'9')

/** Dialog for configuring random text unlock settings. */
@Composable
fun RandomTextLockConfigDialog(
        onDismiss: () -> Unit,
        onConfirm: (Int) -> Unit,
        initialLength: Int = 100
) {
        val haptic = LocalHapticFeedback.current
        var textLength by remember { mutableIntStateOf(initialLength) }

        val lengthOptions = listOf(50, 75, 100, 150, 200)

        KavachDialog(onDismissRequest = onDismiss) {
                Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                        Box(
                                modifier = Modifier.fillMaxWidth().wrapContentHeight(),
                                contentAlignment = Alignment.Center
                        ) {
                                KavachIconBox(
                                        icon = Icons.Default.Keyboard,
                                        tint = KavachPurple,
                                        containerColor = KavachPurple.copy(alpha = 0.2f),
                                        boxSize = 64.dp,
                                        iconSize = 32.dp,
                                        shape = RoundedCornerShape(16.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                                text = "Random Text Unlock",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text =
                                        "To unlock, you'll need to type a randomly generated text correctly",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Text(
                                text = "Text Length",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                                lengthOptions.forEach { length ->
                                        val isSelected = length == textLength
                                        Surface(
                                                modifier =
                                                        Modifier.weight(1f)
                                                                .height(44.dp)
                                                                .clip(RoundedCornerShape(8.dp)),
                                                color =
                                                        if (isSelected) KavachPurple
                                                        else Color.White.copy(alpha = 0.05f),
                                                shape = RoundedCornerShape(8.dp),
                                                border =
                                                        BorderStroke(
                                                                1.dp,
                                                                if (isSelected) KavachPurple
                                                                else Color.White.copy(alpha = 0.2f)
                                                        ),
                                                onClick = {
                                                        haptic.performHapticFeedback(
                                                                HapticFeedbackType.TextHandleMove
                                                        )
                                                        textLength = length
                                                }
                                        ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                                text = length.toString(),
                                                                color =
                                                                        if (isSelected) Color.White
                                                                        else
                                                                                Color.White.copy(
                                                                                        alpha = 0.7f
                                                                                ),
                                                                fontSize = 14.sp,
                                                                fontWeight =
                                                                        if (isSelected)
                                                                                FontWeight.Bold
                                                                        else FontWeight.Normal
                                                        )
                                                }
                                        }
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Preview
                        Surface(
                                color = Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(12.dp)
                        ) {
                                Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                                        Text(
                                                text = "Preview (${textLength} characters):",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                                text =
                                                        generateRandomText(
                                                                textLength.coerceAtMost(40)
                                                        ) + "...",
                                                fontSize = 12.sp,
                                                color = Color.White.copy(alpha = 0.8f),
                                                fontFamily = FontFamily.Monospace,
                                                lineHeight = 18.sp
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Warning
                        Surface(
                                color = Color(0xFFef4444).copy(alpha = 0.1f),
                                shape = RoundedCornerShape(12.dp)
                        ) {
                                Text(
                                        text =
                                                "⚠️ This requires patience and focus to unlock. Great for preventing impulsive unblocking!",
                                        fontSize = 13.sp,
                                        color = Color(0xFFef4444).copy(alpha = 0.9f),
                                        lineHeight = 20.sp,
                                        modifier = Modifier.padding(16.dp)
                                )
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        KavachPrimaryButton(
                                text = "Activate Lock",
                                onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onConfirm(textLength)
                                }
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        KavachSecondaryButton(text = "Cancel", onClick = onDismiss)
                }
        }
}

/** Dialog shown when user tries to unlock with random text lock. */
@Composable
fun RandomTextUnlockDialog(textLength: Int, onDismiss: () -> Unit, onUnlock: () -> Unit) {
        val haptic = LocalHapticFeedback.current

        // Generate random text only once
        val targetText = remember { generateRandomText(textLength) }
        var userInput by remember { mutableStateOf("") }

        val isComplete = userInput == targetText
        val correctChars =
                userInput.indices.count { i ->
                        i < targetText.length && userInput[i] == targetText[i]
                }
        val progress = correctChars.toFloat() / targetText.length

        KavachDialog(onDismissRequest = onDismiss) {
                Column(
                        modifier = Modifier.verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally
                ) {
                        Text(
                                text = "Type to Unlock",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                                text = "Type the text below exactly to unlock",
                                fontSize = 14.sp,
                                color = Color.White.copy(alpha = 0.6f)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Progress
                        Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                                LinearProgressIndicator(
                                        progress = { progress },
                                        modifier =
                                                Modifier.weight(1f)
                                                        .height(8.dp)
                                                        .clip(RoundedCornerShape(4.dp)),
                                        color = if (isComplete) KavachGreen else KavachPurple,
                                        trackColor = Color.White.copy(alpha = 0.1f),
                                )
                                Text(
                                        text = "${(progress * 100).toInt()}%",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isComplete) KavachGreen else KavachPurple
                                )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Target text with highlighting
                        Surface(
                                color = Color.White.copy(alpha = 0.05f),
                                shape = RoundedCornerShape(12.dp)
                        ) {
                                Box(
                                        modifier =
                                                Modifier.fillMaxWidth()
                                                        .heightIn(max = 150.dp)
                                                        .padding(12.dp)
                                                        .verticalScroll(rememberScrollState())
                                ) {
                                        Text(
                                                text =
                                                        buildAnnotatedString {
                                                                targetText.forEachIndexed {
                                                                        index,
                                                                        char ->
                                                                        val color =
                                                                                when {
                                                                                        index >=
                                                                                                userInput
                                                                                                        .length ->
                                                                                                Color.White
                                                                                                        .copy(
                                                                                                                alpha =
                                                                                                                        0.5f
                                                                                                        )
                                                                                        userInput[
                                                                                                index] ==
                                                                                                char ->
                                                                                                KavachGreen
                                                                                        else ->
                                                                                                Color(
                                                                                                        0xFFef4444
                                                                                                )
                                                                                }
                                                                        withStyle(
                                                                                SpanStyle(
                                                                                        color =
                                                                                                color
                                                                                )
                                                                        ) { append(char) }
                                                                }
                                                        },
                                                fontSize = 14.sp,
                                                fontFamily = FontFamily.Monospace,
                                                lineHeight = 22.sp
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Input field
                        OutlinedTextField(
                                value = userInput,
                                onValueChange = { userInput = it },
                                modifier = Modifier.fillMaxWidth(),
                                placeholder = {
                                        Text(
                                                "Start typing...",
                                                color = Color.White.copy(alpha = 0.3f)
                                        )
                                },
                                colors =
                                        OutlinedTextFieldDefaults.colors(
                                                focusedTextColor = Color.White,
                                                unfocusedTextColor = Color.White,
                                                focusedBorderColor = KavachPurple,
                                                unfocusedBorderColor =
                                                        Color.White.copy(alpha = 0.2f),
                                                cursorColor = KavachPurple,
                                                focusedContainerColor =
                                                        Color.White.copy(alpha = 0.05f),
                                                unfocusedContainerColor =
                                                        Color.White.copy(alpha = 0.02f)
                                        ),
                                shape = RoundedCornerShape(12.dp),
                                keyboardOptions =
                                        KeyboardOptions(
                                                keyboardType = KeyboardType.Ascii,
                                                imeAction = ImeAction.Done
                                        ),
                                textStyle =
                                        LocalTextStyle.current.copy(
                                                fontFamily = FontFamily.Monospace,
                                                fontSize = 14.sp
                                        ),
                                trailingIcon = {
                                        if (userInput.isNotEmpty()) {
                                                Icon(
                                                        imageVector =
                                                                if (isComplete) Icons.Default.Check
                                                                else Icons.Default.Close,
                                                        contentDescription = null,
                                                        tint =
                                                                if (isComplete) KavachGreen
                                                                else
                                                                        Color(0xFFef4444)
                                                                                .copy(alpha = 0.5f)
                                                )
                                        }
                                }
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                                onClick = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onUnlock()
                                },
                                enabled = isComplete,
                                colors =
                                        ButtonDefaults.buttonColors(
                                                containerColor = KavachGreen,
                                                disabledContainerColor =
                                                        KavachGreen.copy(alpha = 0.3f),
                                                contentColor = Color.White,
                                                disabledContentColor =
                                                        Color.White.copy(alpha = 0.5f)
                                        ),
                                modifier = Modifier.fillMaxWidth().height(56.dp),
                                shape = RoundedCornerShape(16.dp)
                        ) { Text("Unlock", fontSize = 17.sp, fontWeight = FontWeight.Bold) }

                        Spacer(modifier = Modifier.height(12.dp))

                        KavachSecondaryButton(text = "Cancel", onClick = onDismiss)
                }
        }
}

private fun generateRandomText(length: Int): String {
        return (1..length)
                .map { Random.nextInt(0, charPool.size) }
                .map(charPool::get)
                .joinToString("")
}
