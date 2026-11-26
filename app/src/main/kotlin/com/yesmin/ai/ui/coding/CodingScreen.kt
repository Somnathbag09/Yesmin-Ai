package com.yesmin.ai.ui.coding

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yesmin.ai.ui.components.RoadmapData
import com.yesmin.ai.ui.components.RoadmapList

@Composable
fun CodingScreen(onAsk: (String) -> Unit) {
    Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text("Coding", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text("Abhi coding help Gemini chat ke through milti hai (generate, explain, debug, refactor). Chat me code blocks copy button ke saath aate hain.")
        Button(onClick = { onAsk("Coding help. Language: \nTask: ") }, modifier = Modifier.fillMaxWidth()) { Text("Start coding chat") }
        OutlinedButton(onClick = { onAsk("Explain this error and how to fix it:\n") }, modifier = Modifier.fillMaxWidth()) { Text("Explain an error") }
        OutlinedButton(onClick = { onAsk("Review and refactor this code:\n") }, modifier = Modifier.fillMaxWidth()) { Text("Review / refactor code") }
        Text("Roadmap (abhi implemented nahi)", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        RoadmapList(RoadmapData.coding)
    }
}
