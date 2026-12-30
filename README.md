# FluffySleep
Java application designed to help me keep a healthy sleep schedule.

It will automatically disable users network connection to prevent late night browsing. When daylight returns it automatically restores the connection

# Main Features
* Automated Disconnection & Reconnection to internet
* Configurable time and able to choose either Ethernet or Wi-Fi

# Requirements & Dependencies
* Linux
* NetworkManager must be installed and running
* Java 25
* Gson: com.google.code.gson:gson:2.14.0

# Installation
Download the FluffySleep.zip. Then run the Setup.sh

Open System Settings → Keyboard → Shortcuts.
Select Add New → Command or Script.
Enter the following command:
$HOME/apps/FluffySleep/fluffysleep-show
Name the shortcut FluffySleep Show.
Assign your preferred key combination (for example, Ctrl + Shift + P).
Click Apply.

## Uninstalling FluffySleep
Make sure FluffySleep is not running before uninstalling.

Remove the FluffySleep Show shortcut from KDE's keyboard shortcut settings.
Remove the desktop entry:
rm -f ~/.local/share/applications/fluffysleep-show.desktop

Remove the FluffySleep installation directory:
rm -rf ~/apps/FluffySleep/

If FluffySleep is no longer running, check whether a leftover socket exists:
rm -f /tmp/fluffysleep.sock

