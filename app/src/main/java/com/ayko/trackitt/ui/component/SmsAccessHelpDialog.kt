package com.ayko.trackitt.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ayko.trackitt.service.sms.SmsAccess
import com.ayko.trackitt.service.sms.SmsAccessHelp

/** Step-by-step help for turning SMS access on in App info, after Android refused to ask. */
@Composable
fun SmsAccessHelpDialog(help: SmsAccessHelp, onDismiss: () -> Unit) {
    val context = LocalContext.current
    val restricted = help == SmsAccessHelp.RESTRICTED_SETTINGS
    TrackittAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (restricted) "Android blocked SMS access" else "Turn on SMS access") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (restricted) {
                    Text(
                        "Android blocks SMS access for apps installed from a file, like the Trackitt APK, " +
                            "until you allow it. Trackitt still only reads your SMS on this phone.",
                    )
                }
                val steps = buildList {
                    add("Tap Open App info.")
                    if (restricted) add("Tap ⋮ at the top right, then Allow restricted settings. Confirm with your PIN or fingerprint.")
                    add("Tap Permissions, then SMS, then Allow.")
                    add("Come back to Trackitt.")
                }
                steps.forEachIndexed { i, step -> Step(i + 1, step) }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                SmsAccess.openAppInfo(context)
                onDismiss()
            }) { Text("Open App info") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Not now") } },
    )
}

@Composable
private fun Step(number: Int, text: String) {
    Row {
        Text("$number.", fontWeight = FontWeight.SemiBold, modifier = Modifier.width(24.dp))
        Text(text)
    }
}
