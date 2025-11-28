package com.gencrm.android.ui.accounts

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
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ToggleOff
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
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
import com.gencrm.android.data.model.Employee
import com.gencrm.android.ui.theme.*
import com.gencrm.android.ui.viewmodel.EmployeeViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AccountsScreen(
    modifier: Modifier = Modifier,
    viewModel: EmployeeViewModel = viewModel(),
    onNavigateToInbox: ((String) -> Unit)? = null
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAccount by remember { mutableStateOf<Employee?>(null) }
    var showFilterDropdown by remember { mutableStateOf(false) }
    
    val filteredEmployees = viewModel.filteredEmployees
    val departments = listOf("All", "Sales", "Marketing", "Support", "IT", "HR")
    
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
                text = "Accounts",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Heading
            )
            Text(
                text = "${filteredEmployees.size} accounts found",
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
                placeholder = { Text("Search by name, email, department...", color = Paragraph) },
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite,
                    focusedBorderColor = Primary,
                    unfocusedBorderColor = Color.Transparent
                ),
                singleLine = true
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Department Filter
            ExposedDropdownMenuBox(
                expanded = showFilterDropdown,
                onExpandedChange = { showFilterDropdown = !showFilterDropdown }
            ) {
                OutlinedTextField(
                    value = uiState.selectedDepartment,
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    leadingIcon = {
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = Paragraph)
                    },
                    label = { Text("Department") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = showFilterDropdown) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = SurfaceWhite,
                        unfocusedContainerColor = SurfaceWhite,
                        focusedBorderColor = Primary,
                        unfocusedBorderColor = Color.Transparent
                    ),
                    shape = RoundedCornerShape(16.dp)
                )
                ExposedDropdownMenu(
                    expanded = showFilterDropdown,
                    onDismissRequest = { showFilterDropdown = false }
                ) {
                    departments.forEach { dept ->
                        DropdownMenuItem(
                            text = { Text(dept) },
                            onClick = {
                                viewModel.updateDepartmentFilter(dept)
                                showFilterDropdown = false
                            }
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            // Account List
            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Primary)
                }
            } else if (filteredEmployees.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "No accounts found",
                            style = MaterialTheme.typography.titleMedium,
                            color = Paragraph
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Add your first account to get started",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                    }
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredEmployees) { employee ->
                        AccountCard(
                            employee = employee,
                            onClick = { selectedAccount = employee },
                            onInbox = { onNavigateToInbox?.invoke(employee._id ?: "") },
                            onCall = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:${employee.phone}")
                                }
                                context.startActivity(intent)
                            }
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
            Icon(Icons.Default.Add, contentDescription = "Add Account")
        }
    }
    
    // Add Dialog
    if (showAddDialog) {
        AddAccountDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { accountName, department, email, phone, location, website, industry ->
                viewModel.createEmployee(accountName, department, email, phone, location, website, industry)
                showAddDialog = false
            }
        )
    }
    
    // Account Detail Dialog
    selectedAccount?.let { employee ->
        AccountDetailDialog(
            employee = employee,
            onDismiss = { selectedAccount = null },
            onToggleStatus = {
                val newStatus = if (employee.status == "active") "inactive" else "active"
                viewModel.updateEmployee(
                    id = employee._id ?: return@AccountDetailDialog,
                    accountName = null,
                    department = null,
                    email = null,
                    phone = null,
                    location = null,
                    website = null,
                    industry = null,
                    status = newStatus
                )
                selectedAccount = null
            },
            onEdit = { accountName, department, email, phone, location, website, industry ->
                employee._id?.let { id ->
                    viewModel.updateEmployee(
                        id = id,
                        accountName = accountName,
                        department = department,
                        email = email,
                        phone = phone,
                        location = location,
                        website = website,
                        industry = industry,
                        status = null
                    )
                }
                selectedAccount = null
            },
            onDelete = {
                employee._id?.let { viewModel.deleteEmployee(it) }
                selectedAccount = null
            }
        )
    }
}

@Composable
fun AccountCard(
    employee: Employee,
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
                            colors = listOf(AccentGreen, Color(0xFF34D399))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = employee.initials,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            // Info
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = employee.accountName,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                    color = Heading
                )
                
                if (!employee.department.isNullOrEmpty()) {
                    Surface(
                        color = InfoLight,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Text(
                            text = employee.department ?: "",
                            color = Info,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                
                Text(
                    text = employee.email,
                    color = Paragraph,
                    style = MaterialTheme.typography.bodyMedium
                )
                
                Spacer(modifier = Modifier.height(8.dp))
                
                // Status Badge
                Surface(
                    color = if (employee.status == "active") SuccessLight else ErrorLight,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = employee.status?.uppercase() ?: "UNKNOWN",
                        color = if (employee.status == "active") Success else Error,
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
                
                if (!employee.phone.isNullOrEmpty()) {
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
fun AccountDetailDialog(
    employee: Employee,
    onDismiss: () -> Unit,
    onToggleStatus: () -> Unit,
    onEdit: (String, String?, String, String?, String?, String?, String?) -> Unit,
    onDelete: () -> Unit
) {
    var isEditing by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    
    var accountName by remember { mutableStateOf(employee.accountName) }
    var department by remember { mutableStateOf(employee.department ?: "") }
    var email by remember { mutableStateOf(employee.email) }
    var phone by remember { mutableStateOf(employee.phone ?: "") }
    var location by remember { mutableStateOf(employee.location ?: "") }
    var website by remember { mutableStateOf(employee.website ?: "") }
    var industry by remember { mutableStateOf(employee.industry ?: "") }
    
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
                        text = if (isEditing) "Edit Account" else "Account Details",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Heading
                    )
                    Surface(
                        color = if (employee.status == "active") SuccessLight else ErrorLight,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = employee.status?.uppercase() ?: "UNKNOWN",
                            color = if (employee.status == "active") Success else Error,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                
                if (!isEditing) {
                    // Account Info
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(
                                    brush = Brush.linearGradient(
                                        colors = listOf(AccentGreen, Color(0xFF34D399))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = employee.initials,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = employee.accountName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Heading
                            )
                            if (!employee.department.isNullOrEmpty()) {
                                Surface(
                                    color = InfoLight,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = employee.department ?: "",
                                        color = Info,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Text(
                                text = employee.email,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Paragraph
                            )
                        }
                    }
                    
                    // Additional Info
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BackgroundLight),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            if (!employee.phone.isNullOrEmpty()) {
                                Text(
                                    text = "Phone: ${employee.phone}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Heading
                                )
                            }
                            if (!employee.location.isNullOrEmpty()) {
                                Text(
                                    text = "Location: ${employee.location}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Paragraph
                                )
                            }
                            if (!employee.website.isNullOrEmpty()) {
                                Text(
                                    text = "Website: ${employee.website}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Primary
                                )
                            }
                            if (!employee.industry.isNullOrEmpty()) {
                                Text(
                                    text = "Industry: ${employee.industry}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Paragraph
                                )
                            }
                        }
                    }
                } else {
                    // Edit Form
                    StyledTextField(value = accountName, onValueChange = { accountName = it }, label = "Account Name *")
                    StyledTextField(value = department, onValueChange = { department = it }, label = "Department")
                    StyledTextField(value = email, onValueChange = { email = it }, label = "Email *")
                    StyledTextField(value = phone, onValueChange = { phone = it }, label = "Phone")
                    StyledTextField(value = location, onValueChange = { location = it }, label = "Location")
                    StyledTextField(value = website, onValueChange = { website = it }, label = "Website")
                    StyledTextField(value = industry, onValueChange = { industry = it }, label = "Industry")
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
                                if (employee.status == "active") "Deactivate" else "Activate",
                                color = if (employee.status == "active") Warning else Success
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
                                if (accountName.isNotEmpty() && email.isNotEmpty()) {
                                    onEdit(
                                        accountName,
                                        department.takeIf { it.isNotEmpty() },
                                        email,
                                        phone.takeIf { it.isNotEmpty() },
                                        location.takeIf { it.isNotEmpty() },
                                        website.takeIf { it.isNotEmpty() },
                                        industry.takeIf { it.isNotEmpty() }
                                    )
                                }
                            },
                            modifier = Modifier.weight(1f),
                            enabled = accountName.isNotEmpty() && email.isNotEmpty(),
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
                                "Are you sure you want to delete this account?",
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
fun AddAccountDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, String?, String, String?, String?, String?, String?) -> Unit
) {
    var accountName by remember { mutableStateOf("") }
    var department by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var location by remember { mutableStateOf("") }
    var website by remember { mutableStateOf("") }
    var industry by remember { mutableStateOf("") }
    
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
                    "Add Account",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Heading
                )
                
                StyledTextField(value = accountName, onValueChange = { accountName = it }, label = "Account Name *")
                StyledTextField(value = department, onValueChange = { department = it }, label = "Department")
                StyledTextField(value = email, onValueChange = { email = it }, label = "Email *")
                StyledTextField(value = phone, onValueChange = { phone = it }, label = "Phone")
                StyledTextField(value = location, onValueChange = { location = it }, label = "Location")
                StyledTextField(value = website, onValueChange = { website = it }, label = "Website")
                StyledTextField(value = industry, onValueChange = { industry = it }, label = "Industry")
                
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
                            if (accountName.isNotEmpty() && email.isNotEmpty()) {
                                onConfirm(
                                    accountName,
                                    department.takeIf { it.isNotEmpty() },
                                    email,
                                    phone.takeIf { it.isNotEmpty() },
                                    location.takeIf { it.isNotEmpty() },
                                    website.takeIf { it.isNotEmpty() },
                                    industry.takeIf { it.isNotEmpty() }
                                )
                            }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = accountName.isNotEmpty() && email.isNotEmpty(),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Add Account")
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
