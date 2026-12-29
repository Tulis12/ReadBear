package dev.tulis.readbear.utils.errors


import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Commit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import dev.tulis.readbear.R


@Composable
fun ErrorDialog(
    onSend: () -> Unit,
    onDismiss: () -> Unit,
    onNeverAgain: () -> Unit
) {
    var state by remember { mutableStateOf(false) }

    AlertDialog(
        icon = {
            Icon(Icons.Default.BugReport, contentDescription = "Bug")
        },
        title = {
            Text(stringResource(R.string.bug_report))
        },
        text = {
            val text = if(state) {
                stringResource(R.string.bug_report_send)
            } else {
                stringResource(R.string.bug_report_content)
            }

            Text(text, textAlign = TextAlign.Justify)
        },
        onDismissRequest = {
            onDismiss()
        },
        confirmButton = {
            if(state) {
                Row {
                    TextButton(onClick = {}) {
                        Text("E-mail")
                    }

                    TextButton(onClick = {}) {
                        Text("Github")
                    }
                }

                return@AlertDialog
            }

            TextButton(onClick = {
               onSend()
            }) {
                Text(stringResource(R.string.bug_report_proceed))
            }
        },
        dismissButton = {
            if(state) {
                TextButton(onDismiss) {
                    Text(stringResource(R.string.cancel))
                }

                return@AlertDialog
            }

            Row {
                TextButton(onNeverAgain) {
                    Text(stringResource(R.string.never_again))
                }

                TextButton(onDismiss) {
                    Text(stringResource(R.string.dismiss))
                }
            }
        }
    )
}