# Custom AI Key

An Android app that turns the AI key on a Motorola phone into a Do Not Disturb switch. Press the key and DND turns on. Press it again and it turns off. The app appears on the phone as "AI Key DND".

## Features

- Toggles Do Not Disturb (priority mode) from the AI key
- Closes Moto AI after it opens
- Ignores repeat triggers within one second
- A setup screen that shows which permissions are still needed
- Start and stop button for monitoring
- No internet permission, so nothing leaves the phone

## How it works

The app doesn't remap the key. Pressing it opens Motorola's AI app (`com.motorola.uxcore`), and an accessibility service notices that window appearing. The service then toggles DND and sends two "back" actions to close Moto AI. A foreground service shows a notification while monitoring is on.

It's written in Kotlin. The main pieces, under `src/main/java/com/example/aikeydnd/`, are:

- `AIKeyAccessibilityService.kt`: detects the key press and toggles DND
- `MainActivity.kt`: setup screen
- `MonitoringService.kt`: the foreground service and notification

## Setup

This repository holds the `src` folder of the app. To build it, place it in the `app` module of an Android Studio project, then install it on your phone.

1. Open the app and grant Do Not Disturb access.
2. Enable "AI Key DND" in accessibility settings. For sideloaded apps, Android may first ask you to allow restricted settings.
3. Start monitoring, then press the AI key.

## Limitations

- Opening Moto AI any other way also toggles DND while monitoring is on
- Moto AI may flash on screen before it closes
- Monitoring has to be turned on again if Android restarts the app
- "Stop Monitoring" stops the toggling but currently leaves the notification showing
