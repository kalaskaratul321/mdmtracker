#!/usr/bin/env python3
"""One-off export of the PocketBase prototype data into the Spring Boot PostgreSQL schema.

Reads PocketBase's SQLite file (pb_data/data.db) and prints SQL for psql:

    python3 pb_to_postgres.py path/to/pb_data/data.db > import.sql
    psql "$DATABASE_URL" -v ON_ERROR_STOP=1 -f import.sql

Run it after Flyway has created the schema on an empty database (start the API once,
without MDM_BOOTSTRAP_OWNER_EMAIL). Everything runs in one transaction.

PocketBase ids are mapped to stable UUIDs (uuid5), so running it twice gives the same ids.
Prototype data is treated as non-production (ADR-009); review the output before importing.
"""
import sqlite3
import sys
import uuid

NAMESPACE = uuid.UUID("6f1c3f2e-0b7a-4a8e-9d55-7e0d1c2b3a49")

DEVICE_STATUS = {"pending enrollment": "PENDING_ENROLLMENT", "compliant": "COMPLIANT",
                 "non-compliant": "NON_COMPLIANT", "offline": "OFFLINE", "unknown": "UNKNOWN"}
COMMAND_ACTION = {"lock": "LOCK", "reboot": "REBOOT", "retire work profile": "RETIRE_WORK_PROFILE"}
COMMAND_STATE = {"awaiting approval": "AWAITING_APPROVAL", "queued": "QUEUED", "dispatched": "DISPATCHED",
                 "provider accepted": "PROVIDER_ACCEPTED", "device acknowledged": "ACKNOWLEDGED",
                 "succeeded": "SUCCEEDED", "failed": "FAILED", "expired": "EXPIRED"}
TRACKER_STATUS = {"not started": "NOT_STARTED", "in progress": "IN_PROGRESS", "blocked": "BLOCKED",
                  "done": "DONE", "open": "OPEN", "resolved": "RESOLVED"}
ROLES = {"owner", "admin", "security", "helpdesk", "auditor", "employee"}


def uid(pb_id):
    return str(uuid.uuid5(NAMESPACE, pb_id)) if pb_id else None


def lit(value):
    if value is None or value == "":
        return "NULL"
    if isinstance(value, bool):
        return "TRUE" if value else "FALSE"
    if isinstance(value, (int, float)):
        return str(int(value))
    return "'" + str(value).replace("'", "''") + "'"


def ts(value):
    # PocketBase stores "2026-01-02 03:04:05.678Z"
    return lit(value) + "::timestamptz" if value else "now()"


def enum(mapping, value, default, what, warnings):
    key = (value or "").strip().lower()
    if key in mapping:
        return mapping[key]
    warnings.append(f"{what}: unknown value {value!r}, using {default}")
    return default


def rows(db, table):
    try:
        return [dict(r) for r in db.execute(f'SELECT * FROM "{table}"')]
    except sqlite3.OperationalError:
        return []


def main(path):
    db = sqlite3.connect(f"file:{path}?mode=ro", uri=True)
    db.row_factory = sqlite3.Row
    out, warnings = ["BEGIN;"], []

    tenants = {t["id"]: t for t in rows(db, "mdm_tenants")}
    for t in tenants.values():
        out.append("INSERT INTO tenant (id, name, region, quota, created_at, updated_at) VALUES "
                   f"({lit(uid(t['id']))}, {lit(t['name'])}, {lit(t.get('region'))}, "
                   f"{lit(t.get('quota') or None)}, {ts(t.get('created'))}, {ts(t.get('updated'))});")

    owners = {}
    for u in rows(db, "users"):
        if u.get("tenant") not in tenants:
            warnings.append(f"user {u.get('email')}: no tenant, skipped")
            continue
        role = (u.get("role") or "").lower()
        if role not in ROLES:
            warnings.append(f"user {u.get('email')}: role {role!r} unknown, using employee")
            role = "employee"
        if role in ("owner", "admin"):
            owners.setdefault(u["tenant"], uid(u["id"]))
        out.append("INSERT INTO app_user (id, tenant_id, email, name, role, created_at, updated_at) VALUES "
                   f"({lit(uid(u['id']))}, {lit(uid(u['tenant']))}, {lit(u['email'].lower())}, "
                   f"{lit(u.get('name'))}, {lit(role.upper())}, {ts(u.get('created'))}, {ts(u.get('updated'))});")

    device_by_name = {}
    for d in rows(db, "mdm_devices"):
        device_by_name[(d["tenant"], d.get("name"))] = uid(d["id"])
        ownership = "BYOD" if (d.get("ownership") or "").upper() == "BYOD" else "CORPORATE"
        status = enum(DEVICE_STATUS, d.get("status"), "UNKNOWN", f"device {d.get('name')}", warnings)
        out.append("INSERT INTO device (id, tenant_id, name, model, platform, os, ownership, assigned_user, group_name, "
                   "status, last_seen, policy_name, created_at, updated_at) VALUES "
                   f"({lit(uid(d['id']))}, {lit(uid(d['tenant']))}, {lit(d.get('name') or d['id'])}, {lit(d.get('model'))}, "
                   f"{lit(d.get('platform') or 'Android')}, {lit(d.get('os'))}, {lit(ownership)}, {lit(d.get('assigned_user'))}, "
                   f"{lit(d.get('group_name'))}, {lit(status)}, {ts(d.get('last_seen')) if d.get('last_seen') else 'NULL'}, "
                   f"{lit(d.get('policy_name'))}, {ts(d.get('created'))}, {ts(d.get('updated'))});")

    # Drafts first, then published rows, so the immutability trigger never sees an update.
    for p in rows(db, "mdm_policies"):
        published = (p.get("status") or "") == "Published"
        out.append("INSERT INTO policy (id, tenant_id, name, description, platform, ownership, status, policy_version, "
                   "min_os, require_password, disable_camera, published_at, created_at, updated_at) VALUES "
                   f"({lit(uid(p['id']))}, {lit(uid(p['tenant']))}, {lit(p['name'])}, {lit(p.get('description'))}, "
                   f"'Android Enterprise', {lit('BYOD' if p.get('ownership') == 'BYOD' else 'CORPORATE')}, "
                   f"{lit('PUBLISHED' if published else 'DRAFT')}, {lit(p.get('version') or 1)}, "
                   f"{lit(min(30, max(10, int(p.get('min_os') or 14))))}, {lit(bool(p.get('require_password')))}, "
                   f"{lit(bool(p.get('disable_camera')))}, {ts(p.get('updated')) if published else 'NULL'}, "
                   f"{ts(p.get('created'))}, {ts(p.get('updated'))});")

    for c in rows(db, "mdm_commands"):
        device = device_by_name.get((c["tenant"], c.get("device_name")))
        requester = owners.get(c["tenant"])
        if not device or not requester:
            warnings.append(f"command {c['id']}: device {c.get('device_name')!r} or tenant admin not found, skipped")
            continue
        out.append("INSERT INTO device_command (id, tenant_id, device_id, device_name, action, reason, state, "
                   "requested_by, created_at, updated_at) VALUES "
                   f"({lit(uid(c['id']))}, {lit(uid(c['tenant']))}, {lit(device)}, {lit(c.get('device_name'))}, "
                   f"{lit(enum(COMMAND_ACTION, c.get('action'), 'LOCK', 'command action', warnings))}, "
                   f"{lit(c.get('reason') or 'Imported from prototype')}, "
                   f"{lit(enum(COMMAND_STATE, c.get('state'), 'AWAITING_APPROVAL', 'command state', warnings))}, "
                   f"{lit(requester)}, {ts(c.get('created'))}, {ts(c.get('updated'))});")

    for t in rows(db, "mdm_tracker"):
        out.append("INSERT INTO tracker_item (id, tenant_id, item_key, status, created_at, updated_at) VALUES "
                   f"({lit(uid(t['id']))}, {lit(uid(t['tenant']))}, {lit(t['key'])}, "
                   f"{lit(enum(TRACKER_STATUS, t.get('status'), 'OPEN', 'tracker status', warnings))}, "
                   f"{ts(t.get('created'))}, {ts(t.get('updated'))});")

    for a in rows(db, "mdm_audit"):
        out.append("INSERT INTO audit_event (id, tenant_id, actor, action, target, outcome, correlation_id, created_at) VALUES "
                   f"({lit(uid(a['id']))}, {lit(uid(a['tenant']))}, {lit(a.get('actor') or 'System')}, "
                   f"{lit(a.get('action') or 'Imported')}, {lit(a.get('target'))}, {lit(a.get('outcome') or 'Success')}, "
                   f"{lit(a.get('correlation'))}, {ts(a.get('created'))});")

    out.append("COMMIT;")
    print("\n".join(out))
    for w in warnings:
        print("warning: " + w, file=sys.stderr)


if __name__ == "__main__":
    if len(sys.argv) != 2:
        sys.exit("usage: pb_to_postgres.py path/to/pb_data/data.db > import.sql")
    main(sys.argv[1])
