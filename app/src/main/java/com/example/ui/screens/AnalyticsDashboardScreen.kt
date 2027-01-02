package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.PostMetricEntity
import com.example.data.model.SocialPlatform
import com.example.ui.AfriPostViewModel
import com.example.ui.components.DisclosureNoticeCard
import com.example.ui.components.GlassCard
import com.example.ui.components.ScreenTopHeader
import com.example.ui.components.SectionHeading
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsDashboardScreen(
    viewModel: AfriPostViewModel
) {
    val posts by viewModel.posts.collectAsStateWithLifecycle()
    val metrics by viewModel.metrics.collectAsStateWithLifecycle()
    var editingMetric by remember { mutableStateOf<PostMetricEntity?>(null) }

    val df = remember { SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()) }

    val totalViews = metrics.sumOf { it.views }
    val totalLikes = metrics.sumOf { it.likes }
    val totalDislikes = metrics.sumOf { it.dislikes }
    val totalComments = metrics.sumOf { it.comments }
    val totalShares = metrics.sumOf { it.retweetsOrShares }
    val totalReplies = metrics.sumOf { it.replies }

    val viewsByPlatform = remember(metrics) {
        metrics.groupBy { it.platformId }.mapValues { (_, list) -> list.sumOf { it.views } }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        ScreenTopHeader(
            title = "Video & Post Analytics",
            subtitle = "Track views, likes, dislikes, comments, retweets & replies"
        )

        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                DisclosureNoticeCard(
                    "Automatic live metric pulling requires official API credentials from X (Twitter), TikTok, Meta & YouTube on a secure backend. Until connected, tap 'Log Metrics' on any post to record real numbers from each platform dashboard."
                )
            }

            // Summary KPIs
            item {
                GlassCard(cornerRadius = 22.dp) {
                    Text("Campaign Totals", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatCell("Views", "$totalViews")
                        StatCell("Likes", "$totalLikes")
                        StatCell("Dislikes", "$totalDislikes")
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        StatCell("Comments", "$totalComments")
                        StatCell("Shares/RT", "$totalShares")
                        StatCell("Replies", "$totalReplies")
                    }
                }
            }

            // Native Canvas Bar Chart of views per platform
            if (viewsByPlatform.isNotEmpty()) {
                item {
                    GlassCard(cornerRadius = 22.dp) {
                        Text("Views by Platform", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(12.dp))
                        val entries = viewsByPlatform.entries.toList()
                        val maxVal = (entries.maxOfOrNull { it.value } ?: 1).coerceAtLeast(1)
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                        ) {
                            val barCount = entries.size.coerceAtLeast(1)
                            val spacing = 16.dp.toPx()
                            val barWidth = ((size.width - spacing * (barCount - 1)) / barCount).coerceAtLeast(18f)
                            entries.forEachIndexed { idx, (platformId, value) ->
                                val platform = SocialPlatform.fromId(platformId)
                                val heightFrac = value.toFloat() / maxVal.toFloat()
                                val barH = (size.height * heightFrac).coerceAtLeast(8f)
                                val x = idx * (barWidth + spacing)
                                drawRoundRect(
                                    color = platform.accentColor,
                                    topLeft = Offset(x, size.height - barH),
                                    size = Size(barWidth, barH),
                                    cornerRadius = CornerRadius(14f, 14f)
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                            entries.forEach { (pid, value) ->
                                val p = SocialPlatform.fromId(pid)
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(p.shortName, style = MaterialTheme.typography.labelSmall, color = p.accentColor)
                                    Text("$value", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            item { SectionHeading("Post History & Tracking (${posts.size})") }
            if (posts.isEmpty()) {
                item {
                    GlassCard(cornerRadius = 20.dp) {
                        Text(
                            "No posts published yet. Go to Post & Connect to share your first post or video and start tracking platform stats here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(posts, key = { it.id }) { post ->
                    val postMetrics = metrics.filter { it.postId == post.id }
                    GlassCard(cornerRadius = 22.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(post.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "${post.mediaType} • Posted ${df.format(Date(post.postedAt))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                if (post.caption.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(post.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                }
                            }
                            IconButton(onClick = { viewModel.deletePost(post.id) }) {
                                Icon(Icons.Rounded.Delete, contentDescription = "Delete post record")
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        postMetrics.forEach { m ->
                            val platform = SocialPlatform.fromId(m.platformId)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(platform.displayName, style = MaterialTheme.typography.labelLarge, color = platform.accentColor)
                                    Text(
                                        "${m.views} views • ${m.likes} likes • ${m.dislikes} dislikes • ${m.comments} cmt • ${m.retweetsOrShares} RT/sh • ${m.replies} repl",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                OutlinedButton(
                                    onClick = { editingMetric = m },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = "Edit metrics", modifier = Modifier.width(15.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Log")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingMetric?.let { metric ->
        var views by remember(metric) { mutableStateOf(metric.views.toString()) }
        var likes by remember(metric) { mutableStateOf(metric.likes.toString()) }
        var dislikes by remember(metric) { mutableStateOf(metric.dislikes.toString()) }
        var comments by remember(metric) { mutableStateOf(metric.comments.toString()) }
        var shares by remember(metric) { mutableStateOf(metric.retweetsOrShares.toString()) }
        var replies by remember(metric) { mutableStateOf(metric.replies.toString()) }

        AlertDialog(
            onDismissRequest = { editingMetric = null },
            title = { Text("Log ${SocialPlatform.fromId(metric.platformId).displayName} Metrics") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MetricInputRow("Views", views, { views = it }, "Likes", likes, { likes = it })
                    MetricInputRow("Dislikes", dislikes, { dislikes = it }, "Comments", comments, { comments = it })
                    MetricInputRow("Retweets/Shares", shares, { shares = it }, "Replies", replies, { replies = it })
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateMetric(
                        metric.copy(
                            views = views.toIntOrNull() ?: metric.views,
                            likes = likes.toIntOrNull() ?: metric.likes,
                            dislikes = dislikes.toIntOrNull() ?: metric.dislikes,
                            comments = comments.toIntOrNull() ?: metric.comments,
                            retweetsOrShares = shares.toIntOrNull() ?: metric.retweetsOrShares,
                            replies = replies.toIntOrNull() ?: metric.replies
                        )
                    )
                    editingMetric = null
                }) { Text("Save Metrics") }
            },
            dismissButton = { TextButton(onClick = { editingMetric = null }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun StatCell(label: String, value: String) {
    Column {
        Text(value, style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun MetricInputRow(
    l1: String, v1: String, on1: (String) -> Unit,
    l2: String, v2: String, on2: (String) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = v1,
            onValueChange = on1,
            label = { Text(l1) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
        OutlinedTextField(
            value = v2,
            onValueChange = on2,
            label = { Text(l2) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.weight(1f)
        )
    }
}
