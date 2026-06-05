package com.sistemkp.app.designsystem.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.VisualTransformation
import com.sistemkp.app.designsystem.spacing

/**
 * Styled outlined text field for the KP app.
 *
 * Wraps Material 3 [OutlinedTextField] with consistent error display:
 * when [isError] is `true` and [errorMessage] is non-null, the message is
 * shown below the field in [MaterialTheme.colorScheme.error] color.
 *
 * @param value               Current text value.
 * @param onValueChange       Callback invoked on every text change.
 * @param label               Floating label text.
 * @param modifier            Optional [Modifier] applied to the outer [Column].
 * @param isError             Whether the field is in an error state.
 * @param errorMessage        Error text shown below the field when [isError] is true.
 * @param keyboardOptions     Keyboard type, IME action, etc.
 * @param visualTransformation Transformation applied to the displayed text
 *                            (e.g. [PasswordVisualTransformation]).
 * @param trailingIcon        Optional trailing icon composable (e.g. visibility toggle).
 * @param enabled             Whether the field accepts input.
 *
 * Requirements: 27.3
 */
@Composable
fun KpTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false,
    errorMessage: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    trailingIcon: (@Composable () -> Unit)? = null,
    enabled: Boolean = true,
) {
    val spacing = MaterialTheme.spacing

    Column(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(text = label) },
            modifier = Modifier.fillMaxWidth(),
            isError = isError,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            trailingIcon = trailingIcon,
            enabled = enabled,
            singleLine = true,
        )

        if (isError && errorMessage != null) {
            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(
                    start = spacing.l,
                    top = spacing.xs,
                ),
            )
        }
    }
}
