package com.example.flashrecall.ui.prototype

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.flashrecall.ui.theme.FlashRecallTheme
import com.example.flashrecall.ui.theme.OrangeAccent
import com.example.flashrecall.ui.theme.TagBlue
import com.example.flashrecall.ui.theme.TagBlueText
import com.example.flashrecall.ui.theme.TagGreen
import com.example.flashrecall.ui.theme.TagGreenText
import com.example.flashrecall.ui.theme.TagPurple
import com.example.flashrecall.ui.theme.TagPurpleText
import com.example.flashrecall.ui.theme.TagRed
import com.example.flashrecall.ui.theme.TagRedText
import com.example.flashrecall.ui.theme.TagYellow
import com.example.flashrecall.ui.theme.TagYellowText
import com.example.flashrecall.ui.theme.TextPrimary
import com.example.flashrecall.ui.theme.TextSecondary

@Composable
fun PrototypeCleanupScreen() {
        FlashRecallTheme {
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(24.dp)
                ) {
                        // Header
                        Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                                Column {
                                        Text(
                                                text = "Flash Cleanup",
                                                style = MaterialTheme.typography.headlineMedium
                                        )
                                        Text(
                                                text = "Swipe to organize",
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = TextSecondary
                                        )
                                }

                                // Trash Icon with rounded background
                                Surface(
                                        shape = CircleShape,
                                        color = TagRed,
                                        modifier = Modifier.size(48.dp)
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Trash",
                                                        tint = TagRedText
                                                )
                                        }
                                }
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // "All Caught Up" State
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                        ) {
                                Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFF0EAE2), // Muted grey/beige circle
                                        modifier = Modifier.size(120.dp)
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                        imageVector = Icons.Default.Check,
                                                        contentDescription = "Done",
                                                        tint =
                                                                Color(
                                                                        0xFFA19D96
                                                                ), // Muted icon check
                                                        modifier = Modifier.size(64.dp)
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                        text = "All Caught Up!",
                                        style =
                                                MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                ),
                                        color = TextPrimary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                        text = "You've reviewed 0 photos. 0 marked for\ndeletion.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(32.dp))

                                Button(
                                        onClick = {},
                                        colors =
                                                ButtonDefaults.buttonColors(
                                                        containerColor = OrangeAccent,
                                                        contentColor = Color.White
                                                ),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(50.dp)
                                ) {
                                        Text(
                                                text = "Shuffle Again",
                                                style =
                                                        MaterialTheme.typography.labelLarge.copy(
                                                                fontSize = 16.sp
                                                        )
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.weight(1f))
                }
        }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PrototypeKnowledgeTreeScreen() {
        FlashRecallTheme {
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(24.dp)
                ) {
                        Text(
                                text = "Knowledge Tree",
                                style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                                text = "0 tagged photos",
                                style = MaterialTheme.typography.bodyLarge,
                                color = TextSecondary
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // Tags Grid
                        FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                                TagChip(
                                        text = "生活",
                                        count = 0,
                                        color = TagGreen,
                                        textColor = TagGreenText
                                )
                                TagChip(
                                        text = "职业",
                                        count = 0,
                                        color = TagBlue,
                                        textColor = TagBlueText
                                )
                                TagChip(
                                        text = "灵感",
                                        count = 0,
                                        color = TagYellow,
                                        textColor = TagYellowText
                                )
                                TagChip(
                                        text = "文献",
                                        count = 0,
                                        color = TagPurple,
                                        textColor = TagPurpleText
                                )
                                TagChip(
                                        text = "旅行",
                                        count = 0,
                                        color = OrangeAccent.copy(alpha = 0.1f),
                                        textColor = OrangeAccent
                                )
                                TagChip(
                                        text = "美食",
                                        count = 0,
                                        color = TagRed,
                                        textColor = TagRedText
                                )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        // Empty State Icon (Tag)
                        Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.fillMaxWidth()
                        ) {
                                Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFF0EAE2),
                                        modifier = Modifier.size(120.dp)
                                ) {
                                        Box(contentAlignment = Alignment.Center) {
                                                // Use a placeholder icon since we don't have the
                                                // exact outlined tag icon
                                                // available in default icons easily
                                                // Using Refresh as placeholder or similar
                                                Icon(
                                                        imageVector =
                                                                Icons.Default.List, // Placeholder
                                                        contentDescription = "Tag",
                                                        tint = Color(0xFFA19D96),
                                                        modifier = Modifier.size(64.dp)
                                                )
                                        }
                                }

                                Spacer(modifier = Modifier.height(24.dp))

                                Text(
                                        text = "No Tagged Photos",
                                        style =
                                                MaterialTheme.typography.headlineSmall.copy(
                                                        fontWeight = FontWeight.Bold
                                                ),
                                        color = TextPrimary
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                        text =
                                                "Tag photos in the Timeline tab to organize\nthem by category.",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = TextSecondary,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                        }

                        Spacer(modifier = Modifier.weight(1f))
                }
        }
}

@Composable
fun TagChip(text: String, count: Int, color: Color, textColor: Color) {
        Surface(
                color = color,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp)
        ) {
                Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                        // Dot
                        Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(textColor))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                                text = text,
                                style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold
                                        ),
                                color = TextPrimary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                                text = count.toString(),
                                style =
                                        MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.Bold
                                        ),
                                color = TextPrimary
                        )
                }
        }
}

@Preview(showBackground = true)
@Composable
fun PreviewCleanup() {
        PrototypeCleanupScreen()
}

@Preview(showBackground = true)
@Composable
fun PreviewKnowledge() {
        PrototypeKnowledgeTreeScreen()
}
