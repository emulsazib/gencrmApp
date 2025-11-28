package com.gencrm.android.data.api

import com.gencrm.android.data.model.*
import retrofit2.Response
import java.util.*
import kotlinx.coroutines.delay
import okhttp3.ResponseBody.Companion.toResponseBody

class MockApiService : ApiService {
    
    // Mock delay to simulate network
    private suspend fun simulateDelay() {
        delay(500)
    }
    
    // Mock data storage
    private val mockCustomers = mutableListOf<Customer>()
    private val mockEmployees = mutableListOf<Employee>()
    private val mockConversations = mutableListOf<Conversation>()
    private val mockMessages = mutableMapOf<String, MutableList<Message>>()
    
    init {
        // Initialize with demo data
        initializeMockData()
    }
    
    private fun initializeMockData() {
        // Mock Customers
        mockCustomers.addAll(listOf(
            Customer(
                _id = "cust_1",
                cid = "CID001",
                fname = "John",
                lname = "Doe",
                email = "john.doe@example.com",
                phone = "+1234567890",
                location = "123 5th Ave, New York, NY 10001, USA",
                extraEmails = null,
                logo = null,
                status = "active"
            ),
            Customer(
                _id = "cust_2",
                cid = "CID002",
                fname = "Jane",
                lname = "Smith",
                email = "jane.smith@example.com",
                phone = "+1234567891",
                location = "456 Sunset Blvd, Los Angeles, CA 90001, USA",
                extraEmails = null,
                logo = null,
                status = "inactive"
            ),
            Customer(
                _id = "cust_3",
                cid = "CID003",
                fname = "Bob",
                lname = "Johnson",
                email = "bob.johnson@example.com",
                phone = "+1234567892",
                location = "789 Lake Shore Dr, Chicago, IL 60007, USA",
                extraEmails = null,
                logo = null,
                status = "active"
            )
        ))
        
        // Mock Employees
        mockEmployees.addAll(listOf(
            Employee(
                _id = "emp_1",
                accountName = "Acme Corporation",
                department = "Sales",
                email = "sales@acme.com",
                phone = "+1987654321",
                location = "San Francisco, USA",
                website = "https://acme.com",
                industry = "Technology",
                logo = null,
                status = "active"
            ),
            Employee(
                _id = "emp_2",
                accountName = "Tech Solutions Inc",
                department = "Marketing",
                email = "info@techsolutions.com",
                phone = "+1987654322",
                location = "Austin, USA",
                website = "https://techsolutions.com",
                industry = "Software",
                logo = null,
                status = "active"
            ),
            Employee(
                _id = "emp_3",
                accountName = "Global Services",
                department = "Support",
                email = "support@globalservices.com",
                phone = "+1987654323",
                location = "Seattle, USA",
                website = "https://globalservices.com",
                industry = "Services",
                logo = null,
                status = "active"
            )
        ))
        
        // Mock Conversations
        val conv1 = Conversation(
            _id = "conv_1",
            conversationId = "conv_${System.currentTimeMillis()}_john_doe_example_com",
            customerEmail = "john.doe@example.com",
            customerName = "John Doe",
            customerId = "cust_1",
            channel = "Chat",
            priority = "Normal",
            status = "Open",
            lastMessage = "Hello, I need help with my account",
            lastActive = Date().toString(),
            unreadCount = 2
        )
        mockConversations.add(conv1)
        
        mockMessages[conv1._id!!] = mutableListOf(
            Message(
                _id = "msg_1",
                text = "Hello, I need help with my account",
                sender = "John Doe",
                senderType = "customer",
                timestamp = Date().toString()
            )
        )
        
        val conv2 = Conversation(
            _id = "conv_2",
            conversationId = "conv_${System.currentTimeMillis()}_jane_smith_example_com",
            customerEmail = "jane.smith@example.com",
            customerName = "Jane Smith",
            customerId = "cust_2",
            channel = "WhatsApp",
            priority = "High",
            status = "Waiting",
            lastMessage = "When will my order be delivered?",
            lastActive = Date().toString(),
            unreadCount = 0
        )
        mockConversations.add(conv2)
        
        mockMessages[conv2._id!!] = mutableListOf(
            Message(
                _id = "msg_2",
                text = "When will my order be delivered?",
                sender = "Jane Smith",
                senderType = "customer",
                timestamp = Date().toString()
            )
        )
    }
    
    override suspend fun login(request: LoginRequest): Response<LoginResponse> {
        simulateDelay()
        return if (request.email.isNotEmpty() && request.password.isNotEmpty()) {
            Response.success(LoginResponse(
                token = "mock_token_${System.currentTimeMillis()}",
                user = User(
                    id = "user_1",
                    email = request.email,
                    name = "Demo User",
                    avatar = null
                )
            ))
        } else {
            Response.error(401, "Invalid credentials".toResponseBody(null))
        }
    }
    
    override suspend fun getCustomers(page: Int, limit: Int, search: String?): Response<CustomerListResponse> {
        simulateDelay()
        var filtered = mockCustomers.toList()
        search?.let {
            filtered = filtered.filter { customer ->
                customer.fullName.contains(it, ignoreCase = true) ||
                customer.email?.contains(it, ignoreCase = true) == true ||
                customer.phone?.contains(it, ignoreCase = true) == true
            }
        }
        return Response.success(CustomerListResponse(
            customers = filtered,
            total = filtered.size,
            page = page,
            limit = limit
        ))
    }
    
    override suspend fun createCustomer(request: CreateCustomerRequest): Response<Customer> {
        simulateDelay()
        val newCustomer = Customer(
            _id = "cust_${System.currentTimeMillis()}",
            cid = "CID${mockCustomers.size + 1}",
            fname = request.fname,
            lname = request.lname,
            email = request.email,
            phone = request.phone,
            location = request.location,
            extraEmails = null,
            logo = null,
            status = request.status ?: "active"
        )
        mockCustomers.add(newCustomer)
        return Response.success(newCustomer)
    }
    
    override suspend fun updateCustomer(id: String, request: UpdateCustomerRequest): Response<Customer> {
        simulateDelay()
        val index = mockCustomers.indexOfFirst { it._id == id }
        if (index >= 0) {
            val existing = mockCustomers[index]
            val updated = existing.copy(
                fname = request.fname ?: existing.fname,
                lname = request.lname ?: existing.lname,
                email = request.email ?: existing.email,
                phone = request.phone ?: existing.phone,
                location = request.location ?: existing.location,
                status = request.status ?: existing.status
            )
            mockCustomers[index] = updated
            return Response.success(updated)
        }
        return Response.error(404, "Customer not found".toResponseBody(null))
    }
    
    override suspend fun deleteCustomer(id: String): Response<Unit> {
        simulateDelay()
        mockCustomers.removeAll { it._id == id }
        return Response.success(Unit)
    }
    
    override suspend fun getEmployees(page: Int, limit: Int, search: String?): Response<EmployeeListResponse> {
        simulateDelay()
        var filtered = mockEmployees.toList()
        search?.let {
            filtered = filtered.filter { employee ->
                employee.accountName.contains(it, ignoreCase = true) ||
                employee.email.contains(it, ignoreCase = true) ||
                employee.department?.contains(it, ignoreCase = true) == true
            }
        }
        return Response.success(EmployeeListResponse(
            employees = filtered,
            total = filtered.size,
            page = page,
            limit = limit
        ))
    }
    
    override suspend fun createEmployee(request: CreateEmployeeRequest): Response<Employee> {
        simulateDelay()
        val newEmployee = Employee(
            _id = "emp_${System.currentTimeMillis()}",
            accountName = request.accountName,
            department = request.department,
            email = request.email,
            phone = request.phone,
            location = request.location,
            website = request.website,
            industry = request.industry,
            logo = null,
            status = "active"
        )
        mockEmployees.add(newEmployee)
        return Response.success(newEmployee)
    }
    
    override suspend fun updateEmployee(id: String, request: UpdateEmployeeRequest): Response<Employee> {
        simulateDelay()
        val index = mockEmployees.indexOfFirst { it._id == id }
        if (index >= 0) {
            val existing = mockEmployees[index]
            val updated = existing.copy(
                accountName = request.accountName ?: existing.accountName,
                department = request.department ?: existing.department,
                email = request.email ?: existing.email,
                phone = request.phone ?: existing.phone,
                location = request.location ?: existing.location,
                website = request.website ?: existing.website,
                industry = request.industry ?: existing.industry,
                status = request.status ?: existing.status
            )
            mockEmployees[index] = updated
            return Response.success(updated)
        }
        return Response.error(404, "Employee not found".toResponseBody(null))
    }
    
    override suspend fun deleteEmployee(id: String): Response<Unit> {
        simulateDelay()
        mockEmployees.removeAll { it._id == id }
        return Response.success(Unit)
    }
    
    override suspend fun getConversations(
        page: Int,
        limit: Int,
        search: String?,
        status: String?,
        assignedTo: String?,
        channel: String?
    ): Response<ConversationListResponse> {
        simulateDelay()
        var filtered = mockConversations.toList()
        search?.let {
            filtered = filtered.filter { conv ->
                conv.customerName.contains(it, ignoreCase = true) ||
                conv.customerEmail.contains(it, ignoreCase = true) ||
                conv.lastMessage?.contains(it, ignoreCase = true) == true
            }
        }
        status?.let { filtered = filtered.filter { it.status == status } }
        channel?.let { filtered = filtered.filter { it.channel == channel } }
        return Response.success(ConversationListResponse(
            conversations = filtered,
            total = filtered.size,
            page = page,
            limit = limit
        ))
    }
    
    override suspend fun createConversation(request: CreateConversationRequest): Response<Conversation> {
        simulateDelay()
        val newConversation = Conversation(
            _id = "conv_${System.currentTimeMillis()}",
            conversationId = request.conversationId,
            customerEmail = request.customerEmail,
            customerName = request.customerName,
            customerId = request.customerId,
            channel = request.channel,
            priority = request.priority,
            status = request.status,
            lastMessage = null,
            lastActive = Date().toString(),
            unreadCount = 0
        )
        mockConversations.add(newConversation)
        mockMessages[newConversation._id!!] = mutableListOf()
        return Response.success(newConversation)
    }
    
    override suspend fun getMessages(id: String): Response<MessageListResponse> {
        simulateDelay()
        val messages = mockMessages[id] ?: emptyList()
        return Response.success(MessageListResponse(
            messages = messages.sortedByDescending { it.timestamp },
            total = messages.size
        ))
    }
    
    override suspend fun sendMessage(id: String, request: SendMessageRequest): Response<Message> {
        simulateDelay()
        val newMessage = Message(
            _id = "msg_${System.currentTimeMillis()}",
            text = request.text,
            sender = "Agent",
            senderType = request.senderType ?: "agent",
            timestamp = Date().toString()
        )
        if (!mockMessages.containsKey(id)) {
            mockMessages[id] = mutableListOf()
        }
        mockMessages[id]!!.add(newMessage)
        
        // Update conversation last message
        val convIndex = mockConversations.indexOfFirst { it._id == id }
        if (convIndex >= 0) {
            val conv = mockConversations[convIndex]
            mockConversations[convIndex] = conv.copy(
                lastMessage = request.text,
                lastActive = Date().toString()
            )
        }
        
        return Response.success(newMessage)
    }
}

