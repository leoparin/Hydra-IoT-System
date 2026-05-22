import paho.mqtt.client as mqtt
import time, random, json

# 配置：连接到你刚装好的本地 EMQX
broker, port, topic = "127.0.0.1", 1883, "hydra/iot/data"

client = mqtt.Client()
client.connect(broker, port)

print(f"🚀 模拟传感器已启动，正在发送数据到 {topic}...")

try:
    while True:
        data = {
            "deviceId": "SENSOR-PYTHON-01",
            "temperature": round(random.uniform(20.0, 35.0), 1),
            "humidity": round(random.uniform(40.0, 70.0), 1)
        }
        client.publish(topic, json.dumps(data))
        print(f"📡 已上报: {data}")
        time.sleep(5)
except KeyboardInterrupt:
    client.disconnect()