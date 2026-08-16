# MotorLink — Submersible Motor Controller

A simple and reliable Android app for controlling a WiFi-enabled submersible motor controller built with **ESP8266 NodeMCU**.

MotorLink communicates with the ESP8266 over your **local Wi-Fi network**, allowing you to control the motor directly from your Android phone without requiring cloud services or an internet connection.

> **Important:** The current APK is compiled to communicate with the motor controller at `192.168.1.51`.

---

## 🔗 Related Project

The ESP8266 firmware used by MotorLink is available here:

**Submersible Motor Controller — ESP8266 NodeMCU**

https://github.com/adeveloperkk/submersible-motor-controller

Follow the firmware repository first and flash the ESP8266 before installing and using the Android application.

---

## ⚙️ How It Works

```text
Android Phone
     │
     │ Wi-Fi
     ▼
┌───────────────────┐
│   ESP8266 NodeMCU │
│                   │
│  192.168.1.51     │
└─────────┬─────────┘
          │
          ▼
   Relay Controller
          │
          ▼
   Submersible Motor
```

The Android application communicates directly with the ESP8266 over the local network.

No cloud server is required.

No internet connection is required once the ESP8266 and phone are connected to the same Wi-Fi network.

---

# 🚀 Quick Start

Follow these steps to get MotorLink running.

## 1. Prepare the ESP8266

Open the firmware repository:

https://github.com/adeveloperkk/submersible-motor-controller

Download or clone the repository.

You should find the ESP8266 Arduino sketch inside the repository.

---

## 2. Install Arduino IDE

Download and install Arduino IDE:

https://www.arduino.cc/en/software

Open Arduino IDE after installation.

---

## 3. Install ESP8266 Board Support

In Arduino IDE:

**File → Preferences**

Add the ESP8266 Boards Manager URL:

```text
https://arduino.esp8266.com/stable/package_esp8266com_index.json
```

Then open:

**Tools → Board → Boards Manager**

Search for:

```text
ESP8266
```

Install:

```text
ESP8266 Community
```

---

## 4. Open the Motor Controller Firmware

Open the firmware `.ino` file from:

https://github.com/adeveloperkk/submersible-motor-controller

Make sure you are using the latest firmware version available in that repository.

---

## 5. Configure Wi-Fi

Before flashing the ESP8266, configure your Wi-Fi credentials in the firmware.

Example:

```cpp
const char* WIFI_SSID     = "Your WiFi Name";
const char* WIFI_PASSWORD = "Your WiFi Password";
```

Replace them with your actual Wi-Fi credentials.

---

## 6. Keep the Controller IP as 192.168.1.51

**This step is important for MotorLink APK.**

The current MotorLink APK is compiled to communicate with:

```text
192.168.1.51
```

Therefore, configure the ESP8266 with:

```cpp
IPAddress staticIP (192, 168, 1, 51);
IPAddress gateway  (192, 168, 1, 1);
IPAddress subnet   (255, 255, 255, 0);
IPAddress dns1     (8, 8, 8, 8);
```

Your network should therefore normally look like:

```text
Router
192.168.1.1

        │
        ├── Android Phone
        │
        └── ESP8266
             192.168.1.51
```

### ⚠️ Important

Make sure `192.168.1.51` is not already being used by another device.

It is also recommended to keep this address outside your router's DHCP range or reserve the address for the ESP8266.

---

# 🔌 7. Connect the ESP8266 Hardware

The controller firmware is designed around an ESP8266 NodeMCU and a 4-channel relay module.

Typical pin configuration:

| ESP8266 |    GPIO | Function                |
| ------- | ------: | ----------------------- |
| D1      |  GPIO 5 | Relay 1 / Wi-Fi status  |
| D4      |  GPIO 2 | Relay 2 / Motor Phase A |
| D5      | GPIO 14 | Relay 3 / Motor Phase B |
| D6      | GPIO 12 | Relay 4 / Motor Phase C |
| D2      |  GPIO 4 | Push Button             |

Relays 2, 3 and 4 are used together for the motor control.

> ⚠️ **Mains electricity and submersible motors are dangerous. Do not work on live wiring. Use an appropriately rated contactor/relay, protection devices, enclosure and qualified electrical installation where required.**

---

# ⬆️ 8. Flash the ESP8266

Connect the ESP8266 NodeMCU to your computer using a USB cable.

In Arduino IDE select the appropriate board, for example:

```text
Tools → Board → ESP8266 Boards → NodeMCU 1.0 (ESP-12E Module)
```

Select the correct COM port:

```text
Tools → Port → COMxx
```

Then click:

```text
Upload
```

Wait until Arduino IDE shows that the upload has completed successfully.

---

# 📡 9. Connect the ESP8266 to Wi-Fi

After flashing, power the ESP8266.

The controller will attempt to connect to the configured Wi-Fi network.

Once connected, the ESP8266 should be reachable at:

```text
http://192.168.1.51/
```

You can test this before installing the Android application.

Open the address from a phone or computer connected to the **same Wi-Fi network**:

```text
http://192.168.1.51/
```

If the controller dashboard opens, the ESP8266 is ready.

---

# 📱 10. Install MotorLink APK

Go to the **Releases** section of this repository:

https://github.com/adeveloperkk/MotorLink-APK/releases

Download the latest APK.

For example:

```text
MotorLink-v5.10.apk
```

Install the APK on your Android phone.

> Android may ask you to allow installation from an unknown source when installing an APK downloaded outside the Play Store.

---

# 📶 11. Connect Your Phone to the Same Wi-Fi

Your Android phone and ESP8266 must be connected to the same local network.

Example:

```text
Wi-Fi Router
192.168.1.1
      │
      ├── Android Phone
      │
      └── ESP8266
           192.168.1.51
```

Then open the MotorLink app.

The application will communicate with:

```text
http://192.168.1.51/
```

---

# ✅ You're Good to Go!

If:

* ESP8266 firmware is flashed successfully
* ESP8266 is connected to Wi-Fi
* ESP8266 IP is `192.168.1.51`
* Android phone is connected to the same Wi-Fi
* Motor controller is powered

then simply open **MotorLink** and start controlling your motor.

---

# 🎛️ MotorLink Features

Depending on the installed firmware and APK version, MotorLink provides:

* 📱 Mobile-friendly motor control
* ▶️ Motor ON control
* ⏹️ Motor OFF control
* ⏱️ Timer-based motor operation
* ♾️ Unlimited motor operation
* 📊 Live motor status
* 📶 Device connectivity detection
* 🔄 Pull-to-refresh / reconnect support
* ⚠️ Device unreachable handling
* 🚫 Offline/error screen when the controller cannot be reached

---

# 🌐 Controller Address

The current application is configured for:

```text
http://192.168.1.51/
```

### Do not change the ESP8266 IP unless you also update the Android application.

If your ESP8266 gets a different IP such as:

```text
192.168.1.50
192.168.1.100
192.168.1.200
```

the current APK may not be able to communicate with it.

For the current APK, use:

```text
192.168.1.51
```

---

# 🔧 Troubleshooting

## Device Unreachable

If MotorLink shows that the device cannot be reached:

### Check Wi-Fi

Make sure your phone is connected to the same Wi-Fi network as the ESP8266.

### Check the ESP8266

Make sure the ESP8266 is powered and running.

### Test the IP manually

Open:

```text
http://192.168.1.51/
```

in your phone's browser.

If the page does not load, the problem is between the phone and ESP8266 rather than the APK.

### Check the IP

Verify that the firmware contains:

```cpp
IPAddress staticIP (192, 168, 1, 51);
```

### Check for IP conflicts

Make sure another device is not using:

```text
192.168.1.51
```

---

# 🔄 If Wi-Fi Is Not Available

The ESP8266 firmware supports local/offline motor operation depending on the configured firmware behavior.

However, the Android application requires a network connection to communicate with the ESP8266.

If the phone cannot reach:

```text
192.168.1.51
```

MotorLink will show the device as unreachable.

---

# 🧪 Recommended First Test

Before connecting the actual submersible motor:

1. Flash the ESP8266.
2. Connect it to Wi-Fi.
3. Open `http://192.168.1.51/`.
4. Test the relay outputs.
5. Verify ON/OFF behavior.
6. Install MotorLink.
7. Test the APK.
8. Test timer functionality.
9. Only after everything works, connect the actual motor system.

> **Never test unknown relay wiring directly with a live high-voltage motor.**

---

# 📦 Releases

Download the latest MotorLink APK from:

https://github.com/adeveloperkk/MotorLink-APK/releases

The latest stable release should be used unless you specifically need an older version.

---

# 🔗 Useful Links

### ESP8266 Firmware

https://github.com/adeveloperkk/submersible-motor-controller

### MotorLink Android App

https://github.com/adeveloperkk/MotorLink-APK/releases

### Arduino IDE

https://www.arduino.cc/en/software

---

# 🛠️ Development

MotorLink is designed to work with the local ESP8266 motor controller firmware.

The communication architecture is intentionally simple:

```text
MotorLink APK
     │
     │ HTTP
     ▼
192.168.1.51
     │
     ▼
ESP8266 Web Server
     │
     ▼
Relay Controller
     │
     ▼
Submersible Motor
```

This makes the system suitable for local-network motor control without depending on an external cloud service.

---

# ⚠️ Safety

This project controls electrical motor hardware.

Improper wiring or installation can result in:

* Electric shock
* Fire
* Equipment damage
* Motor damage
* Serious injury or death

Use appropriately rated electrical protection and switching equipment.

Do not work on mains wiring while energized.

Test the software and relay logic with a safe low-voltage/test load before connecting the actual motor.

---

# 📄 License

For educational and research purposes only.

## 📺 YouTube Channel

🎥 Learn more here: 👉 https://www.youtube.com/@developerkk

---

## 📄 License

For educational and research purposes only.

---

## 👨‍💻 Author

**DeveloperKK** 🌐 https://developerkk.in
📧 [info@developerkk.in](mailto:info@developerkk.in)

---

## 💖 Support

Buy Me a Coffee ☕ 👉 https://razorpay.me/@elevatebharat

---

## 💸 Collaboration

Open to collaboration on **IoT, home automation, and embedded projects** — sponsorships, feature requests, and PRs are all welcome.

Reach out via email or open an issue if you'd like to work together or suggest an improvement.
