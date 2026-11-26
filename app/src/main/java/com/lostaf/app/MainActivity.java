package com.lostaf.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import java.util.*;

public class MainActivity extends BaseActivity {
 LinearLayout list; EditText search; String filter="All";
 @Override protected void onCreate(Bundle b){super.onCreate(b);setup("Let's get your stuff back.");
  note("Lost something? Found something? You're in the right place.");
  search=field("Search items, categories or locations");
  button("Search",false,v->loadItems(search.getText().toString().trim()));
  LinearLayout actions=new LinearLayout(this); actions.setOrientation(LinearLayout.HORIZONTAL);
  Button lost=new Button(this);lost.setText("＋ Report lost");lost.setAllCaps(false);lost.setTextColor(BG);lost.setBackground(shape(PURPLE,16));
  Button found=new Button(this);found.setText("＋ Report found");found.setAllCaps(false);found.setTextColor(BG);found.setBackground(shape(LIME,16));
  actions.addView(lost,new LinearLayout.LayoutParams(0,-2,1));actions.addView(found,new LinearLayout.LayoutParams(0,-2,1));
  page.addView(actions); lost.setOnClickListener(v->report("Lost"));found.setOnClickListener(v->report("Found"));
  LinearLayout nav=new LinearLayout(this);nav.setOrientation(LinearLayout.HORIZONTAL);
  String[] tabs={"All","Lost","Found"}; for(String tab:tabs){Button x=new Button(this);x.setText(tab);x.setAllCaps(false);x.setTextColor(WHITE);x.setBackground(shape(CARD,14));nav.addView(x,new LinearLayout.LayoutParams(0,-2,1));x.setOnClickListener(v->{filter=tab;loadItems("");});}
  page.addView(nav); page.addView(text("Recently spotted 👀",20,true,WHITE));
  list=new LinearLayout(this);list.setOrientation(LinearLayout.VERTICAL);page.addView(list);
  button("My reports",false,v->startActivity(new Intent(this,MyReportsActivity.class)));
  FirebaseFirestore.getInstance().collection("users").document(FirebaseAuth.getInstance().getUid()).get().addOnSuccessListener(d->{
   if(d.exists()&&"admin".equals(d.getString("role")))button("Admin dashboard",false,v->startActivity(new Intent(this,AdminActivity.class)));
  });
  button("Log out",false,v->{FirebaseAuth.getInstance().signOut();startActivity(new Intent(this,LoginActivity.class));finish();});
  loadItems("");
 }
 void report(String type){Intent i=new Intent(this,ReportActivity.class);i.putExtra("type",type);startActivity(i);}
 void loadItems(String q){
  list.removeAllViews();
  Query query=FirebaseFirestore.getInstance().collection("items").orderBy("createdAt",Query.Direction.DESCENDING).limit(60);
  query.get().addOnSuccessListener(s->{
   for(DocumentSnapshot d:s){String type=d.getString("type"),title=d.getString("title"),loc=d.getString("location"),status=d.getString("status");
    if(!"All".equals(filter)&&!filter.equals(type))continue;
    String hay=(String.valueOf(title)+" "+String.valueOf(loc)+" "+String.valueOf(d.getString("category"))).toLowerCase();
    if(!q.isEmpty()&&!hay.contains(q.toLowerCase()))continue;
    TextView card=text((type==null?"ITEM":type.toUpperCase())+"  ·  "+(title==null?"Untitled":title)+"\n"+String.valueOf(d.getString("category"))+"  ·  "+String.valueOf(loc)+"\nStatus: "+String.valueOf(status),16,true,WHITE);
    card.setPadding(18,18,18,18);card.setBackground(shape(CARD,18));LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.bottomMargin=12;list.addView(card,p);
    card.setOnClickListener(v->{Intent i=new Intent(this,DetailActivity.class);i.putExtra("id",d.getId());startActivity(i);});
   }
   if(list.getChildCount()==0)note("No matching posts yet. Be the first to report one!");
  }).addOnFailureListener(e->toast("Could not load reports: "+e.getMessage()));
 }
 @Override protected void onResume(){super.onResume();if(list!=null)loadItems("");}
}
