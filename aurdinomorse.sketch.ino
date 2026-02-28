#include <ESP8266WiFi.h>
#include <MD_Parola.h>
#include <MD_MAX72XX.h>
#include <SPI.h>

const char* ssid = "bhikri";
const char* password = "12345679";

WiFiServer server(8080);

#define RELAY   D1
#define DATA_PIN D7
#define CLK_PIN  D5
#define CS_PIN   D6

#define HARDWARE_TYPE MD_MAX72XX::FC16_HW
#define MAX_DEVICES 4

MD_Parola display = MD_Parola(HARDWARE_TYPE, DATA_PIN, CLK_PIN, CS_PIN, MAX_DEVICES);

String currentText = "";
String morseSequence = "";
int morseIndex = 0;

unsigned long previousMillis = 0;
unsigned long morseInterval = 0;

bool morseActive = false;

int dotTime = 200;
int dashTime = 600;
int letterGap = 400;

String getMorse(char c) {
  switch (c) {
    case 'A': return ".-";
    case 'B': return "-...";
    case 'C': return "-.-.";
    case 'D': return "-..";
    case 'E': return ".";
    case 'F': return "..-.";
    case 'G': return "--.";
    case 'H': return "....";
    case 'I': return "..";
    case 'J': return ".---";
    case 'K': return "-.-";
    case 'L': return ".-..";
    case 'M': return "--";
    case 'N': return "-.";
    case 'O': return "---";
    case 'P': return ".--.";
    case 'Q': return "--.-";
    case 'R': return ".-.";
    case 'S': return "...";
    case 'T': return "-";
    case 'U': return "..-";
    case 'V': return "...-";
    case 'W': return ".--";
    case 'X': return "-..-";
    case 'Y': return "-.--";
    case 'Z': return "--..";
    case ' ': return " ";
  }
  return "";
}

void setup() {
  Serial.begin(115200);

  pinMode(RELAY, OUTPUT);
  digitalWrite(RELAY, HIGH);

  display.begin();
  display.setIntensity(2);
  display.displayClear();

  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
  }

  server.begin();
}

void loop() {

  // ===== ALWAYS KEEP DISPLAY ANIMATING =====
  if (morseActive) {
    if (display.displayAnimate()) {
      display.displayReset();  // Restart scroll when finished
    }
  }

  // ===== CHECK WIFI INPUT =====
  WiFiClient client = server.available();
  if (client) {

    currentText = client.readStringUntil('\n');
    currentText.trim();
    currentText.toUpperCase();

    display.displayClear();
    display.displayText(currentText.c_str(), PA_CENTER, 80, 0, PA_SCROLL_LEFT, PA_SCROLL_LEFT);

    morseSequence = "";
    for (int i = 0; i < currentText.length(); i++) {
      morseSequence += getMorse(currentText[i]) + " ";
    }

    morseIndex = 0;
    previousMillis = millis();
    morseActive = true;

    client.stop();
  }

  // ===== NON-BLOCKING MORSE ENGINE =====
  if (morseActive && morseIndex < morseSequence.length()) {

    unsigned long currentMillis = millis();

    if (currentMillis - previousMillis >= morseInterval) {

      char symbol = morseSequence[morseIndex];

      if (symbol == '.') {
        digitalWrite(RELAY, LOW);
        morseInterval = dotTime;
      }
      else if (symbol == '-') {
        digitalWrite(RELAY, LOW);
        morseInterval = dashTime;
      }
      else {
        digitalWrite(RELAY, HIGH);
        morseInterval = letterGap;
      }

      previousMillis = currentMillis;
      morseIndex++;
    }
  }
  else if (morseActive && morseIndex >= morseSequence.length()) {

    digitalWrite(RELAY, HIGH);
    morseActive = false;       // Stop blinking
    display.displayClear();    // Stop scrolling
  }
}