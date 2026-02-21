package com.example.flashrecall.ui.tags

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.flashrecall.data.FlashRecallDatabase
import com.example.flashrecall.data.PhotoRepository
import com.example.flashrecall.ui.theme.FlashRecallTheme
import com.example.flashrecall.ui.theme.OrangeAccent
import com.example.flashrecall.ui.theme.OrangeLight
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

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TagScreen(
        onPhotoClick: (Long) -> Unit,
        viewModel: TagViewModel =
                viewModel(
                        factory =
                                TagViewModelFactory(
                                        PhotoRepository(
                                                FlashRecallDatabase.getDatabase(
                                                                LocalContext.current
                                                        )
                                                        .photoDao(),
                                                LocalContext.current
                                        )
                                )
                )
) {
        val selectedTag by viewModel.selectedTag.collectAsState()
        val photos by viewModel.photos.collectAsState()

        FlashRecallTheme {
                Column(
                        modifier =
                                Modifier.fillMaxSize()
                                        .background(MaterialTheme.colorScheme.background)
                                        .padding(24.dp)
                ) {
                        Text(
                                text = "Knowledge Tree",
                                style =
                                        MaterialTheme.typography.headlineMedium.copy(
                                                fontWeight = FontWeight.Bold
                                        )
                        )
                        Text(
                                text =
                                        if (selectedTag != null) "Viewing $selectedTag"
                                        else "Select a tag to explore",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.secondary
                        )

                        Spacer(modifier = Modifier.padding(12.dp))

                        // Tag Chips
                        val tagColorMap =
                                mapOf(
                                        "Life" to TagGreen,
                                        "Career" to TagBlue,
                                        "Inspiration" to TagYellow,
                                        "Literature" to TagPurple,
                                        "Travel" to OrangeLight,
                                        "Food" to TagRed
                                )
                        val tagTextMap =
                                mapOf(
                                        "Life" to TagGreenText,
                                        "Career" to TagBlueText,
                                        "Inspiration" to TagYellowText,
                                        "Literature" to TagPurpleText,
                                        "Travel" to OrangeAccent,
                                        "Food" to TagRedText
                                )

                        FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                                viewModel.availableTags.forEach { tag ->
                                        val bg = tagColorMap[tag] ?: TagGreen
                                        val fg = tagTextMap[tag] ?: TagGreenText
                                        val isSelected = selectedTag == tag

                                        TagChip(
                                                text = tag,
                                                count = null,
                                                color = if (isSelected) fg else bg,
                                                textColor = if (isSelected) Color.White else fg,
                                                onClick = { viewModel.selectTag(tag) }
                                        )
                                }
                        }

                        Spacer(modifier = Modifier.padding(24.dp))

                        if (selectedTag == null) {
                                // Empty State / Select Prompt
                                Spacer(modifier = Modifier.weight(1f))
                                Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                        Surface(
                                                shape = CircleShape,
                                                color = Color(0xFFF0EAE2),
                                                modifier = Modifier.size(120.dp)
                                        ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                                imageVector =
                                                                        Icons.AutoMirrored.Filled
                                                                                .List,
                                                                contentDescription = "Select Tag",
                                                                tint = Color(0xFFA19D96),
                                                                modifier = Modifier.size(64.dp)
                                                        )
                                                }
                                        }
                                        Spacer(modifier = Modifier.padding(16.dp))
                                        Text(
                                                "No Tag Selected",
                                                style =
                                                        MaterialTheme.typography.titleLarge.copy(
                                                                fontWeight = FontWeight.Bold
                                                        ),
                                                color = MaterialTheme.colorScheme.onBackground
                                        )
                                        Text(
                                                "Tap a tag above to view your collection.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = MaterialTheme.colorScheme.secondary
                                        )
                                }
                                Spacer(modifier = Modifier.weight(1f))
                        } else {
                                if (photos.isEmpty()) {
                                        Box(
                                                modifier = Modifier.fillMaxSize(),
                                                contentAlignment = Alignment.Center
                                        ) { Text("No photos found for #$selectedTag") }
                                } else {
                                        LazyVerticalGrid(
                                                columns = GridCells.Fixed(3),
                                                modifier = Modifier.fillMaxSize(),
                                                contentPadding = PaddingValues(bottom = 80.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                                items(photos) { photo ->
                                                        Box(
                                                                modifier =
                                                                        Modifier.aspectRatio(1f)
                                                                                .clip(
                                                                                        RoundedCornerShape(
                                                                                                12.dp
                                                                                        )
                                                                                )
                                                                                .clickable {
                                                                                        onPhotoClick(
                                                                                                photo.id
                                                                                        )
                                                                                }
                                                        ) {
                                                                AsyncImage(
                                                                        model =
                                                                                ImageRequest
                                                                                        .Builder(
                                                                                                LocalContext
                                                                                                        .current
                                                                                        )
                                                                                        .data(
                                                                                                photo.uri
                                                                                        )
                                                                                        .crossfade(
                                                                                                true
                                                                                        )
                                                                                        .build(),
                                                                        contentDescription = null,
                                                                        contentScale =
                                                                                ContentScale.Crop,
                                                                        modifier =
                                                                                Modifier.fillMaxSize()
                                                                )
                                                        }
                                                }
                                        }
                                }
                        }
                }
        }
}

@Composable
fun TagChip(text: String, count: Int?, color: Color, textColor: Color, onClick: () -> Unit) {
        Surface(
                color = color,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.height(40.dp).clickable(onClick = onClick)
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
                                color = if (color == textColor) Color.White else TextPrimary
                        )
                        if (count != null) {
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
}
