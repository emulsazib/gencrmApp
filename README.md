# GenCRM - Android CRM Application

A modern, full-featured CRM (Customer Relationship Management) Android application built with Kotlin, Jetpack Compose, and MVVM architecture. Fully integrated with a live backend deployed on Railway.

## 🚀 Features

### Core Modules
- ✅ **Authentication** - Login, Register, Token Refresh, Logout
- ✅ **Customer Management** - CRUD operations for customers with search and filtering
- ✅ **Employee Management** - Manage accounts with department filtering
- ✅ **Department Management** - Organize teams and departments
- ✅ **Ticket System** - Support ticket management with comments
- ✅ **Conversation/Messaging** - Real-time chat with customers
- ✅ **Call Records** - Voice call logging and management
- ✅ **SuperUser Management** - Admin user management
- ✅ **Voice Calling** - In-app voice calling with backend integration

### UI Features
- 🎨 Modern Material 3 design with gradient themes
- 📱 Responsive layouts for all screen sizes
- 🔍 Search and filter functionality across modules
- 📊 Dashboard with analytics and statistics
- 🎯 Bottom navigation with 4 main tabs (Home, Clients, Inbox, Reports)
- 📁 Side drawer with additional modules (Accounts, Deals, Tasks, Settings)
- 🔔 Real-time updates and notifications

## 🛠 Tech Stack

### Android
- **Language:** Kotlin
- **Min SDK:** 24 (Android 7.0)
- **Target SDK:** 35 (Android 15)
- **UI Framework:** Jetpack Compose
- **Architecture:** MVVM (Model-View-ViewModel)

### Libraries
- **Networking:** Retrofit 2.11.0 + OkHttp 4.12.0
- **JSON Parsing:** Moshi 1.15.1
- **Navigation:** Jetpack Navigation Compose 2.8.3
- **State Management:** StateFlow + ViewModel
- **Local Storage:** DataStore Preferences 1.1.1
- **Async:** Kotlin Coroutines 1.9.0
- **Voice Calling:** ZegoCloud SDK
- **Material Design:** Material 3

### Backend
- **Base URL:** `https://gencrm-production.up.railway.app/api/`
- **Platform:** Railway (Cloud)
- **API Style:** RESTful

## 📁 Project Structure

```
app/src/main/java/com/gencrm/android/
├── data/
│   ├── api/
│   │   ├── ApiConfig.kt           # API configuration
│   │   ├── ApiService.kt          # Retrofit interface
│   │   ├── RetrofitClient.kt      # Retrofit setup
│   │   └── MockApiService.kt      # Mock implementation
│   ├── model/
│   │   ├── AuthModels.kt          # Auth data models
│   │   ├── CustomerModels.kt      # Customer models
│   │   ├── EmployeeModels.kt      # Employee models
│   │   ├── DepartmentModels.kt    # Department models
│   │   ├── TicketModels.kt        # Ticket models
│   │   ├── ConversationModels.kt  # Conversation models
│   │   ├── CallRecordModels.kt    # Call record models
│   │   └── SuperUserModels.kt     # SuperUser models
│   ├── repository/
│   │   ├── Result.kt              # Result wrapper
│   │   ├── AuthRepository.kt      # Auth operations
│   │   ├── CustomerRepository.kt  # Customer operations
│   │   ├── EmployeeRepository.kt  # Employee operations
│   │   ├── DepartmentRepository.kt
│   │   ├── TicketRepository.kt
│   │   ├── ConversationRepository.kt
│   │   ├── CallRecordRepository.kt
│   │   └── SuperUserRepository.kt
│   └── storage/
│       ├── AuthManager.kt         # Token management
│       └── AuthTokenInterceptor.kt # Auth interceptor
├── ui/
│   ├── theme/                      # Theme configuration
│   ├── components/                 # Reusable components
│   ├── auth/                       # Login/Register screens
│   ├── home/                       # Dashboard screen
│   ├── customers/                  # Customer screens
│   ├── inbox/                      # Conversation screens
│   ├── accounts/                   # Employee screens
│   ├── deals/                      # Deals screens
│   ├── tasks/                      # Tasks screens
│   ├── call/                       # Voice call screen
│   └── viewmodel/                  # ViewModels
├── navigation/
│   └── NavGraph.kt                 # Navigation setup
├── voicecall/
│   └── VoiceCallService.kt         # Voice call logic
└── MainActivity.kt                 # Main activity

```

## 🔧 Setup Instructions

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17 or higher
- Android device/emulator with API 24+
- Internet connection for API calls

### Installation

1. **Clone the repository**
```bash
git clone https://github.com/emulsazib/genCRM.git
cd genCRM
```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an Existing Project"
   - Navigate to the cloned directory
   - Wait for Gradle sync to complete

3. **Configure Backend (Optional)**
   
   The app is pre-configured to use the production Railway backend. To change:
   
   Edit `app/src/main/java/com/gencrm/android/data/api/ApiConfig.kt`:
   ```kotlin
   object ApiConfig {
       const val USE_MOCK_API = false // Set to true for mock data
       const val BASE_URL = "https://your-backend-url.com/api/"
   }
   ```

4. **Build the project**
   - Click "Build > Make Project" or press `Ctrl+F9` (Windows/Linux) / `Cmd+F9` (Mac)

5. **Run the app**
   - Connect an Android device via USB (with USB Debugging enabled) or start an emulator
   - Click the "Run" button (▶️) or press `Shift+F10` (Windows/Linux) / `Ctrl+R` (Mac)

## 📱 App Usage

### First Launch
1. **Sign In**: Use your credentials to log in
2. **Register**: Create a new account if you don't have one
3. **Account Type**: Select between Agent, Customer, or Admin

### Main Features

#### Home Screen
- View dashboard statistics
- Quick access cards for all modules
- Activity overview and trends

#### Clients (Customers)
- View all customers in a grid layout
- Search customers by name, email, or phone
- Add new customers with contact details
- Edit or delete existing customers
- Click on a customer card to view full details
- Call or message customers directly

#### Inbox (Conversations)
- View all customer conversations
- Filter by status (Recent, All, Archived)
- Create new conversations with customers
- Send and receive messages
- View conversation history
- Initiate voice calls from conversations

#### Accounts (Employees)
- Manage employee accounts
- Filter by department
- View employee details
- Add, edit, or delete employees

#### Side Drawer Features
- **Deals**: Manage sales deals and opportunities
- **Tasks**: Create and track tasks
- **Reports**: View analytics and reports
- **Settings**: App configuration

### Voice Calling
1. Click the call icon on any customer/conversation card
2. Grant microphone permission when prompted
3. Call screen opens with controls:
   - **Mute**: Toggle microphone
   - **Speaker**: Toggle speakerphone
   - **End Call**: Terminate the call
4. Call duration is automatically logged to the backend

## 🔐 Security Features

- **Token-based Authentication**: JWT tokens stored securely in DataStore
- **Automatic Token Refresh**: Seamless re-authentication
- **Encrypted Storage**: Sensitive data encrypted at rest
- **HTTPS Only**: All API calls use secure HTTPS
- **Permission Management**: Runtime permission requests

## 🧪 Testing

### Manual Testing
1. Enable logging in `RetrofitClient`:
   ```kotlin
   level = HttpLoggingInterceptor.Level.BODY
   ```

2. View logs in Logcat:
   - Filter by: `RetrofitClient`, `AuthRepository`, `CustomerRepository`, etc.

### Test Scenarios
- [ ] Login with valid credentials
- [ ] Create a new customer
- [ ] Search and filter customers
- [ ] Send a message in a conversation
- [ ] Initiate a voice call
- [ ] Logout and re-login

## 📊 API Integration

See [API_INTEGRATION.md](API_INTEGRATION.md) for detailed API documentation including:
- All available endpoints
- Request/Response models
- Error handling
- Authentication flow
- Voice calling integration

## 🎨 UI/UX Highlights

### Design Principles
- **Material Design 3**: Latest design guidelines
- **Gradient Themes**: Modern blue/purple gradient palette
- **Consistent Spacing**: 8dp grid system
- **Typography**: Clear hierarchy and readability
- **Iconography**: Material Icons Extended

### Color Palette
- **Primary**: Blue (#2196F3)
- **Secondary**: Purple (#9C27B0)
- **Accent Colors**: Green, Orange, Pink, Cyan
- **Backgrounds**: Gradient from GradientStart to GradientEnd

## 🚀 Performance Optimizations

- **Lazy Loading**: Efficient list rendering with LazyColumn/LazyVerticalGrid
- **Pagination**: Load data in chunks (50 items per page)
- **Caching**: Repository-level caching
- **Coroutines**: Non-blocking async operations
- **StateFlow**: Efficient state updates

## 🐛 Troubleshooting

### Build Issues
```bash
# Clean and rebuild
./gradlew clean
./gradlew assembleDebug

# In Android Studio
File > Invalidate Caches and Restart
```

### Network Issues
- Check internet connection
- Verify BASE_URL is correct
- Check Railway backend status
- Enable logging to see API responses

### Permission Issues
- Go to Settings > Apps > GenCRM > Permissions
- Grant all required permissions (Microphone, Phone, etc.)

### Call Issues
- Ensure CALL_PHONE permission is granted
- Check phone number format
- Verify backend is logging calls correctly

## 📈 Future Roadmap

- [ ] Push notifications for new messages
- [ ] Real-time messaging with WebSocket
- [ ] Video calling support
- [ ] File attachments in conversations
- [ ] Offline mode with local database
- [ ] Dark mode support
- [ ] Multi-language support
- [ ] Advanced analytics dashboard
- [ ] Export reports to PDF/Excel

## 🤝 Contributing

Contributions are welcome! Please follow these steps:

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 License

This project is proprietary software. All rights reserved.

## 👥 Team

- **Developer**: Sajib Mac Mini
- **Backend**: Railway Production Team
- **Design**: GenCRM Design Team

## 📞 Support

For issues, questions, or feature requests:
- **GitHub Issues**: [https://github.com/emulsazib/genCRM/issues](https://github.com/emulsazib/genCRM/issues)
- **Email**: support@gencrm.com

## 🙏 Acknowledgments

- **Railway** for cloud hosting
- **Jetpack Compose** team for the amazing UI toolkit
- **Retrofit & OkHttp** for robust networking
- **Material Design** for design guidelines
- **ZegoCloud** for voice calling SDK

---

**Built with ❤️ using Kotlin and Jetpack Compose**

**Version**: 1.0.0  
**Last Updated**: December 2025

# gencrmApp
