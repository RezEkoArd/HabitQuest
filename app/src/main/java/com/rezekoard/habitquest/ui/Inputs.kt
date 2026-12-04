package com.rezekoard.habitquest.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rezekoard.habitquest.R
import java.time.LocalTime

internal val FieldShape = RoundedCornerShape(18.dp)

@Composable
internal fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true) {
    Button(onClick = onClick, enabled = enabled, shape = FieldShape, modifier = modifier.fillMaxWidth().heightIn(min = 56.dp)) {
        Text(text, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
    }
}

@Composable
internal fun QuietButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, enabled: Boolean = true, color: Color = Forest) {
    TextButton(onClick = onClick, enabled = enabled, shape = FieldShape, colors = ButtonDefaults.textButtonColors(contentColor = color), modifier = modifier.fillMaxWidth().heightIn(min = 48.dp)) {
        Text(text, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center)
    }
}

/** Text field with its label above the box. The label is part of the field, so screen readers announce them together. */
@Composable
internal fun LabeledField(
    value: String, onValueChange: (String) -> Unit, label: String, modifier: Modifier = Modifier,
    enabled: Boolean = true, hint: String? = null, error: String? = null, placeholder: String = "",
    minLines: Int = 1, maxLines: Int = 1,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default, keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    val style = MaterialTheme.typography.bodyLarge.copy(color = Ink, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp)
    BasicTextField(
        value = value, onValueChange = onValueChange, enabled = enabled, textStyle = style,
        singleLine = maxLines == 1, minLines = minLines, maxLines = maxLines,
        keyboardOptions = keyboardOptions, keyboardActions = keyboardActions,
        interactionSource = interaction, cursorBrush = SolidColor(Forest),
        modifier = modifier.semantics(mergeDescendants = true) { if (error != null) error(error) },
        decorationBox = { input ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge, color = Ink)
                Box(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).background(MaterialTheme.colorScheme.surface, FieldShape)
                        .border(2.dp, if (error != null) MaterialTheme.colorScheme.error else if (focused) Forest else FieldBorder, FieldShape)
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = if (maxLines == 1) Alignment.CenterStart else Alignment.TopStart,
                ) {
                    if (value.isEmpty() && placeholder.isNotEmpty()) Text(placeholder, style = style, color = Muted)
                    input()
                }
                val support = error ?: hint
                if (support != null) Text(support, style = MaterialTheme.typography.bodySmall, color = if (error != null) MaterialTheme.colorScheme.error else Muted)
            }
        },
    )
}

private class PrefixTransformation(private val prefix: String) : VisualTransformation {
    override fun filter(text: AnnotatedString) = TransformedText(AnnotatedString(prefix) + text, object : OffsetMapping {
        override fun originalToTransformed(offset: Int) = offset + prefix.length
        override fun transformedToOriginal(offset: Int) = (offset - prefix.length).coerceAtLeast(0)
    })
}

/** Shrinks a number so all its digits fit [width]; a scrolled field would show 7500 as 500. */
@Composable
private fun fittedSize(largest: Dp, width: Dp, characters: Int): TextUnit =
    with(LocalDensity.current) { minOf(largest, (width - 6.dp) / (characters.coerceAtLeast(1) * .6f)).toSp() }

/** Number input of a fixed [width], used where a label or button sits right beside it. */
@Composable
internal fun FittedNumberInput(text: String, onTextChange: (String) -> Unit, description: String, width: Dp, largest: Dp, enabled: Boolean, prefix: String = "") {
    val size = fittedSize(largest, width, text.length + prefix.length)
    NumberInput(text, onTextChange, description, MaterialTheme.typography.headlineLarge.copy(color = Ink, fontSize = size, lineHeight = size * 1.2f), Modifier.width(width), enabled, prefix = prefix)
}

/** Editable number shown as large text. An underline marks that it can also be typed. */
@Composable
internal fun NumberInput(
    text: String, onTextChange: (String) -> Unit, description: String, style: TextStyle,
    modifier: Modifier = Modifier, enabled: Boolean = true, maxDigits: Int = 5, underline: Boolean = true, prefix: String = "",
    interaction: MutableInteractionSource = remember { MutableInteractionSource() },
) {
    val focused by interaction.collectIsFocusedAsState()
    val focusManager = LocalFocusManager.current
    val lineColor = if (focused) Forest else FieldBorder
    var field by remember { mutableStateOf(TextFieldValue(text, TextRange(text.length))) }
    if (field.text != text) field = TextFieldValue(text, TextRange(text.length))
    // Typing replaces the current number instead of appending to it.
    LaunchedEffect(focused) { if (focused) field = field.copy(selection = TextRange(0, field.text.length)) }
    BasicTextField(
        value = field, enabled = enabled, singleLine = true, interactionSource = interaction, cursorBrush = SolidColor(Forest),
        onValueChange = { next ->
            if (next.text.length <= maxDigits && next.text.all { it in '0'..'9' }) {
                val changed = next.text != field.text
                field = next
                if (changed) onTextChange(next.text)
            }
        },
        textStyle = style.copy(textAlign = TextAlign.Center), visualTransformation = remember(prefix) { if (prefix.isEmpty()) VisualTransformation.None else PrefixTransformation(prefix) },
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
        modifier = modifier.semantics { contentDescription = description }.drawBehind {
            if (underline) drawLine(lineColor, Offset(0f, size.height), Offset(size.width, size.height), 2.dp.toPx())
        },
    )
}

@Composable
internal fun StepButton(increase: Boolean, description: String, onClick: () -> Unit, enabled: Boolean, size: Dp = 60.dp) {
    OutlinedIconButton(
        onClick = onClick, enabled = enabled, shape = RoundedCornerShape(size / 3), border = BorderStroke(2.dp, FieldBorder),
        colors = IconButtonDefaults.outlinedIconButtonColors(containerColor = MaterialTheme.colorScheme.surface, contentColor = Forest, disabledContainerColor = MaterialTheme.colorScheme.surface),
        modifier = Modifier.size(size),
    ) { Icon(if (increase) Icons.Outlined.Add else ImageVector.vectorResource(R.drawable.ic_minus), description, Modifier.size(26.dp)) }
}

/** Large minus / number / plus row used when recording progress. [text] may be empty while typing. */
@Composable
internal fun AmountStepper(text: String, onTextChange: (String) -> Unit, range: IntRange, caption: String, description: String, prefix: String = "", enabled: Boolean = true) {
    val number = text.toIntOrNull()
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StepButton(false, "Kurangi satu", { onTextChange(((number ?: range.first) - 1).coerceIn(range).toString()) }, enabled && number != null && number > range.first)
        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
            BoxWithConstraints(Modifier.heightIn(min = 64.dp), contentAlignment = Alignment.Center) {
                FittedNumberInput(text, onTextChange, description, minOf(maxWidth, 190.dp), 52.dp, enabled, prefix)
            }
            Text(caption, style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
        }
        StepButton(true, "Tambah satu", { onTextChange(((number ?: (range.first - 1)) + 1).coerceIn(range).toString()) }, enabled && (number == null || number < range.last))
    }
}

/** Shortcut amount that stays useful for targets such as 15 pages and 10,000 steps. */
internal fun quickAmount(target: Int): Int = when {
    target < 50 -> 5
    target < 500 -> 50
    target < 5_000 -> 500
    else -> 1_000
}

/** Next or previous value on a wrapping dial; values between steps snap to the neighbouring step. */
internal fun dialStep(value: Int, size: Int, step: Int, forward: Boolean): Int =
    if (forward) (value / step + 1) * step % size
    else if (value % step != 0) value / step * step
    else (value - step + size) % size

@Composable
internal fun TimeSelector(time: LocalTime, onChange: (LocalTime) -> Unit, enabled: Boolean = true) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        TimeDial("Jam", time.hour, 24, 1, enabled) { onChange(time.withHour(it)) }
        Text(".", Modifier.padding(horizontal = 10.dp), style = MaterialTheme.typography.headlineLarge)
        TimeDial("Menit", time.minute, 60, 5, enabled) { onChange(time.withMinute(it)) }
    }
}

private fun twoDigits(value: Int) = value.toString().padStart(2, '0')

@Composable
private fun TimeDial(name: String, value: Int, size: Int, step: Int, enabled: Boolean, onChange: (Int) -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val focused by interaction.collectIsFocusedAsState()
    var typed by remember { mutableStateOf(twoDigits(value)) }
    // While typing, "7" stays "7"; otherwise the tile always shows the saved value with two digits.
    if (!focused || (typed.toIntOrNull() ?: 0) != value) typed = twoDigits(value)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        dialStep(value, size, step, forward = true).let { next -> DialButton(next, "$name berikutnya, ${twoDigits(next)}", enabled) { onChange(next) } }
        Box(Modifier.size(width = 92.dp, height = 68.dp).background(SoftGreen, RoundedCornerShape(20.dp)), contentAlignment = Alignment.Center) {
            NumberInput(
                typed, { text -> if ((text.toIntOrNull() ?: 0) < size) { typed = text; onChange(text.toIntOrNull() ?: 0) } }, name,
                MaterialTheme.typography.headlineLarge.copy(color = OnSoftGreen, fontSize = with(LocalDensity.current) { 34.dp.toSp() }, lineHeight = with(LocalDensity.current) { 44.dp.toSp() }),
                Modifier.width(84.dp), enabled, maxDigits = 2, underline = focused, interaction = interaction,
            )
        }
        dialStep(value, size, step, forward = false).let { previous -> DialButton(previous, "$name sebelumnya, ${twoDigits(previous)}", enabled) { onChange(previous) } }
    }
}

@Composable
private fun DialButton(value: Int, description: String, enabled: Boolean, onClick: () -> Unit) {
    TextButton(onClick = onClick, enabled = enabled, colors = ButtonDefaults.textButtonColors(contentColor = Muted), shape = FieldShape, modifier = Modifier.width(92.dp).heightIn(min = 48.dp).semantics { contentDescription = description }) {
        Text(twoDigits(value), style = MaterialTheme.typography.titleLarge)
    }
}

private val Weekdays = listOf("Sen" to "Senin", "Sel" to "Selasa", "Rab" to "Rabu", "Kam" to "Kamis", "Jum" to "Jumat", "Sab" to "Sabtu", "Min" to "Minggu")

/** Side-by-side choices wrap onto more rows once text is this large. */
@Composable
internal fun largeText() = LocalDensity.current.fontScale > 1.4f

@Composable
internal fun WeekdayPicker(mask: Int, enabled: Boolean, onChange: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Weekdays.withIndex().chunked(if (largeText()) 4 else 7).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                row.forEach { (index, day) ->
                    val bit = 1 shl index
                    val selected = mask and bit != 0
                    Surface(
                        checked = selected, onCheckedChange = { onChange(mask xor bit) }, enabled = enabled,
                        modifier = Modifier.weight(1f).alpha(if (enabled) 1f else .6f).semantics { contentDescription = day.second }, shape = RoundedCornerShape(14.dp),
                        color = if (selected) Forest else MaterialTheme.colorScheme.surface, contentColor = if (selected) OnForest else Muted,
                        border = BorderStroke(2.dp, if (selected) Forest else FieldBorder),
                    ) {
                        Box(Modifier.heightIn(min = 52.dp), contentAlignment = Alignment.Center) { Text(day.first, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false) }
                    }
                }
                if (largeText()) repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
        if (mask == 0) Text("Pilih minimal satu hari.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        else if (mask != 127) TextButton(onClick = { onChange(127) }, enabled = enabled, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("Pilih setiap hari") }
    }
}

@Composable
internal fun CategoryPicker(selected: String, enabled: Boolean, onSelect: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("Olahraga", "Belajar", "Kreativitas", "Personal").chunked(if (largeText()) 1 else 2).forEach { row ->
            Row(Modifier.fillMaxWidth().height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { category ->
                    val style = categoryStyle(category)
                    val isSelected = category == selected
                    Surface(
                        selected = isSelected, onClick = { onSelect(category) }, enabled = enabled, modifier = Modifier.weight(1f).fillMaxHeight(), shape = FieldShape,
                        color = if (isSelected) style.tint else MaterialTheme.colorScheme.surface, contentColor = Ink,
                        border = BorderStroke(2.dp, if (isSelected) style.color else Hairline),
                    ) {
                        Row(Modifier.heightIn(min = 60.dp).padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(painterResource(style.icon), null, Modifier.size(24.dp), tint = style.color)
                            Text(category, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }
    }
}

/** Two or three mutually exclusive views of the same page. */
@Composable
internal fun SegmentedChoice(options: List<String>, selected: Int, onSelect: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().background(Hairline, FieldShape).padding(4.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        options.forEachIndexed { index, option ->
            Surface(
                selected = index == selected, onClick = { onSelect(index) }, modifier = Modifier.weight(1f).semantics { role = Role.Tab }, shape = RoundedCornerShape(14.dp),
                color = if (index == selected) MaterialTheme.colorScheme.surface else Color.Transparent, contentColor = Ink,
            ) { Box(Modifier.heightIn(min = 48.dp).padding(horizontal = 8.dp), contentAlignment = Alignment.Center) { Text(option, style = MaterialTheme.typography.labelLarge, textAlign = TextAlign.Center) } }
        }
    }
}

/** One row of a settings-style card. [value] sits at the end; [detail] explains the row underneath its title. */
@Composable
internal fun SettingRow(icon: Painter, title: String, onClick: () -> Unit, detail: String? = null, value: String? = null, enabled: Boolean = true) {
    Row(
        Modifier.fillMaxWidth().clickable(enabled = enabled, role = Role.Button, onClick = onClick).heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Icon(icon, null, Modifier.size(24.dp), tint = Forest)
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (detail != null) Text(detail, style = MaterialTheme.typography.bodySmall, color = Muted)
        }
        if (value != null) Text(value, Modifier.widthIn(max = 190.dp), style = MaterialTheme.typography.bodyMedium, color = Muted, textAlign = TextAlign.End)
    }
}

/** White rounded card that holds a list of rows. */
@Composable
internal fun RowCard(content: @Composable ColumnScope.() -> Unit) {
    Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(20.dp), border = BorderStroke(1.dp, Hairline)) { Column(Modifier.fillMaxWidth(), content = content) }
}

@Composable
internal fun RowDivider() = HorizontalDivider(Modifier.padding(horizontal = 16.dp), color = Hairline)

/** Back arrow and title for pages that cover the tabs. */
@Composable
internal fun PageHeader(title: String, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        IconButton(onClick = onBack, modifier = Modifier.size(48.dp)) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Kembali") }
        Text(title, Modifier.weight(1f).semantics { heading() }, style = MaterialTheme.typography.headlineSmall)
    }
}
