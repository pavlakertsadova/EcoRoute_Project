import requests
import json
import os

# API Configuration using OpenWeatherMap credentials
# This key is used to authenticate requests to the Air Pollution API
API_KEY = "752fb5e1651748630b67f254c3d0f5de"
# Default coordinates for Sofia, Bulgaria
LAT, LON = 42.6977, 23.3219

# Data persistence settings
# The file path is relative to the execution directory
file_path = "air_quality.json"

def save_to_file(aqi_value, status_msg):
    """
    Saves the processed AQI data into a JSON file.
    This file acts as a bridge between the Python data scraper and the Java Backend.
    """
    result = {
        "data": {
            "aqi": aqi_value,
            "city": {
                "name": "Sofia (Satellite Live)",
                "geo": [LAT, LON]
            },
            "status_info": status_msg
        }
    }

    try:
        with open(file_path, "w", encoding="utf-8") as f:
            json.dump(result, f, indent=4)
        print(f"Data synchronized successfully. AQI: {aqi_value} ({status_msg})")
    except IOError as e:
        print(f"File writing error: {e}")

def fetch_air_quality():
    """
    Performs an HTTP GET request to the OpenWeatherMap API.
    Processes raw satellite data into a standardized AQI scale (1-100).
    """
    try:
        # Constructing the API endpoint with lat, lon, and appid parameters
        url = f"http://api.openweathermap.org/data/2.5/air_pollution?lat={LAT}&lon={LON}&appid={API_KEY}"
        response = requests.get(url, timeout=10)

        # HTTP 200 indicates a successful connection and data retrieval
        if response.status_code == 200:
            data = response.json()
            # OpenWeatherMap returns AQI on a scale of 1 (Good) to 5 (Very Poor)
            raw_aqi = data['list'][0]['main']['aqi']

            # NORMALIZATION: Convert 1-5 scale to 1-100 scale for Java Backend compatibility
            # This allows the Java logic to handle percentage-based pollution thresholds
            real_aqi = raw_aqi * 20
            save_to_file(real_aqi, "Live satellite data")

        else:
            # Error handling for invalid API keys or server issues
            error_msg = response.json().get('message', 'Unknown error')
            print(f"OpenWeather API Error ({response.status_code}): {error_msg}")

            # FALLBACK LOGIC: Provide a safe default value (25) to prevent Java crashes
            save_to_file(25, "Fallback data used due to API error")

    except requests.exceptions.RequestException as e:
        # Networking error handling (e.g., no internet connection)
        print(f"Critical connection error: {e}")

if __name__ == "__main__":
    # Script entry point
    fetch_air_quality()