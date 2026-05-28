import csv
import re
import os

RESTAURANTS_CSV = "restaurants.csv"
MENUS_CSV = "restaurant-menus.csv"
OUTPUT_SQL = "_kaggle_data.sql"
MAX_RESTAURANTS = 200

def esc(value):
    if value is None or str(value).strip() == "" or str(value).strip().lower() == "nan":
        return "NULL"
    s = str(value).strip()
    s = s.replace("\\", "\\\\")
    s = s.replace("'", "''")
    s = s.replace("\n", " ").replace("\r", "")
    return f"'{s}'"

def clean_price(raw):
    if not raw or str(raw).strip().lower() in ("", "nan"):
        return "NULL"
    numeric = re.sub(r"[^\d.]", "", str(raw).strip())
    if not numeric:
        return "NULL"
    try:
        val = float(numeric)
        if val < 0.5 or val > 200:
            return "NULL"
        return f"{val:.2f}"
    except ValueError:
        return "NULL"

def clean_score(raw):
    if not raw or str(raw).strip().lower() in ("", "nan"):
        return "NULL"
    try:
        return f"{float(raw):.1f}"
    except ValueError:
        return "NULL"

def clean_int(raw):
    if not raw or str(raw).strip().lower() in ("", "nan"):
        return "NULL"
    try:
        return str(int(float(raw)))
    except ValueError:
        return "NULL"

def main():
    for f in (RESTAURANTS_CSV, MENUS_CSV):
        if not os.path.exists(f):
            print(f"ERROR: '{f}' not found.")
            return

    restaurants_by_id = {}
    with open(RESTAURANTS_CSV, encoding="utf-8", errors="replace") as f:
        for row in csv.DictReader(f):
            rid = row.get("id", "").strip()
            if rid and rid.lower() != "nan":
                restaurants_by_id[rid] = row

    ids_with_menus = set()
    with open(MENUS_CSV, encoding="utf-8", errors="replace") as f:
        for row in csv.DictReader(f):
            rid = row.get("restaurant_id", "").strip()
            if rid:
                ids_with_menus.add(rid)

    selected_ids = [rid for rid in restaurants_by_id if rid in ids_with_menus][:MAX_RESTAURANTS]
    selected_set = set(selected_ids)

    menu_rows = []
    with open(MENUS_CSV, encoding="utf-8", errors="replace") as f:
        for row in csv.DictReader(f):
            if row.get("restaurant_id", "").strip() in selected_set:
                menu_rows.append(row)

    print(f"Restaurants: {len(selected_ids)}")
    print(f"Menu items:  {len(menu_rows)}")

    with open(OUTPUT_SQL, "w", encoding="utf-8") as out:
        out.write("USE forkboxd;\n\n")
        out.write("SET FOREIGN_KEY_CHECKS = 0;\n")
        out.write("TRUNCATE TABLE reviews;\n")
        out.write("TRUNCATE TABLE meal_logs;\n")
        out.write("TRUNCATE TABLE menu_items;\n")
        out.write("TRUNCATE TABLE restaurants;\n")
        out.write("SET FOREIGN_KEY_CHECKS = 1;\n\n")

        out.write("INSERT INTO restaurants (restaurant_id, name, categories, price_range, score, ratings, full_address) VALUES\n")
        rows_sql = []
        for rid in selected_ids:
            r = restaurants_by_id[rid]
            rows_sql.append(
                f"  ({rid}, {esc(r.get('name'))}, {esc(r.get('category'))}, "
                f"{esc(r.get('price_range'))}, {clean_score(r.get('score'))}, "
                f"{clean_int(r.get('ratings'))}, {esc(r.get('full_address'))})"
            )
        out.write(",\n".join(rows_sql) + ";\n\n")

        BATCH = 500
        for i in range(0, len(menu_rows), BATCH):
            batch = menu_rows[i:i + BATCH]
            items_sql = []
            for m in batch:
                rid   = m.get("restaurant_id", "").strip()
                section = esc(m.get("category"))
                name  = esc(m.get("name"))
                desc  = esc(m.get("description"))
                price = clean_price(m.get("price"))
                if not rid or name == "NULL":
                    continue
                items_sql.append(f"  ({rid}, {section}, {name}, {desc}, {price})")
            if items_sql:
                out.write("INSERT INTO menu_items (restaurant_id, menu_section, item_name, description, price) VALUES\n")
                out.write(",\n".join(items_sql) + ";\n\n")

    print(f"Written to {OUTPUT_SQL}")

if __name__ == "__main__":
    main()