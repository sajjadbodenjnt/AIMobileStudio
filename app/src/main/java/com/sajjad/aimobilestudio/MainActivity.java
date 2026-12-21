package com.sajjad.aimobilestudio;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.content.Intent;
import android.net.Uri;
import org.json.JSONArray;
import org.json.JSONObject;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final int BG=Color.rgb(7,17,27), PANEL=Color.rgb(15,29,43), GREEN=Color.rgb(22,199,132), MUTED=Color.rgb(155,174,190);
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private LinearLayout root, projectList;
    private TextView status, selectedLabel, chatgptLabel;
    private EditText prompt;
    private Spinner language;
    private ProjectStore store;
    private String selectedProject="";
    private static final int EXPORT_REQUEST=740;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        store=new ProjectStore(this);
        buildUi();
        refreshProjects();
        refreshChatGPT();
    }
    private int dp(float n){return (int)(n*getResources().getDisplayMetrics().density+0.5f);}
    private GradientDrawable shape(int color,int radius,int stroke){
        GradientDrawable d=new GradientDrawable(); d.setColor(color); d.setCornerRadius(dp(radius));
        if(stroke!=0)d.setStroke(dp(1),stroke); return d;
    }
    private TextView text(String value,int size,int color,boolean bold){
        TextView v=new TextView(this); v.setText(value); v.setTextSize(size); v.setTextColor(color);
        if(bold)v.setTypeface(Typeface.DEFAULT,Typeface.BOLD); return v;
    }
    private void gap(LinearLayout p,int h){View v=new View(this);p.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private LinearLayout panel(){
        LinearLayout p=new LinearLayout(this);p.setOrientation(1);p.setPadding(dp(16),dp(15),dp(16),dp(15));
        p.setBackground(shape(PANEL,18,Color.rgb(32,55,69)));return p;
    }
    private Button button(String label,boolean primary,Runnable action){
        Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(14);
        b.setTextColor(primary?BG:Color.WHITE);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);
        b.setBackground(shape(primary?GREEN:Color.rgb(29,47,62),13,primary?GREEN:Color.rgb(48,72,88)));
        b.setPadding(dp(12),dp(7),dp(12),dp(7));b.setOnClickListener(v->action.run());return b;
    }
    private void buildUi(){
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);
        root=new LinearLayout(this);root.setOrientation(1);root.setPadding(dp(18),dp(22),dp(18),dp(28));root.setBackgroundColor(BG);
        scroll.addView(root);setContentView(scroll);
        LinearLayout header=new LinearLayout(this);header.setGravity(Gravity.CENTER_VERTICAL);
        TextView mark=text("✦",29,GREEN,true);mark.setGravity(Gravity.CENTER);mark.setBackground(shape(Color.rgb(16,54,53),16,GREEN));
        header.addView(mark,new LinearLayout.LayoutParams(dp(54),dp(54)));
        LinearLayout brand=new LinearLayout(this);brand.setOrientation(1);brand.setPadding(dp(12),0,0,0);
        brand.addView(text("AI MOBILE STUDIO",20,Color.WHITE,true));brand.addView(text("CODE • CREATE • BUILD",10,GREEN,true));header.addView(brand);root.addView(header);gap(root,20);
        LinearLayout hero=panel();hero.setBackground(shape(Color.rgb(12,43,48),20,Color.rgb(22,111,91)));
        hero.addView(text("Your idea. Your code. Your Android app.",21,Color.WHITE,true));gap(hero,7);
        hero.addView(text("Generate real project source files with AI, save them in a project workspace, then build with Android Gradle tooling.",13,MUTED,false));
        gap(hero,13);hero.addView(text("JAVA   KOTLIN   HTML   CSS   JAVASCRIPT   XML   GRADLE",11,GREEN,true));root.addView(hero);gap(root,16);
        LinearLayout account=panel();account.addView(text("CHATGPT PLAN CONNECTION",13,GREEN,true));gap(account,7);
        chatgptLabel=text("Not connected — start the local Termux bridge first.",13,MUTED,false);account.addView(chatgptLabel);gap(account,10);
        account.addView(button("Continue with ChatGPT",true,this::connectChatGPT));gap(account,7);
        account.addView(button("Refresh connection status",false,this::refreshChatGPT));gap(account,7);
        account.addView(button("Manage ChatGPT usage",false,()->openUrl("https://chatgpt.com/settings/usage")));
        root.addView(account);gap(root,16);
        LinearLayout projects=panel();projects.addView(text("01  PROJECT WORKSPACE",13,GREEN,true));gap(projects,8);
        selectedLabel=text("No project selected",13,MUTED,false);projects.addView(selectedLabel);gap(projects,10);
        projects.addView(button("＋  Create new Android project",true,this::newProject));gap(projects,10);
        projectList=new LinearLayout(this);projectList.setOrientation(1);projects.addView(projectList);gap(projects,4);
        projects.addView(button("View generated project files",false,this::showProjectFiles));gap(projects,8);
        projects.addView(button("Export project ZIP to phone storage",false,this::exportProject));root.addView(projects);gap(root,16);
        LinearLayout ai=panel();ai.addView(text("02  AI CODING AGENT",13,GREEN,true));gap(ai,6);
        ai.addView(text("AI returns a structured file list. The app validates paths and writes each file into the selected project.",13,MUTED,false));gap(ai,12);
        language=new Spinner(this);
        String[] langs={"Android Java","Android Kotlin","HTML + CSS + JavaScript","XML + Gradle","Flutter (Dart)","React Native (JavaScript)","C / C++","Python"};
        ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,langs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);language.setAdapter(adapter);ai.addView(language);gap(ai,10);
        prompt=new EditText(this);prompt.setTextColor(Color.WHITE);prompt.setHintTextColor(MUTED);
        prompt.setHint("Describe the complete app you want to create…");prompt.setTextSize(14);prompt.setGravity(Gravity.TOP);
        prompt.setMinLines(5);prompt.setPadding(dp(13),dp(12),dp(13),dp(12));
        prompt.setBackground(shape(Color.rgb(8,19,29),13,Color.rgb(48,72,88)));ai.addView(prompt,new LinearLayout.LayoutParams(-1,-2));gap(ai,10);
        ai.addView(button("✦  Generate and write project files",true,this::generate));gap(ai,8);
        ai.addView(text("Uses your connected ChatGPT plan through the local Termux bridge. No API key is required.",12,GREEN,false));root.addView(ai);gap(root,16);
        LinearLayout build=panel();build.addView(text("03  BUILD & PACKAGE",13,GREEN,true));gap(build,8);
        build.addView(text("Project source generation is implemented. APK/AAB compilation and on-device installation are not yet implemented inside this app; use the included Termux build script or CI workflow for builds.",13,MUTED,false));
        gap(build,8);build.addView(button("Show project build instructions",false,this::showBuildInfo));root.addView(build);gap(root,16);
        status=text("● Ready — create a project to begin.",12,GREEN,false);status.setPadding(dp(4),dp(8),dp(4),dp(8));root.addView(status);
        TextView footer=text("AI MOBILE STUDIO  •  BUILD YOUR NEXT IDEA",10,MUTED,true);footer.setGravity(Gravity.CENTER);root.addView(footer);
    }
    private void newProject(){
        EditText name=new EditText(this);name.setSingleLine(true);name.setHint("MyAndroidApp");
        new AlertDialog.Builder(this).setTitle("Create Android project").setView(name).setPositiveButton("Create",(d,w)->{
            try{selectedProject=store.createProject(name.getText().toString());selectedLabel.setText("Selected: "+selectedProject);
                status.setText("● Android project scaffold created.");refreshProjects();}
            catch(Exception e){status.setText("Create failed: "+e.getMessage());}
        }).setNegativeButton("Cancel",null).show();
    }
    private void refreshProjects(){
        projectList.removeAllViews();
        for(String n:store.listProjects()){
            projectList.addView(button((n.equals(selectedProject)?"✓  ":"›  ")+n,false,()->{
                selectedProject=n;selectedLabel.setText("Selected: "+n);status.setText("● Project selected.");refreshProjects();
            }),new LinearLayout.LayoutParams(-1,-2));
        }
        if(projectList.getChildCount()==0)projectList.addView(text("Your projects will appear here.",12,MUTED,false));
    }
    private JSONObject bridgeRequest(String path,JSONObject body)throws Exception{
        java.net.HttpURLConnection c=(java.net.HttpURLConnection)new java.net.URL("http://127.0.0.1:8765"+path).openConnection();
        c.setConnectTimeout(8000);c.setReadTimeout(600000);
        String bridgeToken=getSharedPreferences("local_bridge",MODE_PRIVATE).getString("token","");
        c.setRequestProperty("Authorization","Bearer "+bridgeToken);
        if(body!=null){c.setRequestMethod("POST");c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");
            try(java.io.OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));}}
        int code=c.getResponseCode();java.io.InputStream in=code>=200&&code<300?c.getInputStream():c.getErrorStream();
        StringBuilder raw=new StringBuilder();try(java.io.BufferedReader r=new java.io.BufferedReader(new java.io.InputStreamReader(in,java.nio.charset.StandardCharsets.UTF_8))){String line;while((line=r.readLine())!=null)raw.append(line);}
        c.disconnect();JSONObject result=new JSONObject(raw.toString());if(code<200||code>=300)throw new Exception(result.optString("error","Bridge request failed ("+code+")"));return result;
    }
    private void openUrl(String url){try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){status.setText("Could not open browser: "+e.getMessage());}}
    private void refreshChatGPT(){
        status.setText("● Checking local ChatGPT connection…");
        worker.execute(()->{try{JSONObject data=bridgeRequest("/api/session",null);JSONObject session=data.optJSONObject("session");
            String email=session!=null&&session.optJSONObject("identity")!=null?session.getJSONObject("identity").optString("email",""):session==null?"":session.optString("profileLabel","");
            boolean sharing=session!=null&&session.optBoolean("sharing",false);
            runOnUiThread(()->{chatgptLabel.setText(sharing?"Connected: "+email+"\nChatGPT plan usage enabled.":session!=null&&"connected".equals(session.optString("status"))?"Signed in, but plan usage permission is not enabled. Reconnect and approve it.":"Not connected — tap Continue with ChatGPT.");status.setText(sharing?"● ChatGPT plan connected.":"● ChatGPT plan not connected.");});
        }catch(Exception e){runOnUiThread(()->{chatgptLabel.setText("Termux bridge unavailable. Run tools/termux-ai-studio/start.sh in Termux.");status.setText("● Bridge error: "+e.getMessage());});}});
    }
    private void ensureBridgeToken(Runnable next){
        String saved=getSharedPreferences("local_bridge",MODE_PRIVATE).getString("token","");
        if(saved.length()>=32){next.run();return;}
        EditText input=new EditText(this);input.setSingleLine(true);input.setHint("Paste the 64-character token from Termux");
        new AlertDialog.Builder(this).setTitle("Connect local Termux bridge")
            .setMessage("Start tools/termux-ai-studio/start.sh in Termux, then copy the Local bridge token printed in the terminal. This is not an OpenAI API key.")
            .setView(input).setPositiveButton("Save and continue",(d,w)->{
                String token=input.getText().toString().trim();
                if(token.length()<32){status.setText("Invalid local bridge token. Copy it again from Termux.");return;}
                getSharedPreferences("local_bridge",MODE_PRIVATE).edit().putString("token",token).apply();next.run();
            }).setNegativeButton("Cancel",null).show();
    }
    private void connectChatGPT(){
        ensureBridgeToken(()->startChatGPTSignIn());
    }
    private void startChatGPTSignIn(){
        status.setText("● Starting ChatGPT sign-in. Complete approval in your browser…");
        worker.execute(()->{try{JSONObject data=bridgeRequest("/api/signin",new JSONObject());JSONObject session=data.optJSONObject("session");
            boolean sharing=session!=null&&session.optBoolean("sharing",false);
            String email=session!=null&&session.optJSONObject("identity")!=null?session.getJSONObject("identity").optString("email",""):"";
            runOnUiThread(()->{chatgptLabel.setText(sharing?"Connected: "+email+"\nChatGPT plan usage enabled.":"Sign-in returned, but plan usage permission is missing.");status.setText(sharing?"● ChatGPT connected — no API key required.":"● Approve Use your ChatGPT plan during sign-in.");});
        }catch(Exception e){runOnUiThread(()->{status.setText("● ChatGPT sign-in error: "+e.getMessage());chatgptLabel.setText("Check Termux bridge and try again.");});}});
    }
    private void generate(){
        if(selectedProject.isEmpty()){status.setText("Create/select a project first.");return;}
        String request=prompt.getText().toString().trim();if(request.isEmpty()){status.setText("Describe your app first.");return;}
        final String project=selectedProject, tech=String.valueOf(language.getSelectedItem());
        JSONObject payload=new JSONObject();
        try{payload.put("prompt","Create a complete "+tech+" project named "+project+". User requirements: "+request+
            "\nReturn ONLY valid JSON, no markdown fences, with schema {\"files\":[{\"path\":\"relative/path\",\"content\":\"complete file content\"}],\"notes\":\"build instructions\"}. "+
            "For Android include app/build.gradle, AndroidManifest.xml and all required source/resource files. Use relative paths only, no absolute paths or .. segments. Include full contents. Do not claim an APK was built.");}
        catch(Exception e){status.setText("Could not prepare request: "+e.getMessage());return;}
        status.setText("● Asking your connected ChatGPT plan to generate project files…");
        worker.execute(()->{try{JSONObject response=bridgeRequest("/api/chat",payload);String raw=response.optString("text","").trim();
            if(raw.startsWith("```"))raw=raw.replaceFirst("^```(?:json)?\\s*","").replaceFirst("\\s*```$","");
            JSONObject result=new JSONObject(raw);JSONArray files=result.optJSONArray("files");
            if(files==null||files.length()==0)throw new Exception("AI response has no files array. Please regenerate.");
            int saved=0;for(int i=0;i<files.length();i++){JSONObject file=files.getJSONObject(i);store.saveText(project,file.getString("path"),file.getString("content"));saved++;}
            final int count=saved;final String notes=result.optString("notes","No extra notes.");
            runOnUiThread(()->{status.setText("● Wrote "+count+" project files using ChatGPT plan. APK is not built yet.");
                new AlertDialog.Builder(this).setTitle("Project source generated").setMessage(count+" files were written into "+project+".\n\n"+notes+"\n\nNext: inspect files and build with Gradle.").setPositiveButton("View files",(d,w)->showProjectFiles()).setNegativeButton("Close",null).show();});
        }catch(Exception e){runOnUiThread(()->status.setText("ChatGPT/file error: "+e.getMessage()));}});
    }
    private void showProjectFiles(){
        if(selectedProject.isEmpty()){status.setText("Select a project first.");return;}
        String[] files=store.listFiles(selectedProject);
        StringBuilder body=new StringBuilder();for(String f:files)body.append("• ").append(f).append("\n");
        new AlertDialog.Builder(this).setTitle(selectedProject+" — project files")
            .setMessage(body.length()==0?"No files yet.":body.toString()).setPositiveButton("Close",null).show();
    }
    private void exportProject(){
        if(selectedProject.isEmpty()){status.setText("Select a project first.");return;}
        Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/zip");intent.putExtra(Intent.EXTRA_TITLE,selectedProject+".zip");
        startActivityForResult(intent,EXPORT_REQUEST);
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode==EXPORT_REQUEST&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){
            Uri uri=data.getData();String project=selectedProject;status.setText("● Exporting project ZIP…");
            worker.execute(()->{try{ProjectExporter.write(this,store.projectDirectory(project),uri);
                runOnUiThread(()->status.setText("● Project ZIP exported to selected location."));
            }catch(Exception e){runOnUiThread(()->status.setText("Export failed: "+e.getMessage()));}});
        }
    }
    private void showBuildInfo(){
        if(selectedProject.isEmpty()){status.setText("Select a project first.");return;}
        new AlertDialog.Builder(this).setTitle("Build status")
            .setMessage("Project folder: "+store.projectPath(selectedProject)+
                "\n\nThis version creates and saves source files. It does not yet contain an embedded Gradle/Android SDK build engine. Build the project with Gradle from Termux/PC or CI.")
            .setPositiveButton("OK",null).show();
    }
    @Override protected void onDestroy(){super.onDestroy();worker.shutdownNow();}
}
