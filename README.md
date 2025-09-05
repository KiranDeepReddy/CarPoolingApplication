# PoolItUp - Carpooling Application

A modern carpooling platform built with Spring Boot and Thymeleaf that connects drivers and passengers for shared rides.

## 🚗 Features

- **User Authentication**: Secure login/signup with password encryption
- **Role-Based Access**: Users can be Drivers, Passengers, or Both
- **Modern UI**: Responsive design with Bootstrap and custom CSS
- **Database Support**: H2 (development) and MySQL (production)
- **Security**: Spring Security integration with session management

## 🛠️ Tech Stack

- **Backend**: Spring Boot 3.5.4, Spring Security, Spring Data JPA
- **Frontend**: Thymeleaf, Bootstrap 5.3.0, Font Awesome
- **Database**: H2 (development), MySQL (production)
- **Build Tool**: Maven
- **Java Version**: 17

## 📋 Prerequisites

Before running this application, make sure you have the following installed:

- **Java 17** or higher
- **Maven 3.6+** (or use the included Maven wrapper)
- **MySQL 8.0+** (optional, for production use)

## 🚀 Quick Start

### 1. Clone the Repository

```bash
git clone <repository-url>
cd carPooling
```

### 2. Run with H2 Database (Recommended for Development)

The application is pre-configured to use H2 in-memory database for quick setup:

```bash
# Windows
./mvnw.cmd spring-boot:run

# Linux/Mac
./mvnw spring-boot:run
```

### 3. Access the Application

- **Application**: http://localhost:8080
- **Login Page**: http://localhost:8080/login
- **Signup Page**: http://localhost:8080/signup
- **H2 Console**: http://localhost:8080/h2-console (for database inspection)

### H2 Database Connection Details
- **JDBC URL**: `jdbc:h2:mem:carpooling_db`
- **Username**: `sa`
- **Password**: (leave empty)

## 🗄️ MySQL Setup (Optional)

If you prefer to use MySQL instead of H2:

### 1. Install and Configure MySQL

```sql
-- Create database
CREATE DATABASE carpooling_db;

-- Create user (optional)
CREATE USER 'carpooling_user'@'localhost' IDENTIFIED BY 'your_password';
GRANT ALL PRIVILEGES ON carpooling_db.* TO 'carpooling_user'@'localhost';
FLUSH PRIVILEGES;
```

### 2. Update Configuration

Edit `src/main/resources/application.properties`:

```properties
# Comment out H2 configuration and uncomment MySQL configuration
spring.datasource.url=jdbc:mysql://localhost:3306/carpooling_db
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.datasource.username=root
spring.datasource.password=your_password
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

## 👥 User Roles

The application supports three user roles:

1. **Driver**: Can offer rides to passengers
2. **Passenger**: Can search and book rides
3. **Both**: Can both offer and book rides

## 🎯 Usage

### Creating an Account

1. Navigate to http://localhost:8080/signup
2. Fill in the registration form:
   - Username (required)
   - Email (required)
   - Full Name (required)
   - Phone Number (optional)
   - Select your role (Driver/Passenger/Both)
   - Create a password (minimum 6 characters)
3. Accept terms and conditions
4. Click "Create Account"

### Logging In

1. Go to http://localhost:8080/login
2. Enter your username and password
3. Click "Sign In"
4. You'll be redirected to the dashboard

### Dashboard

After login, you'll see the main dashboard with:
- Welcome message
- Navigation with logout option
- Preview of upcoming features (Create Ride, Find Rides, My Rides)

## 🔧 Development

### Running in Development Mode

```bash
# With Maven wrapper
./mvnw spring-boot:run

# With installed Maven
mvn spring-boot:run

# With IDE
# Import as Maven project and run CarPoolingApplication.java
```

### Building the Application

```bash
# Create JAR file
./mvnw clean package

# Run the JAR
java -jar target/carPooling-0.0.1-SNAPSHOT.jar
```

### Development Features

- **Hot Reload**: Thymeleaf templates reload automatically
- **H2 Console**: Database inspection at http://localhost:8080/h2-console
- **SQL Logging**: All SQL queries are logged to console
- **Auto DDL**: Database schema created automatically

## 📁 Project Structure

```
carPooling/
├── src/
│   ├── main/
│   │   ├── java/com/vibecoding/poolitup/carPooling/
│   │   │   ├── CarPoolingApplication.java     # Main application class
│   │   │   ├── config/
│   │   │   │   └── SecurityConfig.java        # Spring Security configuration
│   │   │   ├── controller/
│   │   │   │   └── AuthController.java        # Authentication endpoints
│   │   │   ├── model/
│   │   │   │   ├── User.java                  # User entity
│   │   │   │   └── UserRole.java              # User role enum
│   │   │   ├── repository/
│   │   │   │   └── UserRepository.java        # Data access layer
│   │   │   └── service/
│   │   │       ├── UserService.java           # Business logic
│   │   │       └── CustomUserDetailsService.java # Spring Security integration
│   │   └── resources/
│   │       ├── application.properties         # Configuration
│   │       ├── static/css/
│   │       │   └── auth.css                   # Custom styles
│   │       └── templates/
│   │           ├── auth/
│   │           │   ├── login.html             # Login page
│   │           │   └── signup.html            # Registration page
│   │           └── dashboard/
│   │               └── index.html             # Dashboard
├── pom.xml                                    # Maven dependencies
└── README.md                                  # This file
```

## 🔒 Security Features

- **Password Encryption**: BCrypt hashing for secure password storage
- **Session Management**: Secure session handling with Spring Security
- **CSRF Protection**: Enabled for production (disabled for development)
- **Role-Based Access**: Different permissions for drivers and passengers
- **Input Validation**: Form validation and sanitization

## 🐛 Troubleshooting

### Common Issues

1. **Port 8080 already in use**
   ```bash
   # Kill process using port 8080
   netstat -ano | findstr :8080
   taskkill /PID <process_id> /F
   ```

2. **Database connection failed**
   - Ensure MySQL is running (if using MySQL)
   - Check database credentials in application.properties
   - For H2, no additional setup needed

3. **Maven build failed**
   ```bash
   # Clean and rebuild
   ./mvnw clean install
   ```

4. **Template not found errors**
   - Ensure all HTML templates are in `src/main/resources/templates/`
   - Check Thymeleaf configuration in application.properties

## 🚧 Upcoming Features

- Ride creation and management
- Ride search and booking system
- User profiles and ratings
- Payment integration
- Real-time notifications
- Route optimization
- Mobile responsiveness improvements

## 📝 License

This project is licensed under the MIT License - see the LICENSE file for details.

## 🤝 Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## 📞 Support

For support and questions, please contact the development team or create an issue in the repository.

---

**Happy Carpooling! 🚗💨** 