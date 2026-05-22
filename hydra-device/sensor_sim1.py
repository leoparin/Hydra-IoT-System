import paho.mqtt.client as mqtt
import time, random, json

# ================= 基础配置 =================
broker, port = "127.0.0.1", 1883
device_id = "SENSOR-PYTHON-01"
data_topic = "hydra/iot/data"                   # 传感器数据上报主题
status_topic = f"device/status/{device_id}"     # 设备状态上报主题 (Java端用来存Redis)

# ================= 回调函数 =================
def on_connect(client, userdata, flags, rc):
    """
    当成功连接到 MQTT Broker 时触发的回调
    """
    if rc == 0:
        print("✅ 成功连接到本地 EMQX Broker！")
        # 2. 主动发送“上线”消息
        # ⚠️ 注意: retain=True 表示让Broker保留这条消息，Java端即使晚几秒启动，连上也能立刻收到最新状态
        online_msg = {"deviceId": device_id, "status": "online"}
        client.publish(status_topic, json.dumps(online_msg), qos=1, retain=True)
        print(f"🟢 已主动发送上线状态: {online_msg}")
    else:
        print(f"❌ 连接失败，错误码: {rc}")

# ================= 客户端初始化 =================
# 建议显式指定 client_id，这样 Broker 才能准确识别是哪个设备断线了
client = mqtt.Client(client_id=device_id)

# 绑定连接回调函数
client.on_connect = on_connect

# 1. 核心重点：配置 MQTT 遗嘱消息 (Last Will and Testament)
# ⚠️ 必须在 connect() 之前设置！
# 当设备异常断开（断网、进程被强杀）时，Broker 会自动代发这条 offline 消息
lwt_msg = {"deviceId": device_id, "status": "offline"}
client.will_set(status_topic, json.dumps(lwt_msg), qos=1, retain=True)

# 连接 Broker
client.connect(broker, port)

# 3. 启动后台网络处理线程（极其重要！）
# 有了它，on_connect 回调才能正常触发，Broker 的心跳机制(Ping)才能正常维持
client.loop_start()

print(f"🚀 模拟传感器 [{device_id}] 已启动！")
print(f"--> 数据主题: {data_topic}")
print(f"--> 状态主题: {status_topic}\n")

# ================= 业务循环 =================
try:
    while True:
        # 模拟温湿度数据
        data = {
            "deviceId": device_id,
            "temperature": round(random.uniform(20.0, 35.0), 1),
            "humidity": round(random.uniform(40.0, 70.0), 1)
        }
        client.publish(data_topic, json.dumps(data))
        print(f"📡 已上报数据: {data}")
        time.sleep(5)
        
except KeyboardInterrupt:
    # 4. 优雅停机处理
    print("\n🛑 接收到退出指令 (Ctrl+C)，正在安全下线...")
    
    # ⚠️ 面试细节：如果设备是正常调用 client.disconnect() 下线，Broker 是【不会】触发遗嘱的！
    # 所以正常下线时，我们要自己手动发一条 offline 消息
    offline_msg = {"deviceId": device_id, "status": "offline"}
    client.publish(status_topic, json.dumps(offline_msg), qos=1, retain=True)
    
    time.sleep(0.5) # 给一点点时间让离线消息发往 Broker
    client.disconnect()
    client.loop_stop()
    print("👋 设备已安全退出。")