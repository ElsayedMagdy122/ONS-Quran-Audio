package dev.sayed.uns.designsystem.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection as ComposeLayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.sayed.uns.designsystem.theme.Theme
import dev.sayed.uns.designsystem.theme.UNSTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.tooling.preview.Preview
import uns.designsystem.generated.resources.Res
import uns.designsystem.generated.resources.ic_loading_circle
import uns.designsystem.generated.resources.ic_search_selected

@Composable
fun InputField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    error: String = "",
    isErrorMessageShown: Boolean = true,
    isSingleLine: Boolean = true,
    isPasswordField: Boolean = false,
    readOnly: Boolean = false,
    maxCharacters: Int? = 100,
    leadingIcon: DrawableResource? = null,
    trailingIcon: DrawableResource? = null,
    mirrorIconInRtl: Boolean = false,
    onTrailingIconClick: () -> Unit = {},
    onFocusChanged: (Boolean) -> Unit = {},
    isFocusEnabled: Boolean = true,
    onClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    var hasFocus by rememberSaveable { mutableStateOf(false) }
    var textFieldValue by rememberSaveable(stateSaver = TextFieldValue.Saver) {
        mutableStateOf(TextFieldValue(text = value, selection = TextRange(value.length)))
    }

    LaunchedEffect(value) {
        if (value != textFieldValue.text) {
            textFieldValue = textFieldValue.copy(text = value, selection = TextRange(value.length))
        }
    }
    val isRtl = LocalLayoutDirection.current == ComposeLayoutDirection.Rtl

    val inputFieldHeight = 48.dp

    val hasFocusGradientColors = listOf(
        Theme.color.brand.onPrimary,
        Theme.color.brand.primary
    )
    val hasFocusGradient = Brush.horizontalGradient(
        if (isRtl) {
            hasFocusGradientColors.reversed()
        } else {
            hasFocusGradientColors
        }
    )
    val textColor = if (error.isNotBlank()) {
        Theme.color.system.errorContainer
    } else {
        Theme.color.surfaces.onSurfaceContainer
    }
    val noErrorBorder = if (hasFocus) {
        hasFocusGradient
    } else {
        SolidColor(Color.Transparent)
    }

    val errorGradientColors = listOf(
        Theme.color.system.onError,
        Theme.color.system.errorContainer
    )
    val errorBorder = Brush.horizontalGradient(
        if (isRtl) {
            errorGradientColors.reversed()
        } else {
            errorGradientColors
        }
    )

    val borderColor = if (error.isBlank()) {
        noErrorBorder
    } else {
        errorBorder
    }

    // Configure text selection handle colors to match the design system
    val customTextSelectionColors = TextSelectionColors(
        handleColor = Theme.color.brand.primary,
        backgroundColor = Theme.color.brand.primary.copy(alpha = 0.4f)
    )

    Column(
        modifier = modifier
    ) {
        CompositionLocalProvider(LocalTextSelectionColors provides customTextSelectionColors) {
            BasicTextField(
                value = textFieldValue,
                readOnly = readOnly,
                onValueChange = { newValue ->
                    val filteredValue =
                        if (maxCharacters != null && newValue.text.length > maxCharacters) {
                            val truncatedText = newValue.text.take(maxCharacters)
                            newValue.copy(
                                text = truncatedText,
                                selection = TextRange(truncatedText.length.coerceAtMost(newValue.selection.start))
                            )
                        } else {
                            newValue
                        }

                    textFieldValue = filteredValue
                    onValueChange(filteredValue.text.trimStart())
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(inputFieldHeight)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Theme.color.surfaces.surfaceContainer)
                    .then(
                        other = if (isFocusEnabled) Modifier.onFocusChanged { focusState ->
                            onFocusChanged(focusState.isFocused)
                            hasFocus = focusState.isFocused
                        }
                        else Modifier
                    )
                    .then(
                        if (hasFocus || error.isNotBlank()) {
                            Modifier.border(
                                width = 1.dp,
                                brush = borderColor,
                                shape = RoundedCornerShape(8.dp)
                            )
                        } else {
                            Modifier
                        }
                    )
                    .padding(horizontal = 12.dp),
                singleLine = isSingleLine,
                maxLines = 1,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                textStyle = Theme.textStyle.label.smallRegular14.copy(
                    color = Theme.color.surfaces.onSurface,
                    lineHeight = 20.sp
                ),
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .then(
                                if (onClick != null) Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onClick
                                )
                                else Modifier
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextFieldIcon(
                            leadingIcon,
                            hasFocus,
                            error = error.isNotBlank(),
                            mirrorInRtl = mirrorIconInRtl,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            innerTextField()

                            if (textFieldValue.text.isEmpty()) {
                                Text(
                                    text = placeholder,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = Theme.textStyle.label.smallRegular14.copy(
                                        color = textColor,
                                        lineHeight = 20.sp
                                    )
                                )
                            }
                        }
                        TextFieldIcon(
                            trailingIcon,
                            hasFocus,
                            modifier = Modifier.padding(start = 8.dp),
                            error = error.isNotBlank(),
                            onClick = onTrailingIconClick,
                        )
                    }
                },
                cursorBrush = SolidColor(
                    Theme.color.surfaces.onSurface
                ),
                visualTransformation = if (isPasswordField) PasswordVisualTransformation() else VisualTransformation.None,
            )
        }

        AnimatedVisibility(
            error.isNotBlank() && isErrorMessageShown,
            modifier = Modifier.padding(top = 12.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    painter = painterResource(Res.drawable.ic_loading_circle),
                    contentDescription = null,
                    tint = Theme.color.system.errorContainer,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = error,
                    style = Theme.textStyle.label.smallRegular12,
                    color = Theme.color.system.errorContainer,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun TextFieldIcon(
    icon: DrawableResource?,
    isFocused: Boolean,
    modifier: Modifier = Modifier,
    error: Boolean = false,
    mirrorInRtl: Boolean = false,
    onClick: (() -> Unit)? = null
) {
    val isRtl = LocalLayoutDirection.current == ComposeLayoutDirection.Rtl
    val scaleX = if (mirrorInRtl && isRtl) -1f else 1f
    val tintColor = if (error) {
        Theme.color.system.errorContainer
    } else {
        if (isFocused) Theme.color.surfaces.onSurface else Theme.color.surfaces.onSurfaceContainer
    }

    if (icon != null) {
        AnimatedContent(
            targetState = icon,
            transitionSpec = {
                scaleIn(animationSpec = tween(300)).togetherWith(scaleOut(animationSpec = tween(300)))
            }
        ) { targetIcon ->
            Icon(
                painter = painterResource(targetIcon),
                contentDescription = null,
                tint = tintColor,
                modifier = modifier
                    .size(20.dp)
                    .graphicsLayer(scaleX = scaleX)
                    .then(
                        if (onClick != null) {
                            Modifier.clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onClick
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        }
    }
}

@Preview
@Composable
private fun PreviewInputFieldNormal() {
    UNSTheme {
        InputField(
            value = "",
            onValueChange = {},
            placeholder = "ابحث عن السورة أو القارئ...",
            leadingIcon = Res.drawable.ic_search_selected,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview
@Composable
private fun PreviewInputFieldWithValue() {
    UNSTheme {
        InputField(
            value = "سورة البقرة",
            onValueChange = {},
            placeholder = "ابحث هنا...",
            leadingIcon = Res.drawable.ic_search_selected,
            trailingIcon = Res.drawable.ic_loading_circle,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview
@Composable
private fun PreviewInputFieldErrorState() {
    UNSTheme {
        InputField(
            value = "نص خاطئ",
            onValueChange = {},
            placeholder = "ابحث هنا...",
            leadingIcon = Res.drawable.ic_search_selected,
            error = "عذراً، حدث خطأ في إدخال البيانات",
            modifier = Modifier.padding(16.dp)
        )
    }
}
