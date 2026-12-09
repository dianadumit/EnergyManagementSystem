# import pika
# import json
# import time
# from datetime import datetime
# import random
# import os
#
# def load_device_id():
#   path = "/config/device_id.txt"
#   if os.path.exists(path):
#     with open(path, "r") as f:
#       return f.read().strip()
#   return "device_default"
#
# DEVICE_ID = load_device_id()
#
# def generate_measurement():
#   hour = datetime.now().hour
#
#   if 7 <= hour < 9:
#     base = 0.6
#   elif 9 <= hour < 17:
#     base = 0.4
#   elif 17 <= hour < 22:
#     base = 0.8
#   else:
#     base = 0.2
#
#   fluctuation = random.uniform(-0.05, 0.05)
#   value = max(0, base + fluctuation)
#
#   return round(value, 3)
#
# def send_to_rabbitmq(message):
#   while True:
#     try:
#       connection = pika.BlockingConnection(
#           pika.ConnectionParameters(
#               host="rabbitmq",
#               credentials=pika.PlainCredentials(os.environ["RABBITMQ_USER"], os.environ["RABBITMQ_PASSWORD"])
#           )
#       )
#       break
#     except Exception as e:
#       print("RabbitMQ not ready, retrying in 5 seconds...")
#       time.sleep(5)
#
#   channel = connection.channel()
#   channel.queue_declare(queue="data_collection_queue", durable=True)
#   channel.basic_publish(
#     exchange="",
#     routing_key="data_collection_queue",
#     body=json.dumps(message),
#     properties=pika.BasicProperties(content_type="application/json")
# )
#   connection.close()
#
#
# if __name__ == "__main__":
#   print(f"Simulator started for DEVICE ID: {DEVICE_ID}")
#
#   while True:
#     measurement = {
#       "timestamp": datetime.now().isoformat(),
#       "device_id": DEVICE_ID,
#       "measurement_value": generate_measurement()
#     }
#
#     send_to_rabbitmq(measurement)
#
#     time.sleep(600)

import pika
import json
from datetime import datetime, timedelta
import random
import os
import time

def load_device_id():
  path = "/config/device_id.txt"
  if os.path.exists(path):
    with open(path, "r") as f:
      return f.read().strip()
  return "device_default"

DEVICE_ID = load_device_id()

def load_user_id():
  path = "/config/user_id.txt"
  if os.path.exists(path):
    with open(path, "r") as f:
      return f.read().strip()
  return "user_default"

USER_ID = load_user_id()

RABBITMQ_USER = os.environ["RABBITMQ_USER"]
RABBITMQ_PASSWORD = os.environ["RABBITMQ_PASSWORD"]

def generate_measurement_for_hour(hour):
  if 4 <= hour < 12:
    base = 10.6
  elif 12 <= hour < 17:
    base = 0.4
  elif 17 <= hour < 22:
    base = 10.8
  else:
    base = 0.2

  fluctuation = random.uniform(-0.05, 0.05)
  return round(max(0, base + fluctuation), 3)

def send_to_rabbitmq(message):
  while True:
    try:
      connection = pika.BlockingConnection(
          pika.ConnectionParameters(
              host="rabbitmq",
              credentials=pika.PlainCredentials(RABBITMQ_USER, RABBITMQ_PASSWORD)
          )
      )
      break
    except Exception:
      print("RabbitMQ not ready, retrying in 3 seconds...")
      time.sleep(3)

  channel = connection.channel()
  channel.queue_declare(queue="data_collection_queue", durable=True)
  channel.basic_publish(
      exchange="",
      routing_key="data_collection_queue",
      body=json.dumps(message),
      properties=pika.BasicProperties(content_type="application/json")
  )
  connection.close()

# if __name__ == "__main__":
#   print(f"DEVICE SIMULATOR STARTED — DEVICE: {DEVICE_ID}, USER: {USER_ID}")
#
#   while True:
#     today = datetime.now().date()
#
#     for hour in range(24):
#       for minute_block in range(6):
#         timestamp = datetime(
#             today.year,
#             today.month,
#             today.day,
#             hour,
#             minute_block * 10,
#             0
#         ).isoformat()
#
#         measurement = {
#           "timestamp": timestamp,
#           "deviceId": DEVICE_ID,
#           "userId": USER_ID,
#           "measurementValue": generate_measurement_for_hour(hour)
#         }
#
#         send_to_rabbitmq(measurement)
#
#         time.sleep(0.1)
#
#     print("Simulated full day, continuing with next day...")
#     time.sleep(1)


if __name__ == "__main__":
  print(f"FAST SIMULATOR START — DEVICE: {DEVICE_ID}")

  today = datetime.now().date()

  for hour in range(24):
    for minute_block in range(6):
      timestamp = datetime(
          today.year,
          today.month,
          today.day,
          hour,
          minute_block * 10,
          0
      ).isoformat()

      measurement = {
        "timestamp": timestamp,
        "deviceId": DEVICE_ID,
        "userId": USER_ID,
        "measurementValue": generate_measurement_for_hour(hour)
      }

      print(f"Sending simulated: {measurement}")
      send_to_rabbitmq(measurement)

      time.sleep(5)

  print("DONE: Full day of data generated!")

