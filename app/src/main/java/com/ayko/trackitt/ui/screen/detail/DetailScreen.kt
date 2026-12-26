package com.ayko.trackitt.ui.screen.detail

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import com.ayko.trackitt.ui.component.BannerEnter
import com.ayko.trackitt.ui.component.BannerExit
import com.ayko.trackitt.ui.component.Haptics
import com.ayko.trackitt.ui.component.scalePressEffect
import kotlinx.coroutines.delay
import com.ayko.trackitt.data.local.entity.Review
import com.ayko.trackitt.service.sms.SenderCheck
import com.ayko.trackitt.ui.component.CATEGORY_CELL_MIN_WIDTH
import com.ayko.trackitt.ui.component.sheetMaxWidth
import com.ayko.trackitt.ui.component.TrackittAlertDialog
import android.app.Application
import androidx.compose.foundation.background
import com.ayko.trackitt.ui.component.isCompactHeight
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ayko.trackitt.domain.model.Transaction
import com.ayko.trackitt.domain.model.TransactionCategory
import com.ayko.trackitt.ui.component.CookieIcon
import com.ayko.trackitt.ui.component.DisplayNumber
import com.ayko.trackitt.ui.theme.RobotoMonoFamily
import com.ayko.trackitt.ui.theme.TrackittBodyFamily
import com.ayko.trackitt.ui.theme.SurfaceContainerHigh
import com.ayko.trackitt.ui.theme.TertiaryContainer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DetailScreen(
    transactionId: Long,
    onBack: () -> Unit = {},
    onConfirm: () -> Unit = {},
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val viewModel: DetailViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                return DetailViewModel(application, transactionId) as T
            }
        }
    )

    val transaction by viewModel.transaction.collectAsStateWithLifecycle(initialValue = null)
    val deleted by viewModel.deleted.collectAsStateWithLifecycle()
    var showMenu by remember { mutableStateOf(false) }

    var showCategoryPicker by remember { mutableStateOf(false) }
    var showEditMerchant by remember { mutableStateOf(false) }
    var showEditPayeeName by remember { mutableStateOf(false) }
    val payeeName by viewModel.payeeName.collectAsStateWithLifecycle(initialValue = null)
    var showEditNote by remember { mutableStateOf(false) }

    LaunchedEffect(deleted) {
        if (deleted) onBack()
    }

    val tx = transaction ?: return
    val view = LocalView.current

    val category = tx.category
    val dateFormatted = SimpleDateFormat("MMM d · h:mm a", Locale.US).format(Date(tx.date))
    val refText = if (tx.reference != null) " · Ref ${tx.reference}" else ""

    val compactHeight = isCompactHeight()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .navigationBarsPadding()
            // In landscape the details don't fit: scroll rather than push the buttons off-screen.
            .then(if (compactHeight) Modifier.verticalScroll(rememberScrollState()) else Modifier),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.weight(1f))
            IconButton(onClick = {
                Haptics.warning(view)
                viewModel.delete()
            }) {
                Icon(Icons.Filled.Delete, contentDescription = "Delete", modifier = Modifier.size(22.dp))
            }
            Box {
                IconButton(onClick = { showMenu = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "More", modifier = Modifier.size(22.dp))
                }
                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (tx.isExcluded) "Include in totals" else "Exclude from totals") },
                        onClick = {
                            showMenu = false
                            viewModel.setExcluded(!tx.isExcluded)
                        },
                    )
                }
            }
        }

        if (tx.isFromSms) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(start = 20.dp, top = 4.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(100.dp))
                    .padding(start = 10.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            ) {
                Icon(Icons.Filled.Sms, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(6.dp))
                Text("Parsed from ${tx.source} SMS", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
        }

        DisplayNumber(
            value = if (tx.isIncome) tx.amount else -tx.amount,
            sizeSp = 56f,
            showSign = true,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp),
        )

        Text(
            text = "$dateFormatted$refText",
            fontFamily = RobotoMonoFamily,
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 20.dp, top = 8.dp),
        )

        // Category card — tappable to change
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, RoundedCornerShape(16.dp))
                .clickable { showCategoryPicker = true }
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            CookieIcon(fillColor = category.bgColor, strokeColor = category.fgColor, size = 40.dp) {
                Icon(category.icon, contentDescription = null, tint = category.fgColor, modifier = Modifier.size(18.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(category.label, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Text(tx.merchant, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
        }

        // Editable fields
        EditableRow(label = "Merchant", value = tx.merchant) { showEditMerchant = true }
        tx.payeeNumber?.let { number ->
            EditableRow(label = "Name for $number", value = payeeName ?: "Add a name", muted = payeeName == null) {
                showEditPayeeName = true
            }
        }
        EditableRow(label = "Note", value = tx.note ?: "Add a note", muted = tx.note == null) { showEditNote = true }

        if (tx.isFromSms) {
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 8.dp)
                    .fillMaxWidth()
                    .background(TertiaryContainer, RoundedCornerShape(16.dp))
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = Color(0xFF002023), modifier = Modifier.size(18.dp))
                Text(
                    text = buildAnnotatedString {
                        append("We guessed ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Bold)) { append(category.label) }
                        append(" from \"${tx.merchant.uppercase().take(15)}\". Tap to change — we'll learn your preference.")
                    },
                    fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF002023),
                )
            }
        }

        Column(modifier = Modifier.padding(start = 20.dp, top = 12.dp)) {
            Text("${tx.source}${if (tx.fee > 0) " · Fee GH₵${String.format(Locale.US, "%.2f", tx.fee)}" else ""}", fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            tx.balance?.let { balance ->
                Text(
                    "Balance after: GH₵${String.format(Locale.US, "%,.2f", balance)}",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        val isHeld = Review.isHeld(tx.review)
        // Counting a held payment shows a tick for a moment, then the notice folds away.
        var counted by remember(tx.id) { mutableStateOf(false) }
        var showTick by remember(tx.id) { mutableStateOf(false) }
        // The notice keeps its wording while it changes, even though the payment no longer needs it.
        val heldTx = remember(tx.id) { arrayOf(tx) }
        if (isHeld) heldTx[0] = tx
        LaunchedEffect(showTick) {
            if (showTick) {
                delay(1400)
                showTick = false
            }
        }
        AnimatedVisibility(visible = (isHeld && !counted) || showTick, enter = BannerEnter, exit = BannerExit) {
            AnimatedContent(
                targetState = counted,
                transitionSpec = { fadeIn(tween(220)).togetherWith(fadeOut(tween(120))).using(SizeTransform(clip = false)) },
                label = "countIt",
            ) { done ->
                if (done) {
                    CountedBanner()
                } else {
                    HeldBanner(
                        heldTx[0],
                        onCount = {
                            Haptics.success(view)
                            counted = true
                            showTick = true
                            viewModel.countHeld()
                        },
                        onDelete = {
                            Haptics.warning(view)
                            viewModel.delete()
                        },
                    )
                }
            }
        }
        AnimatedVisibility(visible = !isHeld && !showTick && tx.isExcluded, enter = BannerEnter, exit = BannerExit) {
            StatusBanner(
                text = "Left out of your totals.",
                action = "Include",
                onAction = { viewModel.setExcluded(false) },
            )
        }

        if (tx.isOwnTransfer) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(16.dp))
                    .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(10.dp))
                Text(
                    "A transfer, so it isn't counted as spending or income.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = { viewModel.unlinkOwnTransfer() }) {
                    Text("Not a transfer", fontSize = 13.sp)
                }
            }
        }

        if (compactHeight) Spacer(Modifier.height(8.dp)) else Spacer(Modifier.weight(1f))

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = { if (tx.isOwnTransfer) viewModel.unlinkOwnTransfer() else viewModel.markAsTransfer() },
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1f).height(40.dp).scalePressEffect(),
            ) {
                Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    if (tx.isOwnTransfer) "Not a transfer" else "Transfer",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    fontFamily = TrackittBodyFamily,
                )
            }
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.weight(1.2f).height(40.dp).scalePressEffect(),
            ) {
                Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Confirm", fontSize = 13.sp, fontWeight = FontWeight.Medium, fontFamily = TrackittBodyFamily)
            }
        }
    }

    // Category picker bottom sheet
    if (showCategoryPicker) {
        ModalBottomSheet(
            sheetMaxWidth = sheetMaxWidth(),
            onDismissRequest = { showCategoryPicker = false },
            // Opens tall enough to show every category, scrolling only on a short screen.
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Text(
                "Change category",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = TrackittBodyFamily,
                modifier = Modifier.padding(start = 24.dp, bottom = 16.dp),
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(CATEGORY_CELL_MIN_WIDTH),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(horizontal = 16.dp).weight(1f, fill = false),
            ) {
                itemsIndexed(TransactionCategory.assignable) { _, cat ->
                    val isSelected = cat == category
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.clickable {
                            viewModel.updateCategory(cat, tx.merchant)
                            showCategoryPicker = false
                        },
                    ) {
                        CookieIcon(
                            fillColor = if (isSelected) cat.bgColor else SurfaceContainerHigh,
                            strokeColor = if (isSelected) cat.fgColor else null,
                            size = 48.dp,
                        ) {
                            Icon(cat.icon, contentDescription = cat.label, tint = if (isSelected) cat.fgColor else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(22.dp))
                        }
                        Text(cat.label, fontSize = 11.sp, fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium, fontFamily = TrackittBodyFamily, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
            Spacer(Modifier.height(32.dp))
        }
    }

    // Edit merchant dialog
    if (showEditMerchant) {
        var text by remember { mutableStateOf(tx.merchant) }
        TrackittAlertDialog(
            onDismissRequest = { showEditMerchant = false },
            title = { Text("Edit merchant", fontFamily = TrackittBodyFamily) },
            text = {
                OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = { viewModel.updateMerchant(text); showEditMerchant = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditMerchant = false }) { Text("Cancel") }
            },
        )
    }

    // Name for the phone number the SMS gave instead of a name
    val payeeNumber = tx.payeeNumber
    if (showEditPayeeName && payeeNumber != null) {
        var text by remember { mutableStateOf(payeeName.orEmpty()) }
        var suggestions by remember { mutableStateOf(emptyList<String>()) }
        LaunchedEffect(tx.id) { suggestions = viewModel.payeeNameSuggestions(tx) }
        TrackittAlertDialog(
            onDismissRequest = { showEditPayeeName = false },
            title = { Text("Name for $payeeNumber", fontFamily = TrackittBodyFamily) },
            text = {
                Column {
                    Text(
                        "Shown instead of the number on every payment to or from it, including new ones.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(bottom = 12.dp),
                    )
                    OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    val shown = suggestions.filterNot { it.equals(text.trim(), ignoreCase = true) }
                    if (shown.isNotEmpty()) {
                        Text(
                            "From your other payments for \"${(tx.reference ?: tx.note).orEmpty().trim()}\"",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 12.dp, bottom = 4.dp),
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            shown.forEach { name ->
                                SuggestionChip(onClick = { text = name }, label = { Text(name) })
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.namePayee(payeeNumber, text); showEditPayeeName = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditPayeeName = false }) { Text("Cancel") }
            },
        )
    }

    // Edit note dialog
    if (showEditNote) {
        var text by remember { mutableStateOf(tx.note ?: "") }
        TrackittAlertDialog(
            onDismissRequest = { showEditNote = false },
            title = { Text("Edit note", fontFamily = TrackittBodyFamily) },
            text = {
                OutlinedTextField(value = text, onValueChange = { text = it }, singleLine = true, modifier = Modifier.fillMaxWidth())
            },
            confirmButton = {
                Button(onClick = { viewModel.updateNote(text.ifBlank { null }, tx.merchant, tx.reference); showEditNote = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showEditNote = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun EditableRow(
    label: String,
    value: String,
    muted: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 10.dp),
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                label.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                letterSpacing = 0.3.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontFamily = TrackittBodyFamily,
            )
            Text(
                value,
                fontSize = 15.sp,
                fontWeight = if (muted) FontWeight.Normal else FontWeight.Medium,
                color = if (muted) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Icon(
            Icons.Filled.Edit,
            contentDescription = "Edit",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp),
        )
    }
}

@Composable
private fun HeldBanner(tx: Transaction, onCount: () -> Unit, onDelete: () -> Unit) {
    val why = when (tx.review) {
        Review.LOOKALIKE ->
            "This sender looks like ${SenderCheck.imitated(tx.source)?.name ?: "a bank or wallet"} but isn't. Fake payment alerts are often sent this way."
        Review.BALANCE ->
            "Your ${tx.source} balances before and after this message don't include it, so the money may never have arrived."
        else -> "Trackitt doesn't know ${tx.source} yet, and payment alerts can be faked."
    }
    Column(
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.errorContainer, RoundedCornerShape(16.dp))
            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 4.dp),
    ) {
        Text(
            "Not counted yet",
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onErrorContainer,
        )
        Text(
            "$why Check your balance in your bank or wallet app before sending any money back.",
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(top = 4.dp, end = 8.dp),
        )
        Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
            TextButton(onClick = onDelete) { Text("Delete", fontSize = 13.sp) }
            TextButton(onClick = onCount) {
                Text(if (tx.review == Review.BALANCE) "It arrived, count it" else "It's real, count it", fontSize = 13.sp)
            }
        }
    }
}

@Composable
private fun CountedBanner() {
    // The tick pops in a beat after the banner changes colour.
    val tick = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(80)
        tick.animateTo(1f, tween(320, easing = CubicBezierEasing(0.175f, 0.885f, 0.32f, 1.275f)))
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(16.dp))
            .padding(horizontal = 14.dp, vertical = 14.dp),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(24.dp)
                .graphicsLayer { scaleX = tick.value; scaleY = tick.value; alpha = tick.value.coerceIn(0f, 1f) }
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        ) {
            Icon(Icons.Filled.Check, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            "Counted in your totals.",
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
        )
    }
}

@Composable
private fun StatusBanner(text: String, action: String, onAction: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .padding(horizontal = 20.dp, vertical = 6.dp)
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.secondaryContainer, RoundedCornerShape(16.dp))
            .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
    ) {
        Text(
            text,
            fontSize = 13.sp,
            lineHeight = 18.sp,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
        )
        TextButton(onClick = onAction) { Text(action, fontSize = 13.sp) }
    }
}
