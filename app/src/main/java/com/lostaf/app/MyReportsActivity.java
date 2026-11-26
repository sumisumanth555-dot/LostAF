package com.lostaf.app;

import android.os.Bundle;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;

public class MyReportsActivity extends BaseActivity {
 @Override protected void onCreate(Bundle b){super.onCreate(b);setup("My reports");
  LinearLayout list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);page.addView(list);
  FirebaseFirestore.getInstance().collection("items").whereEqualTo("ownerId",FirebaseAuth.getInstance().getUid()).get().addOnSuccessListener(s->{
   for(DocumentSnapshot d:s){TextView t=text(String.valueOf(d.getString("type"))+" · "+String.valueOf(d.getString("title"))+"\n"+String.valueOf(d.getString("location"))+"  |  "+String.valueOf(d.getString("status")),16,true,WHITE);t.setPadding(16,16,16,16);t.setBackground(shape(CARD,16));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=10;list.addView(t,p);}
   if(s.isEmpty())note("You haven't posted anything yet.");
  }).addOnFailureListener(e->toast(e.getMessage()));
 }
}
