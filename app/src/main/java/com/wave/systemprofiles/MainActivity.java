package com.wave.systemprofiles;

import android.app.*;
import android.os.Bundle;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout root, profilesBox;
    ArrayList<Profile> profiles = new ArrayList<>();
    int selected = 0;
    final String PREF="wave_profiles", KEY="profiles";
    int cyan=Color.rgb(0,190,235);
    static class Profile {
        String name, packageName;
        Profile(String n,String p){name=n;packageName=p;}
    }
    @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setFlags(1024,1024);load();showHome();}
    void load(){
        try {
            JSONArray a=new JSONArray(getSharedPreferences(PREF,0).getString(KEY,"[]"));
            for(int i=0;i<a.length();i++){JSONObject o=a.getJSONObject(i);profiles.add(new Profile(o.getString("name"),o.optString("app","")));}
        } catch(Exception ignored){}
        if(profiles.isEmpty()){profiles.add(new Profile("Jogador 1",""));save();}
    }
    void save(){
        JSONArray a=new JSONArray();
        try{for(Profile p:profiles){JSONObject o=new JSONObject();o.put("name",p.name);o.put("app",p.packageName);a.put(o);}}catch(Exception ignored){}
        getSharedPreferences(PREF,0).edit().putString(KEY,a.toString()).apply();
    }
    TextView text(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.WHITE);t.setTextSize(size);t.setGravity(17);return t;}
    GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);d.setStroke(2,Color.argb(100,255,255,255));return d;}
    void base(String subtitle){
        root=new LinearLayout(this);root.setOrientation(1);root.setGravity(Gravity.CENTER);root.setPadding(28,18,28,18);
        root.setBackgroundColor(Color.rgb(8,18,38));setContentView(root);
        TextView title=text("WAVE SYSTEM PROFILES",24);title.setTypeface(null,Typeface.BOLD);title.setTextColor(cyan);root.addView(title);
        TextView sub=text(subtitle,15);sub.setTextColor(Color.LTGRAY);root.addView(sub);
    }
    void showHome(){
        base("Quem vai jogar?");
        ScrollView scroll=new ScrollView(this);profilesBox=new LinearLayout(this);profilesBox.setGravity(Gravity.CENTER);profilesBox.setOrientation(1);scroll.addView(profilesBox);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        for(int i=0;i<profiles.size();i++){
            final int ix=i;Profile p=profiles.get(i);
            LinearLayout card=new LinearLayout(this);card.setGravity(Gravity.CENTER_VERTICAL);card.setPadding(14,8,14,8);card.setBackground(bg(Color.rgb(20,39,69),18));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,68);cp.setMargins(0,7,0,7);profilesBox.addView(card,cp);
            TextView avatar=text("●",28);avatar.setTextColor(cyan);card.addView(avatar,new LinearLayout.LayoutParams(58,-1));
            TextView name=text(p.name,19);name.setGravity(Gravity.CENTER_VERTICAL);name.setTypeface(null,Typeface.BOLD);card.addView(name,new LinearLayout.LayoutParams(0,-1,1));
            Button open=button("ENTRAR");card.addView(open);open.setOnClickListener(v->showProfile(ix));
            card.setFocusable(true);card.setOnClickListener(v->showProfile(ix));
        }
        Button add=button("+  ADICIONAR PERFIL");root.addView(add);add.setOnClickListener(v->addProfile());
        Button settings=button("EDITAR PERFIL SELECIONADO");root.addView(settings);settings.setOnClickListener(v->{if(!profiles.isEmpty())editProfile(0);});
    }
    Button button(String s){Button b=new Button(this);b.setText(s);b.setTextColor(Color.WHITE);b.setTextSize(13);b.setAllCaps(false);b.setBackground(bg(Color.rgb(0,105,155),14));b.setFocusable(true);return b;}
    void addProfile(){
        EditText input=new EditText(this);input.setSingleLine();input.setHint("Nome do perfil");
        new AlertDialog.Builder(this).setTitle("Novo perfil").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Criar",(d,w)->{
            String n=input.getText().toString().trim();if(!n.isEmpty()){profiles.add(new Profile(n,""));save();showHome();}
        }).show();
    }
    void showProfile(int i){
        selected=i;Profile p=profiles.get(i);base("Perfil: "+p.name);
        TextView assigned=text(p.packageName.isEmpty()?"Nenhum aplicativo escolhido":appName(p.packageName),18);root.addView(assigned);
        Button choose=button("ESCOLHER APLICATIVO");root.addView(choose);choose.setOnClickListener(v->chooseApp(i));
        Button launch=button("INICIAR APLICATIVO");root.addView(launch);launch.setOnClickListener(v->launchApp(i));
        Button rename=button("RENOMEAR PERFIL");root.addView(rename);rename.setOnClickListener(v->rename(i));
        Button back=button("VOLTAR");root.addView(back);back.setOnClickListener(v->showHome());
    }
    String appName(String pkg){try{return getPackageManager().getApplicationLabel(getPackageManager().getApplicationInfo(pkg,0)).toString();}catch(Exception e){return pkg;}}
    void chooseApp(int i){
        ArrayList<ResolveInfo> apps=new ArrayList<>(getPackageManager().queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0));
        Collections.sort(apps,(a,b)->String.CASE_INSENSITIVE_ORDER.compare(a.loadLabel(getPackageManager()).toString(),b.loadLabel(getPackageManager()).toString()));
        String[] names=new String[apps.size()];for(int j=0;j<apps.size();j++)names[j]=apps.get(j).loadLabel(getPackageManager()).toString();
        new AlertDialog.Builder(this).setTitle("Escolha o aplicativo").setItems(names,(d,which)->{
            profiles.get(i).packageName=apps.get(which).activityInfo.packageName;save();showProfile(i);
        }).setNegativeButton("Cancelar",null).show();
    }
    void launchApp(int i){
        String pkg=profiles.get(i).packageName;
        if(pkg.isEmpty()){new AlertDialog.Builder(this).setMessage("Escolha um aplicativo primeiro.").setPositiveButton("OK",null).show();return;}
        Intent in=getPackageManager().getLaunchIntentForPackage(pkg);
        if(in!=null){in.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);startActivity(in);}
        else new AlertDialog.Builder(this).setMessage("Esse aplicativo não está instalado ou não pode ser iniciado.").setPositiveButton("OK",null).show();
    }
    void editProfile(int i){ rename(i); }
    void rename(int i){
        EditText input=new EditText(this);input.setText(profiles.get(i).name);
        new AlertDialog.Builder(this).setTitle("Renomear perfil").setView(input).setNegativeButton("Cancelar",null).setPositiveButton("Salvar",(d,w)->{
            String n=input.getText().toString().trim();if(!n.isEmpty()){profiles.get(i).name=n;save();showProfile(i);}
        }).show();
    }
    @Override public boolean onKeyDown(int key,KeyEvent e){
        if(key==KeyEvent.KEYCODE_BUTTON_A||key==KeyEvent.KEYCODE_DPAD_CENTER||key==KeyEvent.KEYCODE_ENTER)return super.onKeyDown(key,e);
        return super.onKeyDown(key,e);
    }
}
