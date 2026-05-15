package com.example.manekelsa.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.manekelsa.data.model.AvailabilityStatus
import com.example.manekelsa.ui.theme.SuccessGreen

@Composable
fun StatusBadge(status: AvailabilityStatus) {
    val (color, text) = when (status) {
        AvailabilityStatus.AVAILABLE -> SuccessGreen to "AVAILABLE"
        AvailabilityStatus.BUSY -> Color.Yellow to "BUSY"
        AvailabilityStatus.OFFLINE -> Color.Gray to "OFFLINE"
    }
    
    Text(
        text = text,
        color = color,
        modifier = Modifier
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold
    )
}
