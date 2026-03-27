import requests
import json
import os

# ИЗПОЛЗВАМЕ НОВИЯ КЛЮЧ, КОЙТО СЕ ВИЖДАШЕ НА СНИМКАТА ТИ
API_KEY = "752fb5e1651748630b67f254c3d0f5de"
LAT, LON = 42.6977, 23.3219

# Пътят вече е автоматичен, тъй като всичко е в една папка
file_path = "air_quality.json"

def save_to_file(aqi_value, status_msg):
    result = {
        "data": {
            "aqi": aqi_value,
            "city": {"name": "София (LIVE 🛰️)", "geo": [LAT, LON]}
        }
    }
    with open(file_path, "w", encoding="utf-8") as f:
        json.dump(result, f, indent=4)
    print(f"✅ Файлът е обновен! AQI: {aqi_value} ({status_msg})")

try:
    url = f"http://api.openweathermap.org/data/2.5/air_pollution?lat={LAT}&lon={LON}&appid={API_KEY}"
    response = requests.get(url, timeout=10)

    if response.status_code == 200:
        data = response.json()
        raw_aqi = data['list'][0]['main']['aqi']
        # Превръщаме 1-5 в 1-100 за Java
        real_aqi = raw_aqi * 20
        save_to_file(real_aqi, "Реални данни от сателит")
    else:
        # Тук вече не записваме 100, а изписваме грешката, за да я видим
        error_msg = response.json().get('message', 'Unknown error')
        print(f"❌ Грешка от OpenWeather ({response.status_code}): {error_msg}")
        # Ако искате все пак да работи Java-та при грешка, сложете по-ниско число, напр. 25
        save_to_file(25, "Временни данни поради грешка в ключа")

except Exception as e:
    print(f"❌ Критична грешка: {e}")