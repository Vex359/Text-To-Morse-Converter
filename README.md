# Text-to-Morse Converter

An ESP8266-based device that converts text to Morse code, displays it on an LED matrix, and outputs the Morse code via a relay.

## Hardware

- ESP8266 (e.g., NodeMCU)
- 4x8x8 LED Matrix (FC16 module)
- Relay module
- Power supply

## Wiring

| Component | ESP8266 Pin |
|----------|-------------|
| Relay | D1 |
| Matrix Data | D7 |
| Matrix Clock | D5 |
| Matrix CS | D6 |

## Setup

1. Update `ssid` and `password` in `aurdinomorse.sketch.ino` with your WiFi credentials
2. Upload the sketch to your ESP8266
3. Find the device's IP address
4. Send text to `http://<IP>:8080/<your message>`

## Morse Code Output

The relay blinks to output the Morse code:
- **Dot**: 200ms on
- **Dash**: 600ms on
- **Letter gap**: 400ms off

## Files

- `aurdinomorse.sketch.ino` - Main Arduino sketch
- `main.java` - Java test file
- `morsesender.java` - Java Morse sender
- `SimpleEnvironmentalMonitor.java` - Java utility
- `IoTCalculator.java` - Java utility

## License

MIT
