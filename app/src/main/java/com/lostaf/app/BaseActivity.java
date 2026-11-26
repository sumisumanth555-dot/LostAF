package com.lostaf.app;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

public class BaseActivity extends AppCompatActivity {
    protected final int BG=Color.rgb(16,16,20), CARD=Color.rgb(28,28,36),
        PURPLE=Color.rgb(167,139,250), LIME=Color.rgb(199,244,100),
        WHITE=Color.WHITE, MUTED=Color.rgb(161,161,170);
    protected LinearLayout page;
    protected GradientDrawable shape(int color,int radius) {
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(radius); return d;
    }
    protected void setup(String title) {
        page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(22,20,22,22); page.setBackgroundColor(BG);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.addView(page);
        setContentView(scroll);
        TextView brand=text("LostAF.",32,true,WHITE); page.addView(brand);
        TextView heading=text(title,23,true,WHITE); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2); hp.topMargin=8; hp.bottomMargin=18; page.addView(heading,hp);
    }
    protected TextView text(String s,int size,boolean bold,int color) {
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return t;
    }
    protected EditText field(String hint) {
        EditText e=new EditText(this); e.setSingleLine(true); e.setHint(hint); e.setHintTextColor(MUTED); e.setTextColor(WHITE);
        e.setPadding(16,12,16,12); e.setBackground(shape(CARD,18));
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=12; page.addView(e,p); return e;
    }
    protected Button button(String label, boolean primary, View.OnClickListener click) {
        Button b=new Button(this); b.setText(label); b.setAllCaps(false); b.setTextSize(15);
        b.setTextColor(primary?BG:WHITE); b.setBackground(shape(primary?LIME:CARD,18)); b.setOnClickListener(click);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=10; page.addView(b,p); return b;
    }
    protected void note(String s) { TextView t=text(s,13,false,MUTED); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.bottomMargin=14; page.addView(t,p); }
    protected void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
}
