# ERD basis data

```mermaid
erDiagram
    USERS ||--o{ ORDERS : membuat
    RESTAURANTS ||--o{ FOODS : menawarkan
    RESTAURANTS ||--o{ ORDERS : menerima
    ORDERS ||--|{ ORDER_DETAILS : berisi
    FOODS ||--o{ ORDER_DETAILS : dipesan
    ORDERS ||--o{ DELIVERY_LOCATIONS : dilacak
    USERS {
      int user_id PK
      string name
      string email UK
      string password_hash
      string role
    }
    RESTAURANTS {
      int restaurant_id PK
      string name
      string category
      string address
      real latitude
      real longitude
      real rating
    }
    FOODS {
      int food_id PK
      int restaurant_id FK
      string name
      string description
      int price
      string emoji
    }
    ORDERS {
      int order_id PK
      int user_id FK
      int restaurant_id FK
      datetime created_at
      int total
      string address
      real latitude
      real longitude
      string status
    }
    ORDER_DETAILS {
      int detail_id PK
      int order_id FK
      int food_id FK
      int quantity
      int price
    }
    COURIERS {
      int courier_id PK
      string name
      string phone
    }
    DELIVERY_LOCATIONS {
      int delivery_id PK
      int order_id FK
      real latitude
      real longitude
      datetime timestamp
    }
```

Database SQLite dibuat ketika aplikasi dibuka. Koordinat disimpan sebagai REAL WGS 84. Jika backend spasial ditambahkan, kolom titik dapat dimodelkan sebagai `GEOGRAPHY(POINT,4326)` di PostGIS.
