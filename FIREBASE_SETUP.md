# Firebase setup (required before running online mode)

1. Create a Firebase project.
2. Register Android app with package `com.foodsaver`.
3. Download `google-services.json` and place it in `app/`.
4. Enable services:
   - Authentication (Email/Password)
   - Firestore Database
   - Cloud Messaging
5. Deploy `app/firestore.rules`.
6. Sync Gradle so the `com.google.gms.google-services` plugin is applied.

FCM sending model:
- Disabled for offline-only mode (no `notification_requests` writes).

Topic convention:
- Merchant: `merchant_{merchantId}`
- Client: `client_{clientId}`
- All clients: `clients_all`

Notification request schema:
```
{
  target: "clients_all" | "merchant_{id}" | "client_{id}",
  topic: true,
  title: "string",
  body: "string",
  type: "reservation_created | reservation_confirmed | surprise_panier",
  commerceId: "optional",
  createdAt: 1234567890
}
```

Cloud Functions:
- Not used for offline-only mode (Spark plan). No deploy steps required.
