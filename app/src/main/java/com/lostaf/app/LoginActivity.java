package com.lostaf.app;

import android.content.Intent;
import android.os.Bundle;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends BaseActivity {
    @Override protected void onCreate(Bundle b){super.onCreate(b);
        if(FirebaseAuth.getInstance().getCurrentUser()!=null){startActivity(new Intent(this,MainActivity.class));finish();return;}
        setup("Your stuff. Found.");
        note("The campus lost & found spot. Sign in to get started.");
        android.widget.EditText email=field("College email");
        android.widget.EditText pass=field("Password"); pass.setInputType(129);
        button("Let's go",true,v->{
            String e=email.getText().toString().trim(),p=pass.getText().toString();
            if(e.isEmpty()||p.isEmpty()){toast("Enter your email and password");return;}
            FirebaseAuth.getInstance().signInWithEmailAndPassword(e,p).addOnSuccessListener(r->{startActivity(new Intent(this,MainActivity.class));finish();})
            .addOnFailureListener(x->toast(x.getMessage()));
        });
        button("Create an account",false,v->startActivity(new Intent(this,RegisterActivity.class)));
    }
}
