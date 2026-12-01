import mysql.connector
from config import DB_CONFIG

def get_db():
    return mysql.connector.connect(**DB_CONFIG)

def query(sql, params=None, fetch=True):
    conn = get_db()
    cursor = conn.cursor(dictionary=True)
    cursor.execute(sql, params or ())
    if fetch:
        result = cursor.fetchall()
    else:
        conn.commit()
        result = cursor.lastrowid
    cursor.close()
    conn.close()
    return result