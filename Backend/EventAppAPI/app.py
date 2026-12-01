from flask import Flask, request, jsonify, send_from_directory
from werkzeug.security import generate_password_hash, check_password_hash
from werkzeug.utils import secure_filename
import mysql.connector
import os
import time
from datetime import datetime
from db import query
from config import MAX_CONTENT_LENGTH, UPLOAD_FOLDER, ALLOWED_IMAGE_EXT, ALLOWED_VIDEO_EXT, SERVER_BASE_URL

app = Flask(__name__)
app.config["MAX_CONTENT_LENGTH"] = MAX_CONTENT_LENGTH

# ==========================================
# HELPERS
# ==========================================
def ok(data=None, code=200):
    return jsonify({"success": True, "data": data}), code

def err(msg, code=400):
    return jsonify({"success": False, "error": msg}), code

def allowed_file(filename, allowed_set):
    return '.' in filename and filename.rsplit('.', 1)[1].lower() in allowed_set

def clean_date_for_mysql(date_string):
    """Safely converts Android date strings to MySQL DATETIME format."""
    if not date_string or date_string == "null" or date_string == "":
        return None
    try:
        if "," in date_string:
            dt = datetime.strptime(date_string, "%a, %d %b %Y %H:%M:%S %Z")
            return dt.strftime("%Y-%m-%d %H:%M:%S")
        elif "T" in date_string:
            dt = datetime.strptime(date_string.split(".")[0], "%Y-%m-%dT%H:%M:%S")
            return dt.strftime("%Y-%m-%d %H:%M:%S")
        else:
            return date_string
    except Exception as e:
        print(f"Date parsing failed for {date_string}: {e}")
        return None

# ==========================================
# BASIC & AUTH
# ==========================================

@app.route("/api/ping")
def ping():
    return ok({"status": "connected successfully"})

@app.route("/api/signup", methods=["POST"])
def signup():
    d = request.get_json() or {}
    name     = (d.get("name") or "").strip()
    email    = (d.get("email") or "").strip().lower()
    password = d.get("password") or ""
    contact  = d.get("contact")
    address  = d.get("address")

    if not name or not email or not password:
        return err("Validation Error: name, email, and password are required.")
    if len(password) < 6:
        return err("Validation Error: Password must be at least 6 characters long.")

    if query("SELECT id FROM user WHERE email=%s", (email,)):
        return err("Conflict: This email is already registered.", 409)

    pw_hash = generate_password_hash(password)
    try:
        new_id = query(
            "INSERT INTO user (name, contact, email, password, address) "
            "VALUES (%s,%s,%s,%s,%s)",
            (name, contact, email, pw_hash, address),
            fetch=False,
        )
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)

    return ok({"id": new_id, "name": name, "email": email}, 201)

@app.route("/api/login", methods=["POST"])
def login():
    d = request.get_json() or {}
    email    = (d.get("email") or "").strip().lower()
    password = d.get("password") or ""
    
    if not email or not password:
        return err("Validation Error: email and password are required.")

    rows = query("SELECT id, name, email, password FROM user WHERE email=%s", (email,))
    if not rows:
        return err("Auth Error: Invalid email or password.", 401)
    
    user = rows[0]
    if not check_password_hash(user["password"], password):
        return err("Auth Error: Invalid email or password.", 401)

    return ok({
        "user_id": user["id"],
        "name":    user["name"],
        "email":   user["email"],
        "token":   f"user-{user['id']}",
    })


# ==========================================
# USER PROFILE & SETTINGS
# ==========================================

@app.route("/api/profile/<int:user_id>", methods=["GET"])
def get_profile(user_id):
    rows = query("SELECT id, name, contact, email, address, created_at FROM user WHERE id = %s", (user_id,))
    if not rows:
        return err("Not Found: User does not exist.", 404)
    return ok(rows[0])

@app.route("/api/profile/<int:user_id>", methods=["PUT"])
def update_profile(user_id):
    d = request.get_json() or {}
    fields = []
    params = []
    allowed_fields = ["name", "contact", "address"]
    
    for field in allowed_fields:
        if field in d:
            val = d[field]
            if val == "":
                val = None
            fields.append(f"{field} = %s")
            params.append(val)
            
    if not fields:
        return err("Validation Error: No valid fields to update.")
        
    params.append(user_id)
    sql = f"UPDATE user SET {', '.join(fields)} WHERE id = %s"
    
    try:
        query(sql, tuple(params), fetch=False)
        return ok({"message": "Profile updated successfully."})
    except mysql.connector.Error as e:
        print(f"DEBUG UPDATE PROFILE ERROR: {e}")
        return err(f"Database Error: {e}", 500)

@app.route("/api/profile/<int:user_id>", methods=["DELETE"])
def delete_user(user_id):
    if not query("SELECT id FROM user WHERE id = %s", (user_id,)):
        return err("Not Found: User does not exist.", 404)

    try:
        query("DELETE FROM user WHERE id = %s", (user_id,), fetch=False)
        return ok({"message": "User and all related data deleted successfully."})
    except mysql.connector.Error as e:
        print(f"DEBUG DELETE USER ERROR: {e}")
        return err(f"Database Error: {e}", 500)


# ==========================================
# EVENTS (User Isolated)
# ==========================================

@app.route("/api/events", methods=["POST"])
def create_event():
    d = request.get_json() or {}
    title = d.get("title")
    owner_id = d.get("owner_id")
    start_date = clean_date_for_mysql(d.get("start_date"))
    end_date = clean_date_for_mysql(d.get("end_date"))
    type_of_event = d.get("type_of_event")

    if not title or not owner_id or not start_date:
        return err("Validation Error: title, owner_id, and start_date are required.")

    try:
        new_id = query(
            "INSERT INTO event (title, owner_id, start_date, end_date, type_of_event) "
            "VALUES (%s, %s, %s, %s, %s)",
            (title, owner_id, start_date, end_date, type_of_event),
            fetch=False
        )
        return ok({"id": new_id, "message": "Event created successfully."}, 201)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/events", methods=["GET"])
def get_all_events():
    user_id = request.args.get("user_id")
    
    if not user_id:
        return err("Validation Error: user_id is required to fetch events.")

    try:
        sql = """
            SELECT e.*, u.name AS owner_name 
            FROM event e 
            JOIN user u ON e.owner_id = u.id 
            WHERE e.owner_id = %s
            ORDER BY e.start_date DESC
        """
        events = query(sql, (user_id,))
        return ok(events)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/events/<int:event_id>", methods=["GET"])
def get_single_event(event_id):
    try:
        sql = """
            SELECT e.*, u.name AS owner_name 
            FROM event e 
            JOIN user u ON e.owner_id = u.id 
            WHERE e.id = %s
        """
        rows = query(sql, (event_id,))
        if not rows:
            return err("Not Found: Event does not exist.", 404)
        
        event = rows[0]
        event["tasks"] = query("SELECT * FROM task WHERE event_id = %s", (event_id,))
        event["resources"] = query("SELECT * FROM resource WHERE event_id = %s", (event_id,))
        event["contributions"] = query("SELECT * FROM contribution WHERE event_id = %s", (event_id,))
        event["pictures"] = query("SELECT * FROM picture WHERE event_id = %s", (event_id,))
        event["videos"] = query("SELECT * FROM video WHERE event_id = %s", (event_id,))
        
        return ok(event)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/events/<int:event_id>", methods=["PUT"])
def update_event(event_id):
    d = request.get_json() or {}
    
    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)

    fields = []
    params = []
    
    for field in ["title", "type_of_event"]:
        if field in d:
            fields.append(f"{field} = %s")
            params.append(d[field] if d[field] != "" else None)
            
    for field in ["start_date", "end_date"]:
        if field in d:
            fields.append(f"{field} = %s")
            params.append(clean_date_for_mysql(d[field]))

    if not fields:
        return err("Validation Error: No valid fields provided to update.")
        
    params.append(event_id)
    sql = f"UPDATE event SET {', '.join(fields)} WHERE id = %s"
    
    try:
        query(sql, tuple(params), fetch=False)
        return ok({"message": "Event updated successfully."})
    except mysql.connector.Error as e:
        print(f"DEBUG UPDATE EVENT ERROR: {e}")
        return err(f"Database Error: {e}", 500)


@app.route("/api/events/<int:event_id>", methods=["DELETE"])
def delete_event(event_id):
    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)
    try:
        query("DELETE FROM event WHERE id = %s", (event_id,), fetch=False)
        return ok({"message": "Event deleted successfully."})
    except mysql.connector.Error as e:
        return err(f"Database Error: Cannot delete event. {e}", 500)


# ==========================================
# TASKS (User Isolated)
# ==========================================

@app.route("/api/events/<int:event_id>/tasks", methods=["POST"])
def create_task(event_id):
    d = request.get_json() or {}
    title = d.get("title")
    assigned_to = d.get("assigned_to")
    deadline = clean_date_for_mysql(d.get("deadline"))
    
    if not title:
        return err("Validation Error: Task title is required.")

    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)

    try:
        new_id = query(
            "INSERT INTO task (event_id, title, assigned_to, deadline) "
            "VALUES (%s, %s, %s, %s)",
            (event_id, title, assigned_to, deadline),
            fetch=False
        )
        return ok({"id": new_id, "message": "Task created successfully."}, 201)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/tasks/my-tasks", methods=["GET"])
def get_my_tasks():
    user_id = request.args.get("user_id")
    
    if not user_id:
        return err("Validation Error: user_id is required.")

    try:
        sql = """
            SELECT t.*, e.title AS event_title, u.name AS assigned_to_name 
            FROM task t 
            JOIN event e ON t.event_id = e.id
            LEFT JOIN user u ON t.assigned_to = u.id 
            WHERE t.assigned_to = %s
            ORDER BY t.deadline ASC
        """
        tasks = query(sql, (user_id,))
        return ok(tasks)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/events/<int:event_id>/tasks", methods=["GET"])
def get_event_tasks(event_id):
    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)
        
    sql = """
        SELECT t.*, u.name AS assigned_to_name 
        FROM task t 
        LEFT JOIN user u ON t.assigned_to = u.id 
        WHERE t.event_id = %s
        ORDER BY t.created_at ASC
    """
    tasks = query(sql, (event_id,))
    return ok(tasks)


@app.route("/api/tasks/<int:task_id>", methods=["PUT"])
def update_task(task_id):
    d = request.get_json() or {}
    
    if not query("SELECT id FROM task WHERE id = %s", (task_id,)):
        return err("Not Found: Task does not exist.", 404)

    fields = []
    params = []
    
    for field in ["title", "status"]:
        if field in d:
            fields.append(f"{field} = %s")
            params.append(d[field] if d[field] != "" else None)
            
    if "assigned_to" in d:
        fields.append("assigned_to = %s")
        params.append(d["assigned_to"] if d["assigned_to"] != "" else None)
        
    if "deadline" in d:
        fields.append("deadline = %s")
        params.append(clean_date_for_mysql(d["deadline"]))

    if not fields:
        return err("Validation Error: No valid fields provided to update.")
        
    params.append(task_id)
    sql = f"UPDATE task SET {', '.join(fields)} WHERE id = %s"
    
    try:
        query(sql, tuple(params), fetch=False)
        return ok({"message": "Task updated successfully."})
    except mysql.connector.Error as e:
        print(f"DEBUG UPDATE TASK ERROR: {e}")
        return err(f"Database Error: {e}", 500)


@app.route("/api/tasks/<int:task_id>", methods=["DELETE"])
def delete_task(task_id):
    if not query("SELECT id FROM task WHERE id = %s", (task_id,)):
        return err("Not Found: Task does not exist.", 404)
    try:
        query("DELETE FROM task WHERE id = %s", (task_id,), fetch=False)
        return ok({"message": "Task deleted successfully."})
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


# ==========================================
# CONTRIBUTIONS
# ==========================================

@app.route("/api/events/<int:event_id>/contributions", methods=["POST"])
def create_contribution(event_id):
    d = request.get_json() or {}
    contributor_name = d.get("contributor_name")
    amount = d.get("amount")
    currency = d.get("currency", "PKR")
    
    contributor_contact = d.get("contributor_contact")
    contributor_user_id = d.get("contributor_user_id")
    comment = d.get("comment")
    paid_at = clean_date_for_mysql(d.get("paid_at"))
    
    if not contributor_name or not amount:
        return err("Validation Error: contributor_name and amount are required.")

    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)

    try:
        new_id = query(
            "INSERT INTO contribution (event_id, contributor_name, contributor_contact, contributor_user_id, amount, currency, comment, paid_at) "
            "VALUES (%s, %s, %s, %s, %s, %s, %s, %s)",
            (event_id, contributor_name, contributor_contact, contributor_user_id, amount, currency, comment, paid_at),
            fetch=False
        )
        return ok({"id": new_id, "message": "Contribution recorded successfully."}, 201)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/events/<int:event_id>/contributions", methods=["GET"])
def get_event_contributions(event_id):
    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)
        
    sql = "SELECT * FROM contribution WHERE event_id = %s ORDER BY created_at DESC"
    contributions = query(sql, (event_id,))
    return ok(contributions)


@app.route("/api/contributions/<int:contrib_id>/verify", methods=["PUT"])
def verify_contribution(contrib_id):
    d = request.get_json() or {}
    new_status = d.get("verified_status")
    
    if new_status not in ["verified", "unverified"]:
        return err("Validation Error: verified_status must be 'verified' or 'unverified'.")
        
    if not query("SELECT id FROM contribution WHERE id = %s", (contrib_id,)):
        return err("Not Found: Contribution does not exist.", 404)
        
    try:
        query(
            "UPDATE contribution SET verified_status = %s WHERE id = %s",
            (new_status, contrib_id),
            fetch=False
        )
        return ok({"message": f"Contribution marked as {new_status}."})
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)

@app.route("/api/contributions/<int:contrib_id>", methods=["DELETE"])
def delete_contribution(contrib_id):
    if not query("SELECT id FROM contribution WHERE id = %s", (contrib_id,)):
        return err("Not Found: Contribution does not exist.", 404)
    try:
        query("DELETE FROM contribution WHERE id = %s", (contrib_id,), fetch=False)
        return ok({"message": "Contribution deleted successfully."})
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


# ==========================================
# RESOURCES
# ==========================================

@app.route("/api/events/<int:event_id>/resources", methods=["POST"])
def create_resource(event_id):
    d = request.get_json() or {}
    name = d.get("name")
    quantity = d.get("quantity", 1)
    unit = d.get("unit")
    status = d.get("status", "needed")
    provider_name = d.get("provider_name")
    provided_by = d.get("provided_by")
    
    if not name:
        return err("Validation Error: Resource name is required.")

    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)

    try:
        new_id = query(
            "INSERT INTO resource (event_id, name, quantity, unit, status, provider_name, provided_by) "
            "VALUES (%s, %s, %s, %s, %s, %s, %s)",
            (event_id, name, quantity, unit, status, provider_name, provided_by),
            fetch=False
        )
        return ok({"id": new_id, "message": "Resource added successfully."}, 201)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


@app.route("/api/events/<int:event_id>/resources", methods=["GET"])
def get_event_resources(event_id):
    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)
        
    sql = "SELECT * FROM resource WHERE event_id = %s ORDER BY created_at ASC"
    resources = query(sql, (event_id,))
    return ok(resources)


@app.route("/api/resources/<int:resource_id>/status", methods=["PUT"])
def update_resource_status(resource_id):
    d = request.get_json() or {}
    new_status = d.get("status")
    
    if new_status not in ["needed", "provided"]:
        return err("Validation Error: status must be 'needed' or 'provided'.")
        
    if not query("SELECT id FROM resource WHERE id = %s", (resource_id,)):
        return err("Not Found: Resource does not exist.", 404)
        
    try:
        query(
            "UPDATE resource SET status = %s WHERE id = %s",
            (new_status, resource_id),
            fetch=False
        )
        return ok({"message": f"Resource marked as {new_status}."})
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)

@app.route("/api/resources/<int:resource_id>", methods=["DELETE"])
def delete_resource(resource_id):
    if not query("SELECT id FROM resource WHERE id = %s", (resource_id,)):
        return err("Not Found: Resource does not exist.", 404)
    try:
        query("DELETE FROM resource WHERE id = %s", (resource_id,), fetch=False)
        return ok({"message": "Resource deleted successfully."})
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


# ==========================================
# MEDIA UPLOADS (PICTURES & VIDEOS)
# ==========================================

@app.route("/api/events/<int:event_id>/upload/<media_type>", methods=["POST"])
def upload_media(event_id, media_type):
    if media_type not in ["picture", "video"]:
        return err("Validation Error: media_type must be 'picture' or 'video'.")

    if not query("SELECT id FROM event WHERE id = %s", (event_id,)):
        return err("Not Found: Event does not exist.", 404)

    if 'file' not in request.files:
        return err("Validation Error: No file part in the request.")
    
    file = request.files['file']
    if file.filename == '':
        return err("Validation Error: No selected file.")
        
    if media_type == "picture" and not allowed_file(file.filename, ALLOWED_IMAGE_EXT):
        return err(f"Validation Error: Allowed image types are {', '.join(ALLOWED_IMAGE_EXT)}.")
    if media_type == "video" and not allowed_file(file.filename, ALLOWED_VIDEO_EXT):
        return err(f"Validation Error: Allowed video types are {', '.join(ALLOWED_VIDEO_EXT)}.")

    taken_by_user_id = request.form.get("taken_by_user_id", "unknown")
    
    original_name = secure_filename(file.filename)
    ext = original_name.rsplit('.', 1)[1].lower()
    base_name = original_name.rsplit('.', 1)[0]
    timestamp = int(time.time())
    
    new_filename = f"{event_id}-{taken_by_user_id}-{timestamp}-{base_name}.{ext}"
    
    event_dir = os.path.join(UPLOAD_FOLDER, "events", str(event_id))
    os.makedirs(event_dir, exist_ok=True)
    file_path = os.path.join(event_dir, new_filename)
    file.save(file_path)
    
    db_link = f"{SERVER_BASE_URL}/uploads/events/{event_id}/{new_filename}"
    
    title = request.form.get("title", "Untitled")
    captured_at = clean_date_for_mysql(request.form.get("captured_at"))
    
    duration_raw = request.form.get("duration_seconds")
    duration_seconds = None
    if duration_raw and duration_raw != "" and duration_raw != "null":
        try:
            duration_seconds = int(duration_raw)
        except ValueError:
            duration_seconds = None

    try:
        if media_type == "picture":
            new_id = query(
                "INSERT INTO picture (event_id, title, location_link, taken_by_user_id, captured_at) "
                "VALUES (%s, %s, %s, %s, %s)",
                (event_id, title, db_link, taken_by_user_id, captured_at),
                fetch=False
            )
        else:
            new_id = query(
                "INSERT INTO video (event_id, title, location_link, taken_by_user_id, captured_at, duration_seconds) "
                "VALUES (%s, %s, %s, %s, %s, %s)",
                (event_id, title, db_link, taken_by_user_id, captured_at, duration_seconds),
                fetch=False
            )
            
        return ok({
            "id": new_id, 
            "message": f"{media_type.capitalize()} uploaded successfully.", 
            "location_link": db_link
        }, 201)
    except mysql.connector.Error as e:
        print(f"DEBUG MEDIA UPLOAD ERROR: {e}")
        return err(f"Database Error: {e}", 500)


# ==========================================
# FETCH ALL MEDIA FOR A USER (For Media Tab)
# ==========================================

@app.route("/api/media/all", methods=["GET"])
def get_all_user_media():
    user_id = request.args.get("user_id")
    
    if not user_id:
        return err("Validation Error: user_id is required.")

    try:
        sql_pictures = """
            SELECT p.id, p.title, p.location_link, p.uploaded_at, 'picture' AS media_type, e.title AS event_title
            FROM picture p
            JOIN event e ON p.event_id = e.id
            WHERE e.owner_id = %s
        """
        pictures = query(sql_pictures, (user_id,))
        
        sql_videos = """
            SELECT v.id, v.title, v.location_link, v.uploaded_at, 'video' AS media_type, e.title AS event_title
            FROM video v
            JOIN event e ON v.event_id = e.id
            WHERE e.owner_id = %s
        """
        videos = query(sql_videos, (user_id,))
        
        all_media = pictures + videos
        all_media.sort(key=lambda x: x['uploaded_at'], reverse=True)
        
        return ok(all_media)
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


# ==========================================
# DELETE MEDIA (PICTURE & VIDEO)
# ==========================================

@app.route("/api/media/<media_type>/<int:media_id>", methods=["DELETE"])
def delete_media(media_type, media_id):
    if media_type not in ["picture", "video"]:
        return err("Invalid media type.", 400)
    
    table = "picture" if media_type == "picture" else "video"
    
    rows = query(f"SELECT location_link FROM {table} WHERE id = %s", (media_id,))
    if not rows:
        return err("Not Found: Media does not exist.", 404)
    
    # Try to delete the physical file from the disk
    try:
        file_url = rows[0]["location_link"]
        if "/uploads/" in file_url:
            relative = file_url.split("/uploads/")[1]
            abs_path = os.path.join(UPLOAD_FOLDER, relative)
            if os.path.exists(abs_path):
                os.remove(abs_path)
    except Exception as e:
        print(f"DEBUG FILE DELETE ERROR: {e}")
    
    try:
        query(f"DELETE FROM {table} WHERE id = %s", (media_id,), fetch=False)
        return ok({"message": f"{media_type.capitalize()} deleted successfully."})
    except mysql.connector.Error as e:
        return err(f"Database Error: {e}", 500)


# ==========================================
# SERVE MEDIA (FOR DIRECT URL ACCESS)
# ==========================================
@app.route('/uploads/<path:filename>')
def serve_uploads(filename):
    return send_from_directory(UPLOAD_FOLDER, filename)


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=5000, debug=True)