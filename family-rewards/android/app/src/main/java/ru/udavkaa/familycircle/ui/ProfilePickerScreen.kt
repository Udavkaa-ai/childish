package ru.udavkaa.familycircle.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ru.udavkaa.familycircle.data.FamilyState
import ru.udavkaa.familycircle.data.Member
import ru.udavkaa.familycircle.data.Role

@Composable
fun ProfilePickerScreen(
    state: FamilyState,
    initialMemberId: String,
    onConfirm: (Member) -> Unit
) {
    var selectedId by remember(initialMemberId) { mutableStateOf(initialMemberId) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 34.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Кто я?", fontSize = 34.sp, fontWeight = FontWeight.Black, color = WarmText)
        Text(
            "Выберите профиль: задания, уровень и награды будут показаны именно для вас.",
            fontSize = 14.sp,
            color = Color(0xFF806E63)
        )
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(11.dp)
        ) {
            items(state.members) { member ->
                val selected = member.id == selectedId
                Card(
                    onClick = { selectedId = member.id },
                    shape = CardDefaults.outlinedShape,
                    border = if (selected) BorderStroke(2.dp, Coral) else BorderStroke(1.dp, Color(0xFFE5D8CC)),
                    colors = CardDefaults.cardColors(containerColor = if (selected) SoftCoral else Color.White)
                ) {
                    Row(
                        modifier = Modifier.padding(13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        MemberAvatar(member.id, modifier = Modifier.size(76.dp))
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(member.name, fontSize = 19.sp, fontWeight = FontWeight.Black, color = WarmText)
                            Text(
                                if (member.role == Role.PARENT) "Родитель · взрослые задания" else "${member.age} лет · детские задания",
                                fontSize = 12.sp,
                                color = if (selected) Coral else Color(0xFF88766B)
                            )
                        }
                    }
                }
            }
        }
        Button(
            onClick = { onConfirm(state.members.first { it.id == selectedId }) },
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 14.dp)
        ) {
            Text("Продолжить как ${state.members.first { it.id == selectedId }.name}", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
