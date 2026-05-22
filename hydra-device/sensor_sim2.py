import paho.mqtt.client as mqtt
import time, random, json

# ================= 基础配置 =================
broker, port = "YOUR_SERVER_PUBLIC_IP", 1883
# broker, port = "127.0.0.1", 1883
device_id = "SENSOR-PYTHON-01"
data_topic = "hydra/iot/data"                   # 传感器数据上报主题
status_topic = f"device/status/{device_id}"     # 设备在线状态主题
cmd_topic = f"cmnd/{device_id}/power"           # 控制指令订阅主题

# 🚀 核心逻辑变量：控制设备是否正在采集并发送数据
is_active = True 

# ================= 回调函数 =================
def on_connect(client, userdata, flags, rc):
    if rc == 0:
        print("✅ 成功连接到本地 EMQX Broker！")
        client.subscribe(cmd_topic)
        print(f"👂 已开始监听控制指令: {cmd_topic}")

        # 发送在线状态（表示设备网络连通）
        online_msg = {"deviceId": device_id, "status": "online"}
        client.publish(status_topic, json.dumps(online_msg), qos=1, retain=True)
    else:
        print(f"❌ 连接失败，错误码: {rc}")

def on_message(client, userdata, msg):
    """
    处理指令：控制设备开启或停止数据上报
    """
    global is_active
    payload_str = msg.payload.decode()
    try:
        data = json.loads(payload_str)
        state = data.get("state")
        
        if state == "ON":
            if not is_active:
                is_active = True
                print("\n▶️ [指令收悉] 恢复数据采集与上报...")
        elif state == "OFF":
            if is_active:
                is_active = False
                print("\n⏸️ [指令收悉] 停止数据采集，进入休眠模式...")
        
    except Exception as e:
        print(f"⚠️ 收到解析错误的消息: {payload_str}, 错误: {e}")

# ================= 客户端初始化 =================
client = mqtt.Client(client_id=device_id)
client.on_connect = on_connect
client.on_message = on_message

lwt_msg = {"deviceId": device_id, "status": "offline"}
client.will_set(status_topic, json.dumps(lwt_msg), qos=1, retain=True)

client.connect(broker, port)
client.loop_start()

print(f"🚀 模拟传感器 [{device_id}] 已启动！")
print("提示：默认处于【运行】状态。")
print(f"提示：发送 {{\"state\": \"OFF\"}} 到 {cmd_topic} 可远程停止上报。\n")

# ================= 业务循环 =================
try:
    while True:
        if is_active:
            # 只有在激活状态下才生成并发送数据
            data = {
                "deviceId": device_id,
                "temperature": round(random.uniform(20.0, 35.0), 1),
                "humidity": round(random.uniform(40.0, 70.0), 1)
            }
            client.publish(data_topic, json.dumps(data))
            print(f"📡 [运行中] 已上报数据: {data}")
        else:
            # 停止上报时的提示（或者保持静默）
            print("💤 [休眠中] 数据采集已暂停，等待开启指令...", end="\r")
            
        time.sleep(5) # 建议频率不要太低，方便观察启停效果
        
except KeyboardInterrupt:
    print("\n🛑 正在安全下线...")
    offline_msg = {"deviceId": device_id, "status": "offline"}
    client.publish(status_topic, json.dumps(offline_msg), qos=1, retain=True)
    time.sleep(0.5) 
    client.disconnect()
    client.loop_stop()