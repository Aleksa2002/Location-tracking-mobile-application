package com.example.findteacher.components

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.findteacher.R

@Composable
fun InputField(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType = KeyboardType.Text,
    @StringRes label: Int,
    leadingIcon: ImageVector = Icons.Filled.PlayArrow,
    painter: Painter? = null,
    isPassword: Boolean = false,
    singleLine: Boolean = true,
) {
    var isVisible by remember { mutableStateOf(true) }

    val icon = if (isVisible)
        painterResource(id = R.drawable.visibility_on)
    else
        painterResource(id = R.drawable.visibility_off)

    OutlinedTextField(
        modifier = modifier,
        value = value,
        onValueChange = { onValueChange(it) },
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = ImeAction.Next
        ),
        singleLine = singleLine,
        label = {
            Text(text = stringResource(id = label))
        },
        leadingIcon = {
            if (painter != null)
                Icon(painter = painter, contentDescription = "")
            else
                Icon(imageVector = leadingIcon, contentDescription = "")
        },
        trailingIcon = {
            if (isPassword) {
                IconButton(onClick = {isVisible = !isVisible}) {
                    Icon(painter = icon, "")
                }
            }
        },
        visualTransformation = if (isVisible)
            VisualTransformation.None
        else
            PasswordVisualTransformation()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DropdownMenu(
    modifier: Modifier = Modifier,
    optionsList: List<String>,
    value: String,
    onValueChange: (String) -> Unit,
    @StringRes label: Int,
    leadingIcon: ImageVector = Icons.Filled.PlayArrow
) {
    val isExpanded = remember {
        mutableStateOf(false)
    }
    ExposedDropdownMenuBox(
        expanded = isExpanded.value,
        onExpandedChange = { isExpanded.value = !isExpanded.value }
    ) {
        OutlinedTextField(
            modifier = Modifier.menuAnchor(MenuAnchorType.PrimaryEditable),
            value = value,
            onValueChange = {},
            label = { Text(text = stringResource(id = label)) },
            readOnly = true,
            leadingIcon = { Icon(imageVector = leadingIcon, contentDescription = "") },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = isExpanded.value)}
        )
        ExposedDropdownMenu(
            expanded = isExpanded.value,
            onDismissRequest = { isExpanded.value = false }
        ) {
            optionsList.forEachIndexed {index, text ->
                DropdownMenuItem(
                    text = { Text(text = text) },
                    onClick = {
                        onValueChange(optionsList[index])
                        isExpanded.value = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Composable
fun PlusMinusNumberInput(
    modifier: Modifier = Modifier,
    @StringRes label: Int,
    value: Int,
    minValue: Int = 18,
    maxValue: Int = 100,
    onIncrement: () -> Unit,
    onDecrement: () -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${stringResource(id = label)}: ",
            style = MaterialTheme.typography.bodyLarge
        )
        Icon(
            modifier = Modifier.clickable {
                if (value > minValue)
                    onDecrement()
            },
            painter = painterResource(id = R.drawable.remove_circle),
            contentDescription = "",
            tint = MaterialTheme.colorScheme.surfaceTint
        )

        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium
        )
        Icon(
            modifier = Modifier.clickable {
                if (value < maxValue)
                    onIncrement()
            },
            painter = painterResource(id = R.drawable.add_circle),
            contentDescription = "",
            tint = MaterialTheme.colorScheme.surfaceTint

        )

    }
}

@Composable
fun LabelWithText(
    modifier: Modifier = Modifier,
    @StringRes label: Int,
    text: String
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.padding_small)),
        verticalAlignment =
            if(label != R.string.description)
                Alignment.CenterVertically
            else
                Alignment.Top

    ) {
        Text(
            text = "${stringResource(id = label)}:",
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
