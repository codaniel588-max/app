package com.codaniel588.boardai;

import android.app.Activity;
import android.os.Bundle;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=0xFFF5F7FC, INK=0xFF17233B, MUTED=0xFF718096, PURPLE=0xFF5B55E7, TEAL=0xFF18A999, WHITE=0xFFFFFFFF;
    private LinearLayout root, content, nav;
    private TextToSpeech tts;
    private boolean ttsReady=false;
    private String screen="home";
    private int quizIndex=0, quizScore=0, learned=0, placementIndex=0, placementScore=0;
    private EditText chatInput;
    private LinearLayout chatMessages;
    private String scenario="היכרות";
    private int scenarioStep=0;

    public MainActivity(){}
    private static SharedPreferences prefsHolder;

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefsHolder=getSharedPreferences("english_course",MODE_PRIVATE);
        learned=prefsHolder.getInt("learned",0);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(WHITE);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        tts=new TextToSpeech(this,status->{ if(status==TextToSpeech.SUCCESS){ int result=tts.setLanguage(Locale.US); ttsReady=result!=TextToSpeech.LANG_MISSING_DATA && result!=TextToSpeech.LANG_NOT_SUPPORTED; }});
        buildShell();
        if(prefsHolder.getBoolean("placement_done",false)) showHome(); else showPlacementIntro();
    }

    private void buildShell(){
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG); root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ScrollView scroll=new ScrollView(this); scroll.setFillViewport(true); scroll.addView(content,new ScrollView.LayoutParams(-1,-2));
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this); nav.setGravity(Gravity.CENTER); nav.setPadding(dp(5),dp(8),dp(5),dp(8)); nav.setBackgroundColor(WHITE);
        root.addView(nav,new LinearLayout.LayoutParams(-1,dp(66)));
        setContentView(root);
        updateNav();
        nav.setVisibility(prefsHolder.getBoolean("placement_done",false)?View.VISIBLE:View.GONE);
    }

    private void updateNav(){
        nav.removeAllViews();
        String[][] items={{"בית","⌂","home"},{"מילים","Aa","words"},{"שיחה","☏","chat"},{"תרגול","✓","practice"},{"התקדמות","↗","progress"}};
        for(String[] item:items){
            LinearLayout tab=new LinearLayout(this); tab.setOrientation(LinearLayout.VERTICAL); tab.setGravity(Gravity.CENTER);
            TextView icon=txt(item[1],20,true,screen.equals(item[2])?PURPLE:MUTED); icon.setGravity(Gravity.CENTER);
            TextView label=txt(item[0],11,true,screen.equals(item[2])?PURPLE:MUTED); label.setGravity(Gravity.CENTER);
            tab.addView(icon); tab.addView(label);
            tab.setOnClickListener(v->{screen=item[2]; updateNav(); if(screen.equals("home"))showHome(); else if(screen.equals("words"))showWords(); else if(screen.equals("chat"))showChat(); else if(screen.equals("practice"))startQuiz(); else showProgress();});
            nav.addView(tab,new LinearLayout.LayoutParams(0,-1,1));
        }
    }

    private void base(String title,String subtitle){
        content.removeAllViews();
        LinearLayout head=new LinearLayout(this); head.setOrientation(LinearLayout.VERTICAL); head.setPadding(dp(20),dp(22),dp(20),dp(18)); head.setBackground(bgDrawable(WHITE,0,0,22,22));
        TextView brand=txt("ENGLISH • אנגלית בכיף",11,true,PURPLE); head.addView(brand);
        TextView h=txt(title,27,true,INK); h.setPadding(0,dp(7),0,0); head.addView(h);
        TextView sub=txt(subtitle,14,false,MUTED); sub.setPadding(0,dp(5),0,0); head.addView(sub);
        content.addView(head,margin(-1,-2,0,0,0,14));
    }


    private final String[][] placementQuestions={
        {"Choose the correct translation: Hello","שלום","להתראות","בבקשה","1"},
        {"Complete: I ___ a student.","am","is","are","1"},
        {"What is the meaning of \"usually\"?","לעיתים רחוקות","בדרך כלל","אף פעם","2"},
        {"Choose the correct sentence.","She go to work.","She going to work.","She goes to work.","3"},
        {"Complete: I have lived here ___ 2020.","for","since","during","2"},
        {"What does \"although\" express?","ניגוד","סיבה","תוצאה","1"},
        {"Choose the best response: \"Would you mind opening the window?\"","Not at all.","Yes, I would mind it.","I don't know window.","1"},
        {"Complete: If I had known, I ___ you.","will call","would have called","called","2"}
    };

    private void showPlacementIntro(){
        screen="placement"; nav.setVisibility(View.GONE); content.removeAllViews();
        LinearLayout page=card(); page.setPadding(dp(22),dp(26),dp(22),dp(24));
        TextView mark=txt("ENGLISH • מבחן התאמה",12,true,PURPLE); page.addView(mark);
        page.addView(txt("בואו נמצא את הרמה שלך",27,true,INK),margin(-1,-2,0,12,0,0));
        page.addView(txt("לפני שמתחילים, נבדוק בקצרה מה כבר מוכר לך באנגלית. לפי התוצאה נבנה לך מסלול לימוד מתאים.",16,false,MUTED),margin(-1,-2,0,6,0,18));
        page.addView(txt("• 8 שאלות קצרות\n• רמת קושי שעולה בהדרגה\n• אין ציון עובר או נכשל\n• אפשר לחזור על המבחן בכל עת",15,false,INK),margin(-1,-2,0,0,0,20));
        page.addView(action("מתחילים במבחן",PURPLE,()->{placementIndex=0;placementScore=0;showPlacementQuestion();}));
        content.addView(page,margin(-1,-2,16,32,16,16));
        TextView offline=txt("המבחן פועל ללא אינטרנט ונשמר רק במכשיר.",12,false,MUTED);offline.setGravity(Gravity.CENTER);content.addView(offline);
    }

    private void showPlacementQuestion(){
        screen="placement"; content.removeAllViews();
        LinearLayout header=card(); header.addView(txt("מבחן מיון לרמה",13,true,PURPLE));
        header.addView(txt("שאלה "+(placementIndex+1)+" מתוך "+placementQuestions.length,20,true,INK),margin(-1,-2,0,8,0,8));
        ProgressBar progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        progress.setMax(placementQuestions.length);progress.setProgress(placementIndex+1);
        header.addView(progress,new LinearLayout.LayoutParams(-1,dp(8)));
        content.addView(header,margin(-1,-2,16,18,16,12));
        String[] q=placementQuestions[placementIndex];
        LinearLayout panel=card();panel.addView(txt(q[0],21,true,INK),margin(-1,-2,0,0,0,18));
        String[] options={q[1],q[2],q[3]};
        for(int i=0;i<3;i++){
            final int selected=i+1;
            Button choice=button(options[i],0xFFF0F2F8);choice.setTextColor(INK);
            panel.addView(choice,margin(-1,dp(56),0,7,0,0));
            choice.setOnClickListener(v->{if(selected==Integer.parseInt(q[4]))placementScore++;placementIndex++;if(placementIndex<placementQuestions.length)showPlacementQuestion();else showPlacementResult();});
        }
        content.addView(panel,margin(-1,-2,16,0,16,14));
        TextView help=txt("בחרו את התשובה המתאימה ביותר. אין הגבלת זמן.",13,false,MUTED);help.setGravity(Gravity.CENTER);content.addView(help);
    }

    private void showPlacementResult(){
        int score=placementScore; String level,detail,route;
        if(score<=2){level="מתחילים";detail="נתחיל מהיסודות: מילים יומיומיות, משפטים קצרים והיכרות עם הזמנים.";route="אוצר מילים בסיסי";}
        else if(score<=4){level="בסיסי";detail="נחזק אוצר מילים, מבנה משפטים ושיחות קצרות מהיום־יום.";route="משפטים ושיחות יומיומיות";}
        else if(score<=6){level="בינוני";detail="נתרגל שיחה שוטפת יותר, זמנים מורכבים והבנת טקסטים.";route="שיחה ודקדוק ברמה בינונית";}
        else {level="מתקדם";detail="נתמקד בדיוק, ביטויים טבעיים, הבנת הנקרא ושיחה מורכבת.";route="אנגלית מתקדמת";}
        prefsHolder.edit().putBoolean("placement_done",true).putInt("placement_score",score).putString("level_name",level).putString("learning_route",route).apply();
        screen="placementResult";content.removeAllViews();
        LinearLayout result=card();result.setPadding(dp(22),dp(28),dp(22),dp(26));
        TextView emoji=txt("🎉",38,true,PURPLE);emoji.setGravity(Gravity.CENTER);result.addView(emoji);
        TextView title=txt("מצאנו את נקודת ההתחלה שלך",23,true,INK);title.setGravity(Gravity.CENTER);result.addView(title,margin(-1,-2,0,8,0,0));
        TextView levelText=txt("הרמה שלך: "+level,24,true,PURPLE);levelText.setGravity(Gravity.CENTER);result.addView(levelText,margin(-1,-2,0,14,0,0));
        TextView scoreText=txt("ענית נכון על "+score+" מתוך "+placementQuestions.length+" שאלות",15,true,MUTED);scoreText.setGravity(Gravity.CENTER);result.addView(scoreText);
        result.addView(txt(detail,15,false,INK),margin(-1,-2,0,18,0,0));
        result.addView(txt("המסלול המומלץ: "+route,16,true,TEAL),margin(-1,-2,0,16,0,18));
        result.addView(action("למסלול הלימוד שלי",PURPLE,()->{nav.setVisibility(View.VISIBLE);screen="home";updateNav();showHome();}));
        content.addView(result,margin(-1,-2,16,36,16,18));
    }

    private void showHome(){
        screen="home"; updateNav(); base("מתחילים לדבר אנגלית","כמה דקות ביום, והביטחון באנגלית גדל.");
        LinearLayout levelCard=card(); levelCard.addView(txt("הרמה שלך: "+prefsHolder.getString("level_name","מתחילים"),16,true,TEAL)); levelCard.addView(txt("המסלול שלך: "+prefsHolder.getString("learning_route","אוצר מילים בסיסי"),13,false,MUTED),margin(-1,-2,0,5,0,0)); content.addView(levelCard,margin(-1,-2,16,0,16,12));
        LinearLayout hero=card(); hero.setBackground(bgDrawable(0xFF242B58,22));
        hero.addView(txt("המסע שלך לאנגלית מתחיל כאן ✨",20,true,WHITE));
        hero.addView(txt("לומדים מילים, מתרגלים שיחות ומתקדמים בקצב שלך.",14,false,0xFFE0E5FF),margin(-1,-2,0,8,0,14));
        hero.addView(action("מתחילים ללמוד",PURPLE,()->{screen="words";updateNav();showWords();}));
        content.addView(hero,margin(-1,-2,16,0,16,14));
        LinearLayout stats=new LinearLayout(this); stats.setOrientation(LinearLayout.HORIZONTAL);
        stats.addView(statCard("מילים שנלמדו",String.valueOf(learned),"📚"),new LinearLayout.LayoutParams(0,dp(94),1));
        stats.addView(statCard("תרגול יומי","5 דקות","⏱"),marginWeight(1,0,8,0,0));
        content.addView(stats,margin(-1,-2,16,0,16,16));
        content.addView(sectionTitle("מה לומדים היום?"));
        addHomeTile("📖","אוצר מילים","מילים שימושיות עם תרגום והגייה","words");
        addHomeTile("💬","שיחה באנגלית","תרחישים יומיומיים עם בוט מובנה","chat");
        addHomeTile("🎯","תרגול קצר","שאלות, תשובות וחיזוק הזיכרון","practice");
        LinearLayout note=card(); note.addView(txt("עובד גם בלי אינטרנט",16,true,TEAL)); note.addView(txt("כל התרגולים והתרחישים נמצאים בתוך האפליקציה. ההתקדמות נשמרת במכשיר.",13,false,MUTED),margin(-1,-2,0,6,0,0)); content.addView(note,margin(-1,-2,16,10,16,20));
    }

    private void addHomeTile(String emoji,String title,String sub,String target){
        LinearLayout c=card(); c.setOrientation(LinearLayout.HORIZONTAL); TextView e=txt(emoji,26,true,PURPLE); c.addView(e,margin(-2,-2,0,0,14,0));
        LinearLayout words=new LinearLayout(this); words.setOrientation(LinearLayout.VERTICAL); words.addView(txt(title,16,true,INK)); words.addView(txt(sub,12,false,MUTED),margin(-1,-2,0,4,0,0)); c.addView(words,new LinearLayout.LayoutParams(0,-2,1));
        c.addView(txt("‹",26,true,PURPLE)); c.setOnClickListener(v->{screen=target;updateNav();if(target.equals("words"))showWords();else if(target.equals("chat"))showChat();else startQuiz();});
        content.addView(c,margin(-1,-2,16,0,16,10));
    }

    private void showWords(){
        screen="words"; updateNav(); base("אוצר המילים","מילים שימושיות באנגלית עם תרגום והגייה.");
        String[][] data={{"Hello","שלום","heh-LOH"},{"Thank you","תודה","THANK yoo"},{"Please","בבקשה","pleez"},{"Good morning","בוקר טוב","good MOR-ning"},{"Water","מים","WAW-ter"},{"Food","אוכל","food"},{"House","בית","hows"},{"Work","עבודה","werk"},{"Friend","חבר","frend"},{"Beautiful","יפה","BYOO-ti-ful"},{"Understand","להבין","un-der-STAND"},{"Tomorrow","מחר","tuh-MOR-oh"},{"Where is…?","איפה נמצא…?","wair iz"},{"How much?","כמה זה עולה?","how much"},{"I need help","אני צריך עזרה","eye need help"},{"I don't know","אני לא יודע","eye dohnt noh"}};
        for(String[] w:data){
            LinearLayout row=card(); row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout labels=new LinearLayout(this); labels.setOrientation(LinearLayout.VERTICAL);
            labels.addView(txt(w[0],18,true,INK)); labels.addView(txt(w[1]+"  •  "+w[2],13,false,MUTED),margin(-1,-2,0,4,0,0));
            row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            TextView listen=txt("🔊",22,true,PURPLE); listen.setPadding(dp(10),dp(6),dp(10),dp(6)); row.addView(listen);
            listen.setOnClickListener(v->speak(w[0]));
            row.setOnClickListener(v->{speak(w[0]);learned++;prefsHolder.edit().putInt("learned",learned).apply();});
            content.addView(row,margin(-1,-2,16,0,16,9));
        }
        TextView tip=txt("טיפ: לחצו על מילה כדי לשמוע אותה. ההגייה משתמשת בקול האנגלי שמותקן במכשיר.",12,false,MUTED); tip.setPadding(dp(18),dp(8),dp(18),dp(18)); content.addView(tip);
    }

    private void showChat(){
        screen="chat"; updateNav(); base("בואו נדבר באנגלית","בחרו מצב שיחה וענו באנגלית. הבוט מגיב לפי תרחישים מובנים.");
        LinearLayout choose=card(); choose.addView(txt("בחרו תרחיש",16,true,INK));
        String[] scenarios={"היכרות","בבית קפה","במלון","קניות","כיוונים בדרך"};
        Spinner spinner=new Spinner(this); ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,scenarios); spinner.setAdapter(adapter); spinner.setSelection(Math.max(0,Arrays.asList(scenarios).indexOf(scenario))); choose.addView(spinner,margin(-1,dp(48),0,8,0,0));
        content.addView(choose,margin(-1,-2,16,0,16,10));
        chatMessages=new LinearLayout(this); chatMessages.setOrientation(LinearLayout.VERTICAL); chatMessages.setPadding(dp(12),dp(12),dp(12),dp(12)); chatMessages.setBackground(bgDrawable(WHITE,18));
        content.addView(chatMessages,margin(-1,-2,16,0,16,10));
        LinearLayout composer=new LinearLayout(this); composer.setGravity(Gravity.CENTER_VERTICAL);
        chatInput=new EditText(this); chatInput.setSingleLine(true); chatInput.setHint("כתבו תשובה באנגלית…"); chatInput.setTextSize(15); chatInput.setPadding(dp(12),dp(10),dp(12),dp(10)); chatInput.setBackground(bgDrawable(WHITE,14)); composer.addView(chatInput,new LinearLayout.LayoutParams(0,dp(50),1));
        Button send=button("שליחה",PURPLE); composer.addView(send,margin(-2,dp(50),8,0,0,0)); content.addView(composer,margin(-1,-2,16,0,16,18));
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){String next=scenarios[pos];if(!next.equals(scenario)){scenario=next;scenarioStep=0;renderChatStart();}}});
        send.setOnClickListener(v->sendChat()); renderChatStart();
    }

    private void renderChatStart(){
        if(chatMessages==null)return; chatMessages.removeAllViews(); scenarioStep=0;
        String prompt=chatPrompt(); addBubble("מדריך",prompt,false);
    }
    private String chatPrompt(){
        if(scenario.equals("בבית קפה"))return "Hello! Welcome. What would you like to drink?";
        if(scenario.equals("במלון"))return "Good evening! Do you have a reservation?";
        if(scenario.equals("קניות"))return "Hi! Can I help you find something?";
        if(scenario.equals("כיוונים בדרך"))return "Excuse me! Where would you like to go?";
        return "Hello! Nice to meet you. What is your name?";
    }
    private void sendChat(){
        if(chatInput==null)return; String answer=chatInput.getText().toString().trim(); if(answer.isEmpty())return;
        addBubble("אתם",answer,true); chatInput.setText("");
        String lower=answer.toLowerCase(Locale.US); String reply; String tip="";
        if(!lower.matches(".*\\b(i am|i'm|my name|i would|i want|i\u2019d|yes|no|please|thank|hello|hi|good|the|a|an|to|is|are|can|where|one|two|water|coffee|tea|room|help|looking|go|need|like).*")){
            tip="נסה לבנות משפט קצר עם I, למשל: I would like…";
        } else if(lower.contains("i am") && lower.contains("name")) tip="אפשר לומר בפשטות: My name is…";
        if(scenario.equals("בבית קפה")) reply=lower.contains("coffee")||lower.contains("tea")||lower.contains("water")?"Great choice! Would you like anything to eat?":"You can say: I would like a coffee, please.";
        else if(scenario.equals("במלון")) reply=lower.contains("yes")||lower.contains("reservation")?"Wonderful. May I have your name, please?":"You can say: Yes, I have a reservation.";
        else if(scenario.equals("קניות")) reply=lower.contains("looking")||lower.contains("shirt")||lower.contains("shoes")?"Sure! What size or color do you need?":"You can say: I'm looking for a shirt, please.";
        else if(scenario.equals("כיוונים בדרך")) reply=lower.contains("station")||lower.contains("hotel")||lower.contains("center")?"Go straight ahead and turn left at the next street.":"You can ask: How can I get to the train station?";
        else reply=lower.contains("name")||lower.contains("daniel")?"Nice to meet you! Where are you from?":"You can answer: My name is Daniel. What's your name?";
        if(!tip.isEmpty())addBubble("טיפ בעברית",tip,false);
        addBubble("מדריך",reply,false);
        scenarioStep++;
    }
    private void addBubble(String who,String message,boolean user){
        LinearLayout b=new LinearLayout(this); b.setOrientation(LinearLayout.VERTICAL); b.setPadding(dp(12),dp(9),dp(12),dp(9)); b.setBackground(bgDrawable(user?0xFFECEBFF:0xFFF3F6FA,14));
        b.addView(txt(who,11,true,user?PURPLE:TEAL)); TextView m=txt(message,15,false,INK); m.setGravity(Gravity.LEFT); b.addView(m,margin(-1,-2,0,3,0,0));
        chatMessages.addView(b,margin(-1,-2,0,0,0,8));
    }

    private void startQuiz(){screen="practice";updateNav();quizIndex=0;quizScore=0;showQuizQuestion();}
    private final String[][] questions={
        {"איך אומרים באנגלית ״תודה״?","Please","Thank you","Sorry","2"},
        {"מה פירוש המילה Water?","מים","אוכל","בית","1"},
        {"בחרו את המשפט הנכון:","I is happy","I am happy","I are happy","2"},
        {"איך אומרים ״איפה השירותים?״","Where is the bathroom?","How much bathroom?","I need bathroom where?","1"},
        {"מה פירוש Tomorrow?","אתמול","היום","מחר","3"},
        {"השלימו: She ___ a student.","am","is","are","2"}
    };
    private void showQuizQuestion(){
        base("תרגול קצר","שאלה "+(quizIndex+1)+" מתוך "+questions.length+" • בחרו תשובה אחת.");
        if(quizIndex>=questions.length){
            LinearLayout result=card(); result.addView(txt("סיימתם! 🎉",24,true,PURPLE)); result.addView(txt("עניתם נכון על "+quizScore+" מתוך "+questions.length+" שאלות.",17,true,INK),margin(-1,-2,0,10,0,12));
            result.addView(action("מבחן נוסף",PURPLE,()->startQuiz())); content.addView(result,margin(-1,-2,16,10,16,10)); prefsHolder.edit().putInt("last_score",quizScore).apply();return;
        }
        String[] q=questions[quizIndex]; LinearLayout panel=card(); panel.addView(txt(q[0],20,true,INK));
        String[] opts={q[1],q[2],q[3]}; for(int i=0;i<3;i++){final int choice=i+1; Button b=button(opts[i],0xFFF0F2F8); b.setTextColor(INK); panel.addView(b,margin(-1,dp(54),0,10,0,0)); b.setOnClickListener(v->{if(choice==Integer.parseInt(q[4]))quizScore++;quizIndex++;showQuizQuestion();});}
        content.addView(panel,margin(-1,-2,16,10,16,12));
        TextView score=txt("תשובות נכונות עד עכשיו: "+quizScore,13,true,MUTED); score.setPadding(dp(20),dp(4),dp(20),dp(12)); content.addView(score);
    }

    private void showProgress(){
        screen="progress";updateNav();base("ההתקדמות שלי","כל צעד קטן מקרב אותך לשטף באנגלית.");
        LinearLayout c=card(); c.addView(txt("📚  "+learned+" מילים שנלמדו",20,true,INK)); c.addView(txt("המשיכו לחזור על המילים ולתרגל שיחות קצרות מדי יום.",14,false,MUTED),margin(-1,-2,0,8,0,0)); content.addView(c,margin(-1,-2,16,0,16,12));
        LinearLayout d=card(); d.addView(txt("🎯  תוצאת התרגול האחרון",16,true,INK)); d.addView(txt(prefsHolder.getInt("last_score",0)+" תשובות נכונות במבחן האחרון",14,false,MUTED),margin(-1,-2,0,8,0,0)); content.addView(d,margin(-1,-2,16,0,16,12));
        content.addView(action("להמשיך ללמוד",PURPLE,()->{screen="words";updateNav();showWords();}),margin(-1,dp(52),16,8,16,10));
        content.addView(action("לבצע מבחן מיון מחדש",0xFF77718F,()->{placementIndex=0;placementScore=0;showPlacementIntro();}),margin(-1,dp(52),16,8,16,10));
        TextView offline=txt("הנתונים נשמרים מקומית במכשיר שלך.",12,false,MUTED);offline.setGravity(Gravity.CENTER);content.addView(offline,margin(-1,-2,0,12,0,20));
    }

    private LinearLayout statCard(String title,String value,String icon){LinearLayout c=card();c.addView(txt(icon+"  "+title,12,true,MUTED));c.addView(txt(value,21,true,INK),margin(-1,-2,0,7,0,0));return c;}
    private TextView sectionTitle(String s){TextView t=txt(s,18,true,INK);t.setPadding(dp(20),dp(8),dp(20),dp(10));content.addView(t);return t;}
    private LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(LinearLayout.VERTICAL);c.setPadding(dp(16),dp(15),dp(16),dp(15));c.setBackground(bgDrawable(WHITE,18));return c;}
    private Button action(String label,int color,Runnable run){Button b=button(label,color);b.setTextColor(WHITE);b.setOnClickListener(v->run.run());return b;}
    private Button button(String label,int color){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(bgDrawable(color,14));b.setPadding(dp(12),dp(5),dp(12),dp(5));return b;}
    private TextView txt(String s,int size,boolean bold,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable bgDrawable(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;}
    private GradientDrawable bgDrawable(int color,int tl,int tr,int bl,int br){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadii(new float[]{dp(tl),dp(tl),dp(tr),dp(tr),dp(br),dp(br),dp(bl),dp(bl)});return d;}
    private LinearLayout.LayoutParams margin(int w,int h,int l,int t,int r,int b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.setMargins(dp(l),dp(t),dp(r),dp(b));return p;}
    private LinearLayout.LayoutParams marginWeight(float weight,int l,int t,int r,int b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(0,dp(94),weight);p.setMargins(dp(l),dp(t),dp(r),dp(b));return p;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    private void speak(String word){if(ttsReady)tts.speak(word,TextToSpeech.QUEUE_FLUSH,null,"word");else Toast.makeText(this,"מנוע ההקראה אינו מוכן. בדקו שמותקן קול אנגלי במכשיר.",Toast.LENGTH_LONG).show();}
    @Override protected void onDestroy(){if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}
