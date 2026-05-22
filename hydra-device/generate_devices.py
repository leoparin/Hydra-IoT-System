import pymysql
import random
from datetime import datetime

# 数据库连接
conn = pymysql.connect(
    host="localhost",
    port=3306,
    user="root",
    password="zx20010208",
    database="iot_db",
    charset="utf8mb4"
)

cursor = conn.cursor()

# 插入 SQL
sql = """
INSERT INTO devices (
    device_id,
    device_name,
    status,
    latest_temperature,
    latest_humidity,
    latest_updated_at
)
VALUES (%s, %s, %s, %s, %s, %s)
"""

# 模拟设备数据
devices = []

for i in range(1, 11):
    device_id = f"device_{i:03d}"
    device_name = f"Temperature Sensor {i}"

    status = random.choice(["online", "offline", "maintenance"])

    temperature = round(random.uniform(20, 35), 2)
    humidity = round(random.uniform(30, 80), 2)

    updated_at = datetime.now()

    devices.append((
        device_id,
        device_name,
        status,
        temperature,
        humidity,
        updated_at
    ))

# 批量插入
cursor.executemany(sql, devices)

# 提交事务
conn.commit()

print(f"成功插入 {cursor.rowcount} 条设备数据")

# 关闭连接
cursor.close()
conn.close()