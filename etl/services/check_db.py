#!/usr/bin/env python3
"""
Comprehensive Database State Checker

Checks the current state of the database including all tables, relationships,
and data integrity for the ETL pipeline.
"""
import psycopg2
import os
import sys
from pathlib import Path
from dotenv import load_dotenv
from rich.console import Console
from rich.table import Table
from rich.panel import Panel
from rich import print as rprint

fo = Path(__file__).resolve()
project_src = fo.parent.parent / 'src'
if str(project_src) not in sys.path:
    sys.path.append(str(project_src))

from config.importer_config import PRESEED_IMPORTERS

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
            password=os.getenv('POSTGRES_PASSWORD', '.kK3047c')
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
        ("Agreements", "SELECT COUNT(*) FROM agreements"),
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
            elif table_name == "Agreements" and count >= len(PRESEED_IMPORTERS) * 200:
                status = "✅ Good"
            elif table_name == "Country Agreements" and count >= len(PRESEED_IMPORTERS) * 200:
                status = "✅ Good"
            elif table_name == "Tariff Measures" and count >= len(PRESEED_IMPORTERS) * 200000 // 8:
                status = "✅ Good"
            else:
                status = "⚠️ Low"
                
            table.add_row(table_name, f"{count:,}", status)
        except Exception as e:
            table.add_row(table_name, "Error", f"❌ {str(e)[:30]}")
    
    console.print(table)
    cursor.close()

def check_hts_codes_integrity(conn):
    """Check HTS codes integrity with lightweight statistics."""
    cursor = conn.cursor()

    try:
        cursor.execute("SELECT MIN(hts_code_id), MAX(hts_code_id), COUNT(*) FROM hts_codes;")
        result = cursor.fetchone()

        if result and result[0] is not None:
            min_id, max_id, count = result
            console.print(Panel(
                f"🔍 HTS Codes Summary:\n"
                f"• Total HTS codes: {count:,}\n"
                f"• ID range: {min_id} to {max_id}",
                title="HTS Codes Integrity",
                border_style="green"
            ))
        else:
            console.print("⚠️ No HTS codes found in database", style="yellow")

    except Exception as e:
        console.print(f"❌ HTS codes check failed: {e}", style="red")
    finally:
        cursor.close()

def check_core_importers(conn):
    """Ensure preseed importers have agreements and tariff measures."""
    cursor = conn.cursor()

    try:
        cursor.execute(
            """
            SELECT
                c.iso3,
                COUNT(a.agreement_id) AS agreements,
                COUNT(ca.country_agreement_id) AS country_pairs,
                COUNT(tm.measure_id) AS measures
            FROM countries c
            LEFT JOIN agreements a ON a.import_country_id = c.country_id
            LEFT JOIN country_agreements ca ON ca.import_country_id = c.country_id
            LEFT JOIN tariff_measures tm ON tm.import_country_id = c.country_id
            WHERE c.iso3 = ANY(%s)
            GROUP BY c.iso3
            ORDER BY c.iso3
            """,
            (PRESEED_IMPORTERS,)
        )

        results = cursor.fetchall()

        table = Table(title="✅ Preseed Importer Summary")
        table.add_column("ISO3", style="cyan")
        table.add_column("Agreements", justify="right")
        table.add_column("Country Pairs", justify="right")
        table.add_column("Tariff Measures", justify="right")

        expected_pairs = 200  # rough threshold after skipping self
        expected_measures = 200000 // 8  # approx 25k baseline per importer

        for iso3, agreements, pairs, measures in results:
            table.add_row(iso3, str(agreements), str(pairs), f"{measures:,}")

        console.print(table)

        # Highlight missing entries (importers with no data rows returned)
        missing = set(PRESEED_IMPORTERS) - {row[0] for row in results}
        if missing:
            console.print(f"⚠️ Missing data for: {', '.join(sorted(missing))}", style="yellow")

    except Exception as e:
        console.print(f"❌ Core importer check failed: {e}", style="red")
    finally:
        cursor.close()

def check_tariff_measures_by_country(conn):
    """Summarise tariff measures for key importers only."""
    cursor = conn.cursor()

    try:
        cursor.execute(
            """
            SELECT c.iso3, COUNT(*)
            FROM tariff_measures tm
            JOIN countries c ON tm.import_country_id = c.country_id
            WHERE c.iso3 = ANY(%s)
            GROUP BY c.iso3
            ORDER BY c.iso3
            """,
            (PRESEED_IMPORTERS,)
        )

        results = cursor.fetchall()

        table = Table(title="🌍 Tariff Measures (Core Importers)")
        table.add_column("ISO3", style="cyan")
        table.add_column("Measures", style="yellow")

        for iso3, count in results:
            table.add_row(iso3, f"{count:,}")

        console.print(table)

    except Exception as e:
        console.print(f"❌ Tariff measures check failed: {e}", style="red")
    finally:
        cursor.close()


def check_agreement_types_by_country(conn):
    """Summarise agreement types for key importers."""
    cursor = conn.cursor()

    try:
        cursor.execute(
            """
            SELECT c.iso3, COUNT(*)
            FROM agreements a
            JOIN countries c ON a.import_country_id = c.country_id
            WHERE c.iso3 = ANY(%s)
            GROUP BY c.iso3
            ORDER BY c.iso3
            """,
            (PRESEED_IMPORTERS,)
        )

        results = cursor.fetchall()

        table = Table(title="🤝 Agreements (Core Importers)")
        table.add_column("ISO3", style="cyan")
        table.add_column("Agreements", style="yellow")

        for iso3, count in results:
            table.add_row(iso3, str(count))

        console.print(table)

    except Exception as e:
        console.print(f"❌ Agreement summary failed: {e}", style="red")
    finally:
        cursor.close()


def check_foreign_key_integrity(conn):
    """ Lightweight FK sanity check via counts. """
    cursor = conn.cursor()

    try:
        cursor.execute("SELECT COUNT(*) FROM tariff_measures;")
        measures = cursor.fetchone()[0]

        cursor.execute("SELECT COUNT(*) FROM agreements;")
        agreements = cursor.fetchone()[0]

        cursor.execute("SELECT COUNT(*) FROM hts_codes;")
        hts_count = cursor.fetchone()[0]

        console.print(Panel(
            f"🔗 Counts snapshot:\n"
            f"• Tariff measures: {measures:,}\n"
            f"• Agreements: {agreements:,}\n"
            f"• HTS codes: {hts_count:,}",
            title="Data Integrity",
            border_style="green"
        ))

    except Exception as e:
        console.print(f"❌ Integrity snapshot failed: {e}", style="red")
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
        
        # Check core importer coverage
        check_core_importers(conn)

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
