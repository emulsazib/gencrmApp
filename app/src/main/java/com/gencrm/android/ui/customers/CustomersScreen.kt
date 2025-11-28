package com.gencrm.android.ui.customers

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gencrm.android.data.model.Customer
import com.gencrm.android.ui.theme.*
import com.gencrm.android.ui.viewmodel.CustomerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClientsScreen(
    modifier: Modifier = Modifier,
    viewModel: CustomerViewModel = viewModel(),
    onNavigateToInbox: ((String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedClient by remember { mutableStateOf<Customer?>(null) }
    
    val filteredCustomers = viewModel.filteredCustomers
    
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
                text = "Clients",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Heading
            )
            Text(
                text = "${filteredCustomers.size} clients found",
                style = MaterialTheme.typography.bodyMedium,
                color = Paragraph
            )
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Search Bar
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = { viewModel.updateSearchQuery(it) },
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = {
                    Icon(
                        Icons.Default.Search,
                        contentDescription = null,
                        tint = Paragraph
                    )
                },
                placeholder = { Text("Search by name, email, phone...", color = Paragraph) },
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
            
            // Client List
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else if (filteredCustomers.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No clients found",
                            style = MaterialTheme.typography.titleMedium,
                            color = Paragraph
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add your first client to get started",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredCustomers) { customer ->
                        ClientCard(
                            customer = customer,
                            onClick = { selectedClient = customer },
                            onInbox = { onNavigateToInbox?.invoke(customer._id ?: "") },
                            onCall = { customer.phone?.let { openZohoCall(context, it) } }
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
            Icon(Icons.Default.Add, contentDescription = "Add Client")
        }
    }
    
    // Add Dialog
    if (showAddDialog) {
        AddClientDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { fname, lname, email, phone, location ->
                viewModel.createCustomer(fname, lname, email, phone, location, "", "", "", "active")
                showAddDialog = false
            }
        )
    }
    
    // Client Detail Dialog
    selectedClient?.let { customer ->
        ClientDetailDialog(
            customer = customer,
            onDismiss = { selectedClient = null },
            onToggleStatus = {
                viewModel.toggleStatus(customer)
                selectedClient = null
            },
            onEdit = { fname, lname, email, phone, location ->
                customer._id?.let { id ->
                    viewModel.updateCustomer(id, fname, lname, email, phone, location, "", "", "", customer.status ?: "active")
                }
                selectedClient = null
            },
            onDelete = {
                customer._id?.let { viewModel.deleteCustomer(it) }
                selectedClient = null
            }
        )
    }
}

private fun openZohoCall(context: Context, number: String) {
    val encodedNumber = Uri.encode(number)
    val uri = Uri.parse("https://www.zoho.com/phonebridge/call?number=$encodedNumber")
    val intent = Intent(Intent.ACTION_VIEW, uri)
    context.startActivity(intent)
}

@Composable
fun ClientCard(
    customer: Customer,
    onClick: () -> Unit,
    onInbox: () -> Unit,
    onCall: () -> Unit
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
            // Avatar
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(Primary, PrimaryLight)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = customer.initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = customer.fullName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Heading
                )
                Text(
                    text = customer.email ?: "No email",
                    color = Paragraph,
                    style = MaterialTheme.typography.bodyMedium
                )
                if (!customer.phone.isNullOrEmpty()) {
                    Text(
                        text = customer.phone ?: "",
                        color = Paragraph,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Status Badge
                Surface(
                    color = if (customer.status.equals("active", true)) SuccessLight else WarningLight,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = customer.status?.uppercase() ?: "UNKNOWN",
                        color = if (customer.status.equals("active", true)) Success else Warning,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
            
            // Action Icons
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onInbox,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(InfoLight)
                ) {
                    Icon(
                        Icons.Default.Inbox,
                        contentDescription = "Inbox",
                        tint = Info,
                        modifier = Modifier.size(20.dp)
                    )
                }
                
                if (!customer.phone.isNullOrBlank()) {
                    IconButton(
                        onClick = onCall,
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Primary.copy(alpha = 0.1f))
                    ) {
                        Icon(
                            Icons.Default.Call,
                            contentDescription = "Call",
                            tint = Primary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ClientDetailDialog(
    customer: Customer,
    onDismiss: () -> Unit,
    onToggleStatus: () -> Unit,
    onEdit: (String, String, String, String, String) -> Unit,
    onDelete: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    val locationParts = (customer.location ?: "").split(",").map { it.trim() }
    var fname by remember { mutableStateOf(customer.fname ?: "") }
    var lname by remember { mutableStateOf(customer.lname ?: "") }
    var email by remember { mutableStateOf(customer.email ?: "") }
    var phone by remember { mutableStateOf(customer.phone ?: "") }
    var location by remember { mutableStateOf(customer.location ?: "") }
    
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
                        text = if (isEditing) "Edit Client" else "Client Details",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Heading
                    )
                    Surface(
                        color = if (customer.status.equals("active", true)) SuccessLight else WarningLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = customer.status?.uppercase() ?: "UNKNOWN",
                            color = if (customer.status.equals("active", true)) Success else Warning,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
                // Avatar and Name
                if (!isEditing) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(Primary, PrimaryLight)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = customer.initials,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = customer.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Heading
                            )
                            Text(
                                text = customer.email ?: "No email",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Paragraph
                            )
                            if (!customer.phone.isNullOrEmpty()) {
                                Text(
                                    text = customer.phone ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Paragraph
                                )
                            }
                            if (!customer.location.isNullOrEmpty()) {
                                Text(
                                    text = customer.location ?: "",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                } else {
                    // Edit Form
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StyledTextField(
                            value = fname,
                            onValueChange = { fname = it },
                            label = "First Name *",
                            modifier = Modifier.weight(1f)
                        )
                        StyledTextField(
                            value = lname,
                            onValueChange = { lname = it },
                            label = "Last Name *",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    
                    StyledTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = "Email *"
                    )
                    
                    StyledTextField(
                        value = phone,
                        onValueChange = { phone = it },
                        label = "Phone"
                    )
                    
                    StyledTextField(
                        value = location,
                        onValueChange = { location = it },
                        label = "Location"
                    )
                }
                
                // Action Buttons
                if (!isEditing) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        // Toggle Status
                        OutlinedButton(
                            onClick = onToggleStatus,
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                if (customer.status.equals("active", true)) "Deactivate" else "Activate",
                                color = if (customer.status.equals("active", true)) Warning else Success
                            )
                        }
                        
                        // Edit
                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(containerColor = Info),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Edit")
                        }
                        
                        // Delete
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
                                if (fname.isNotEmpty() && lname.isNotEmpty() && email.isNotEmpty()) {
                                    onEdit(fname, lname, email, phone, location)
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = fname.isNotEmpty() && lname.isNotEmpty() && email.isNotEmpty(),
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
                                "Are you sure you want to delete this client?",
                                color = Error,
                                fontWeight = FontWeight.Medium
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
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
                
                // Close Button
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddClientDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    var fname by remember { mutableStateOf("") }
    var lname by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    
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
                    "Add Client",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Heading
                )
                
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StyledTextField(
                        value = fname,
                        onValueChange = { fname = it },
                        label = "First Name *",
                        modifier = Modifier.weight(1f)
                    )
                    StyledTextField(
                        value = lname,
                        onValueChange = { lname = it },
                        label = "Last Name *",
                        modifier = Modifier.weight(1f)
                    )
                }
                
                StyledTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = "Email *"
                )
                
                StyledTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = "Phone"
                )
                
                StyledTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = "Location"
                )
                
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
                            if (fname.isNotEmpty() && lname.isNotEmpty() && email.isNotEmpty()) {
                                onConfirm(fname, lname, email, phone, location)
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = fname.isNotEmpty() && lname.isNotEmpty() && email.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add Client")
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
