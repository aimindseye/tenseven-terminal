/*
 * TenSeven Terminal
 * Copyright 2026 TenSeven Terminal contributors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.connectbot.tenseven

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.edit
import androidx.preference.PreferenceManager
import org.connectbot.R

/** Asset with the server-side zsh setup script shown on the Zsh setup help page. */
const val ZSH_SETUP_ASSET = "zsh/tenseven-zsh-setup.sh"

/**
 * Recent commands for one host, newest first. Tapping a command puts it on the command line;
 * the send button runs it.
 */
@Composable
fun CommandHistoryDialog(
    hostKey: String,
    onSend: (command: String, run: Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val store = remember { CommandHistoryStore(context) }
    val enabled = remember {
        PreferenceManager.getDefaultSharedPreferences(context).getBoolean(CommandHistoryStore.PREF_ENABLED, false)
    }
    var entries by remember(hostKey) { mutableStateOf(store.list(hostKey)) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tenseven_history_title)) },
        text = {
            when {
                !enabled -> Text(stringResource(R.string.tenseven_history_off))

                entries.isEmpty() -> Text(stringResource(R.string.tenseven_history_empty))

                else -> LazyColumn(modifier = Modifier.fillMaxHeight(HISTORY_HEIGHT)) {
                    items(entries) { command ->
                        ListItem(
                            headlineContent = {
                                Text(
                                    text = command,
                                    fontFamily = FontFamily.Monospace,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                            trailingContent = {
                                IconButton(onClick = { onSend(command, true) }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.Send,
                                        contentDescription = stringResource(R.string.tenseven_history_run),
                                    )
                                }
                            },
                            modifier = Modifier.clickable { onSend(command, false) },
                        )
                        HorizontalDivider()
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
        dismissButton = {
            if (enabled && entries.isNotEmpty()) {
                TextButton(onClick = {
                    store.clear(hostKey)
                    entries = emptyList()
                }) { Text(stringResource(R.string.tenseven_history_clear_host)) }
            }
        },
    )
}

/** The TenSeven section of Settings: Menu as Ctrl, and opt-in command history. */
fun LazyListScope.tenSevenSettingsItems() {
    item { TenSevenSettingsSection() }
}

@Composable
private fun TenSevenSettingsSection() {
    val context = LocalContext.current
    val prefs = remember { PreferenceManager.getDefaultSharedPreferences(context) }
    val store = remember { CommandHistoryStore(context) }
    var menuCtrl by remember { mutableStateOf(prefs.getBoolean(TenSevenTerminalKeys.PREF_MENU_CTRL, false)) }
    var history by remember { mutableStateOf(prefs.getBoolean(CommandHistoryStore.PREF_ENABLED, false)) }
    var saved by remember { mutableIntStateOf(store.count()) }

    Column {
        Text(
            text = stringResource(R.string.tenseven_settings_category),
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        )
        SwitchRow(
            title = stringResource(R.string.tenseven_menu_ctrl_title),
            summary = stringResource(R.string.tenseven_menu_ctrl_summary),
            checked = menuCtrl,
        ) {
            menuCtrl = it
            prefs.edit { putBoolean(TenSevenTerminalKeys.PREF_MENU_CTRL, it) }
        }
        SwitchRow(
            title = stringResource(R.string.tenseven_history_pref_title),
            summary = stringResource(R.string.tenseven_history_pref_summary),
            checked = history,
        ) {
            history = it
            prefs.edit { putBoolean(CommandHistoryStore.PREF_ENABLED, it) }
        }
        ListItem(
            headlineContent = { Text(stringResource(R.string.tenseven_history_clear_all)) },
            supportingContent = { Text(pluralStringResource(R.plurals.tenseven_history_saved_count, saved, saved)) },
            modifier = Modifier.clickable {
                store.clearAll()
                saved = 0
                Toast.makeText(context, R.string.tenseven_history_cleared, Toast.LENGTH_SHORT).show()
            },
        )
        HorizontalDivider()
    }
}

@Composable
private fun SwitchRow(title: String, summary: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Column {
        ListItem(
            headlineContent = { Text(title) },
            supportingContent = { Text(summary) },
            trailingContent = { Switch(checked = checked, onCheckedChange = onChange) },
            modifier = Modifier.clickable { onChange(!checked) },
        )
        HorizontalDivider()
    }
}

/** Help page: how to get zsh, Oh My Zsh, autosuggestions and Powerlevel10k on the host. */
@Composable
fun ZshSetupDialog(onDismiss: () -> Unit) {
    val context = LocalContext.current
    val script = remember { readAsset(context, ZSH_SETUP_ASSET) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.tenseven_zsh_title)) },
        text = {
            Column(modifier = Modifier.fillMaxHeight(HISTORY_HEIGHT).verticalScroll(rememberScrollState())) {
                Text(stringResource(R.string.tenseven_zsh_intro), style = MaterialTheme.typography.bodyMedium)
                Text(
                    text = script,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp)
                        .horizontalScroll(rememberScrollState()),
                )
                Text(stringResource(R.string.tenseven_zsh_after), style = MaterialTheme.typography.bodyMedium)
            }
        },
        confirmButton = {
            TextButton(onClick = { copyToClipboard(context, script) }) {
                Text(stringResource(R.string.tenseven_zsh_copy))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.ok)) }
        },
    )
}

private const val HISTORY_HEIGHT = 0.7f

private fun readAsset(context: Context, path: String): String {
    context.assets.open(path).bufferedReader().use { return it.readText() }
}

private fun copyToClipboard(context: Context, text: String) {
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText(context.getString(R.string.tenseven_zsh_title), text))
    Toast.makeText(context, R.string.tenseven_zsh_copied, Toast.LENGTH_SHORT).show()
}
