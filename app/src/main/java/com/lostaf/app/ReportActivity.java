package com.lostaf.app;

import android.os.Bundle;
import android.net.Uri;
import android.content.Intent;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.storage.FirebaseStorage;
import java.util.*;

public class ReportActivity extends BaseActivity {
 Uri photo=null; String type;
 ActivityResultLauncher<String> picker;
 @Override protected void onCreate(Bundle b){super.onCreate(b);type=getIntent().getStringExtra("type");if(type==null)type="Lost";
  setup("Report "+type.toLowerCase()+" item");
  note("Give enough detail so the right item can find its way home.");
  EditText title=field("Item name"),category=field("Category (e.g. Electronics)"),location=field("Location on campus"),date=field("Date (e.g. 17 Nov)"),description=field("Description / identifying details"),contact=field("Contact info (optional)");
  description.setSingleLine(false);description.setMinLines(3);
  TextView photoLabel=text("No photo selected",13,false,MUTED);page.addView(photoLabel);
  picker=registerForActivityResult(new ActivityResultContracts.GetContent(),uri->{photo=uri;photoLabel.setText(uri==null?"No photo selected":"Photo selected ✓");});
  button("Choose photo",false,v->picker.launch("image/*"));
  button("Publish report",true,v->{
   String t=title.getText().toString().trim(),c=category.getText().toString().trim(),l=location.getText().toString().trim();
   if(t.isEmpty()||c.isEmpty()||l.isEmpty()){toast("Item name, category and location are required");return;}
   Map<String,Object> data=new HashMap<>();data.put("title",t);data.put("category",c);data.put("location",l);data.put("date",date.getText().toString().trim());data.put("description",description.getText().toString().trim());data.put("contact",contact.getText().toString().trim());data.put("type",type);data.put("status","Open");data.put("ownerId",FirebaseAuth.getInstance().getUid());data.put("createdAt",System.currentTimeMillis());
   if(photo==null)save(data);else{
    String path="item_images/"+FirebaseAuth.getInstance().getUid()+"/"+UUID.randomUUID()+".jpg";
    FirebaseStorage.getInstance().getReference(path).putFile(photo).continueWithTask(task->{if(!task.isSuccessful())throw task.getException();return FirebaseStorage.getInstance().getReference(path).getDownloadUrl();})
    .addOnSuccessListener(uri->{data.put("imageUrl",uri.toString());save(data);}).addOnFailureListener(e->toast("Photo upload failed: "+e.getMessage()));
   }
  });
  button("Cancel",false,v->finish());
 }
 void save(Map<String,Object>d){FirebaseFirestore.getInstance().collection("items").add(d).addOnSuccessListener(x->{toast("Your report is live!");finish();}).addOnFailureListener(e->toast(e.getMessage()));}
}
