package com.shakhawat.phoneagent;
import android.app.Activity;
import android.content.*;
import android.content.pm.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.text.InputType;
import android.text.TextUtils;
import android.util.TypedValue;
import android.view.*;
import android.widget.*;
import java.io.*;
import java.net.*;
import java.text.SimpleDateFormat;
import java.util.*;
import org.json.*;

public class MainActivity extends Activity {
    // v20: deep-space navy + electric blue from the SHAKHAWAT.AI logo. Flat, sharp, no gradients.
    static final int BG=0xFF05070D, CARD=0xFF0B101C, CARD2=0xFF080D17,
        TEXT=0xFFF2F5FA, MUTED=0xFF9FB0C7, FAINT=0xFF64748F, INPUTBG=0xFF0B101C,
        USERB=0xFF12233D, LINE=0xFF1B2740, VIOLET=0xFF2E9BFF, CYAN=0xFF2E9BFF,
        GREEN=0xFF3DDC97, AMBER=0xFF2E9BFF, INK=0xFFFFFFFF;
    static final int[] PROVCOLOR={0xFFF97316,0xFF8B5CF6,0xFF4285F4,0xFF76B900,0xFFFF6B35,0xFF39594D,0xFFF15A29,0xFF4D6BFE,0xFFFF7000,0xFF0F6FFF,0xFFFFD21E,0xFF3859FF,0xFF624AFF,0xFF2E9BFF,0xFF3DDC97,0xFFE8A33D};
    static final int[][] GRADS={{0xFF8B5CF6,0xFF22D3EE},{0xFFEC4899,0xFF8B5CF6},{0xFF06B6D4,0xFF3B82F6},{0xFFF59E0B,0xFFEC4899}};
    // name, prefKey, chatUrl, model, keyPage, note, letter, keyless(1/0)
    static final String[][] PROV={
        {"Groq","key_groq","https://api.groq.com/openai/v1/chat/completions","openai/gpt-oss-120b","https://console.groq.com/keys","Free key, very fast","Gr","0"},
        {"OpenRouter","key_openrouter","https://openrouter.ai/api/v1/chat/completions","deepseek/deepseek-chat-v3-0324:free","https://openrouter.ai/keys","Many free models, one key","O","0"},
        {"Gemini","key_gemini","gemini","gemini-2.0-flash","https://aistudio.google.com/apikey","Free key from Google AI Studio","G","0"},
        {"NVIDIA NIM","key_nvidia","https://integrate.api.nvidia.com/v1/chat/completions","meta/llama-3.3-70b-instruct","https://build.nvidia.com","Free prototyping, big models","N","0"},
        {"SambaNova","key_sambanova","https://api.sambanova.ai/v1/chat/completions","Meta-Llama-3.3-70B-Instruct","https://cloud.sambanova.ai","Free tier, 20/day","S","0"},
        {"Cohere","key_cohere","https://api.cohere.com/compatibility/v1/chat/completions","command-a-03-2025","https://dashboard.cohere.com/api-keys","Trial key, 1000 calls/month","Co","0"},
        {"Cerebras","key_cerebras","https://api.cerebras.ai/v1/chat/completions","llama-3.3-70b","https://cloud.cerebras.ai","Very fast, trial credits","Ce","0"},
        {"DeepSeek","key_deepseek","https://api.deepseek.com/chat/completions","deepseek-chat","https://platform.deepseek.com/api_keys","May need small balance","D","0"},
        {"Mistral","key_mistral","https://api.mistral.ai/v1/chat/completions","mistral-small-latest","https://console.mistral.ai/api-keys","May need billing","M","0"},
        {"Together","key_together","https://api.together.xyz/v1/chat/completions","meta-llama/Llama-3.3-70B-Instruct-Turbo","https://api.together.ai/settings/api-keys","Starter credits","T","0"},
        {"Hugging Face","key_hf","https://router.huggingface.co/v1/chat/completions","meta-llama/Llama-3.3-70B-Instruct","https://huggingface.co/settings/tokens","Many open models","HF","0"},
        {"GLM (Zhipu)","key_glm","https://open.bigmodel.cn/api/paas/v4/chat/completions","glm-4-flash","https://open.bigmodel.cn","GLM-4-Flash is free","GL","0"},
        {"ModelScope","key_modelscope","https://api-inference.modelscope.cn/v1/chat/completions","Qwen/Qwen2.5-72B-Instruct","https://modelscope.cn/my/myaccesstoken","Free daily quota","MS","0"},
        {"Pollinations","key_pollinations","https://text.pollinations.ai/openai","openai-fast","https://enter.pollinations.ai","NO KEY NEEDED - free","P","1"},
        {"LLM7","key_llm7","https://api.llm7.io/v1/chat/completions","default","https://llm7.io","NO KEY NEEDED - free","L7","1"},
        {"APIsFreeLLM","key_apisfree","https://api.apisfreellm.com/v1/chat/completions","free-ai","https://apisfreellm.com","NO KEY NEEDED - free","AF","1"}
    };
    static final Set<String> KNOWN=new HashSet<>(Arrays.asList(
        "com.openai.chatgpt","com.google.android.apps.bard","com.google.android.apps.gemini",
        "com.anthropic.claude","ai.x.grok","com.microsoft.copilot","ai.perplexity.app.android",
        "com.deepseek.chat","com.moonshot.kimichat","com.manus.app","com.genspark.app",
        "com.google.android.apps.notebooklm","com.alibaba.qwen","ai.mistral.lechat",
        "com.quora.poe","ai.character.app","ai.replika.app","com.meta.ai"));
    static final String[] KEYWORDS={"chatgpt","gpt","gemini","claude","grok","copilot","perplexity",
        "deepseek","kimi","manus","genspark","notebooklm","qwen","mistral","chatbot","ai assistant","ai chat","openai","anthropic"};
    static final String[][] WEB={
        {"ChatGPT","https://chatgpt.com","C"},{"Gemini","https://gemini.google.com","G"},
        {"Claude","https://claude.ai","Cl"},{"Grok","https://grok.com","Gr"},
        {"DeepSeek","https://chat.deepseek.com","D"},{"Perplexity","https://www.perplexity.ai","P"},
        {"Kimi","https://www.kimi.com","K"},{"Qwen","https://chat.qwen.ai","Q"},
        {"Copilot","https://copilot.microsoft.com","Co"}};

    SharedPreferences prefs;
    LinearLayout chatBox, aiGridHolder, content;
    ScrollView chatScroll;
    EditText input, prompt;
    TextView status, aiCount, pillText, profileStatus;
    View pillDot;
    Button sendBtn;
    Button[] tabBtns=new Button[3];
    View[] pages=new View[3];
    List<TextView> provStatus=new ArrayList<>();
    List<String[]> history=new ArrayList<>();
    boolean busy=false;
    LinearLayout recentBox;
    String currentChatId="";
    View greetingView;

    int dp(int v){ return (int)TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP,v,getResources().getDisplayMetrics()); }
    GradientDrawable glass(int r){ GradientDrawable g=new GradientDrawable(); g.setColor(CARD);
        g.setCornerRadius(dp(Math.min(r,14))); g.setStroke(dp(1),LINE); return g; }
    GradientDrawable glassColor(int c,int r){ GradientDrawable g=new GradientDrawable(); g.setColor(c);
        g.setCornerRadius(dp(Math.min(r,14))); g.setStroke(dp(1),LINE); return g; }
    GradientDrawable solid(int c,int r){ GradientDrawable g=new GradientDrawable(); g.setColor(c); g.setCornerRadius(dp(r)); return g; }
    GradientDrawable grad(int c1,int c2,int r){ return solid(c1,r); }
    GradientDrawable accentGrad(int r){ return grad(VIOLET,CYAN,r); }
    View dot(int color,int size){ View v=new View(this); v.setBackground(solid(color,999));
        v.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size))); return v; }
    TextView tv(String s,int size,int color,boolean bold){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        if(bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t;
    }
    TextView display(String s,int size,int color){
        TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD)); t.setLetterSpacing(-0.01f); t.setLineSpacing(dp(2),1f); return t;
    }
    void fadeSlide(View v,int delay){
        v.setAlpha(0f); v.setTranslationY(dp(18));
        v.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(420)
            .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }
    void pressable(View v){
        v.setOnTouchListener((view,ev)->{
            if(ev.getAction()==MotionEvent.ACTION_DOWN) view.animate().scaleX(0.97f).scaleY(0.97f).setDuration(90).start();
            else if(ev.getAction()==MotionEvent.ACTION_UP||ev.getAction()==MotionEvent.ACTION_CANCEL)
                view.animate().scaleX(1f).scaleY(1f).setDuration(140).start();
            return false;
        });
    }
    String userName(){ return prefs.getString("user_name","").trim(); }
    TextView credit(){
        TextView t=tv("Developed by K A SHAKHAWAT",13,AMBER,true);
        t.setGravity(Gravity.END); t.setLetterSpacing(0.08f); return t;
    }
    void pulse(View v){
        android.animation.ObjectAnimator a=android.animation.ObjectAnimator.ofFloat(v,"alpha",1f,0.35f);
        a.setDuration(900); a.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        a.setRepeatMode(android.animation.ValueAnimator.REVERSE); a.start();
    }
    String dayPart(){
        int h=java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY);
        if(h<5) return "Still awake"; if(h<12) return "Good morning";
        if(h<17) return "Good afternoon"; if(h<21) return "Good evening"; return "Good night";
    }
    LinearLayout.LayoutParams lp(int w,int h,int top){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h); p.topMargin=dp(top); return p; }
    void toast(String s){ Toast.makeText(this,s,Toast.LENGTH_LONG).show(); }
    String keyOf(int i){ return prefs.getString(PROV[i][1],"").trim(); }
    boolean keyless(int i){ return PROV[i][7].equals("1"); }
    boolean hasKey(int i){ return keyless(i)||!keyOf(i).isEmpty(); }
    int keyCount(){ int n=0; for(int i=0;i<PROV.length;i++) if(hasKey(i)) n++; return n; }
    int preferred(){ return prefs.getInt("preferred",0)%PROV.length; }
    int activeProvider(){ int p=preferred();
        for(int k=0;k<PROV.length;k++){ int i=(p+k)%PROV.length; if(hasKey(i)) return i; }
        return p; }
    List<Integer> providerOrder(){ List<Integer> o=new ArrayList<>(); int p=preferred();
        for(int k=0;k<PROV.length;k++) o.add((p+k)%PROV.length); return o; }
    ImageView orb(int size){ ImageView iv=new ImageView(this);
        try{ iv.setImageDrawable(getPackageManager().getApplicationIcon(getPackageName())); }catch(Exception e){}
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(size),dp(size))); return iv; }
    ImageView logoView(int widthDp){
        ImageView iv=new ImageView(this);
        int id=getResources().getIdentifier("logo","drawable",getPackageName());
        if(id!=0) iv.setImageResource(id);
        iv.setAdjustViewBounds(true);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(widthDp),-2));
        android.animation.ObjectAnimator a=android.animation.ObjectAnimator.ofFloat(iv,"translationY",0f,-dp(6));
        a.setDuration(2600); a.setRepeatCount(android.animation.ValueAnimator.INFINITE);
        a.setRepeatMode(android.animation.ValueAnimator.REVERSE);
        a.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()); a.start();
        android.animation.ObjectAnimator b=android.animation.ObjectAnimator.ofFloat(iv,"scaleX",1f,1.03f);
        android.animation.ObjectAnimator c=android.animation.ObjectAnimator.ofFloat(iv,"scaleY",1f,1.03f);
        for(android.animation.ObjectAnimator o:new android.animation.ObjectAnimator[]{b,c}){
            o.setDuration(3200); o.setRepeatCount(android.animation.ValueAnimator.INFINITE);
            o.setRepeatMode(android.animation.ValueAnimator.REVERSE);
            o.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator()); o.start();
        }
        iv.setAlpha(0f); iv.animate().alpha(1f).setDuration(900).start();
        return iv;
    }
    String now(){ return new SimpleDateFormat("HH:mm",Locale.US).format(new Date()); }

    @Override protected void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("shakhawat_ai",MODE_PRIVATE);
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(BG);
        LinearLayout root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BG); root.setPadding(dp(20),dp(16),dp(20),dp(10));

        // Header: orb left, provider pill center, settings gear right
        LinearLayout header=new LinearLayout(this); header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.addView(orb(40));
        LinearLayout pill=new LinearLayout(this); pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER); pill.setPadding(dp(16),dp(10),dp(16),dp(10));
        pill.setBackground(glass(999)); pill.setClickable(true);
        pillDot=dot(GREEN,8); pill.addView(pillDot); pulse(pillDot);
        pillText=tv("",14,TEXT,true); pill.addView(pillText);
        pill.setOnClickListener(v->cycleProvider());
        LinearLayout.LayoutParams pillLp=new LinearLayout.LayoutParams(0,-2,1f);
        pillLp.leftMargin=dp(14); pillLp.rightMargin=dp(14);
        header.addView(pill,pillLp);
        Button gear=new Button(this); gear.setText("\u2699"); gear.setTextColor(MUTED); gear.setTextSize(18);
        gear.setBackground(glass(999)); gear.setPadding(0,0,0,0);
        gear.setOnClickListener(v->showPage(2));
        header.addView(gear,new LinearLayout.LayoutParams(dp(42),dp(42)));
        root.addView(header);

        // Segmented tabs
        LinearLayout tabs=new LinearLayout(this); tabs.setOrientation(LinearLayout.HORIZONTAL);
        tabs.setPadding(dp(0),dp(0),dp(0),dp(0));
        String[] names={"Chat","AI Apps","Settings"};
        for(int i=0;i<3;i++){
            final int idx=i;
            tabBtns[i]=new Button(this); tabBtns[i].setText(names[i]); tabBtns[i].setAllCaps(false);
            tabBtns[i].setTextSize(14); tabBtns[i].setOnClickListener(v->showPage(idx));
            tabs.addView(tabBtns[i],new LinearLayout.LayoutParams(0,-2,1f));
        }
        root.addView(tabs,lp(-1,-2,16));

        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        root.addView(content,new LinearLayout.LayoutParams(-1,0,1f));
        pages[0]=chatPage(); pages[1]=appsPage(); pages[2]=settingsPage();
        for(View p:pages) content.addView(p,new LinearLayout.LayoutParams(-1,-1));
        showPage(0);
        refreshPill();
        if(userName().isEmpty()) setContentView(welcomePage(root));
        else { showGreeting(); setContentView(root); }
    }
    @Override protected void onResume(){ super.onResume(); if(aiGridHolder!=null) scanAiApps(); refreshPill(); }

    View welcomePage(View root){
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setBackgroundColor(BG); page.setPadding(dp(28),dp(64),dp(28),dp(32));
        page.addView(logoView(300));
        TextView h=display("Welcome to\nShakhawat.Ai",40,TEXT); page.addView(h,lp(-1,-2,26));
        TextView sub=tv("All your free AI in one place. When one limit ends, another takes over.",16,MUTED,false);
        sub.setLineSpacing(dp(4),1f); page.addView(sub,lp(-1,-2,16));
        View rule=new View(this); rule.setBackgroundColor(AMBER);
        LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(dp(44),dp(3)); rp.topMargin=dp(28);
        page.addView(rule,rp);
        TextView label=tv("Choose your name",18,TEXT,true); page.addView(label,lp(-1,-2,34));
        EditText name=new EditText(this); name.setHint("Your name"); name.setHintTextColor(FAINT);
        name.setTextColor(TEXT); name.setTextSize(18); name.setSingleLine(true);
        name.setPadding(dp(18),dp(16),dp(18),dp(16)); name.setBackground(glass(16));
        page.addView(name,lp(-1,-2,12));
        Button go=new Button(this); go.setText("Continue"); go.setAllCaps(false);
        go.setTextSize(16); go.setTypeface(Typeface.DEFAULT_BOLD); go.setTextColor(INK);
        go.setBackground(solid(AMBER,16)); go.setPadding(dp(18),dp(16),dp(18),dp(16));
        pressable(go);
        go.setOnClickListener(v->{
            String n=name.getText().toString().trim();
            if(n.isEmpty()){ toast("Write your name first"); return; }
            prefs.edit().putString("user_name",n).apply();
            root.setAlpha(0f); setContentView(root);
            root.animate().alpha(1f).setDuration(450).start();
            showGreeting();
        });
        page.addView(go,lp(-1,-2,16));
        TextView note=tv("Your keys stay only on your phone.",12,FAINT,false);
        page.addView(note,lp(-1,-2,18));
        for(int i=0;i<page.getChildCount();i++) fadeSlide(page.getChildAt(i),i*90);
        return page;
    }
    void cycleProvider(){
        if(keyCount()==0){ toast("Add a free key first"); showPage(2); return; }
        int cur=activeProvider(), next=cur;
        for(int k=1;k<=PROV.length;k++){ int i=(cur+k)%PROV.length; if(hasKey(i)){ next=i; break; } }
        prefs.edit().putInt("preferred",next).apply();
        refreshPill();
        toast("Active AI: "+PROV[next][0]+" (auto-switch still on)");
    }
    void refreshPill(){
        if(pillText==null) return;
        int a=activeProvider();
        pillText.setText("  "+PROV[a][0]+(hasKey(a)?"":" (no key)")+"  \u25BE");
        pillDot.setBackground(solid(hasKey(a)?GREEN:AMBER,999));
        if(profileStatus!=null)
            profileStatus.setText(keyCount()+" of "+PROV.length+" providers connected \u2022 auto-switch on");
        for(int i=0;i<provStatus.size()&&i<PROV.length;i++){
            provStatus.get(i).setText(hasKey(i)?"\u25CF Connected":"\u25CB Not added");
            provStatus.get(i).setTextColor(hasKey(i)?GREEN:FAINT);
        }
    }
    void showPage(int idx){
        for(int i=0;i<3;i++){
            pages[i].setVisibility(i==idx?View.VISIBLE:View.GONE);
            tabBtns[i].setBackground(solid(Color.TRANSPARENT,0));
            tabBtns[i].setTypeface(idx==i?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
            tabBtns[i].setTextColor(idx==i?AMBER:MUTED);
            tabBtns[i].setPadding(dp(6),dp(9),dp(6),dp(9));
        }
        if(idx==1) scanAiApps();
        pages[idx].setAlpha(0f); pages[idx].setTranslationY(dp(10));
        pages[idx].animate().alpha(1f).translationY(0f).setDuration(280)
            .setInterpolator(new android.view.animation.DecelerateInterpolator()).start();
    }

    // ---------- CHAT ----------
    void showGreeting(){
        LinearLayout g=new LinearLayout(this); g.setOrientation(LinearLayout.VERTICAL);
        g.setPadding(dp(4),dp(34),dp(4),dp(10));
        g.addView(logoView(280));
        TextView h=display(dayPart()+",\n"+(userName().isEmpty()?"friend":userName())+".",36,TEXT); g.addView(h,lp(-1,-2,20));
        TextView sub=tv(new SimpleDateFormat("EEEE, d MMMM",Locale.US).format(new Date())+"  \u00b7  What shall we create today?",15,MUTED,false); g.addView(sub,lp(-1,-2,6));
        String[][] sug={
            {"01","Write","Paragraphs, essays, emails","Write a short paragraph about "},
            {"02","Study help","Explain any topic simply","Explain this topic simply: "},
            {"03","Ideas","Brainstorm anything","Give me 5 ideas for "},
            {"04","Code","Build and debug code","Write code to "}};
        for(int r=0;r<2;r++){
            LinearLayout row=btnRow();
            for(int c=0;c<2;c++){
                String[] s=sug[r*2+c]; final String fill=s[3];
                LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
                card.setPadding(dp(18),dp(18),dp(18),dp(18)); card.setBackground(glass(16)); pressable(card);
                card.setClickable(true);
                card.setOnClickListener(v->{ input.setText(fill); input.setSelection(fill.length()); input.requestFocus(); });
                card.addView(tv(s[0],12,AMBER,true));
                card.addView(tv(s[1],16,TEXT,true),lp(-1,-2,12));
                card.addView(tv(s[2],12,MUTED,false),lp(-1,-2,3));
                LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1f);
                cp.leftMargin=dp(c==0?0:5); cp.rightMargin=dp(c==0?5:0); cp.topMargin=dp(12);
                row.addView(card,cp);
            }
            g.addView(row,lp(-1,-2,0));
        }
        TextView hint=tv("Add 2\u20133 free keys in Settings \u2014 when one AI hits its limit, I switch automatically.",12,FAINT,false);
        hint.setGravity(Gravity.CENTER); g.addView(hint,lp(-1,-2,20));
        greetingView=g; chatBox.addView(g);
        for(int i=0;i<g.getChildCount();i++) fadeSlide(g.getChildAt(i),i*80);
    }
    View chatPage(){
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top=new LinearLayout(this); top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL); top.setPadding(dp(2),dp(14),dp(2),dp(2));
        Button newBtn=new Button(this); newBtn.setText("+  New chat"); newBtn.setAllCaps(false);
        newBtn.setTextColor(INK); newBtn.setTextSize(14); newBtn.setTypeface(Typeface.DEFAULT_BOLD);
        newBtn.setBackground(solid(AMBER,12)); newBtn.setPadding(dp(16),dp(10),dp(16),dp(10));
        pressable(newBtn); newBtn.setOnClickListener(v->newChat());
        top.addView(newBtn);
        Button recBtn=new Button(this); recBtn.setText("Recent chats"); recBtn.setAllCaps(false);
        recBtn.setTextColor(MUTED); recBtn.setTextSize(14);
        recBtn.setBackground(glass(12)); recBtn.setPadding(dp(16),dp(10),dp(16),dp(10));
        pressable(recBtn);
        recBtn.setOnClickListener(v->{
            boolean show=recentBox.getVisibility()!=View.VISIBLE;
            recentBox.setVisibility(show?View.VISIBLE:View.GONE);
            if(show) refreshRecent();
        });
        LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(-2,-2); rlp.leftMargin=dp(10);
        top.addView(recBtn,rlp);
        page.addView(top);
        recentBox=new LinearLayout(this); recentBox.setOrientation(LinearLayout.VERTICAL);
        recentBox.setVisibility(View.GONE); recentBox.setPadding(dp(2),dp(10),dp(2),dp(4));
        page.addView(recentBox);
        chatScroll=new ScrollView(this); chatScroll.setFillViewport(true);
        chatScroll.setVerticalScrollBarEnabled(false);
        chatBox=new LinearLayout(this); chatBox.setOrientation(LinearLayout.VERTICAL);
        chatBox.setPadding(dp(2),dp(16),dp(2),dp(18));
        chatScroll.addView(chatBox);
        page.addView(chatScroll,new LinearLayout.LayoutParams(-1,0,1f));
        LinearLayout bar=new LinearLayout(this); bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(dp(10),dp(8),dp(8),dp(8)); bar.setBackground(glass(28));
        bar.setElevation(dp(8));
        Button plus=new Button(this); plus.setText("+"); plus.setTextColor(MUTED); plus.setTextSize(22);
        plus.setBackground(solid(Color.TRANSPARENT,999)); plus.setPadding(0,0,0,0);
        plus.setOnClickListener(v->toast("Attachments coming soon"));
        bar.addView(plus,new LinearLayout.LayoutParams(dp(40),dp(40)));
        input=new EditText(this);
        input.setHint("Message Shakhawat AI\u2026"); input.setHintTextColor(FAINT);
        input.setTextColor(TEXT); input.setTextSize(16); input.setMaxLines(4);
        input.setLineSpacing(dp(2),1f);
        input.setPadding(dp(4),dp(10),dp(4),dp(10)); input.setBackground(solid(Color.TRANSPARENT,0));
        bar.addView(input,new LinearLayout.LayoutParams(0,-2,1f));
        Button mic=new Button(this); mic.setText("\uD83C\uDFA4"); mic.setTextColor(MUTED); mic.setTextSize(15);
        mic.setBackground(solid(Color.TRANSPARENT,999)); mic.setPadding(0,0,0,0);
        mic.setOnClickListener(v->toast("Voice coming soon"));
        bar.addView(mic,new LinearLayout.LayoutParams(dp(40),dp(40)));
        sendBtn=new Button(this); sendBtn.setText("\u2191"); sendBtn.setTextSize(18);
        sendBtn.setTypeface(Typeface.DEFAULT_BOLD); sendBtn.setPadding(0,0,0,0);
        sendBtn.setTextColor(INK); sendBtn.setBackground(solid(AMBER,999)); pressable(sendBtn);
        LinearLayout.LayoutParams sp=new LinearLayout.LayoutParams(dp(42),dp(42)); sp.leftMargin=dp(2);
        bar.addView(sendBtn,sp);
        sendBtn.setOnClickListener(v->send());
        page.addView(bar,lp(-1,-2,8));
        TextView disc=tv("Shakhawat AI can make mistakes. Check important information.",11,FAINT,false);
        disc.setGravity(Gravity.CENTER); page.addView(disc,lp(-1,-2,8));
        return page;
    }
    void addBubble(String role,String text,String provider){
        // (animation applied at end of method)
        boolean user=role.equals("user"), notice=role.equals("notice");
        LinearLayout wrap=new LinearLayout(this); wrap.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams wp=new LinearLayout.LayoutParams(-1,-2); wp.topMargin=dp(14);
        if(user){
            wrap.setGravity(Gravity.END);
            TextView b=tv(text,16,TEXT,false);
            b.setLineSpacing(dp(3),1.15f); b.setTextIsSelectable(true);
            b.setPadding(dp(18),dp(13),dp(18),dp(13)); b.setBackground(glassColor(USERB,24));
            LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,-2); p.leftMargin=dp(64);
            wrap.addView(b,p);
            TextView t=tv(now(),10,FAINT,false);
            LinearLayout.LayoutParams tp=new LinearLayout.LayoutParams(-2,-2); tp.topMargin=dp(4); tp.rightMargin=dp(6);
            wrap.addView(t,tp);
        } else if(notice){
            wrap.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView b=tv(text,12,AMBER,false); b.setGravity(Gravity.CENTER);
            b.setLineSpacing(dp(2),1.1f); b.setTextIsSelectable(true);
            b.setPadding(dp(16),dp(10),dp(16),dp(10)); b.setBackground(glass(20));
            wrap.addView(b,new LinearLayout.LayoutParams(-2,-2));
        } else {
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(orb(30));
            LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
            TextView b=tv(text,16,TEXT,false);
            b.setLineSpacing(dp(3),1.2f); b.setTextIsSelectable(true);
            col.addView(b);
            TextView meta=tv((provider!=null?"via "+provider+"  \u2022  ":"")+now(),10,FAINT,false);
            col.addView(meta,lp(-1,-2,6));
            LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,-2,1f); cp.leftMargin=dp(12);
            row.addView(col,cp);
            wrap.addView(row);
        }
        chatBox.addView(wrap,wp);
        fadeSlide(wrap,0);
        chatScroll.post(()->chatScroll.fullScroll(View.FOCUS_DOWN));
    }
    JSONArray loadChats(){
        try{ return new JSONArray(prefs.getString("chats","[]")); }catch(Exception e){ return new JSONArray(); }
    }
    void saveCurrentChat(){
        if(history.isEmpty()) return;
        try{
            JSONArray all=loadChats(); JSONArray out=new JSONArray();
            if(currentChatId.isEmpty()) currentChatId=String.valueOf(System.currentTimeMillis());
            String title=history.get(0)[1]; if(title.length()>42) title=title.substring(0,42)+"\u2026";
            JSONObject cur=new JSONObject(); cur.put("id",currentChatId); cur.put("title",title);
            JSONArray msgs=new JSONArray();
            for(String[] h:history){ JSONObject m=new JSONObject(); m.put("r",h[0]); m.put("t",h[1]); msgs.put(m); }
            cur.put("msgs",msgs); out.put(cur);
            for(int i=0;i<all.length()&&out.length()<30;i++){
                JSONObject c=all.getJSONObject(i);
                if(!c.getString("id").equals(currentChatId)) out.put(c);
            }
            prefs.edit().putString("chats",out.toString()).apply();
        }catch(Exception e){}
    }
    void newChat(){
        saveCurrentChat();
        history.clear(); currentChatId="";
        chatBox.removeAllViews(); greetingView=null; showGreeting();
        if(recentBox!=null) recentBox.setVisibility(View.GONE);
        toast("New chat");
    }
    void openChat(JSONObject c){
        try{
            saveCurrentChat();
            history.clear(); chatBox.removeAllViews(); greetingView=null;
            currentChatId=c.getString("id");
            JSONArray msgs=c.getJSONArray("msgs");
            for(int i=0;i<msgs.length();i++){
                JSONObject m=msgs.getJSONObject(i);
                history.add(new String[]{m.getString("r"),m.getString("t")});
                addBubble(m.getString("r").equals("user")?"user":"ai",m.getString("t"),null);
            }
            recentBox.setVisibility(View.GONE);
        }catch(Exception e){ toast("Could not open chat"); }
    }
    void refreshRecent(){
        recentBox.removeAllViews();
        JSONArray all=loadChats();
        if(all.length()==0){ recentBox.addView(tv("No recent chats yet.",13,FAINT,false)); return; }
        for(int i=0;i<all.length();i++){
            try{
                final JSONObject c=all.getJSONObject(i);
                LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16),dp(13),dp(10),dp(13)); row.setBackground(glass(12));
                row.setClickable(true); pressable(row);
                row.setOnClickListener(v->openChat(c));
                TextView t=tv(c.getString("title"),14,TEXT,false); t.setSingleLine(true);
                t.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(t,new LinearLayout.LayoutParams(0,-2,1f));
                Button del=new Button(this); del.setText("\u2715"); del.setTextColor(FAINT); del.setTextSize(13);
                del.setBackground(solid(Color.TRANSPARENT,999)); del.setPadding(dp(8),dp(4),dp(8),dp(4));
                del.setOnClickListener(v->{
                    try{
                        JSONArray a=loadChats(),o=new JSONArray();
                        for(int j=0;j<a.length();j++) if(!a.getJSONObject(j).getString("id").equals(c.getString("id"))) o.put(a.getJSONObject(j));
                        prefs.edit().putString("chats",o.toString()).apply(); refreshRecent();
                    }catch(Exception e){}
                });
                row.addView(del);
                recentBox.addView(row,lp(-1,-2,i==0?0:8));
            }catch(Exception e){}
        }
    }
    void send(){
        if(busy) return;
        String msg=input.getText().toString().trim();
        if(msg.isEmpty()) return;
        input.setText("");
        if(greetingView!=null){ chatBox.removeView(greetingView); greetingView=null; }
        addBubble("user",msg,null);
        history.add(new String[]{"user",msg});
        busy=true; sendBtn.setText("\u2026");
        final List<String[]> hist=new ArrayList<>(history);
        final List<Integer> order=providerOrder();
        new Thread(()->{
            String lastErr="";
            for(int oi=0;oi<order.size();oi++){
                int i=order.get(oi);
                if(!hasKey(i)) continue;
                try{
                    String reply=callProvider(i,hist);
                    final int fi=i;
                    runOnUiThread(()->{
                        history.add(new String[]{"assistant",reply}); saveCurrentChat();
                        addBubble("ai",reply,PROV[fi][0]);
                        busy=false; sendBtn.setText("\u2191");
                    });
                    return;
                }catch(Exception e){
                    lastErr+=(lastErr.isEmpty()?"":"\n")+PROV[i][0]+": "+e.getMessage();
                    int nxt=-1;
                    for(int oj=oi+1;oj<order.size();oj++) if(hasKey(order.get(oj))){ nxt=order.get(oj); break; }
                    if(nxt>=0){
                        final String from=PROV[i][0], to=PROV[nxt][0];
                        runOnUiThread(()->addBubble("notice","Limit/problem on "+from+" \u2014 switched to "+to+" automatically.",null));
                    }
                }
            }
            final String err=lastErr;
            runOnUiThread(()->{
                addBubble("notice","Sob AI ekhon busy / limit sesh. Ektu pore abar try koro, or add another free key in Settings.\n("+err+")",null);
                busy=false; sendBtn.setText("\u2191");
            });
        }).start();
    }

    // ---------- PROVIDERS ----------
    String callProvider(int i,List<String[]> hist) throws Exception{
        String key=keyOf(i);
        if(PROV[i][2].equals("gemini")){
            JSONObject body=new JSONObject(); JSONArray contents=new JSONArray();
            for(String[] h:tail(hist)){
                JSONObject c=new JSONObject();
                c.put("role",h[0].equals("assistant")?"model":"user");
                JSONArray parts=new JSONArray(); parts.put(new JSONObject().put("text",h[1]));
                c.put("parts",parts); contents.put(c);
            }
            body.put("contents",contents);
            String url="https://generativelanguage.googleapis.com/v1beta/models/"+PROV[i][3]+":generateContent";
            JSONObject r=new JSONObject(httpPost(url,body.toString(),key,"x-goog-api-key",null));
            return r.getJSONArray("candidates").getJSONObject(0).getJSONObject("content")
                    .getJSONArray("parts").getJSONObject(0).getString("text").trim();
        }
        JSONObject body=new JSONObject(); body.put("model",PROV[i][3]);
        JSONArray msgs=new JSONArray();
        msgs.put(new JSONObject().put("role","system").put("content","You are Shakhawat AI, a friendly helpful assistant. Reply in the same language as the user (English or Bangla/Banglish). Keep answers clear and not too long."));
        for(String[] h:tail(hist)) msgs.put(new JSONObject().put("role",h[0]).put("content",h[1]));
        body.put("messages",msgs);
        Map<String,String> extra=null;
        if(PROV[i][0].equals("OpenRouter")){ extra=new HashMap<>(); extra.put("HTTP-Referer","https://shakhawat.ai"); extra.put("X-Title","Shakhawat AI"); }
        String auth=keyless(i)&&key.isEmpty()?null:"Bearer "+key;
        JSONObject r=new JSONObject(httpPost(PROV[i][2],body.toString(),auth,auth==null?null:"Authorization",extra));
        return r.getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim();
    }
    List<String[]> tail(List<String[]> h){ return h.size()<=20?h:h.subList(h.size()-20,h.size()); }
    String httpPost(String url,String body,String authVal,String authHeader,Map<String,String> extra) throws Exception{
        HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
        c.setRequestMethod("POST"); c.setDoOutput(true);
        c.setConnectTimeout(20000); c.setReadTimeout(60000);
        c.setRequestProperty("Content-Type","application/json");
        if(authHeader!=null) c.setRequestProperty(authHeader,authVal);
        if(extra!=null) for(Map.Entry<String,String> e:extra.entrySet()) c.setRequestProperty(e.getKey(),e.getValue());
        OutputStream os=c.getOutputStream(); os.write(body.getBytes("UTF-8")); os.close();
        int code=c.getResponseCode();
        InputStream is=code>=200&&code<300?c.getInputStream():c.getErrorStream();
        StringBuilder sb=new StringBuilder();
        if(is!=null){ BufferedReader br=new BufferedReader(new InputStreamReader(is,"UTF-8"));
            String line; while((line=br.readLine())!=null) sb.append(line); }
        if(code<200||code>=300){
            String m=sb.toString();
            if(m.length()>160) m=m.substring(0,160);
            throw new Exception("HTTP "+code+" "+m);
        }
        return sb.toString();
    }

    // ---------- SETTINGS ----------
    View settingsPage(){
        ScrollView sv=new ScrollView(this); sv.setVerticalScrollBarEnabled(false);
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(2),dp(20),dp(2),dp(28));
        // Profile header
        LinearLayout prof=new LinearLayout(this); prof.setOrientation(LinearLayout.HORIZONTAL);
        prof.setGravity(Gravity.CENTER_VERTICAL);
        prof.setPadding(dp(20),dp(20),dp(20),dp(20)); prof.setBackground(glass(28));
        prof.addView(orb(56));
        LinearLayout pcol=new LinearLayout(this); pcol.setOrientation(LinearLayout.VERTICAL);
        pcol.addView(tv("Shakhawat AI",20,TEXT,true));
        profileStatus=tv("",12,MUTED,false); pcol.addView(profileStatus,lp(-1,-2,4));
        pcol.addView(tv("v24 \u2022 personal edition",11,FAINT,false),lp(-1,-2,2));
        LinearLayout.LayoutParams pcp=new LinearLayout.LayoutParams(0,-2,1f); pcp.leftMargin=dp(16);
        prof.addView(pcol,pcp);
        page.addView(prof);
        page.addView(tv("Your name",20,TEXT,true),lp(-1,-2,26));
        page.addView(tv("This is the name the app calls you.",13,MUTED,false),lp(-1,-2,6));
        final EditText nameField=new EditText(this);
        nameField.setHint("Your name"); nameField.setHintTextColor(FAINT);
        nameField.setTextColor(TEXT); nameField.setTextSize(16); nameField.setSingleLine(true);
        nameField.setText(userName());
        nameField.setPadding(dp(18),dp(16),dp(18),dp(16)); nameField.setBackground(glass(16));
        page.addView(nameField,lp(-1,-2,12));
        Button saveName=new Button(this); saveName.setText("Save name"); saveName.setAllCaps(false);
        saveName.setTextColor(INK); saveName.setTextSize(15); saveName.setTypeface(Typeface.DEFAULT_BOLD);
        saveName.setBackground(solid(AMBER,16)); saveName.setPadding(dp(16),dp(14),dp(16),dp(14));
        pressable(saveName);
        saveName.setOnClickListener(v->{
            String n=nameField.getText().toString().trim();
            if(n.isEmpty()){ toast("Write your name first"); return; }
            prefs.edit().putString("user_name",n).apply();
            toast("Okay, "+n);
            if(greetingView!=null){ chatBox.removeView(greetingView); greetingView=null; showGreeting(); }
            showPage(0);
        });
        page.addView(saveName,lp(-1,-2,12));
        page.addView(tv("Free API Keys",20,TEXT,true),lp(-1,-2,30));
        page.addView(tv("Paste your own free keys. They are saved ONLY on this phone \u2014 never sent anywhere except that AI company. Add 2\u20133 keys so auto-switch can work.\n\nAndroid cannot take your logged-in ChatGPT/Gemini account from other apps. Free API keys are the legal way \u2014 same AI, your own account.",13,MUTED,false),lp(-1,-2,6));
        final EditText[] fields=new EditText[PROV.length];
        provStatus.clear();
        for(int i=0;i<PROV.length;i++){
            final int idx=i;
            LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
            card.setPadding(dp(20),dp(18),dp(20),dp(18)); card.setBackground(glass(28));
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView av=tv(PROV[i][6],16,TEXT,true); av.setGravity(Gravity.CENTER);
            av.setBackground(solid(PROVCOLOR[i],999));
            row.addView(av,new LinearLayout.LayoutParams(dp(46),dp(46)));
            LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
            col.addView(tv(PROV[i][0],16,TEXT,true));
            TextView st=tv("",12,FAINT,false); provStatus.add(st); col.addView(st,lp(-1,-2,2));
            col.addView(tv(PROV[i][5],12,MUTED,false),lp(-1,-2,2));
            LinearLayout.LayoutParams ccp=new LinearLayout.LayoutParams(0,-2,1f); ccp.leftMargin=dp(14);
            row.addView(col,ccp);
            card.addView(row);
            fields[i]=new EditText(this);
            fields[i].setHint(keyless(i)?"No key needed (optional)":"Paste "+PROV[i][0]+" API key here");
            fields[i].setHintTextColor(FAINT); fields[i].setTextColor(TEXT); fields[i].setTextSize(13);
            fields[i].setSingleLine(true);
            fields[i].setInputType(InputType.TYPE_CLASS_TEXT|InputType.TYPE_TEXT_VARIATION_PASSWORD);
            fields[i].setText(keyOf(i));
            fields[i].setPadding(dp(16),dp(14),dp(16),dp(14)); fields[i].setBackground(glassColor(CARD2,18));
            card.addView(fields[i],lp(-1,-2,16));
            Button get=new Button(this); get.setText("Get free key \u2197"); get.setAllCaps(false);
            get.setTextColor(CYAN); get.setTextSize(13); get.setBackground(solid(Color.TRANSPARENT,999));
            get.setPadding(dp(4),dp(8),dp(4),dp(2)); get.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
            get.setOnClickListener(v->{ try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(PROV[idx][4]))); }catch(Exception e){ toast("No browser found"); } });
            card.addView(get,lp(-1,-2,4));
            page.addView(card,lp(-1,-2,14));
        }
        Button save=new Button(this); save.setText("Save Keys"); save.setAllCaps(false);
        save.setTextColor(INK); save.setTextSize(16); pressable(save); save.setTypeface(Typeface.DEFAULT_BOLD);
        save.setBackground(accentGrad(999)); save.setPadding(dp(16),dp(16),dp(16),dp(16));
        save.setOnClickListener(v->{
            SharedPreferences.Editor e=prefs.edit();
            for(int i=0;i<PROV.length;i++) e.putString(PROV[i][1],fields[i].getText().toString().trim());
            e.apply(); refreshPill();
            toast(keyCount()+" key(s) saved on this phone");
            addBubble("notice","Keys saved ("+keyCount()+" provider"+(keyCount()==1?"":"s")+" ready). Ekhon chat koro!",null);
            showPage(0);
        });
        page.addView(save,lp(-1,-2,18));
        Button clear=new Button(this); clear.setText("Clear chat history"); clear.setAllCaps(false);
        clear.setTextColor(MUTED); clear.setBackground(glass(999)); clear.setPadding(dp(16),dp(13),dp(16),dp(13));
        clear.setOnClickListener(v->{ history.clear(); chatBox.removeAllViews(); greetingView=null; showGreeting(); toast("Chat cleared"); });
        page.addView(clear,lp(-1,-2,12));
        page.addView(credit(),lp(-1,-2,28));
        sv.addView(page); return sv;
    }

    // ---------- AI APPS ----------
    View sectionTitle(String title,String sub){
        LinearLayout h=new LinearLayout(this); h.setOrientation(LinearLayout.VERTICAL);
        h.addView(tv(title,20,TEXT,true));
        if(sub!=null) h.addView(tv(sub,12,MUTED,false),lp(-1,-2,3));
        return h;
    }
    View appsPage(){
        ScrollView sv=new ScrollView(this); sv.setVerticalScrollBarEnabled(false);
        LinearLayout page=new LinearLayout(this); page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(2),dp(20),dp(2),dp(28));
        aiCount=tv("Your AI Apps",20,TEXT,true);
        page.addView(aiCount);
        page.addView(tv("Installed on your phone \u2014 tap to open.",12,MUTED,false),lp(-1,-2,3));
        prompt=new EditText(this);
        prompt.setHint("Type a question, tap an AI \u2014 it copies for pasting");
        prompt.setHintTextColor(FAINT); prompt.setTextColor(TEXT); prompt.setTextSize(14);
        prompt.setMinLines(2); prompt.setGravity(Gravity.TOP); prompt.setLineSpacing(dp(2),1.1f);
        prompt.setPadding(dp(18),dp(16),dp(18),dp(16)); prompt.setBackground(glass(24));
        page.addView(prompt,lp(-1,-2,16));
        aiGridHolder=new LinearLayout(this); aiGridHolder.setOrientation(LinearLayout.VERTICAL);
        page.addView(aiGridHolder,lp(-1,-2,14));
        page.addView(sectionTitle("Free AI on the Web \u2022 "+WEB.length,"No install needed \u2014 opens in your browser."),lp(-1,-2,26));
        page.addView(webGrid(),lp(-1,-2,14));
        status=tv("Ready",13,MUTED,false); page.addView(status,lp(-1,-2,16));
        sv.addView(page); return sv;
    }
    Button toolBtn(String s,View.OnClickListener c){
        Button b=new Button(this); b.setText(s); b.setTextColor(TEXT); b.setTextSize(14);
        b.setAllCaps(false); b.setBackground(glassColor(CARD2,18)); b.setPadding(dp(10),dp(14),dp(10),dp(14));
        b.setOnClickListener(c);
        LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.topMargin=dp(10); b.setLayoutParams(p);
        return b;
    }
    LinearLayout btnRow(){ LinearLayout r=new LinearLayout(this); r.setOrientation(LinearLayout.HORIZONTAL); return r; }
    LinearLayout.LayoutParams rowLp(){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);
        p.topMargin=dp(10); p.leftMargin=dp(5); p.rightMargin=dp(5); return p; }
    LinearLayout.LayoutParams cardLp(){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,-2,1f);
        p.leftMargin=dp(5); p.rightMargin=dp(5); p.bottomMargin=dp(10); return p; }
    boolean isAiApp(String label,String pkg){
        if(KNOWN.contains(pkg)) return true;
        String l=label.toLowerCase(Locale.US), p=pkg.toLowerCase(Locale.US);
        if(l.matches(".*\\bai\\b.*")) return true;
        for(String k:KEYWORDS) if(l.contains(k)||p.contains(k.replace(" ",""))) return true;
        return false;
    }
    void scanAiApps(){
        if(aiGridHolder==null) return;
        aiGridHolder.removeAllViews();
        PackageManager pm=getPackageManager();
        List<ApplicationInfo> found=new ArrayList<>();
        try{ for(ApplicationInfo ai:pm.getInstalledApplications(0)){
            if(ai.packageName.equals(getPackageName())) continue;
            if(pm.getLaunchIntentForPackage(ai.packageName)==null) continue;
            if(isAiApp(pm.getApplicationLabel(ai).toString(),ai.packageName)) found.add(ai);
        }}catch(Exception e){}
        Collections.sort(found,(a,b)->pm.getApplicationLabel(a).toString().compareToIgnoreCase(pm.getApplicationLabel(b).toString()));
        aiCount.setText("Your AI Apps \u2022 "+found.size());
        if(found.isEmpty()){
            TextView none=tv("No AI apps found \u2014 use Free AI on the Web below.",13,MUTED,false);
            none.setPadding(dp(18),dp(18),dp(18),dp(18)); none.setBackground(glass(24));
            aiGridHolder.addView(none); return;
        }
        LinearLayout row=null;
        for(int i=0;i<found.size();i++){
            if(i%3==0){ row=btnRow(); aiGridHolder.addView(row); }
            final ApplicationInfo ai=found.get(i);
            String label=pm.getApplicationLabel(ai).toString();
            Drawable icon=null; try{ icon=pm.getApplicationIcon(ai); }catch(Exception e){}
            row.addView(card(label,"Tap to open",icon,null,v->openAiApp(ai,label)),cardLp());
        }
        if(row!=null){ int rem=found.size()%3; if(rem!=0) for(int i=rem;i<3;i++) row.addView(new View(this),cardLp()); }
    }
    LinearLayout card(String name,String sub,Drawable icon,String letter,View.OnClickListener c){
        LinearLayout card=new LinearLayout(this); card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp(8),dp(20),dp(8),dp(18)); card.setBackground(glass(28));
        card.setClickable(true); card.setOnClickListener(c);
        if(icon!=null){ ImageView iv=new ImageView(this); iv.setImageDrawable(icon);
            card.addView(iv,new LinearLayout.LayoutParams(dp(54),dp(54))); }
        else{ TextView av=tv(letter,20,TEXT,true); av.setGravity(Gravity.CENTER);
            int[] gg=GRADS[Math.abs(name.hashCode())%GRADS.length];
            av.setBackground(grad(gg[0],gg[1],999)); card.addView(av,new LinearLayout.LayoutParams(dp(54),dp(54))); }
        TextView n=tv(name,14,TEXT,true); n.setGravity(Gravity.CENTER); n.setMaxLines(2);
        n.setEllipsize(TextUtils.TruncateAt.END); card.addView(n,lp(-1,-2,12));
        TextView s=tv(sub,11,MUTED,false); s.setGravity(Gravity.CENTER); card.addView(s,lp(-1,-2,3));
        return card;
    }
    LinearLayout webGrid(){
        LinearLayout holder=new LinearLayout(this); holder.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row=null;
        for(int i=0;i<WEB.length;i++){
            if(i%3==0){ row=btnRow(); holder.addView(row); }
            final String[] w=WEB[i];
            row.addView(card(w[0],"Web \u2022 Free",null,w[2],v->openWeb(w[0],w[1])),cardLp());
        }
        return holder;
    }
    boolean copyPrompt(){
        String t=prompt.getText().toString().trim(); if(t.isEmpty()) return false;
        ClipboardManager cm=(ClipboardManager)getSystemService(Context.CLIPBOARD_SERVICE);
        if(cm!=null) cm.setPrimaryClip(ClipData.newPlainText("Shakhawat AI prompt",t));
        return true;
    }
    void openAiApp(ApplicationInfo ai,String label){
        boolean copied=copyPrompt();
        Intent i=getPackageManager().getLaunchIntentForPackage(ai.packageName);
        if(i==null){ toast("Cannot open "+label); return; }
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        try{ startActivity(i); if(copied) toast("Prompt copied, paste it in "+label); }
        catch(Exception e){ toast("Could not open "+label); }
    }
    void openWeb(String name,String url){
        boolean copied=copyPrompt();
        try{ startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));
            if(copied) toast("Prompt copied, paste it in "+name); }
        catch(Exception e){ toast("No browser found"); }
    }
    void setStatus(String s){ if(status!=null) status.setText(s); }
}
