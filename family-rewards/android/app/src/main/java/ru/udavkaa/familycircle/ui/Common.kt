package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.udavkaa.familycircle.R

@Composable
fun MemberAvatar(memberId: String, modifier: Modifier = Modifier) {
    val resource = when (memberId) {
        "boom" -> R.drawable.boom
        "mima" -> R.drawable.mima
        "vivi" -> R.drawable.vivi
        else -> R.drawable.pippa
    }
    Image(
        painter = painterResource(resource),
        contentDescription = memberId,
        modifier = modifier
    )
}

@Composable
fun BalancePill(balance: Int) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(Color(0xFFFFF0B9))
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Text("✦ $balance", fontWeight = FontWeight.Bold, color = Color(0xFF795912), fontSize = 13.sp)
    }
}

@Composable
fun ScreenHeading(title: String, subtitle: String, balance: Int) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        androidx.compose.foundation.layout.Column(modifier = Modifier.weight(1f)) {
            Text(subtitle, fontSize = 12.sp, color = Color(0xFF8A796E))
            Text(title, fontSize = 25.sp, fontWeight = FontWeight.Black, color = WarmText)
        }
        BalancePill(balance)
    }
}

@Composable
fun AppCard(modifier: Modifier = Modifier, container: Color = Color.White, content: @Composable () -> Unit) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = container),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        content()
    }
}

@Composable
fun SectionTitle(title: String, trailing: String? = null) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(title, modifier = Modifier.weight(1f), fontSize = 16.sp, fontWeight = FontWeight.Bold, color = WarmText)
        trailing?.let { Text(it, fontSize = 11.sp, color = Coral, fontWeight = FontWeight.Bold) }
    }
}

@Composable
fun WarmProgress(progress: Float, color: Color = Coral, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.55f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth(progress.coerceIn(0f, 1f))
                .height(10.dp)
                .clip(RoundedCornerShape(50))
                .background(color)
        )
    }
}
