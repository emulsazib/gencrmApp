package com.gencrm.android.ui.deals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.gencrm.android.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class Deal(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val budget: Double,
    val deadline: String,
    val description: String = "",
    val status: String = "active",
    val clientName: String = "",
    val clientEmail: String = ""
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DealsScreen(
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedDeal by remember { mutableStateOf<Deal?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    
    // Mock deals data
    val deals = remember {
        mutableStateListOf(
            Deal(
                title = "Enterprise Software License",
                budget = 50000.0,
                deadline = "2024-12-31",
                description = "Annual enterprise software license renewal",
                status = "active",
                clientName = "Tech Corp",
                clientEmail = "sales@techcorp.com"
            ),
            Deal(
                title = "Marketing Campaign",
                budget = 15000.0,
                deadline = "2024-11-15",
                description = "Q4 marketing campaign for product launch",
                status = "pending",
                clientName = "Marketing Inc",
                clientEmail = "contact@marketing.com"
            ),
            Deal(
                title = "Consulting Services",
                budget = 25000.0,
                deadline = "2024-10-30",
                description = "Business consulting and strategy planning",
                status = "active",
                clientName = "Consulting LLC",
                clientEmail = "info@consulting.com"
            ),
            Deal(
                title = "Cloud Migration",
                budget = 75000.0,
                deadline = "2025-03-01",
                description = "Full infrastructure cloud migration project",
                status = "inactive",
                clientName = "Cloud Solutions",
                clientEmail = "projects@cloudsol.com"
            )
        )
    }
    
    val filteredDeals = deals.filter {
        it.title.contains(searchQuery, ignoreCase = true) ||
        it.budget.toString().contains(searchQuery)
    }
    
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(BackgroundGradientStart, BackgroundGradientEnd)
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp)
        ) {
            // Header
            Text(
                text = "Deals",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Heading
            )
            Text(
                text = "${filteredDeals.size} deals found",
                style = MaterialTheme.typography.bodyMedium,
                color = Paragraph
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Search Bar
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = Paragraph
                    )
                },
                placeholder = { Text("Search by title or budget...", color = Paragraph) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Deals List
            if (isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else if (filteredDeals.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No deals found",
                            style = MaterialTheme.typography.titleMedium,
                            color = Paragraph
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add your first deal to get started",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredDeals) { deal ->
                        DealCard(
                            deal = deal,
                            onClick = { selectedDeal = deal }
                        )
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
        
        // FAB
        FloatingActionButton(
            onClick = { showAddDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(20.dp),
            containerColor = Primary,
            contentColor = Color.White,
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Deal")
        }
    }
    
    // Add Dialog
    if (showAddDialog) {
        AddDealDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { title, budget, deadline, description, clientName, clientEmail ->
                deals.add(
                    Deal(
                        title = title,
                        budget = budget,
                        deadline = deadline,
                        description = description,
                        clientName = clientName,
                        clientEmail = clientEmail
                    )
                )
                showAddDialog = false
            }
        )
    }
    
    // Deal Detail Dialog
    selectedDeal?.let { deal ->
        DealDetailDialog(
            deal = deal,
            onDismiss = { selectedDeal = null },
            onToggleStatus = {
                val index = deals.indexOf(deal)
                if (index >= 0) {
                    val newStatus = if (deal.status == "active") "inactive" else "active"
                    deals[index] = deal.copy(status = newStatus)
                }
                selectedDeal = null
            },
            onEdit = { title, budget, deadline, description, clientName, clientEmail ->
                val index = deals.indexOf(deal)
                if (index >= 0) {
                    deals[index] = deal.copy(
                        title = title,
                        budget = budget,
                        deadline = deadline,
                        description = description,
                        clientName = clientName,
                        clientEmail = clientEmail
                    )
                }
                selectedDeal = null
            },
            onDelete = {
                deals.remove(deal)
                selectedDeal = null
            }
        )
    }
}

@Composable
fun DealCard(
    deal: Deal,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar (Square)
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(AccentPink, Color(0xFFF472B6))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = deal.title.take(2).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deal.title,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Heading
                )
                
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        Icons.Default.AttachMoney,
                        contentDescription = null,
                        tint = AccentGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "$${String.format("%,.2f", deal.budget)}",
                        color = AccentGreen,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CalendarToday,
                        contentDescription = null,
                        tint = Paragraph,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = deal.deadline,
                        color = Paragraph,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Status Badge
                Surface(
                    color = when (deal.status) {
                        "active" -> SuccessLight
                        "pending" -> WarningLight
                        else -> ErrorLight
                    },
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = deal.status.uppercase(),
                        color = when (deal.status) {
                            "active" -> Success
                            "pending" -> Warning
                            else -> Error
                        },
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            // View Button
            IconButton(
                onClick = onClick,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Primary.copy(alpha = 0.1f))
            ) {
                Icon(
                    Icons.Default.ArrowForward,
                    contentDescription = "View",
                    tint = Primary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun DealDetailDialog(
    deal: Deal,
    onDismiss: () -> Unit,
    onToggleStatus: () -> Unit,
    onEdit: (String, Double, String, String, String, String) -> Unit,
    onDelete: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    var title by remember { mutableStateOf(deal.title) }
    var budget by remember { mutableStateOf(deal.budget.toString()) }
    var deadline by remember { mutableStateOf(deal.deadline) }
    var description by remember { mutableStateOf(deal.description) }
    var clientName by remember { mutableStateOf(deal.clientName) }
    var clientEmail by remember { mutableStateOf(deal.clientEmail) }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEditing) "Edit Deal" else "Deal Details",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Heading
                    )
                    Surface(
                        color = when (deal.status) {
                            "active" -> SuccessLight
                            "pending" -> WarningLight
                            else -> ErrorLight
                        },
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = deal.status.uppercase(),
                            color = when (deal.status) {
                                "active" -> Success
                                "pending" -> Warning
                                else -> Error
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
                if (!isEditing) {
                    // Deal Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(AccentPink, Color(0xFFF472B6))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = deal.title.take(2).uppercase(),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = deal.title,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Heading
                            )
                            Text(
                                text = "$${String.format("%,.2f", deal.budget)}",
                                style = MaterialTheme.typography.titleMedium,
                                color = AccentGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Deadline: ${deal.deadline}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Paragraph
                            )
                        }
                    }
                    
                    if (deal.description.isNotEmpty()) {
                        Text(
                            text = deal.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Paragraph
                        )
                    }
                    
                    if (deal.clientName.isNotEmpty()) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = BackgroundLight),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Client: ${deal.clientName}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = Heading
                                )
                                if (deal.clientEmail.isNotEmpty()) {
                                    Text(
                                        text = deal.clientEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Paragraph
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Edit Form
                    StyledTextField(value = title, onValueChange = { title = it }, label = "Title *")
                    StyledTextField(value = budget, onValueChange = { budget = it }, label = "Budget *")
                    StyledTextField(value = deadline, onValueChange = { deadline = it }, label = "Deadline (YYYY-MM-DD) *")
                    StyledTextField(value = description, onValueChange = { description = it }, label = "Description")
                    StyledTextField(value = clientName, onValueChange = { clientName = it }, label = "Client Name")
                    StyledTextField(value = clientEmail, onValueChange = { clientEmail = it }, label = "Client Email")
                }
                
                // Action Buttons
                if (!isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onToggleStatus,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (deal.status == "active") "Deactivate" else "Activate",
                                color = if (deal.status == "active") Warning else Success
                            )
                        }
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Info),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Edit")
                        }
                        Button(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Error),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Delete")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { isEditing = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancel")
                        }
                        Button(
                            onClick = {
                                val budgetValue = budget.toDoubleOrNull() ?: 0.0
                                if (title.isNotEmpty() && budgetValue > 0 && deadline.isNotEmpty()) {
                                    onEdit(title, budgetValue, deadline, description, clientName, clientEmail)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = title.isNotEmpty() && budget.toDoubleOrNull() != null && deadline.isNotEmpty(),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Save")
                        }
                    }
                }
                
                // Delete Confirmation
                if (showDeleteConfirm) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ErrorLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                "Are you sure you want to delete this deal?",
                                color = Error,
                                fontWeight = FontWeight.Medium
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { showDeleteConfirm = false },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Cancel")
                                }
                                Button(
                                    onClick = onDelete,
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(containerColor = Error),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Delete")
                                }
                            }
                        }
                    }
                }
                
                if (!isEditing && !showDeleteConfirm) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Close")
                    }
                }
            }
        }
    }
}

@Composable
fun AddDealDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Double, String, String, String, String) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var budget by remember { mutableStateOf("") }
    var deadline by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var clientName by remember { mutableStateOf("") }
    var clientEmail by remember { mutableStateOf("") }
    
    Dialog(onDismissRequest = onDismiss) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceWhite)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    "Add Deal",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Heading
                )
                
                StyledTextField(value = title, onValueChange = { title = it }, label = "Deal Title *")
                StyledTextField(value = budget, onValueChange = { budget = it }, label = "Budget *")
                StyledTextField(value = deadline, onValueChange = { deadline = it }, label = "Deadline (YYYY-MM-DD) *")
                StyledTextField(value = description, onValueChange = { description = it }, label = "Description")
                StyledTextField(value = clientName, onValueChange = { clientName = it }, label = "Client Name")
                StyledTextField(value = clientEmail, onValueChange = { clientEmail = it }, label = "Client Email")
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cancel")
                    }
                    Button(
                        onClick = {
                            val budgetValue = budget.toDoubleOrNull() ?: 0.0
                            if (title.isNotEmpty() && budgetValue > 0 && deadline.isNotEmpty()) {
                                onConfirm(title, budgetValue, deadline, description, clientName, clientEmail)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = title.isNotEmpty() && budget.toDoubleOrNull() != null && deadline.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add Deal")
                    }
                }
            }
        }
    }
}

@Composable
private fun StyledTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label) },
        modifier = modifier.fillMaxWidth(),
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Primary,
            unfocusedBorderColor = BackgroundLight,
            focusedContainerColor = BackgroundLight.copy(alpha = 0.5f),
            unfocusedContainerColor = BackgroundLight.copy(alpha = 0.5f)
        )
    )
}

