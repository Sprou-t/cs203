#!/usr/bin/env python3
"""
Comprehensive Database State Checker

Checks the current state of the database including all tables, relationships,
and data integrity for the ETL pipeline.
"""
import psycopg2
import os
from dotenv import load_dotenv
from rich.console import Console
from rich.table import Table
from rich.panel import Panel
from rich import print as rprint

load_dotenv()

console = Console()

def get_db_connection():
    """Get database connection."""
    try:
        conn = psycopg2.connect(
            host='127.0.0.1',
            port=int(os.getenv('POSTGRES_PORT', 5432)),
            database=os.getenv('POSTGRES_DB', 'cs203db_dev'),
            user=os.getenv('POSTGRES_USER', 'postgres'),
            password=os.getenv('POSTGRES_PASSWORD', '')
        )
        return conn
    except Exception as e:
        console.print(f"❌ Database connection failed: {e}", style="red")
        return None

def check_table_counts(conn):
    """Check record counts for all main tables."""
    cursor = conn.cursor()
    
    # Table count queries
    queries = [
        ("Countries", "SELECT COUNT(*) FROM countries"),
        ("HTS Codes", "SELECT COUNT(*) FROM hts_codes"),
        ("Agreement Types", "SELECT COUNT(*) FROM agreement_types"),
        ("Country Agreements", "SELECT COUNT(*) FROM country_agreements"),
        ("Tariff Measures", "SELECT COUNT(*) FROM tariff_measures"),
    ]
    
    table = Table(title="📊 Database Record Counts")
    table.add_column("Table", style="cyan")
    table.add_column("Count", style="green")
    table.add_column("Status", style="yellow")
    
    for table_name, query in queries:
        try:
            cursor.execute(query)
            count = cursor.fetchone()[0]
            
            # Determine status based on expected counts
            if table_name == "Countries" and count >= 240:
                status = "✅ Good"
            elif table_name == "HTS Codes" and count >= 12000:
                status = "✅ Good"
            elif table_name == "Agreement Types" and count >= 20:
                status = "✅ Good"
            elif table_name == "Country Agreements" and count >= 200:
                status = "✅ Good"
            elif table_name == "Tariff Measures" and count >= 200000:
                status = "✅ Good"
            else:
                status = "⚠️ Low"
                
            table.add_row(table_name, f"{count:,}", status)
        except Exception as e:
            table.add_row(table_name, "Error", f"❌ {str(e)[:30]}")
    
    console.print(table)
    cursor.close()

def check_hts_codes_integrity(conn):
    """Check HTS codes integrity and ID ranges."""
    cursor = conn.cursor()
    
    try:
        # Check HTS code ID range
        cursor.execute("SELECT MIN(hts_code_id), MAX(hts_code_id), COUNT(*) FROM hts_codes;")
        result = cursor.fetchone()
        
        if result and result[0] is not None:
            min_id, max_id, count = result
            
            # Check for gaps in HTS code IDs (simplified approach)
            cursor.execute("SELECT COUNT(*) FROM hts_codes WHERE hts_code_id > %s;", (count,))
            gaps_result = cursor.fetchone()
            gaps = gaps_result[0] if gaps_result else 0
            
            # Check for duplicates
            cursor.execute("SELECT COUNT(*) FROM hts_codes GROUP BY hts_code_id HAVING COUNT(*) > 1;")
            duplicates_result = cursor.fetchone()
            duplicates = duplicates_result[0] if duplicates_result else 0
            
            # Check if IDs are sequential
            is_sequential = (max_id - min_id + 1) == count
            
            console.print(Panel(
                f"🔍 HTS Codes Analysis:\n"
                f"• Total HTS codes: {count:,}\n"
                f"• ID range: {min_id} to {max_id}\n"
                f"• Sequential IDs: {'✅ Yes' if is_sequential else '❌ No'}\n"
                f"• Duplicate IDs: {duplicates}",
                title="HTS Codes Integrity",
                border_style="green" if is_sequential and duplicates == 0 else "yellow"
            ))
        else:
            console.print("⚠️ No HTS codes found in database", style="yellow")
        
    except Exception as e:
        console.print(f"❌ HTS codes check failed: {e}", style="red")
    finally:
        cursor.close()

def check_tariff_measures_by_country(conn):
    """Check tariff measures distribution by importing country."""
    cursor = conn.cursor()
    
    try:
        cursor.execute("""
            SELECT 
                c.country,
                tm.import_country_id,
                COUNT(*) as measure_count
            FROM tariff_measures tm
            JOIN countries c ON tm.import_country_id = c.country_id
            GROUP BY c.country, tm.import_country_id
            ORDER BY measure_count DESC;
        """)
        
        results = cursor.fetchall()
        
        table = Table(title="🌍 Tariff Measures by Importing Country")
        table.add_column("Country", style="cyan")
        table.add_column("Country ID", style="green")
        table.add_column("Measures", style="yellow")
        
        for country, country_id, count in results:
            table.add_row(country, str(country_id), f"{count:,}")
        
        console.print(table)
        
    except Exception as e:
        console.print(f"❌ Tariff measures check failed: {e}", style="red")
    finally:
        cursor.close()

def check_agreement_types_by_country(conn):
    """Check agreement types distribution by importing country."""
    cursor = conn.cursor()
    
    try:
        cursor.execute("""
            SELECT 
                c.country,
                tm.import_country_id,
                COUNT(DISTINCT tm.agreement_type_id) as agreement_types_count
            FROM tariff_measures tm
            JOIN countries c ON tm.import_country_id = c.country_id
            GROUP BY c.country, tm.import_country_id
            ORDER BY agreement_types_count DESC;
        """)
        
        results = cursor.fetchall()
        
        table = Table(title="🤝 Agreement Types by Importing Country")
        table.add_column("Country", style="cyan")
        table.add_column("Country ID", style="green")
        table.add_column("Agreement Types", style="yellow")
        
        for country, country_id, count in results:
            table.add_row(country, str(country_id), str(count))
        
        console.print(table)
        
    except Exception as e:
        console.print(f"❌ Agreement types check failed: {e}", style="red")
    finally:
        cursor.close()

def check_foreign_key_integrity(conn):
    """Check foreign key relationships integrity."""
    cursor = conn.cursor()
    
    try:
        # Check for orphaned tariff measures
        cursor.execute("""
            SELECT COUNT(*) FROM tariff_measures tm
            LEFT JOIN hts_codes hc ON tm.hts_code_id = hc.hts_code_id
            WHERE hc.hts_code_id IS NULL;
        """)
        orphaned_measures = cursor.fetchone()[0]
        
        # Check for orphaned country agreements
        cursor.execute("""
            SELECT COUNT(*) FROM country_agreements ca
            LEFT JOIN countries c1 ON ca.import_country_id = c1.country_id
            LEFT JOIN countries c2 ON ca.export_country_id = c2.country_id
            WHERE c1.country_id IS NULL OR c2.country_id IS NULL;
        """)
        orphaned_agreements = cursor.fetchone()[0]
        
        console.print(Panel(
            f"🔗 Foreign Key Integrity:\n"
            f"• Orphaned tariff measures: {orphaned_measures}\n"
            f"• Orphaned country agreements: {orphaned_agreements}",
            title="Data Integrity",
            border_style="green" if orphaned_measures == 0 and orphaned_agreements == 0 else "red"
        ))
        
    except Exception as e:
        console.print(f"❌ Foreign key integrity check failed: {e}", style="red")
    finally:
        cursor.close()

def main():
    """Main database state check function."""
    console.print(Panel("🔍 Database State Checker", style="bold blue"))
    
    conn = get_db_connection()
    if not conn:
        return
    
    try:
        # Check table counts
        check_table_counts(conn)
        
        # Check HTS codes integrity
        check_hts_codes_integrity(conn)
        
        # Check tariff measures by country
        check_tariff_measures_by_country(conn)
        
        # Check agreement types by country
        check_agreement_types_by_country(conn)
        
        # Check foreign key integrity
        check_foreign_key_integrity(conn)
        
        console.print("\n✅ Database state check completed!", style="green")
        
    except Exception as e:
        console.print(f"❌ Database check failed: {e}", style="red")
        import traceback
        traceback.print_exc()
    finally:
        conn.close()

if __name__ == "__main__":
    main()
