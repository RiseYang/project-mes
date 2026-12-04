import json
import urllib.request

BASE = "http://127.0.0.1:8080/api"


def call(method, path, body=None, emp=None):
    data = None if body is None else json.dumps(body).encode("utf-8")
    req = urllib.request.Request(BASE + path, data=data, method=method)
    req.add_header("Content-Type", "application/json")
    if emp:
        req.add_header("X-Emp-Id", str(emp))
    with urllib.request.urlopen(req) as resp:
        payload = json.loads(resp.read().decode("utf-8"))
    if payload.get("code") != 0:
        raise SystemExit(path + " " + payload.get("message", ""))
    return payload["data"]


emp = call("GET", "/master/employees?page=1&size=20")["records"][0]
emp_id = emp["id"]
print("emp", emp["empCode"])

pattern = call("POST", "/master/patterns", {
    "patternCode": "J1B001",
    "patternName": "荷兰上衣",
    "garmentType": "JACKET",
})
product = call("POST", "/products", {
    "productCode": "J9001",
    "productName": "单西演示",
    "patternId": pattern["id"],
}, emp_id)
print("category", product["productCategory"])

call("POST", "/size-charts", {
    "patternId": pattern["id"],
    "chartName": "J1B001",
    "parts": [{"partCode": "A", "partNameCn": "半胸围", "tolerance": 1}],
    "items": [{
        "sizeCode": "42",
        "sizeName": "42",
        "bodyGroup": "R",
        "dropCm": 6,
        "dropLabel": "6R",
        "measures": {"A": 52.5},
    }],
})
rows = call("GET", "/size/lookup?patternCode=J1B001&sizeCode=42&dropLabel=6R")
print("lookup", rows[0]["measureCm"])

customer = call("POST", "/master/customers", {"customerCode": "C001", "customerName": "演示客户"})
order = call("POST", "/customer-orders", {
    "orderNo": "207722",
    "customerId": customer["id"],
    "productId": product["id"],
    "requestExFactory": "2020-01-01",
    "transportMode": "Sea",
    "lines": [{"sizeCode": "42", "qty": 2}],
})
production = call("POST", "/production-orders", {
    "customerOrderId": order["id"],
    "productionNo": "NO.455",
    "deliveryDate": "2020-01-01",
    "ownerEmpId": emp_id,
})
call("PUT", f"/production-orders/{production['id']}/size-lines", [
    {"sizeCode": "42", "dropLabel": "6R", "serialFrom": 2945, "serialTo": 2946, "qty": 2}
])
released = call("POST", f"/production-orders/{production['id']}/release")
print("serials", released["serialCount"])
process = [row for row in call("GET", "/master/processes?page=1&size=20")["records"] if row["processCode"] == "CUT"][0]
call("POST", f"/production-orders/{production['id']}/ranges", {
    "processId": process["id"], "serialFrom": 2945, "serialTo": 2946
}, emp_id)
trace = call("POST", "/scans", {"serialCode": "2946NO.455", "processCode": "CUT", "result": "OK"}, emp_id)
print("scanned", trace["serial"]["serialCode"], trace["order"]["status"])
overdue = call("GET", "/board")["overdue"]
print("overdue", any(row["productionNo"] == "NO.455" for row in overdue))
