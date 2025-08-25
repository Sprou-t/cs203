# Database Setup Guide - AWS RDS PostgreSQL

This guide will help team members connect to the CS203 project's AWS RDS PostgreSQL database for development.

## 🗄️ **Database Information**

- **Provider:** AWS RDS (Amazon Relational Database Service)
- **Engine:** PostgreSQL 
- **Instance:** `cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com`
- **Port:** `5432`
- **Database Name:** `cs203db_dev`

## 🔐 **Getting Access**

### **Step 1: Get Database Credentials**
Contact the project administrator (repository owner) to get:
- Database username
- Database password
- Your IP address whitelisted in the security group

### **Step 2: Security Group Configuration**
Your IP address needs to be added to the AWS RDS security group. Provide your public IP address to the administrator:
- Visit https://whatismyipaddress.com/ to find your IP
- Share this IP with the project administrator
- Wait for confirmation that your IP has been added

## 🔧 **Environment Setup**

### **Step 1: Create .env File**
Create a `.env` file in the `backend/` folder (this file should **NOT** be committed to git):

```properties
# AWS RDS Database Configuration
DB_HOST=cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com
DB_PORT=5432
DB_NAME=cs203db_dev
DB_USERNAME=[contact admin for username]
DB_PASSWORD=[contact admin for password]

# JWT Configuration (contact admin for secret)
JWT_SECRET=[contact admin for JWT secret]
```

### **Step 2: Verify .env is Ignored**
Make sure `.env` is in your `.gitignore` file:
```
.env
```

## 🖥️ **Connecting to Database**

### **Option 1: VS Code PostgreSQL Extension (Recommended)**

1. **Install Extension:**
   - Open VS Code
   - Go to Extensions (Ctrl+Shift+X)
   - Search for "PostgreSQL" by Chris Kolkman
   - Install the extension

2. **Connect to Database:**
   - Open Command Palette (Ctrl+Shift+P)
   - Type "PostgreSQL: New Connection"
   - Enter connection details:
     - **Hostname:** `cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com`
     - **Port:** `5432`
     - **Username:** `[from your .env file]`
     - **Password:** `[from your .env file]`
     - **Connection Type:** `Secure Connection` (SSL enabled)
     - **Database:** `cs203db_dev`

3. **View Data:**
   - Expand the database connection in the PostgreSQL panel
   - Right-click on tables (users, todos, products) → "Select Top 1000"
   - Or create new queries to explore data

### **Option 2: pgAdmin (GUI Tool)**

1. **Download & Install:**
   - Go to https://www.pgadmin.org/download/
   - Download for your operating system
   - Install pgAdmin

2. **Create Connection:**
   - Open pgAdmin
   - Right-click "Servers" → "Register" → "Server"
   - **General Tab:** Name: `CS203 Development`
   - **Connection Tab:**
     - Host: `cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com`
     - Port: `5432`
     - Database: `cs203db_dev`
     - Username: `[from your .env file]`
     - Password: `[from your .env file]`
   - **SSL Tab:** SSL Mode: `Require`
   - Click "Save"

3. **Browse Data:**
   - Expand connection → Databases → cs203db_dev → Schemas → public → Tables
   - Right-click tables → "View/Edit Data" → "All Rows"

### **Option 3: Command Line (psql)**

1. **Install PostgreSQL Client:**
   - **Windows:** Download from https://www.postgresql.org/download/windows/
   - **macOS:** `brew install postgresql`
   - **Linux:** `sudo apt-get install postgresql-client`

2. **Connect:**
   ```bash
   psql -h cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com -p 5432 -U [username] -d cs203db_dev
   ```

3. **Common Commands:**
   ```sql
   -- List all tables
   \dt
   
   -- View users
   SELECT * FROM users;
   
   -- View todos
   SELECT * FROM todos;
   
   -- View table structure
   \d users
   
   -- Exit
   \q
   ```

## 🧪 **Testing Your Connection**

### **Step 1: Run the Application**
```bash
cd backend
./run.bat  # Windows
# or
./run.sh   # macOS/Linux
```

### **Step 2: Check Application Logs**
Look for successful database connection messages:
```
🔥 Starting CS203 Application...
🔥🔥🔥 CS203 APPLICATION IS RUNNING! 🔥🔥🔥
```

### **Step 3: Test API Endpoints**
Use Postman or curl to test:
```bash
# Health check
curl http://localhost:8080/api/test/health

# Register a user
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"yourname","email":"your@email.com","password":"password123"}'
```

## 📊 **Database Schema**

### **Main Tables:**

#### **users**
- `id` (Primary Key)
- `username` (Unique)
- `email` (Unique)
- `password` (Hashed)
- `role` (USER/ADMIN)

#### **todos**
- `id` (Primary Key)
- `title`
- `description`
- `completed` (Boolean)
- `user_id` (Foreign Key → users.id)

#### **products**
- `id` (Primary Key)
- `name`
- `description`
- `price`
- `category_id` (Foreign Key)

## 🚨 **Troubleshooting**

### **Connection Timeout:**
- **Issue:** Cannot connect to database
- **Solution:** Contact admin to verify your IP is whitelisted in security group

### **Authentication Failed:**
- **Issue:** Wrong username/password
- **Solution:** Double-check credentials in your `.env` file

### **SSL Connection Required:**
- **Issue:** Connection rejected without SSL
- **Solution:** Always use "Secure Connection" or SSL mode

### **Application Won't Start:**
- **Issue:** Spring Boot fails to connect to database
- **Solution:** 
  1. Verify `.env` file exists and has correct values
  2. Check database credentials
  3. Ensure your IP is whitelisted

### **Can't See Tables:**
- **Issue:** Database connection works but no tables visible
- **Solution:** 
  1. Make sure you're connected to `cs203db_dev` database
  2. Run the application once to let Hibernate create tables
  3. Refresh your database client

## ⚠️ **Important Notes**

1. **Never commit `.env` file** - it contains sensitive credentials
2. **Your IP address may change** - if you lose connection, check if your IP changed
3. **This is a development database** - safe to experiment with test data
4. **Respect shared data** - don't delete other team members' test data unnecessarily
5. **Use meaningful test data** - help your teammates by using clear, descriptive test data

## 📞 **Getting Help**

If you encounter issues:
1. Check this troubleshooting section first
2. Verify your `.env` file configuration
3. Confirm your IP is whitelisted with the admin
4. Ask in the team chat with specific error messages
5. Contact the repository owner for database access issues

## 🔄 **Data Refresh**

The database may occasionally be reset for development. You'll be notified when this happens. After a reset:
1. Re-register your test users
2. Recreate any test data you need
3. Update any hardcoded IDs in your tests

---

**Happy coding! 🚀**
