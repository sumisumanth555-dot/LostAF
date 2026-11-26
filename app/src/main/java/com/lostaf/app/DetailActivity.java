package com.lostaf.app;

import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class DetailActivity extends BaseActivity {
 String id; DocumentSnapshot item;
 @Override protected void onCreate(Bundle b){super.onCreate(b);setup("Item details");id=getIntent().getStringExtra("id");
  FirebaseFirestore.getInstance().collection("items").document(id).get().addOnSuccessListener(d->{
   if(!d.exists()){note("This post is no longer available.");return;}item=d;
   String info=String.valueOf(d.getString("type"))+" · "+String.valueOf(d.getString("status"))+"\n\n"+String.valueOf(d.getString("title"))+"\nCategory: "+String.valueOf(d.getString("category"))+"\nLocation: "+String.valueOf(d.getString("location"))+"\nDate: "+String.valueOf(d.getString("date"))+"\n\n"+String.valueOf(d.getString("description"));
   TextView t=text(info,17,true,WHITE);t.setPadding(18,18,18,18);t.setBackground(shape(CARD,18));page.addView(t);
   String image=d.getString("imageUrl");if(image!=null&&!image.isEmpty())note("Photo: "+image);
   button("Request to claim / connect",true,v->{
    if(FirebaseAuth.getInstance().getUid().equals(d.getString("ownerId"))){toast("This is your own report");return;}
    Map<String,Object> claim=new HashMap<>();claim.put("itemId",id);claim.put("itemTitle",d.getString("title"));claim.put("requesterId",FirebaseAuth.getInstance().getUid());claim.put("ownerId",d.getString("ownerId"));claim.put("status","Pending");claim.put("createdAt",System.currentTimeMillis());
    FirebaseFirestore.getInstance().collection("claims").add(claim).addOnSuccessListener(x->toast("Claim request sent")).addOnFailureListener(e->toast(e.getMessage()));
   });
   String contact=d.getString("contact");if(contact!=null&&!contact.isEmpty())button("Contact details: "+contact,false,v->{
    Intent i=new Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"+contact));startActivity(i);
   });
  }).addOnFailureListener(e->toast(e.getMessage()));
 }
}
