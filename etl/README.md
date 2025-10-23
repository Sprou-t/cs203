# 🚀 Tariff Data ETL Pipeline

A production-ready ETL pipeline that processes raw tariff CSV files and seeds a PostgreSQL database with clean, structured tariff data.

## 📑 Table of Contents

- [👥 Team Setup Instructions](#-team-setup-instructions)
- [📋 Current Workflow](#-current-workflow-raw-csv--database-seeding)
- [🏗️ Project Structure](#️-project-structure)
- [🚀 Complete ETL Pipeline Wrapper](#-complete-etl-pipeline-wrapper)
- [📁 Hierarchical Data Structure](#-hierarchical-data-structure)
- [🚀 Quick Start](#-quick-start)
  - [Prerequisites](#prerequisites)
  - [Installation](#installation)
  - [Environment Setup](#environment-setup)
- [Complete Workflow](#complete-workflow)
- [Smart Seeding Options](#smart-seeding-options)
- [Generate Data for New Countries](#generate-data-for-new-countries)
- [Drop Countries from Database](#drop-countries-from-database)
- [📊 Data Architecture](#-data-architecture)
- [🔧 Configuration](#-configuration)
- [🧪 Data Quality Features](#-data-quality-features)
- [📈 Performance Metrics](#-performance-metrics)
- [🚨 Troubleshooting](#-troubleshooting)
- [🎯 Success Criteria](#-success-criteria)
- [🆘 Support](#-support)

## 👥 Team Setup Instructions

**For Team Collaboration:**
- The entire `data/` folder is ignored by git (except the base raw file)
- Generated data is shared manually between team members
- This prevents git bloat while ensuring everyone has the same data

**Team Setup Steps:**

**1. Data Owner (You):**
```bash
# You already have generated data in your data/ folder
# Share the entire data/ folder with teammates
# (via Google Drive, Dropbox, USB, etc.)
```

**2. Team Members:**
```bash
# Pull the project
git pull

# Put the shared data/ folder into your /etl directory
# (copy/paste the entire data/ folder you received)

# Verify setup
python services/check_db.py
python services/test_tariff_calculations.py
```

**3. Adding New Countries:**
```bash
# Anyone can add new countries
python services/etl_pipeline.py --countries MEX

# Share updated data/ folder with team
```

## 📋 Current Workflow: Raw CSV → Database Seeding

### **Step 1: Raw Data Preparation**
Place your raw tariff CSV files in `data/processed/`:
```
etl/data/processed/
├── tariff_data_USA_2025_2025.csv
├── tariff_data_CHN_2025_2025.csv
├── tariff_data_FRA_2025_2025.csv
├── tariff_data_GBR_2025_2025.csv
├── tariff_data_DEU_2025_2025.csv
├── tariff_data_ITA_2025_2025.csv
├── tariff_data_JPN_2025_2025.csv
├── tariff_data_CAN_2025_2025.csv
├── tariff_data_IND_2025_2025.csv
├── tariff_data_BRA_2025_2025.csv
└── tariff_data_KOR_2025_2025.csv
```

### **Step 2: ETL Processing**
Run the generic ETL pipeline to convert raw CSV data into clean DataFrames:

```bash
# Process single country
python services/convert_to_dataframes.py --countries USA

# Process multiple countries
python services/convert_to_dataframes.py --countries USA,CHN,FRA,GBR

# Process all available countries
python services/convert_to_dataframes.py --countries USA,CHN,FRA,GBR,DEU,ITA,JPN,CAN,IND,BRA,KOR
```

**What happens during ETL processing:**
1. **Countries**: Loads 249 real countries from Kaggle dataset
2. **HTS Codes**: Processes ~12,941 HTS codes per country (removes duplicates, renumbers IDs)
3. **Agreement Types**: Extracts real agreement types from CSV data (~26 per country)
4. **Country Agreement Pairs**: Creates 248 country pairs per importing country
5. **Tariff Measures**: Processes ~282K tariff measures per country
6. **Data Quality**: Fixes HTS code gaps and ensures data integrity

**Output**: Clean CSV files in hierarchical structure in `data/dataframes/`:
```
data/dataframes/
├── shared/                              # Shared data across countries
│   ├── countries.csv                    # 249 countries
│   └── hts_codes.csv                    # Shared HTS codes
└── countries/                           # Country-specific data
    ├── usa/                            # USA data
    │   ├── agreement_types.csv
    │   ├── country_agreement_pairs.csv
    │   ├── tariff_measures.csv
    │   └── metadata.json
    ├── chn/                            # China data
    │   ├── agreement_types.csv
    │   ├── country_agreement_pairs.csv
    │   ├── tariff_measures.csv
    │   └── metadata.json
    └── ... (similar structure for FRA, GBR, DEU, ITA, JPN, CAN, IND, BRA, KOR)
```

### **Step 3: Database Seeding**
Seed the PostgreSQL database with processed data:

```bash
python services/seed_database.py --countries USA,CHN,FRA,GBR
```

**What happens during seeding:**
1. **Database Connection**: Connects to PostgreSQL database
2. **Data Loading**: Uses PostgreSQL COPY command for fast bulk inserts
3. **Countries**: Loads 249 countries
4. **HTS Codes**: Loads ~12,917 unique HTS codes (shared across countries)
5. **Agreement Types**: Loads agreement types per country
6. **Country Agreement Pairs**: Loads country pairs per importing country
7. **Tariff Measures**: Loads ~282K tariff measures per country
8. **Data Integrity**: Ensures no duplicate HTS codes or orphaned records

### **Step 4: Database Verification**
Check the seeded database state:

```bash
python services/check_db.py
```

**Verification includes:**
- **Record Counts**: Countries (249), HTS Codes (12,917), Agreement Types (26), Country Agreements (248), Tariff Measures (~2.5M across 9 countries)
- **HTS Code Integrity**: Sequential IDs, no duplicates, no gaps
- **Country Distribution**: Tariff measures by importing country (281,947 per country)
- **Agreement Types**: Agreement types per importing country (26 per country)
- **Foreign Key Integrity**: No orphaned records

## 🏗️ Project Structure

```
etl/
├── 📊 services/                           # Service scripts
│   ├── etl_pipeline.py                     # Complete ETL pipeline wrapper
│   ├── convert_to_dataframes.py           # Main ETL pipeline
│   ├── seed_database.py                   # Database seeding script
│   ├── check_db.py                        # Database state checker
│   ├── drop_country.py                    # Drop countries from database
│   └── test_tariff_calculations.py        # Tariff calculation tests
├── 📁 src/                                # Core source code
│   ├── extract/
│   │   └── kaggle_extractor.py           # Real country data from Kaggle
│   ├── transform/
│   │   ├── hts_processor.py              # HTS code processing with gap fixing
│   │   ├── agreement_processor.py           # Real agreement extraction
│   │   ├── country_agreement_processor.py  # Country agreement pairs
│   │   └── tariff_processor.py            # Tariff measures processing
│   ├── load/
│   │   └── database_seeder.py            # Database seeding with COPY commands
│   ├── database/
│   │   └── db_manager.py                 # Database connection management
├── 📁 data/                              # Data directory
│   ├── dataframes/                       # Hierarchical CSV structure
│   │   ├── shared/                       # Shared data across countries
│   │   │   ├── countries.csv             # 249 countries from Kaggle
│   │   │   └── hts_codes.csv             # 12,917 HTS codes (shared)
│   │   ├── countries/                    # Country-specific data
│   │   │   ├── usa/
│   │   │   │   ├── agreement_types.csv   # 26 agreement types
│   │   │   │   ├── country_agreement_pairs.csv # 248 country pairs
│   │   │   │   ├── tariff_measures.csv   # ~282K tariff measures
│   │   │   │   └── metadata.json          # Country metadata
│   │   │   ├── chn/
│   │   │   │   ├── agreement_types.csv
│   │   │   │   ├── country_agreement_pairs.csv
│   │   │   │   ├── tariff_measures.csv
│   │   │   │   └── metadata.json
│   │   │   └── ... (similar structure for FRA, GBR, DEU, ITA, JPN, CAN, IND, BRA, KOR)
│   └── processed/                        # Raw CSV files (ETL input)
│       ├── tariff_data_USA_2025_2025.csv
│       ├── tariff_data_CHN_2025_2025.csv
│       ├── tariff_data_FRA_2025_2025.csv
│       ├── tariff_data_GBR_2025_2025.csv
│       ├── tariff_data_DEU_2025_2025.csv
│       ├── tariff_data_ITA_2025_2025.csv
│       ├── tariff_data_JPN_2025_2025.csv
│       ├── tariff_data_CAN_2025_2025.csv
│       ├── tariff_data_IND_2025_2025.csv
│       ├── tariff_data_BRA_2025_2025.csv
│       └── tariff_data_KOR_2025_2025.csv
├── 📁 generate/                          # Data generation
│   └── dataloader.py                      # Data loader with CLI
├── 📋 requirements.txt                   # Python dependencies
└── 📖 README.md                          # This documentation
```

## 🚀 Complete ETL Pipeline Wrapper

The `etl_pipeline.py` script provides a **single command solution** that bundles the entire ETL process:

### **One-Command ETL Pipeline**
```bash
# Complete pipeline for multiple countries
python services/etl_pipeline.py --countries USA,CHN,FRA

# Complete pipeline for India with specific year
python services/etl_pipeline.py --countries IND --year 2025

# Skip data loading (if data already exists)
python services/etl_pipeline.py --countries CAN --skip-data-loading

# Only convert to DataFrames and seed (skip data loading)
python services/etl_pipeline.py --countries MEX --skip-data-loading

# Only seed database (skip data loading and conversion)
python services/etl_pipeline.py --countries KOR --skip-data-loading --skip-dataframe-conversion
```

### **Pipeline Steps**
1. **📥 Data Loading** - Loads/generates tariff data for specified countries
2. **🔄 DataFrame Conversion** - Converts raw data to clean DataFrames  
3. **💾 Database Seeding** - Seeds the database with processed data

### **CLI Arguments**
- `--countries` (required) - Comma-separated ISO3 country codes
- `--year` (optional) - Year for data (default: 2025)
- `--base-data-path` (optional) - Path to base tariff data file
- `--skip-data-loading` (optional) - Skip data loading step
- `--skip-dataframe-conversion` (optional) - Skip DataFrame conversion step
- `--skip-database-seeding` (optional) - Skip database seeding step

### **Example: Adding Brazil to Database**
```bash
python services/etl_pipeline.py --countries BRA --year 2025
```

**Output:**
- ✅ Generated `tariff_data_BRA_2025_2025.csv` (12,941 rows)
- ✅ Created clean DataFrames with 281,947 tariff measures
- ✅ Successfully seeded Brazil into database (Country ID: 32)
- ✅ Total time: ~2 minutes for complete pipeline

## 📁 Hierarchical Data Structure

The ETL pipeline now uses a **hierarchical data structure** organized by data type, providing better organization and scalability:

### **🏗️ Structure Overview**
```
data/dataframes/
├── shared/                               # Global reference data
│   ├── countries.csv                     # 249 countries (shared across all)
│   └── hts_codes.csv                     # 12,917 HTS codes (shared across all)
├── countries/                            # Country-specific data
│   ├── usa/
│   │   ├── agreement_types.csv           # 26 agreement types
│   │   ├── country_agreement_pairs.csv  # 248 country pairs
│   │   ├── tariff_measures.csv           # ~282K tariff measures
│   │   └── metadata.json                 # Country metadata
│   ├── chn/
│   │   ├── agreement_types.csv
│   │   ├── country_agreement_pairs.csv
│   │   ├── tariff_measures.csv
│   │   └── metadata.json
│   └── ... (similar for FRA, GBR, DEU, ITA, JPN, CAN)
```

### **🎯 Benefits of Hierarchical Structure**
- **Clear Separation**: Shared data vs country-specific data
- **Better Organization**: Easy to find files by country or data type
- **Scalability**: Adding new countries doesn't clutter the root directory
- **Metadata Support**: Each country has its own metadata file

### **📊 Data Types**
- **Shared Data**: Countries and HTS codes (used by all countries)
- **Country-Specific Data**: Agreement types, country pairs, tariff measures
- **Metadata**: Processing info, statistics, timestamps per country

## 🚀 Quick Start

### Prerequisites
- Python 3.9+
- PostgreSQL database
- Raw tariff CSV files in `data/processed/`

### Installation
   ```bash
cd etl
   python -m venv venv
   source venv/bin/activate  # On Windows: venv\Scripts\activate
   pip install -r requirements.txt
   ```

### Environment Setup

#### **Local Database Setup**
Create `.env` file in the ETL directory:
   ```bash
POSTGRES_HOST=127.0.0.1
POSTGRES_PORT=5432
POSTGRES_DB=cs203db_dev
POSTGRES_USER=postgres
POSTGRES_PASSWORD=your_password
```

#### **AWS RDS Database Setup**
For team collaboration with AWS RDS database:

**📋 Team Setup Instructions for AWS RDS Access**

**📦 What You Need to Share with Each Teammate:**
- Bastion key file: `cs203db-bastion.pem`
- RDS password: `[YOUR_ACTUAL_RDS_PASSWORD]`

**🔧 Step 1: Set Up SSH Tunnel**

For Windows Users:
   ```bash
# Place cs203db-bastion.pem in your project folder

# Make sure key file has correct permissions (Git Bash/WSL only):
chmod 400 cs203db-bastion.pem

# Create SSH tunnel (keep this terminal open!)
ssh -i cs203db-bastion.pem -L 5432:cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com:5432 ec2-user@52.221.197.32
```

For Mac/Linux Users:
```bash
# Place cs203db-bastion.pem in your project folder

# Set correct permissions:
chmod 400 cs203db-bastion.pem

# Create SSH tunnel (keep this terminal open!)
ssh -i cs203db-bastion.pem -L 5432:cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com:5432 ec2-user@52.221.197.32
```

**✅ Success Indicators:**
- No error messages
- Terminal shows: `[ec2-user@ip-172-31-30-137 ~]$`
- Keep this terminal open while working!

**🔧 Step 2: Configure ETL .env for AWS RDS**

Update your `.env` file in the ETL directory:
```bash
POSTGRES_HOST=localhost
POSTGRES_PORT=5432
POSTGRES_DB=cs203db_dev
POSTGRES_USER=postgres
POSTGRES_PASSWORD=[YOUR_ACTUAL_RDS_PASSWORD]
```

**🔧 Step 3: Set Up DataGrip**

Create New Database Connection:
- Open DataGrip
- Click "+" → "Data Source" → "PostgreSQL"

Connection Settings:
- Host: `localhost`
- Port: `5432`
- Database: `cs203db_dev`
- User: `postgres`
- Password: `[YOUR_ACTUAL_RDS_PASSWORD]`

Test and Connect:
- Click "Test Connection"
- Should show "Successful"
- Click "OK" to connect

**🎯 Your Working Setup:**

Terminal Layout:
- Terminal 1: SSH tunnel (keep running)
- Terminal 2: ETL processing (running)
- DataGrip: Connected to localhost:5432

What You Can Do:
✅ Run ETL pipeline locally
✅ Connect to shared AWS RDS database
✅ See real-time changes from other team members
✅ Use DataGrip for database management

**🚨 Troubleshooting:**

SSH Tunnel Issues:
```bash
# Check if tunnel is working
netstat -an | grep 5432

# Should show: 127.0.0.1:5432 LISTEN

# If port 5432 is busy, kill local PostgreSQL:
# Windows: net stop postgresql-x64-*
# Mac: brew services stop postgresql
# Linux: sudo systemctl stop postgresql
```

ETL Connection Issues:
```bash
# Verify environment variables
echo $POSTGRES_HOST  # Should be: localhost
echo $POSTGRES_PORT  # Should be: 5432

# Check ETL logs for connection errors
python services/check_db.py
```

IPv4 vs IPv6 Localhost Resolution:
```bash
# Issue: localhost resolves to IPv6, causing connection failures
# Check: Test connection with localhost vs 127.0.0.1
ping localhost
ping 127.0.0.1

# Fix: Use 127.0.0.1 instead of localhost in .env file
POSTGRES_HOST=127.0.0.1  # Instead of localhost
```

Authentication Failures:
```bash
# Issue: Password authentication failed for user "postgres"
# Check: Verify password in .env file
echo $POSTGRES_PASSWORD

# Fix: Update password in .env file
POSTGRES_PASSWORD=your_actual_rds_password

# Test: Verify authentication works
psql -h 127.0.0.1 -p 5432 -U postgres -d cs203db_dev -c "SELECT 1;"
```

Database Connection Issues:
```bash
# Check for hanging database connections
psql -h 127.0.0.1 -p 5432 -U postgres -d cs203db_dev -c "SELECT pid, state, query FROM pg_stat_activity WHERE datname = 'cs203db_dev';"

# Kill all hanging connections (use with caution!)
psql -h 127.0.0.1 -p 5432 -U postgres -d cs203db_dev -c "SELECT pg_terminate_backend(pid) FROM pg_stat_activity WHERE datname = 'cs203db_dev' AND pid <> pg_backend_pid();"
```

DataGrip Connection Issues:
- Verify SSH tunnel is still running
- Check connection settings match exactly
- Ensure password is correct
- Try "Test Connection" again

**🔍 Test DataGrip Connection:**
1. **Right-click** on the `cs203db_dev@localhost` folder in the bottom left panel
2. **Select** "Test Connection" from the context menu
3. **Check result**:
   - ✅ **"Successful"** = Connection is alive
   - ❌ **"Failed"** = Connection is dead

**🔄 If Connection is Dead:**
1. **Re-establish SSH tunnel** in terminal:
   ```bash
   ssh -i cs203db-bastion.pem -L 5432:cs203db-dev.cp6i6qi4sy8c.ap-southeast-1.rds.amazonaws.com:5432 ec2-user@52.221.197.32
   ```
2. **Wait** for tunnel to establish (should show `[ec2-user@ip-172-31-30-137 ~]$`)
3. **Re-test connection** in DataGrip (right-click → Test Connection)
4. **Should now show "Successful"**

### Complete Workflow

**🚀 Recommended: One-Command ETL Pipeline**
```bash
# Complete pipeline for multiple countries (recommended)
python services/etl_pipeline.py --countries USA,CHN,FRA,GBR

# Complete pipeline for single country
python services/etl_pipeline.py --countries IND --year 2025

# Verify the database state
python services/check_db.py
```

**📋 Alternative: Step-by-Step Workflow**
```bash
# 1. Process raw CSV files into clean DataFrames
python services/convert_to_dataframes.py --countries USA,CHN,FRA,GBR

# 2. Seed the database with processed data
python services/seed_database.py --countries USA,CHN,FRA,GBR

# 3. Verify the database state
python services/check_db.py
```

### Smart Seeding Options
```bash
# Seed specific countries (preserves existing data)
python services/seed_database.py --countries JPN
python services/seed_database.py --countries DEU,ITA

# Seed multiple countries at once
python services/seed_database.py --countries USA,CHN,FRA,GBR,JPN

# Seed all available countries
python services/seed_database.py --countries USA,CHN,FRA,GBR,DEU,ITA,JPN,CAN,IND,BRA,KOR

# Get help and see all options
python services/seed_database.py --help
```

### Generate Data for New Countries
```bash
# Generate processed CSV data for new countries
python generate/dataloader.py --countries IND,BRA,KOR --year 2025
python generate/dataloader.py --countries BRA --year 2025

# Then process and seed the new data
python services/convert_to_dataframes.py --countries IND,BRA,KOR
python services/seed_database.py --countries IND,BRA,KOR
```

### Drop Countries from Database
```bash
# Preview what will be deleted (dry run)
python services/drop_country.py --countries KHM --dry-run
python services/drop_country.py --countries CAN --dry-run

# Actually drop countries from database
python services/drop_country.py --countries KHM --confirm
python services/drop_country.py --countries CAN,KHM --confirm

# Get help and see all options
python services/drop_country.py --help
```

### Drop Country Functionality Details
The drop country feature safely removes country-specific data while preserving shared data:

#### **🗑️ What Gets Deleted**
- **Tariff Measures**: All tariff measures for the specified countries
- **Country Agreements**: All country agreement pairs for the specified countries
- **Agreement Types**: Preserved (shared across countries)

#### **🛡️ What Gets Preserved**
- **Countries Table**: All 249 countries remain (shared reference data)
- **HTS Codes**: All 12,917 HTS codes remain (shared across countries)
- **Other Countries' Data**: Data for other countries is unaffected

#### **🔒 Safety Features**
- **Dry Run Mode**: Preview deletions without actually deleting (`--dry-run`)
- **Confirmation Required**: Must use `--confirm` flag for actual deletion
- **Transaction Safety**: Uses database transactions with rollback on errors
- **Foreign Key Integrity**: Maintains database referential integrity

#### **📊 Usage Examples**
```bash
# Preview deletion for Cambodia
python services/drop_country.py --countries KHM --dry-run

# Drop Cambodia from database
python services/drop_country.py --countries KHM --confirm

# Drop multiple countries at once
python services/drop_country.py --countries CAN,KHM --confirm

# Preview multiple countries
python services/drop_country.py --countries CAN,KHM --dry-run
```

#### **⚠️ Important Notes**
- **Use ISO3 Codes**: Use correct ISO3 country codes (e.g., KHM for Cambodia, CAN for Canada)
- **Irreversible**: Deletion is permanent (no undo functionality)
- **Shared Data**: Agreement types and HTS codes are never deleted
- **Backup Recommended**: Consider backing up database before bulk deletions

### Synthetic Data Generator Details
The synthetic data generator creates realistic tariff data for new countries based on existing US tariff patterns:

#### **🎯 How It Works**
1. **Base Data**: Uses existing US tariff data as a template
2. **Rate Generation**: Creates realistic tariff rates with ±70% variation from US rates
3. **Rate Types**: Generates appropriate rate type codes (0, 4, 7, K) based on country characteristics
4. **HTS Structure**: Preserves the HTS code structure and descriptions

#### **📊 Rate Type Distributions**
- **USA**: 15% duty-free, 60% ad valorem, 20% compound, 5% specific
- **Major Economies** (CHN, DEU, JPN, GBR, FRA, ITA): 10% duty-free, 70% ad valorem, 15% compound, 5% specific
- **Other Countries**: 20% duty-free, 65% ad valorem, 10% compound, 5% specific

#### **🔧 Usage Examples**
```bash
# Generate data for Canada, Mexico, and South Korea
python generate/dataloader.py --countries IND,BRA,KOR --year 2025

# Generate data for Brazil only
python generate/dataloader.py --countries BRA --year 2025

# Generate data for multiple years
python generate/dataloader.py --countries CAN --year 2020 --end-year 2025
```

#### **📁 Output Files**
Generated files are saved to `data/processed/` with the format:
- `tariff_data_CAN_2025_2025.csv`
- `tariff_data_MEX_2025_2025.csv`
- `tariff_data_KOR_2025_2025.csv`

#### **⚠️ Prerequisites**
- Base tariff data file must exist at `data/raw/tariff_database_2025.txt`
- Country codes must be valid ISO3 codes
- Generated data follows the same format as existing processed files

### Smart Seeding Behavior
The seeding process is designed to be **incremental and safe**:

#### **🌍 Shared Data (Countries & HTS Codes)**
- **Countries**: Only loads if table is empty (preserves existing 249 countries)
- **HTS Codes**: Only loads if table is empty (preserves existing 12,917 codes)
- **Benefit**: No data loss when adding new countries

#### **🇯🇵 Country-Specific Data**
- **Agreement Types**: Always loads (26 types per country)
- **Country Agreement Pairs**: Always loads (248 pairs per country)
- **Tariff Measures**: Clears and reloads only for the target country
- **Benefit**: Updates individual countries without affecting others

#### **📊 Example Scenarios**
```bash
# Scenario 1: First time seeding
python seed_database.py --countries USA,CHN
# Result: Loads countries, HTS codes, USA data, CHN data

# Scenario 2: Add Japan to existing data
python seed_database.py --countries JPN
# Result: Skips countries/HTS codes, loads only JPN data
# Preserves: USA and CHN data remain intact

# Scenario 3: Update existing country
python seed_database.py --countries USA
# Result: Skips countries/HTS codes, reloads only USA data
# Preserves: CHN and JPN data remain intact
```

## 📊 Data Architecture

### **Input**: Raw CSV Files
- **Format**: Tariff data with HTS codes, agreement types, and tariff rates
- **Countries**: USA, CHN, FRA, GBR, DEU, ITA, JPN
- **Size**: ~12,941 rows per country

### **Processing**: ETL Pipeline
- **Countries**: 249 real countries from Kaggle
- **HTS Codes**: ~12,917 unique codes (deduplicated and renumbered)
- **Agreement Types**: ~26 real types per country
- **Country Agreement Pairs**: 248 pairs per importing country
- **Tariff Measures**: ~282K measures per country

### **Output**: Database Tables
- **countries**: 249 countries
- **hts_codes**: 12,917 unique HTS codes
- **agreement_types**: 26 types per country
- **country_agreements**: 248 pairs per importing country
- **tariff_measures**: ~1.1M total measures (4 countries × ~282K each)

## 🔧 Configuration

### Country ID Mapping
The ETL pipeline uses these country IDs (verified against database):
```python
COUNTRY_ID_MAPPING = {
    'USA': 237,  # United States of America
    'CHN': 46,   # China
    'FRA': 77,   # France
    'DEU': 84,   # Germany
    'GBR': 235,  # United Kingdom
    'JPN': 113,  # Japan
    'ITA': 111,  # Italy
}
```

### Database Schema
- **Optimized Schema**: Separates agreement types from country pairs
- **Efficient Data Volume**: 282K vs 3.2M records per country (95% reduction)
- **Data Integrity**: Sequential HTS code IDs, no duplicates, proper foreign keys

## 🧪 Data Quality Features

### **ETL Pipeline Quality**
- **Real Data**: All data extracted from real CSV sources
- **HTS Code Integrity**: Automatic gap fixing and deduplication
- **Data Validation**: Comprehensive error handling and logging
- **Performance**: Fast processing with progress bars

### **Database Seeding Quality**
- **Fast Seeding**: PostgreSQL COPY commands for bulk inserts
- **Data Integrity**: Foreign key validation and orphaned record detection
- **Transaction Safety**: Proper commit/rollback handling
- **Error Logging**: Detailed error reporting and recovery

### **Verification Quality**
- **Comprehensive Checks**: Record counts, data integrity, relationships
- **Visual Reports**: Rich console output with tables and panels
- **Real-time Status**: Live database state monitoring

## 📈 Performance Metrics

### **ETL Processing Speed**
- **Countries**: 249 countries in seconds
- **HTS Codes**: 12,941 codes with gap fixing in ~2 seconds
- **Agreement Types**: 26 types per country in seconds
- **Tariff Measures**: 282K measures per country in ~30 seconds
- **Total**: 4 countries processed in under 5 minutes

### **Database Seeding Speed**
- **Countries**: 249 records in seconds
- **HTS Codes**: 12,917 records in ~2 seconds
- **Agreement Types**: 26 records per country in seconds
- **Country Agreements**: 248 records per country in seconds
- **Tariff Measures**: 282K records per country in ~30 seconds
- **Total**: 1.1M+ records seeded in under 10 minutes

## 🚨 Troubleshooting

### **Common Issues**
1. **Database Connection**: Check `.env` file and database credentials
2. **Missing CSV Files**: Ensure raw CSV files are in `data/processed/`
3. **Country ID Mismatch**: Verify country IDs in `COUNTRY_ID_MAPPING`
4. **Memory Issues**: Process countries one at a time for large datasets

### **Verification Commands**
```bash
# Check database connection
python -c "from src.database.db_manager import PostgreSQLManager; print('✅ Connected')"

# Verify CSV files exist
ls data/processed/

# Check database state
python services/check_db.py
```

## 🎯 Success Criteria

After running the complete workflow, you should have:
- ✅ **249 countries** in the database
- ✅ **12,917 HTS codes** with sequential IDs
- ✅ **26 agreement types** per importing country
- ✅ **248 country agreement pairs** per importing country
- ✅ **~1.1M tariff measures** across all countries
- ✅ **Zero orphaned records** or foreign key violations
- ✅ **Perfect data integrity** with sequential HTS code IDs


## 🆘 Support

For issues and questions:
1. Check the database state: `python services/check_db.py`
2. Verify ETL processing: `python services/convert_to_dataframes.py --help`
3. Review seeding logs: `python seed_database.py`