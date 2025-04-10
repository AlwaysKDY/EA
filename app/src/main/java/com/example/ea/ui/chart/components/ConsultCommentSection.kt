package com.example.ea.ui.chart.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ea.model.ConsultComment
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ConsultCommentSection(
    comments: List<ConsultComment>,
    isDoctor: Boolean,
    onSubmit: (String) -> Unit
) {
    var newComment by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxWidth().padding(top = 16.dp)) {
        Text("💬 医生问诊评论", style = MaterialTheme.typography.titleMedium)
        Spacer(modifier = Modifier.height(8.dp))

        if (comments.isEmpty()) {
            Text("暂无医生评论")
        } else {
            LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                items(comments) { comment ->
                    CommentItem(comment)
                }
            }
        }

        if (isDoctor) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = newComment,
                onValueChange = { newComment = it },
                label = { Text("发布新建议") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = {
                    if (newComment.isNotBlank()) {
                        onSubmit(newComment)
                        newComment = ""
                    }
                },
                modifier = Modifier.align(Alignment.End)
            ) {
                Text("发布")
            }
        }
    }
}

@Composable
private fun CommentItem(comment: ConsultComment) {
    val formatter = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Text("👨‍⚕️ 医生：${comment.doctorId}", style = MaterialTheme.typography.labelLarge)
        Text(comment.content, style = MaterialTheme.typography.bodyMedium)
        Text(formatter.format(Date(comment.timestamp)), style = MaterialTheme.typography.labelSmall)
    }
}
