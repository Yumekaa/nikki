package app.lifelog.nikki.ui.screen.settings

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import app.lifelog.nikki.domain.model.PromptProfile
import app.lifelog.nikki.domain.model.PromptProfiles
import app.lifelog.nikki.presentation.settings.SettingsViewModel
import app.lifelog.nikki.ui.theme.LifeLogAppTheme

@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    SettingsContent(
        selectedChatPromptProfileId = uiState.selectedChatPromptProfileId,
        chatPromptProfiles = uiState.chatPromptProfiles,
        draftChatSystemPrompt = uiState.draftChatSystemPrompt,
        hasUnsavedChatSystemPrompt = uiState.hasUnsavedChatSystemPrompt,
        canSaveChatSystemPrompt = uiState.canSaveChatSystemPrompt,
        onChatPromptProfileSelected = viewModel::onChatPromptProfileSelected,
        onChatSystemPromptChange = viewModel::onChatSystemPromptChange,
        onResetChatSystemPromptClick = viewModel::onResetChatSystemPromptClick,
        onSaveChatSystemPromptClick = viewModel::onSaveChatSystemPromptClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsContent(
    selectedChatPromptProfileId: String,
    chatPromptProfiles: List<PromptProfile>,
    draftChatSystemPrompt: String,
    hasUnsavedChatSystemPrompt: Boolean,
    canSaveChatSystemPrompt: Boolean,
    onChatPromptProfileSelected: (String) -> Unit,
    onChatSystemPromptChange: (String) -> Unit,
    onResetChatSystemPromptClick: () -> Unit,
    onSaveChatSystemPromptClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "設定",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(4.dp))
            }
            item {
                SettingsSectionHeader(
                    title = "口調",
                    description = "今日のチャットで使う返答の温度"
                )
            }
            items(
                items = chatPromptProfiles,
                key = { it.id }
            ) { promptProfile ->
                PromptProfileRow(
                    promptProfile = promptProfile,
                    selected = promptProfile.id == selectedChatPromptProfileId,
                    onClick = { onChatPromptProfileSelected(promptProfile.id) }
                )
            }
            item {
                SystemPromptEditor(
                    systemPrompt = draftChatSystemPrompt,
                    hasUnsavedChanges = hasUnsavedChatSystemPrompt,
                    canSave = canSaveChatSystemPrompt,
                    onSystemPromptChange = onChatSystemPromptChange,
                    onResetClick = onResetChatSystemPromptClick,
                    onSaveClick = onSaveChatSystemPromptClick
                )
            }
            item {
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun SettingsSectionHeader(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun PromptProfileRow(
    promptProfile: PromptProfile,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(8.dp),
        tonalElevation = if (selected) 2.dp else 0.dp
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = onClick
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = promptProfile.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = promptProfile.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun SystemPromptEditor(
    systemPrompt: String,
    hasUnsavedChanges: Boolean,
    canSave: Boolean,
    onSystemPromptChange: (String) -> Unit,
    onResetClick: () -> Unit,
    onSaveClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "基本方針",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground
            )
            TextButton(onClick = onResetClick) {
                Text(text = "初期値に戻す")
            }
        }
        Text(
            text = if (hasUnsavedChanges) "未保存の変更あり" else "保存済み",
            style = MaterialTheme.typography.bodySmall,
            color = if (hasUnsavedChanges) {
                MaterialTheme.colorScheme.primary
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            }
        )
        OutlinedTextField(
            modifier = Modifier.fillMaxWidth(),
            value = systemPrompt,
            onValueChange = onSystemPromptChange,
            minLines = 8,
            maxLines = 16,
            textStyle = MaterialTheme.typography.bodyMedium,
            shape = RoundedCornerShape(8.dp)
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Button(
                enabled = canSave,
                shape = RoundedCornerShape(8.dp),
                onClick = onSaveClick
            ) {
                Text(text = "保存")
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsContentPreview() {
    LifeLogAppTheme {
        SettingsContent(
            selectedChatPromptProfileId = PromptProfiles.ChatCalmListener.id,
            chatPromptProfiles = PromptProfiles.ChatProfiles,
            draftChatSystemPrompt = PromptProfiles.DefaultChatSystemPrompt,
            hasUnsavedChatSystemPrompt = false,
            canSaveChatSystemPrompt = false,
            onChatPromptProfileSelected = {},
            onChatSystemPromptChange = {},
            onResetChatSystemPromptClick = {},
            onSaveChatSystemPromptClick = {}
        )
    }
}
