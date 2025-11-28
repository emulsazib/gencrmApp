package com.gencrm.android.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ConfirmationNumber
import androidx.compose.material.icons.filled.People
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gencrm.android.ui.theme.*
import com.gencrm.android.ui.viewmodel.DashboardUiState
import com.gencrm.android.ui.viewmodel.DashboardViewModel

data class StatItem(
    val title: String,
    val value: Int,
    val subtitle: String,
    val icon: ImageVector,
    val color: Color,
    val lightColor: Color
)

@Composable
fun HomeScreen(
    viewModel: DashboardViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundGradientStart, BackgroundGradientEnd)
                )
            )
    ) {
        if (uiState.isLoading) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Primary)
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Title
                Text(
                    text = "Dashboard Overview",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = Heading
                )
                Text(
                    text = "Monitor your CRM statistics at a glance",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Paragraph
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Stats Grid
                val stats = createStatItems(uiState)
                
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(stats) { stat ->
                        StatCard(stat)
                    }
                }
            }
        }
    }
}

private fun createStatItems(uiState: DashboardUiState): List<StatItem> {
    return listOf(
        StatItem(
            title = "Clients",
            value = uiState.clientsCount,
            subtitle = "Total customers in database",
            icon = Icons.Default.People,
            color = Primary,
            lightColor = PrimaryLight
        ),
        StatItem(
            title = "Accounts",
            value = uiState.accountsCount,
            subtitle = "Total accounts in database",
            icon = Icons.Default.Business,
            color = AccentGreen,
            lightColor = Color(0xFF34D399)
        ),
        StatItem(
            title = "Tickets Raised",
            value = uiState.ticketRaisedCount,
            subtitle = "From Trudesk stored in DB",
            icon = Icons.Default.ConfirmationNumber,
            color = AccentOrange,
            lightColor = Color(0xFFFBBF24)
        ),
        StatItem(
            title = "Issues Solved",
            value = uiState.issueSolvedCount,
            subtitle = "Resolved issues from DB",
            icon = Icons.Default.CheckCircle,
            color = AccentPurple,
            lightColor = Color(0xFFA78BFA)
        ),
        StatItem(
            title = "Deals Pending",
            value = uiState.dealPendingCount,
            subtitle = "Pending deals in database",
            icon = Icons.Default.AttachMoney,
            color = AccentPink,
            lightColor = Color(0xFFF472B6)
        ),
        StatItem(
            title = "Tasks",
            value = uiState.taskCount,
            subtitle = "Total tasks in database",
            icon = Icons.Default.Assignment,
            color = AccentCyan,
            lightColor = Color(0xFF22D3EE)
        )
    )
}

@Composable
private fun StatCard(stat: StatItem) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = Paragraph
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = stat.value.toString(),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Heading
                    )
                }
                
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            brush = Brush.linearGradient(
                                colors = listOf(stat.color, stat.lightColor)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        stat.icon,
                        contentDescription = stat.title,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            
            Text(
                text = stat.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )
        }
    }
}
