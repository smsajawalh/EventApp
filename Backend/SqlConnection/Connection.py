import mysql.connector
db = mysql.connector.connect(
    host="localhost",
    user="root",
    password="1432",
    database="event_app"
)
if db.is_connected():
    print("Connected to the database")
    db.close()

