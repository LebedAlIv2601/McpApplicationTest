# Android Emulator DNS Fix

## If using Android Studio Emulator

### Option 1: Set DNS via Command Line
```bash
# Stop the emulator first, then start with DNS settings
emulator -avd <your_avd_name> -dns-server 8.8.8.8,8.8.4.4
```

### Option 2: Configure in AVD Settings
1. Open Android Studio
2. Tools → Device Manager
3. Edit your emulator (pencil icon)
4. Show Advanced Settings
5. Under "Network", set:
   - DNS Server 1: 8.8.8.8
   - DNS Server 2: 8.8.4.4

### Option 3: Set DNS on Running Emulator
```bash
adb root
adb shell setprop net.dns1 8.8.8.8
adb shell setprop net.dns2 8.8.4.4
adb reboot
```

## If using Physical Device

### Check Network Settings
1. Settings → Network & Internet → Wi-Fi
2. Tap your connected network
3. Tap the pencil/edit icon
4. Advanced → IP Settings → Static
5. Set DNS 1: 8.8.8.8
6. Set DNS 2: 8.8.4.4

## Verify DNS Resolution

After applying fixes, test DNS in your app or via adb:
```bash
adb shell ping -c 3 mcp.api.coingecko.com
```
