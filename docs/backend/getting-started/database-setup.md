### **Option 4: DataGrip (JetBrains - Recommended for Students)**

DataGrip is a powerful database IDE from JetBrains, free for university students with GitHub Student Pack.

#### **Step 1: Get Student License**

1. **Apply for GitHub Student Developer Pack:**

   - Go to https://education.github.com/pack
   - Sign in with your GitHub account
   - Verify your student status with your university email
   - This gives you free access to JetBrains tools

2. **Activate JetBrains License:**
   - Go to https://www.jetbrains.com/student/
   - Click "Apply now"
   - Use the same email you used for GitHub Student Pack
   - You'll get free access to all JetBrains IDEs including DataGrip

#### **Step 2: Download and Install DataGrip**

1. **Download:**

   - Go to https://www.jetbrains.com/datagrip/
   - Download DataGrip for your operating system
   - Install following the setup wizard

2. **Activate License:**
   - Open DataGrip
   - When prompted for license, choose "JetBrains Account"
   - Sign in with your JetBrains account (same as student application)

#### **Step 3: Connect to AWS RDS**

1. **Create New Data Source:**

   - Open DataGrip
   - Click the "+" button in Database panel
   - Select "Data Source" → "PostgreSQL"

2. **Configure Connection:(refer to telegram set up topic)**

   ```
   Name: CS203 Development Database
   Host: cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com
   Port: 5432
   Database: cs203db_dev
   User: [from your .env file]
   Password: [from your .env file]
   ```

3. **Configure SSL:**

   - Click "Advanced" tab
   - Check "Use SSL"
   - SSL Mode: `require`
   - Or go to "SSH/SSL" tab and enable "Use SSL"

4. **Test Connection:**
   - Click "Test Connection" button
   - Should show "Successful" if credentials are correct
   - If successful, click "OK" to save

#### **Step 4: Explore Database Features**

**Basic Navigation:**

- **Database Tree:** Expand CS203 Development Database → cs203db_dev → public → tables
- **View Data:** Double-click any table to see data in a spreadsheet-like view
- **Query Console:** Right-click database → "New Query Console"

**Useful Features for Development:**

```sql
-- View all tables and their relationships
-- DataGrip will show foreign key relationships visually

-- Sample queries you can run:
SELECT * FROM users ORDER BY id DESC LIMIT 10;
SELECT * FROM todos WHERE completed = false;
SELECT u.username, COUNT(t.id) as todo_count
FROM users u
LEFT JOIN todos t ON u.id = t.user_id
GROUP BY u.username;
```

**Data Visualization:**

- **ER Diagrams:** Right-click database → "Diagrams" → "Show Visualization"
- **Table Relations:** See how todos connect to users visually
- **Data Export:** Right-click table → "Export Data" (CSV, JSON, SQL, etc.)

#### **Step 5: Development Workflow with DataGrip**

**Monitor Your API Changes:**

1. **Keep DataGrip open** while developing
2. **Refresh data** after API calls (F5 or refresh button)
3. **Write test queries** to verify your API logic:

   ```sql
   -- After creating a todo via API, verify it exists:
   SELECT * FROM todos WHERE title = 'Your test todo title';

   -- Check user registration worked:
   SELECT username, email, role FROM users WHERE username = 'your_test_user';
   ```

**Database Development:**

- **Schema Changes:** See table structure changes immediately
- **Query Development:** Write and test complex queries before adding to your code
- **Data Cleanup:** Easy to clean test data between development sessions

#### **Step 6: Advanced DataGrip Features**

**Auto-completion:**

- DataGrip learns your database schema
- Smart SQL completion with table/column names
- Suggests JOINs based on foreign keys

**Version Control Integration:**

- Track database schema changes
- Generate migration scripts
- Compare database versions

**Code Generation:**

- Generate INSERT statements from data
- Create table DDL scripts
- Export database structure
