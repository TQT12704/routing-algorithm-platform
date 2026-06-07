# API Documentation

## Base URL
```
http://localhost:8080/api
```

## Endpoints

### 1. Health Check

Kiểm tra trạng thái của server.

**Endpoint:** `GET /algorithm/health`

**Response:**
```
200 OK
"Routing Algorithm Platform is running!"
```

---

### 2. Execute Algorithm

Thực thi thuật toán định tuyến trên đồ thị.

**Endpoint:** `POST /algorithm/execute`

**Request Headers:**
```
Content-Type: application/json
```

**Request Body:**
```json
{
  "nodes": [
    {
      "id": "A",
      "x": 150,
      "y": 200
    },
    {
      "id": "B",
      "x": 350,
      "y": 100
    },
    {
      "id": "C",
      "x": 350,
      "y": 300
    }
  ],
  "edges": [
    {
      "from": "A",
      "to": "B",
      "weight": 4
    },
    {
      "from": "A",
      "to": "C",
      "weight": 2
    },
    {
      "from": "B",
      "to": "C",
      "weight": 1
    }
  ],
  "startNode": "A",
  "endNode": "C",
  "algorithm": "bellman-ford"
}
```

**Parameters:**

| Field | Type | Required | Description |
|-------|------|----------|-------------|
| nodes | Array<Node> | Yes | Danh sách các đỉnh của đồ thị |
| edges | Array<Edge> | Yes | Danh sách các cạnh của đồ thị |
| startNode | String | Yes | Đỉnh bắt đầu |
| endNode | String | Yes | Đỉnh kết thúc |
| algorithm | String | Yes | Tên thuật toán: "bellman-ford" hoặc "floyd-warshall" |

**Node Object:**
```json
{
  "id": "A",        // Tên đỉnh (unique)
  "x": 150,         // Tọa độ X (cho visualization)
  "y": 200          // Tọa độ Y (cho visualization)
}
```

**Edge Object:**
```json
{
  "from": "A",      // Đỉnh xuất phát
  "to": "B",        // Đỉnh đích
  "weight": 4       // Trọng số cạnh
}
```

**Response:**
```json
{
  "algorithmName": "Bellman-Ford",
  "startNode": "A",
  "endNode": "C",
  "steps": [
    {
      "stepNumber": 0,
      "description": "Khởi tạo: dist[A] = 0, dist[others] = ∞",
      "distances": {
        "A": 0,
        "B": 2147483647,
        "C": 2147483647
      },
      "previous": {
        "A": null,
        "B": null,
        "C": null
      },
      "status": {
        "A": "unvisited",
        "B": "unvisited",
        "C": "unvisited"
      },
      "currentNode": "A",
      "priorityQueue": null,
      "edgeProcessing": null
    },
    {
      "stepNumber": 1,
      "description": "Iteration 1: Relaxing edge A→B (weight=4). dist[B] = dist[A] + 4 = 4",
      "distances": {
        "A": 0,
        "B": 4,
        "C": 2147483647
      },
      "previous": {
        "A": null,
        "B": "A",
        "C": null
      },
      "status": {
        "A": "unvisited",
        "B": "visited",
        "C": "unvisited"
      },
      "currentNode": "B",
      "priorityQueue": null,
      "edgeProcessing": "A->B"
    }
  ],
  "finalDistances": {
    "A": 0,
    "B": 3,
    "C": 2
  },
  "finalPrevious": {
    "A": null,
    "B": "C",
    "C": "A"
  },
  "shortestPath": ["A", "C"],
  "pathCost": 2,
  "executionTimeMs": 15
}
```

**Response Fields:**

| Field | Type | Description |
|-------|------|-------------|
| algorithmName | String | Tên thuật toán đã thực thi |
| startNode | String | Đỉnh bắt đầu |
| endNode | String | Đỉnh kết thúc |
| steps | Array<AlgorithmStep> | Danh sách các bước thực thi |
| finalDistances | Map<String, Integer> | Khoảng cách cuối cùng từ startNode đến tất cả đỉnh |
| finalPrevious | Map<String, String> | Đỉnh trước đó trong đường đi ngắn nhất |
| shortestPath | Array<String> | Đường đi ngắn nhất từ start đến end |
| pathCost | Integer | Tổng chi phí của đường đi ngắn nhất |
| executionTimeMs | Long | Thời gian thực thi (milliseconds) |

**AlgorithmStep Object:**

| Field | Type | Description |
|-------|------|-------------|
| stepNumber | Integer | Số thứ tự bước |
| description | String | Mô tả chi tiết bước này |
| distances | Map<String, Integer> | Khoảng cách hiện tại đến các đỉnh |
| previous | Map<String, String> | Đỉnh trước đó trong đường đi |
| status | Map<String, String> | Trạng thái của mỗi đỉnh (unvisited/processing/visited) |
| currentNode | String | Đỉnh đang được xử lý |
| priorityQueue | Array<String> | Hàng đợi ưu tiên (nếu có) |
| edgeProcessing | String | Cạnh đang được xử lý (format: "A->B") |

**Status Codes:**

| Code | Description |
|------|-------------|
| 200 | OK - Thực thi thành công |
| 400 | Bad Request - Dữ liệu đầu vào không hợp lệ |
| 500 | Internal Server Error - Lỗi server |

---

## Error Responses

**400 Bad Request:**
```json
{
  "timestamp": "2025-02-01T10:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Invalid algorithm name",
  "path": "/api/algorithm/execute"
}
```

**500 Internal Server Error:**
```json
{
  "timestamp": "2025-02-01T10:30:00",
  "status": 500,
  "error": "Internal Server Error",
  "message": "An error occurred while processing the algorithm",
  "path": "/api/algorithm/execute"
}
```

---

## Usage Examples

### cURL

```bash
# Health check
curl http://localhost:8080/api/algorithm/health

# Execute Bellman-Ford
curl -X POST http://localhost:8080/api/algorithm/execute \
  -H "Content-Type: application/json" \
  -d '{
    "nodes": [
      {"id": "A", "x": 0, "y": 0},
      {"id": "B", "x": 1, "y": 1}
    ],
    "edges": [
      {"from": "A", "to": "B", "weight": 5}
    ],
    "startNode": "A",
    "endNode": "B",
    "algorithm": "bellman-ford"
  }'
```

### JavaScript (Fetch API)

```javascript
// Execute algorithm
const response = await fetch('http://localhost:8080/api/algorithm/execute', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    nodes: [
      { id: 'A', x: 0, y: 0 },
      { id: 'B', x: 1, y: 1 }
    ],
    edges: [
      { from: 'A', to: 'B', weight: 5 }
    ],
    startNode: 'A',
    endNode: 'B',
    algorithm: 'bellman-ford'
  })
});

const result = await response.json();
console.log(result);
```

### Python (Requests)

```python
import requests

# Execute algorithm
response = requests.post(
    'http://localhost:8080/api/algorithm/execute',
    json={
        'nodes': [
            {'id': 'A', 'x': 0, 'y': 0},
            {'id': 'B', 'x': 1, 'y': 1}
        ],
        'edges': [
            {'from': 'A', 'to': 'B', 'weight': 5}
        ],
        'startNode': 'A',
        'endNode': 'B',
        'algorithm': 'bellman-ford'
    }
)

result = response.json()
print(result)
```

---

## Algorithm Support

### Bellman-Ford
- **Time Complexity:** O(V·E)
- **Space Complexity:** O(V)
- **Features:**
  - Hỗ trợ cạnh có trọng số âm
  - Phát hiện chu trình âm
  - Tìm đường đi ngắn nhất từ một đỉnh đến tất cả đỉnh khác

### Floyd-Warshall
- **Time Complexity:** O(V³)
- **Space Complexity:** O(V²)
- **Features:**
  - Tìm đường đi ngắn nhất giữa tất cả các cặp đỉnh
  - Hỗ trợ cạnh có trọng số âm
  - Phát hiện chu trình âm

---

## Notes

1. Giá trị `2147483647` (Integer.MAX_VALUE) đại diện cho vô cùng (∞)
2. Tọa độ `x` và `y` của node chỉ dùng cho visualization, không ảnh hưởng đến thuật toán
3. Đồ thị có hướng - mỗi cạnh chỉ đi từ `from` đến `to`
4. Trọng số cạnh có thể âm (sẽ được kiểm tra chu trình âm trong Bellman-Ford)
