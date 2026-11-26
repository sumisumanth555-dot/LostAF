LOSTAF — ANDROID STUDIO PROJECT
================================

Package: com.lostaf.app
Language: Java
UI: Native Android views styled in Java (no separate screen XML layouts)
Backend: Firebase Authentication + Cloud Firestore + Firebase Storage

IMPORTANT
---------
This project contains the Android source code and Gradle setup. It does NOT contain
google-services.json because that file is unique to your Firebase project. You must
download your own copy from Firebase and place it at:

LostAF/app/google-services.json

SETUP
-----
1. Install Android Studio (current stable version) and use JDK 17.
2. Extract this ZIP.
3. Open the LostAF folder in Android Studio (the folder containing settings.gradle).
4. Create a Firebase project at https://console.firebase.google.com/
5. In Firebase Project settings, add an Android app:
   Android package name: com.lostaf.app
6. Download google-services.json and copy it into LostAF/app/
7. In Firebase Authentication > Sign-in method, enable Email/Password.
8. Create a Cloud Firestore database.
9. In Firebase Storage, enable a storage bucket.
10. Apply the firestore.rules and storage.rules files included in this project.
11. Sync Gradle, then run on an emulator or Android phone.

FIRESTORE DATA STRUCTURE
------------------------
users/{uid}
  name, email, studentId, role ("student" or "admin"), createdAt

items/{itemId}
  title, category, location, date, description, contact, type ("Lost" or "Found"),
  status ("Open", "Returned"), ownerId, createdAt, optional imageUrl

claims/{claimId}
  itemId, itemTitle, requesterId, ownerId, status ("Pending"), createdAt

MAKE AN ADMIN ACCOUNT
---------------------
1. Register normally in the app.
2. In Firebase Console > Firestore > users, open your user document (document ID
   is your Firebase Authentication UID).
3. Change role from "student" to "admin".
4. Sign out and sign in again. The Admin dashboard button will appear.

SECURITY
--------
The included rules are a starting point for a student project. Review them before
publishing. Do not use open test-mode rules. Admin role is read from users/{uid}.
The sample app does not implement a full in-app claim approval workflow yet;
claim requests are saved to Firestore for the owner/admin to review.

CURRENT PROJECT SCOPE
---------------------
- Email/password registration and login
- User profile record in Firestore
- Lost/found item creation
- Optional photo upload to Firebase Storage
- Search and type filters on the feed
- Item detail view and claim request creation
- My reports
- Basic admin report listing and Returned status update

NOTE
----
The UI is built programmatically in Java to keep the project compact and avoid
a large number of repetitive XML layout files. AndroidManifest.xml and theme
resources are included as XML.
