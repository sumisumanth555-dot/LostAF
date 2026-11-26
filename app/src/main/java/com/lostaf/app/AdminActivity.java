
package com.lostaf.app;

import android.os.Bundle;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

public class AdminActivity extends BaseActivity {

 FirebaseFirestore db;

 LinearLayout statsLayout, reportsLayout, usersLayout, claimsLayout;

 @Override
 protected void onCreate(Bundle b) {
  super.onCreate(b);

  db = FirebaseFirestore.getInstance();

  setup("Admin Dashboard");

  note("Welcome to LostAF administration. Manage campus lost and found activity.");

  button("Refresh Dashboard", true, v -> loadDashboard());

  TextView statsTitle = text("OVERVIEW", 17, true, LIME);
  page.addView(statsTitle);

  statsLayout = new LinearLayout(this);
  statsLayout.setOrientation(LinearLayout.VERTICAL);
  page.addView(statsLayout);

  TextView reportTitle = text("Manage Reports", 21, true, WHITE);
  reportTitle.setPadding(0, 20, 0, 10);
  page.addView(reportTitle);

  reportsLayout = new LinearLayout(this);
  reportsLayout.setOrientation(LinearLayout.VERTICAL);
  page.addView(reportsLayout);

  TextView userTitle = text("Manage Users", 21, true, WHITE);
  userTitle.setPadding(0, 24, 0, 10);
  page.addView(userTitle);

  usersLayout = new LinearLayout(this);
  usersLayout.setOrientation(LinearLayout.VERTICAL);
  page.addView(usersLayout);

  TextView claimTitle = text("Manage Claims", 21, true, WHITE);
  claimTitle.setPadding(0, 24, 0, 10);
  page.addView(claimTitle);

  claimsLayout = new LinearLayout(this);
  claimsLayout.setOrientation(LinearLayout.VERTICAL);
  page.addView(claimsLayout);

  loadDashboard();
 }

 private void loadDashboard() {

  statsLayout.removeAllViews();
  reportsLayout.removeAllViews();
  usersLayout.removeAllViews();
  claimsLayout.removeAllViews();

  loadCount("items", "Total Reports");
  loadCount("users", "Registered Users");
  loadCount("claims", "Total Claims");

  loadReports();
  loadUsers();
  loadClaims();
 }

 private void loadCount(String collection, String label) {

  db.collection(collection).get()
          .addOnSuccessListener(snapshot -> {

           TextView card = text(
                   label + "\n" + snapshot.size(),
                   19, true, LIME
           );

           card.setPadding(18, 18, 18, 18);
           card.setBackground(shape(CARD, 18));

           LinearLayout.LayoutParams params =
                   new LinearLayout.LayoutParams(-1, -2);

           params.bottomMargin = 10;
           statsLayout.addView(card, params);
          })
          .addOnFailureListener(e ->
                  toast(label + " error: " + e.getMessage())
          );
 }

 private void loadReports() {

  db.collection("items")
          .orderBy("createdAt", Query.Direction.DESCENDING)
          .limit(100)
          .get()
          .addOnSuccessListener(snapshot -> {

           if (snapshot.isEmpty()) {
            addMessage(reportsLayout, "No reports available.");
            return;
           }

           for (DocumentSnapshot d : snapshot) {

            String title = d.getString("title");
            String type = d.getString("type");
            String location = d.getString("location");
            String status = d.getString("status");

            LinearLayout card = createCard(reportsLayout);

            TextView details = text(
                    String.valueOf(type) + " · " +
                            String.valueOf(title) +
                            "\nLocation: " + String.valueOf(location) +
                            "\nStatus: " + String.valueOf(status),
                    15, true, WHITE
            );

            card.addView(details);

            if (!"Returned".equalsIgnoreCase(status)) {

             Button returned = new Button(this);
             returned.setText("Mark Returned");
             returned.setAllCaps(false);

             returned.setOnClickListener(v -> {

              d.getReference()
                      .update("status", "Returned")
                      .addOnSuccessListener(x -> {
                       toast("Item marked as returned!");
                       loadDashboard();
                      })
                      .addOnFailureListener(e ->
                              toast(e.getMessage())
                      );
             });

             card.addView(returned);

            } else {

             TextView completed = text(
                     "✓ Returned", 14, true, LIME
             );

             card.addView(completed);
            }
           }
          })
          .addOnFailureListener(e ->
                  toast("Reports error: " + e.getMessage())
          );
 }

 // MANAGE USERS AND ROLES
 private void loadUsers() {

  db.collection("users")
          .limit(100)
          .get()
          .addOnSuccessListener(snapshot -> {

           if (snapshot.isEmpty()) {
            addMessage(usersLayout, "No registered users found.");
            return;
           }

           FirebaseUser currentUser =
                   FirebaseAuth.getInstance().getCurrentUser();

           String currentUid = currentUser == null
                   ? "" : currentUser.getUid();

           for (DocumentSnapshot d : snapshot) {

            String name = d.getString("name");
            String email = d.getString("email");
            String role = d.getString("role");
            String studentId = d.getString("studentId");

            if (role == null) role = "student";

            LinearLayout card = createCard(usersLayout);

            TextView details = text(
                    "Name: " + String.valueOf(name) +
                            "\nEmail: " + String.valueOf(email) +
                            "\nStudent ID: " + String.valueOf(studentId) +
                            "\nRole: " + role.toUpperCase(),
                    15, false, WHITE
            );

            card.addView(details);

            if (d.getId().equals(currentUid)) {

             TextView protectedLabel = text(
                     "✓ Your account (Protected)",
                     13, true, LIME
             );

             protectedLabel.setPadding(0, 10, 0, 0);
             card.addView(protectedLabel);

            } else {

             String newRole =
                     role.equalsIgnoreCase("admin")
                             ? "student" : "admin";

             Button roleButton = new Button(this);

             roleButton.setText(
                     newRole.equals("admin")
                             ? "Promote to Admin"
                             : "Demote to Student"
             );

             roleButton.setAllCaps(false);

             roleButton.setOnClickListener(v -> {

              new android.app.AlertDialog.Builder(this)
                      .setTitle("Change User Role")
                      .setMessage(
                              "Change " +
                                      String.valueOf(name) +
                                      "'s role to " +
                                      newRole.toUpperCase() + "?"
                      )
                      .setNegativeButton("Cancel", null)
                      .setPositiveButton("Confirm",
                              (dialog, which) -> {

                               d.getReference()
                                       .update("role", newRole)
                                       .addOnSuccessListener(x -> {
                                        toast("User role updated!");
                                        loadDashboard();
                                       })
                                       .addOnFailureListener(e ->
                                               toast("Update failed: " +
                                                       e.getMessage())
                                       );
                              })
                      .show();
             });

             card.addView(roleButton);
            }
           }
          })
          .addOnFailureListener(e ->
                  toast("Users error: " + e.getMessage())
          );
 }

 private void loadClaims() {

  db.collection("claims")
          .limit(100)
          .get()
          .addOnSuccessListener(snapshot -> {

           if (snapshot.isEmpty()) {
            addMessage(claimsLayout, "No claim requests available.");
            return;
           }

           for (DocumentSnapshot d : snapshot) {

            LinearLayout card = createCard(claimsLayout);

            TextView details = text(
                    "Claim ID: " + d.getId() +
                            "\nDetails: " + String.valueOf(d.getData()),
                    13, false, WHITE
            );

            card.addView(details);
           }
          })
          .addOnFailureListener(e ->
                  toast("Claims error: " + e.getMessage())
          );
 }

 private LinearLayout createCard(LinearLayout parent) {

  LinearLayout card = new LinearLayout(this);
  card.setOrientation(LinearLayout.VERTICAL);
  card.setPadding(16, 16, 16, 16);
  card.setBackground(shape(CARD, 18));

  LinearLayout.LayoutParams params =
          new LinearLayout.LayoutParams(-1, -2);

  params.bottomMargin = 12;
  parent.addView(card, params);

  return card;
 }

 private void addMessage(LinearLayout layout, String message) {

  TextView t = text(message, 14, false, MUTED);
  t.setPadding(10, 12, 10, 12);
  layout.addView(t);
 }
}
