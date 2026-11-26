package com.lostaf.app;

import android.content.Intent;
import android.os.Bundle;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class RegisterActivity extends BaseActivity {
 @Override protected void onCreate(Bundle b){super.onCreate(b);setup("Join the campus");
  note("Create your LostAF student account.");
  android.widget.EditText name=field("Full name"), email=field("College email"), student=field("Student ID"), pass=field("Password (6+ characters)");
  pass.setInputType(129);
  button("Create account",true,v->{
   String n=name.getText().toString().trim(),e=email.getText().toString().trim(),id=student.getText().toString().trim(),pw=pass.getText().toString();
   if(n.isEmpty()||e.isEmpty()||id.isEmpty()||pw.length()<6){toast("Complete all fields. Password must be at least 6 characters.");return;}
   FirebaseAuth.getInstance().createUserWithEmailAndPassword(e,pw).addOnSuccessListener(r->{
    Map<String,Object> u=new HashMap<>();u.put("name",n);u.put("email",e);u.put("studentId",id);u.put("role","student");u.put("createdAt",System.currentTimeMillis());
    FirebaseFirestore.getInstance().collection("users").document(r.getUser().getUid()).set(u)
     .addOnSuccessListener(x->{startActivity(new Intent(this,MainActivity.class));finish();})
     .addOnFailureListener(x->toast("Account created, but profile save failed: "+x.getMessage()));
   }).addOnFailureListener(x->toast(x.getMessage()));
  });
  button("Back to login",false,v->finish());
 }
}
