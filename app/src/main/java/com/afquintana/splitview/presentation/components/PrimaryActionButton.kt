package com.afquintana.splitview.presentation.components

import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.afquintana.splitview.presentation.theme.SplitViewBlue

@Composable
fun PrimaryActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(45.dp),
        colors = ButtonDefaults.buttonColors(containerColor = SplitViewBlue),
        shape = MaterialTheme.shapes.medium,
    ) {
        Text(text = text)
    }
}
