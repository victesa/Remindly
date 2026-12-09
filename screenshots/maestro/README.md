# Maestro screenshots

Named screen captures are in [`captured/`](captured/). They were captured on the `Medium_Phone_API_37.0` Android emulator with the debug-only authentication bypass enabled.

Screens included: Home, Reminders, Inbox, Profile, Paywall, Capture options, and the manual capture form.

To repeat the capture, provide the app's local `app/google-services.json`, start an Android emulator, and run:

```powershell
maestro test --device emulator-5554 --test-output-dir screenshots\maestro maestro\screens.yaml
```

Maestro run logs and artifacts are kept in timestamped subfolders here.
