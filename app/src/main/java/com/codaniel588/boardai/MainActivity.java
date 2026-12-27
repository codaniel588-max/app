package com.codaniel588.boardai;

import android.app.Activity;
import android.os.Bundle;
import android.content.SharedPreferences;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.speech.RecognizerIntent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.speech.tts.TextToSpeech;
import android.media.MediaPlayer;
import java.io.IOException;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG=0xFFF4F1E9, PAPER=0xFFFFFEFA, INK=0xFF26332F, MUTED=0xFF777C72, GREEN=0xFF526B58, RUST=0xFFB66A4B, LINE=0xFFE3DED2;
    private LinearLayout root,content,nav;
    private SharedPreferences prefs;
    private TextToSpeech tts;
    private boolean ttsReady=false;
    private String course="en",screen="choose";
    private int placementIndex=0,placementScore=0,lessonIndex=0,exerciseIndex=0;
    private boolean placementAudio=false;
    private String teacher="נועם";
    private TextView lessonStatus;
    private MediaPlayer audioPlayer;
    private static final int REQUEST_CONVERSATION_SPEECH=7101, REQUEST_CONVERSATION_MIC=7102;
    private int conversationScenario=0,conversationTurn=0;

    private final String[][] englishLessons={
        {"אותיות וצלילים","A  B  C","אֵיי / בִּי / סִי","שלוש האותיות הראשונות באנגלית","מתחילים מהבסיס: באנגלית כותבים משמאל לימין. לכל אות יש שם וגם צליל. בהמשך נלמד לחבר צלילים למילים, ולא רק לשנן אותן.","A is for apple.","אֵיי אִיז פוֹר אַפֶּל","A היא האות הראשונה במילה תפוח.","איזו אות פותחת את המילה Apple?","A","B","C","1"},
        {"להציג את עצמך","My name is…","מַיי נֵיים אִיז","קוראים לי…","אחרי My name is אומרים את השם. שימו לב: My פירושו שלי, name פירושו שם.","I am from Israel.","אַיי אֶם פְרוֹם יִזְרִיאֵל","אני מישראל.","מה פירוש My name is?","אני רעב","קוראים לי","להתראות","2"},
        {"מילים חשובות","Please / Thank you","פּלִיז / תֶ'נְק יוּ","בבקשה / תודה","Please מוסיף נימוס לבקשה. Thank you היא דרך מנומסת להודות.","Water, please. Thank you!","ווֹטֶר, פּלִיז. תֶ'נְק יוּ","מים, בבקשה. תודה!","איזו מילה פירושה תודה?","Please","Thank you","Sorry","2"},
        {"משפט פשוט","I am…","אַיי אֶם","אני…","באנגלית I פירושו אני ו-am היא צורת הפועל להיות שמתאימה ל-I.","I am happy.","אַיי אֶם הַפִּי","אני שמח.","איך משלימים: I ___ happy?","am","is","are","1"},
        {"שאלות קצרות","What is your name?","וָאט אִיז יוֹר נֵיים","איך קוראים לך?","What is שואל מה. Your פירושו שלך. אפשר לענות: My name is…","Where are you from?","וֶור אַר יוּ פְרוֹם","מאיפה אתה?","מה פירוש What is your name?","בן כמה אתה?","איך קוראים לך?","מאיפה אתה?","2"},
        {"בבית קפה","I would like…","אַיי ווּד לַייק","אני רוצה… בנימוס","I would like היא דרך מנומסת להזמין. בסוף מוסיפים את הדבר שרוצים ואת please.","I would like a coffee, please.","אַיי ווּד לַייק אֶ קוֹפִי, פּלִיז","אני רוצה קפה, בבקשה.","איך מבקשים קפה בנימוס?","I am coffee","I would like a coffee, please","Coffee where?","2"},
        {"זמן ושגרה","Every day","אֶבְרִי דֵיי","כל יום","Every day מתאר פעולה שחוזרת מדי יום. בדרך כלל מציבים אותו בסוף המשפט.","I study every day.","אַיי סְטַאדִי אֶבְרִי דֵיי","אני לומד כל יום.","מה פירוש Every day?","כל יום","מחר","אתמול","1"},
        {"עבר פשוט","I went","אַיי וֶונְט","הלכתי","Went היא צורת העבר של go. באנגלית יש פעלים שמשתנים בעבר ולא מקבלים רק ed.","I went to the store.","אַיי וֶונְט טוּ דֶה סְטוֹר","הלכתי לחנות.","מה פירוש I went?","אני הולך","הלכתי","אני אלך","2"},
        {"מספרים ושעה","What time is it?","וָאט טַיים אִיז אִיט","מה השעה?","What time שואל על שעה. כדי לומר שעה משתמשים ב-it is, למשל: It is three o'clock.","It is three o'clock.","אִיט אִיז תְ'רִי אֶקְלוֹק","השעה שלוש.","מה פירוש What time is it?","מה השעה?","מה היום?","איפה אתה?","1"},
        {"פעולות יומיומיות","I usually…","אַיי יוּז'וּאַלִי","אני בדרך כלל…","Usually מתאר הרגל. אחריו יבוא פועל: I usually study – אני בדרך כלל לומד.","I usually drink tea in the morning.","אַיי יוּז'וּאַלִי דְרִינְק טִי אִין דֶה מוֹרְנִינְג","אני בדרך כלל שותה תה בבוקר.","מה פירוש usually?","לעולם לא","בדרך כלל","לעיתים רחוקות","2"},
        {"הווה פשוט","He works","הִי וֶורְקְס","הוא עובד","במשפט חיובי בזמן הווה פשוט, עם he, she או it מוסיפים בדרך כלל s לפועל.","She studies English.","שִׁי סְטַדִיז אִינְגְלִיש","היא לומדת אנגלית.","איזה משפט נכון?","He work every day.","He works every day.","He working every day.","2"},
        {"בניית שאלות","Do you speak English?","דוּ יוּ סְפִּיק אִינְגְלִיש","האם אתה מדבר אנגלית?","בשאלות בהווה פשוט משתמשים ב-do עם I, you, we, they וב-does עם he, she, it.","Does he live here?","דַאז הִי לִיב הִיר","האם הוא גר כאן?","באיזו מילה מתחילה השאלה Do you speak English?","Do","Is","Are","1"},
        {"אוכל והזמנות","Could I have…?","קוּד אַיי הֶב","אפשר לקבל…?","Could I have היא בקשה מנומסת. אפשר להוסיף אחריה את מה שרוצים להזמין.","Could I have the menu, please?","קוּד אַיי הֶב דֶה מֶנוּ, פּלִיז","אפשר לקבל את התפריט בבקשה?","איזו בקשה מנומסת?","Give menu!","Could I have the menu, please?","Menu where?","2"},
        {"מקומות וכיוונים","Turn left","טֶרְן לֶפְט","פנה שמאלה","Turn היא פקודה לפנות. Left פירושו שמאלה ו-right פירושו ימינה.","Go straight and turn right.","גוֹא סְטְרֵייט אֶנְד טֶרְן רַייט","לך ישר ופנה ימינה.","מה פירוש Turn left?","פנה שמאלה","לך אחורה","עצור כאן","1"},
        {"דיבור על העתיד","I am going to…","אַיי אֶם גוֹאִינְג טוּ","אני עומד ל…","משתמשים ב-am/is/are going to כדי לדבר על תוכנית או כוונה לעתיד.","I am going to visit my friend tomorrow.","אַיי אֶם גוֹאִינְג טוּ וִיזִיט מַיי פְרֶנְד תוּמוֹרוֹ","אני עומד לבקר את חברי מחר.","איזה משפט מתאר תוכנית לעתיד?","I visited yesterday.","I am going to study tomorrow.","I study every day.","2"},
        {"הבנת הנקרא","A short story","אֶ שׁוֹרְט סְטוֹרִי","סיפור קצר","כשקוראים קטע, מחפשים קודם את הרעיון המרכזי, אחר כך פרטים כמו מי, איפה ומתי.","David lives in Haifa. He works in a bank.","דֵיוִיד לִיבְז אִין חַייפַה. הִי וֶורְקְס אִין אֶ בֵּנְק","דוד גר בחיפה. הוא עובד בבנק.","Where does David live?","In Haifa","In London","In a bank","1"}
    };
    private final String[][] arabicLessons={
        {"אותיות וצלילים","ا  ب  ت","אַלִף / בַּא / תַא","שלוש האותיות הראשונות בערבית","מתחילים מהבסיס: בערבית כותבים מימין לשמאל. לאותיות יש צורות שונות לפי מיקומן במילה, ובהמשך נלמד לחבר אותן.","أَب","אַבּ","אבא. כך רואים איך אותיות מתחברות למילה.","איזו אות היא הראשונה באלף־בית הערבי?","ا","ب","ت","1"},
        {"להציג את עצמך","اِسْمِي…","אִסְמִי","שמי…","اِسْمِي פירושו שמי. אחרי המילה מוסיפים את השם.","اِسْمِي دَاوُد","אִסְמִי דַאוּד","שמי דוד.","מה פירוש اِسْمِي?","שמי","בית","מים","1"},
        {"מילים חשובות","شُكْرًا / مِنْ فَضْلِكَ","שוּכְּרַן / מִן פַדְלַכּ","תודה / בבקשה","شُكْرًا פירושה תודה. مِنْ فَضْلِكَ היא דרך מנומסת לומר בבקשה.","شُكْرًا جَزِيلًا","שוּכְּרַן גַ'זִילַן","תודה רבה.","איזו מילה פירושה תודה?","مَرْحَبًا","شُكْرًا","مَاء","2"},
        {"משפט פשוט","أَنَا…","אַנַא","אני…","أَنَا פירושה אני. אפשר לחבר אותה לתיאור או למקצוע.","أَنَا طَالِب","אַנַא טַאלִבּ","אני תלמיד.","מה פירוש أَنَا?","אתה","אני","הוא","2"},
        {"שאלות קצרות","مَا اِسْمُكَ؟","מַא אִסְמוּכַּ","איך קוראים לך?","مَا اِسْمُكَ؟ היא שאלה לגבר. בשיחה אפשר לענות اِسْمِي… – שמי…","مِنْ أَيْنَ أَنْتَ؟","מִן אַיְנַ אַנְתַ","מאיפה אתה?","מה פירוש مَا اِسْمُكَ؟","איפה הבית?","איך קוראים לך?","מה השעה?","2"},
        {"בבית קפה","أُرِيدُ…","אוּרִידוּ","אני רוצה…","أُرِيدُ היא צורת אני רוצה. כדי לבקש בנימוס אפשר להוסיף مِنْ فَضْلِكَ.","أُرِيدُ مَاءً مِنْ فَضْلِكَ","אוּרִידוּ מַאאַן מִן פַדְלַכּ","אני רוצה מים בבקשה.","מה פירוש أُرِيدُ?","אני רוצה","אני הולך","אני יודע","1"},
        {"זמן ושגרה","كُلَّ يَوْم","כּוּלַּ יוֹם","כל יום","كُلَّ يَوْم מתאר פעולה שחוזרת מדי יום. يَوْم פירושו יום.","أَدْرُسُ كُلَّ يَوْم","אַדְרוּסוּ כּוּלַּ יוֹם","אני לומד כל יום.","מה פירוש كُلَّ يَوْم?","מחר","כל יום","אתמול","2"},
        {"עבר פשוט","ذَهَبْتُ","דַ'הַבְּתוּ","הלכתי","ذَهَبْتُ פירושה הלכתי. בערבית סיומת תּוּ מציינת בגוף ראשון עבר.","ذَهَبْتُ إِلَى السُّوق","דַ'הַבְּתוּ אִלַא אֶסוּק","הלכתי לשוק.","מה פירוש ذَهَبْتُ?","אני הולך","הלכתי","אני אלך","2"},
        {"מספרים ושעה","كَمِ السَّاعَة؟","כַּם אֶסַּאעַה","מה השעה?","كَمْ שאלה על כמות. السَّاعَة היא השעה. יחד: מה השעה?","السَّاعَةُ الثَّالِثَة","אַסַּאעַה אֶתַ'אלִת'ה","השעה שלוש.","מה פירוש كَمِ السَّاعَة؟","מה השעה?","מה שמך?","איפה הבית?","1"},
        {"פעולות יומיומיות","أَدْرُسُ","אַדְרוּסוּ","אני לומד","בערבית הפועל משתנה לפי הגוף. أَدْرُسُ היא צורת אני לומד בזמן הווה.","أَدْرُسُ اللُّغَةَ كُلَّ يَوْم","אַדְרוּסוּ אֶלְלֻעַ'ה כּוּלַּ יוֹם","אני לומד את השפה כל יום.","מה פירוש أَدْرُسُ?","אני כותב","אני לומד","אני הולך","2"},
        {"כינויי גוף","هُوَ / هِيَ","הוּוַ / הִיַ","הוא / היא","هُوَ פירושו הוא ו-הِيَ פירושה היא. חשוב לזהות את הגוף כדי להתאים את הפועל.","هِيَ مُعَلِّمَة","הִיַ מֻעַלִּמַה","היא מורה.","מה פירוש هِيَ?","הוא","הם","היא","3"},
        {"בניית שאלות","هَلْ تَتَكَلَّمُ العَرَبِيَّة؟","הַל תַתַכַּלַּם אֶלְעַרַבִּיַּה","האם אתה מדבר ערבית?","هَلْ היא מילת שאלה שמציגה שאלת כן או לא. אחריה בא הפועל.","هَلْ تَفْهَمُ؟","הַל תַפְהַמוּ","האם אתה מבין?","איזו מילה פותחת שאלת כן או לא?","مِنْ","هَلْ","أَيْنَ","2"},
        {"אוכל והזמנות","أُرِيدُ القَائِمَة","אוּרִידוּ אֶלְקַאאִמַה","אני רוצה את התפריט","أُرِيدُ היא אני רוצה. القَائِمَة היא התפריט. אפשר להוסיף مِنْ فَضْلِكَ לבקשה מנומסת.","مَاءٌ مِنْ فَضْلِكَ","מַאא' מִן פַדְלַכּ","מים בבקשה.","מה פירוש أُرِيدُ?","אני רוצה","אני רואה","אני שומע","1"},
        {"מקומות וכיוונים","اِلْتَفِتْ يَمِينًا","אִלְתַפִת יַמִינַן","פנה ימינה","يَمِين פירושו ימין. يَسَار פירושו שמאל. اِلْتَفِتْ היא פקודת פנה.","اِذْهَبْ مُبَاشَرَةً","אִדְ'הַבּ מֻבַּאשַרַה","לך ישר.","מה פירוש يَمِينًا?","שמאלה","ימינה","קדימה","2"},
        {"דיבור על העתיד","سَوْفَ أَذْهَبُ","סַוְפַ אַדְ'הַבּוּ","אני אלך","سَوْفَ מסמנת עתיד. אחריה מופיע הפועל בצורת ההווה.","سَوْفَ أَدْرُسُ غَدًا","סַוְפַ אַדְרוּסוּ עַ'דַן","אלמד מחר.","איזו מילה מסמנת עתיד?","أَمْس","سَوْفَ","اليَوْم","2"},
        {"הבנת הנקרא","نَصٌّ قَصِير","נַצּ קַצִיר","קטע קצר","בקריאת קטע בערבית חפשו תחילה שמות ומילות זמן, ואז נסו להבין את הרעיון הכללי מתוך ההקשר.","دَاوُدُ يَسْكُنُ فِي حَيْفَا وَيَعْمَلُ فِي مَكْتَب","דַאוּד יַסְכּוּן פִי חַיְפַא וַיַעְמַל פִי מַכְּתַבּ","דוד גר בחיפה ועובד במשרד.","أَيْنَ يَسْكُنُ دَاوُدُ؟","בלונדון","בחיפה","בירושלים","2"}
    };

    private final String[][] enPlacement={
        {"Hello","שלום","להתראות","תודה","1"},
        {"Thank you","בבקשה","תודה","סליחה","2"},
        {"My name is…","קוראים לי…","אני רוצה…","איפה…?","1"},
        {"I am happy","אני שמח","אני הולך","אני רעב","1"},
        {"Where are you from?","מה שמך?","מאיפה אתה?","לאן אתה הולך?","2"},
        {"I would like some water","אני רוצה מים","יש לי מים","איפה המים?","1"},
        {"I went yesterday","אלך מחר","אני הולך עכשיו","הלכתי אתמול","3"},
        {"If I had known, I would have called","אם אדע, אתקשר","אילו ידעתי, הייתי מתקשר","אני יודע שהתקשרת","2"}
    };
    private final String[][] arPlacement={
        {"مَرْحَبًا","שלום","תודה","להתראות","1"},
        {"شُكْرًا","בבקשה","תודה","סליחה","2"},
        {"اِسْمِي…","קוראים לי…","אני רוצה…","איפה…?","1"},
        {"أَنَا طَالِب","אני תלמיד","אני מורה","אני בבית","1"},
        {"مِنْ أَيْنَ أَنْتَ؟","מה שמך?","מאיפה אתה?","לאן אתה הולך?","2"},
        {"أُرِيدُ مَاءً","אני רוצה מים","יש לי מים","איפה המים?","1"},
        {"ذَهَبْتُ أَمْس","אלך מחר","אני הולך עכשיו","הלכתי אתמול","3"},
        {"لَوْ كُنْتُ أَعْلَمُ لَاتَّصَلْتُ","אם אדע אתקשר","אילו ידעתי הייתי מתקשר","אני יודע שהתקשרת","2"}
    };

    private final String[][] moroccanLessons={
        {"ברכות ושלום","سلام","סְלַאם","שלום","במרוקאית מדוברת משתמשים בברכה קצרה זו במפגש יומיומי. ההגייה מהירה ורכה.","لاباس؟","לַאבַּאס?","הכול בסדר? מה שלומך?","מה פירוש הברכה שנלמדה?","שלום","תודה","להתראות","1"},
        {"מה שלומך","كيداير؟","כִּידַאיֶר?","מה שלומך? (לגבר)","זו שאלה נפוצה במרוקאית. לנקבה אומרים כִּידַאיְרַה. הביטוי משתנה לפי הפנייה.","لاباس، الحمد لله","לַאבַּאס, לְחַמְדוּלִלַּה","בסדר, תודה לאל.","איך שואלים גבר מה שלומו?","כִּידַאיֶר?","שְׁנוּ סְמִיתְכּ?","בְּשְחַאל?","1"},
        {"תודה ובבקשה","شكرا","שׁוּכְּרַן","תודה","המילה מובנת בכל רחבי העולם הערבי ונפוצה מאוד גם במרוקו.","بزاف","בְּזַּאף","הרבה מאוד. שׁוּכְּרַן בְּזַּאף – תודה רבה.","מה פירוש שׁוּכְּרַן?","בבקשה","תודה","סליחה","2"},
        {"להציג את עצמך","سميتي…","סְמִיתִי","קוראים לי…","סְמִיתִי היא הדרך המרוקאית הטבעית לומר קוראים לי, לפני שמוסיפים שם.","أنا من إسرائيل","אַנַא מִן אִסְרַאאִיל","אני מישראל.","איך אומרים קוראים לי…?","סְמִיתִי…","כִּידַאיֶר?","שְׁנוּ הַדַּא?","1"},
        {"שאלות שימושיות","شنو سميتك؟","שְׁנוּ סְמִיתְכּ?","איך קוראים לך?","שְׁנוּ פירושו מה. סְמִיתְכּ היא שמך. זהו ניסוח יום־יומי במרוקאית.","فين ساكن؟","פִין סַאכֶּן?","איפה אתה גר?","מה פירוש שְׁנוּ סְמִיתְכּ?","איפה אתה גר?","איך קוראים לך?","מה השעה?","2"},
        {"מילים קטנות חשובות","واخا","וַאחַ׳א","בסדר / מקובל","מילה מרוקאית שימושית מאוד להסכמה, אישור או קבלה של הצעה.","يلا نمشيو","יַאלַּה נְמְשִיוּ","יאללה, בוא נלך.","מתי משתמשים בוַאחַ׳א?","כשמסכימים","כשנפרדים","כשמבקשים מים","1"},
        {"בבית קפה","بغيت أتاي","בְּעְ'ית אַתַאי","אני רוצה תה","בְּעִית היא צורת עבר מדוברת שמשמשת גם לבקשה מנומסת: אני רוצה. אַתַאי הוא תה מרוקאי.","بلا سكر عافاك","בְּלַא סֻכַּר עַאפַאכּ","בלי סוכר, בבקשה.","מה פירוש בְּעְ'ית אַתַאי?","אני רוצה תה","אני שותה מים","תביא חשבון","1"},
        {"בשוק ובקניות","بشحال؟","בְּשְחַאל?","כמה זה עולה?","אחת השאלות החשובות בשוק. אפשר להוסיף עַאפַאכּ כדי לרכך את הבקשה.","غالي بزاف","עַ'אלִי בְּזַּאף","יקר מאוד.","איך שואלים כמה זה עולה?","פִין?","בְּשְחַאל?","שְׁנוּ?","2"},
        {"אוכל וטעמים","بنين","בְּנִין","טעים","תיאור נפוץ לאוכל טעים. בהגייה המרוקאית הצליל האחרון נשמע כמו נון ברורה.","الماكلة بنينة","אֶלְמַאכְּלַה בְּנִינַה","האוכל טעים.","מה פירוש בְּנִין?","טעים","יקר","רחוק","1"},
        {"כיוונים","فين؟","פִין?","איפה?","מילת שאלה בסיסית למציאת מקום או אדם. אפשר לצרף שם של מקום אחריה.","سير نيشان","סִיר נִישַאן","לך ישר.","מה פירוש פִין?","מתי?","איפה?","למה?","2"},
        {"תחבורה ותנועה","بغيت نمشي…","בְּעְ'ית נְמְשִי","אני רוצה ללכת ל…","נְמְשִי פירושו ללכת. מוסיפים את שם היעד כדי לבקש להגיע למקום.","طاكسي عافاك","טַאכְּסִי עַאפַאכּ","מונית, בבקשה.","מה פירוש נְמְשִי?","ללכת","לאכול","לישון","1"},
        {"זמן ופגישות","دابا","דַאבַּא","עכשיו","מילה מרכזית בדיבור המרוקאי. היא נשמעת בשיחות רבות ומשמעותה עכשיו.","غدا","עְ'דַא","מחר.","מה פירוש דַאבַּא?","אתמול","עכשיו","מחר","2"},
        {"משפחה ואנשים","خويا","ח׳וּיַא","אחי / ידידי","פנייה ידידותית לגבר. במרוקאית משתמשים בה גם בין חברים, לא רק לאח ביולוגי.","ختي","ח׳ְתִי","אחותי / ידידתי.","למי פונים במילה ח׳וּיַא?","לחבר או אח","למוכר","לנהג בלבד","1"},
        {"פעלים יומיומיים","كنمشي","כַּנְמְשִי","אני הולך","במרוקאית התחילית כְּנְ מציינת פעולה בהווה בגוף ראשון יחיד.","كنقرا","כְּנְקְרַא","אני קורא / לומד.","מה פירוש כַּנְמְשִי?","אני הולך","אני אוכל","אני שותה","1"},
        {"תוכניות לעתיד","غادي نمشي","עַ'אדִי נְמְשִי","אני הולך / מתכוון ללכת","עַ'אדִי לפני פועל מציין עתיד או כוונה. זו תבנית נפוצה מאוד במרוקאית.","غادي نتعلم","עַ'אדִי נְתְעַלְּם","אני עומד ללמוד.","מה מסמן עַ'אדִי?","עבר","עתיד או כוונה","שלילה","2"},
        {"שיחה קצרה והבנה","فين غادي؟","פִין עַ'אדִי?","לאן אתה הולך?","פִין שואלת איפה או לאן, ועַ'אדִי מתאר הליכה או כוונה. הקשיבו לצירוף כולו ולא רק למילה אחת.","غادي للسوق","עַ'אדִי לְסּוּק","אני הולך לשוק.","מה שואלת השאלה פִין עַ'אדִי?","לאן אתה הולך?","מה אכלת?","מה השעה?","1"}
    };

    private final String[][] moroccanPlacement={
        {"سلام","שלום","תודה","להתראות","1"},
        {"لاباس؟","הכול בסדר?","כמה זה עולה?","איפה אתה?","1"},
        {"شكرا","בבקשה","תודה","סליחה","2"},
        {"سميتي…","קוראים לי…","אני רוצה…","אני הולך…","1"},
        {"شنو سميتك؟","איפה אתה גר?","איך קוראים לך?","מה השעה?","2"},
        {"بشحال؟","כמה זה עולה?","איפה?","מתי?","1"},
        {"بغيت أتاي","אני רוצה תה","אני רוצה מים","אני רוצה ללכת","1"},
        {"غادي نمشي","הלכתי אתמול","אני מתכוון ללכת","אני יושב עכשיו","2"}
    };
    private final String[] englishPlacementPron={"הֶלוֹ","תֶ'נְק יוּ","מַיי נֵיים אִיז","אַיי אֶם הַפִּי","וֶור אַר יוּ פְרוֹם?","אַיי ווּד לַייק סַם ווֹטֶר","אַיי וֶנְט יֶסְטֶרְדֵיי","אִף אַיי הַד נוֹון, אַיי ווּד הֶב קוֹלְד"};
    private final String[] arabicPlacementPron={"מַרְחַבַּן","שׁוּכְּרַן","אִסְמִי","אַנַא טַאלִבּ","מִן אַיְנַ אַנְתַ?","אוּרִידוּ מַאאַן","דַ'הַבְּתוּ אַמְס","לַוּ כֻּנְתוּ אַעְלַמוּ לַאתַּצַלְתוּ"};
    private final String[] moroccanPlacementPron={"סְלַאם","לַאבַּאס?","שׁוּכְּרַן","סְמִיתִי","שְׁנוּ סְמִיתְכּ?","בְּשְחַאל?","בְּעְ'ית אַתַאי","עַ'אדִי נְמְשִי"};

    private String[] placementPronunciations(){
        if(course.equals("ma"))return moroccanPlacementPron;
        return isArabic()?arabicPlacementPron:englishPlacementPron;
    }
    private String lessonQuestion(){
        String[] q;
        if(course.equals("ma"))q=new String[]{
            "מה פירוש הברכה שנלמדה?","איך שואלים גבר מה שלומו?","מה פירוש המילה שנלמדה?","איך אומרים קוראים לי?","מה פירוש השאלה?","מתי משתמשים במילה שנלמדה?","מה פירוש הביטוי?","איך שואלים כמה זה עולה?","מה פירוש המילה?","מה פירוש מילת השאלה?","מה פירוש הביטוי?","מה פירוש המילה דַאבַּא?","למי פונים במילה ח׳וּיַא?","מה פירוש הפועל?","מה מסמן הביטוי עַ'אדִי?","מה שואלת השאלה פִין עַ'אדִי?"
        };
        else if(isArabic())q=new String[]{
            "איזו אות פותחת את האלף־בית הערבי?","מה פירוש הביטוי שנלמד?","איזו מילה פירושה תודה?","מה פירוש המילה שנשמעה?","איך שואלים איך קוראים לך?","מה פירוש בקשת ההזמנה?","מה פירוש הביטוי כל יום?","מה פירוש הפועל שנשמע?","מה שואלת המילה הראשונה?","מה פירוש הפועל?","איזו מילה פירושה היא?","איזו מילה פותחת שאלת כן או לא?","מה פירוש המילה אני רוצה?","מה פירוש המילה ימין?","איזו מילה מסמנת עתיד?","איפה דוד גר לפי הקטע?"
        };
        else q=new String[]{
            "איזו אות פותחת את האלפבית האנגלי?","מה פירוש הביטוי שנלמד?","איזו מילה פירושה תודה?","איך אומרים אני במשפט שנלמד?","איך שואלים איך קוראים לך?","איך מבקשים קפה בנימוס?","מה פירוש הביטוי כל יום?","מה פירוש הביטוי שנשמע?","מה שואלת השאלה?","מה פירוש המילה יוּז'וּאַלִי?","מה פירוש המשפט?","באיזו מילה מתחילה השאלה?","איזו בקשה מנומסת?","מה פירוש ההוראה?","איזה משפט מתאר תוכנית לעתיד?","איפה דוד גר לפי הקטע?"
        };
        return q[Math.min(lessonIndex,q.length-1)];
    }
    private String[] lessonChoices(){
        if(course.equals("ma"))return new String[][]{
            {"שלום","תודה","להתראות"},{"כִּידַאיֶר?","שְׁנוּ סְמִיתְכּ?","בְּשְחַאל?"},{"בבקשה","תודה","סליחה"},{"סְמִיתִי…","כִּידַאיֶר?","שְׁנוּ הַדַּא?"},{"איפה אתה גר?","איך קוראים לך?","מה השעה?"},{"כשמסכימים","כשנפרדים","כשמבקשים מים"},{"אני רוצה תה","אני שותה מים","תביא חשבון"},{"פִין?","בְּשְחַאל?","שְׁנוּ?"},{"טעים","יקר","רחוק"},{"מתי?","איפה?","למה?"},{"ללכת","לאכול","לישון"},{"אתמול","עכשיו","מחר"},{"לחבר או אח","למוכר","לנהג בלבד"},{"אני הולך","אני אוכל","אני שותה"},{"עבר","עתיד או כוונה","שלילה"},{"לאן אתה הולך?","מה אכלת?","מה השעה?"}
        }[lessonIndex];
        if(isArabic())return new String[][]{
            {"אַלִף","בַּא","תַא"},{"שמי","בית","מים"},{"מרחבא","שוכרן","מאא'"} ,{"אתה","אני","הוא"},{"איפה הבית?","איך קוראים לך?","מה השעה?"},{"אני רוצה","אני הולך","אני יודע"},{"מחר","כל יום","אתמול"},{"אני הולך","הלכתי","אני אלך"},{"מה השעה?","מה שמך?","איפה הבית?"},{"אני כותב","אני לומד","אני הולך"},{"הוא","הם","היא"},{"מִן","הַל","אַיְן"},{"אני רוצה","אני רואה","אני שומע"},{"שמאלה","ימינה","קדימה"},{"אתמול","בעתיד","היום"},{"בלונדון","בחיפה","בירושלים"}
        }[lessonIndex];
        return new String[][]{
            {"אֵיי","בִּי","סִי"},{"אני רעב","קוראים לי","להתראות"},{"בבקשה","תודה","סליחה"},{"אַם","אִיז","אָר"},{"בן כמה אתה?","איך קוראים לך?","מאיפה אתה?"},{"אני קפה","אני רוצה קפה, בבקשה","איפה הקפה?"},{"כל יום","מחר","אתמול"},{"אני הולך","הלכתי","אני אלך"},{"מה השעה?","מה היום?","איפה אתה?"},{"לעולם לא","בדרך כלל","לעיתים רחוקות"},{"הוא עובד","הוא עובד כל יום","הוא עובד עכשיו"},{"דוּ","אִיז","אָר"},{"תביא תפריט","אפשר לקבל את התפריט בבקשה?","איפה התפריט?"},{"פנה שמאלה","לך אחורה","עצור כאן"},{"הלכתי אתמול","אני עומד ללמוד מחר","אני לומד כל יום"},{"בחיפה","בלונדון","בבנק"}
        }[lessonIndex];
    }
    private String lessonExplanation(){
        if(course.equals("ma"))return new String[]{
            "זו ברכת שלום קצרה ונפוצה בדיבור המרוקאי.",
            "במרוקאית יש צורות פנייה שונות. כאן למדנו שאלה נפוצה לגבר.",
            "המילה משמשת להבעת תודה. אפשר להוסיף אחריה ביטוי שמשמעותו הרבה מאוד.",
            "כך מציגים את השם בשיחה טבעית.",
            "מילת השאלה בתחילת המשפט עוזרת לזהות שמבקשים שם.",
            "זו מילת הסכמה חשובה שתשמעו בשיחות יומיומיות.",
            "כך מבקשים תה. אפשר להוסיף בסוף מילת נימוס.",
            "זו הדרך הנפוצה לשאול מחיר בשוק או בחנות.",
            "מילה קצרה לתיאור אוכל שטעים לנו.",
            "מילת שאלה בסיסית למציאת מקום.",
            "מחברים את הרצון עם הפועל ללכת כדי לבקש להגיע למקום.",
            "מילה שימושית מאוד שמשמעותה עכשיו.",
            "פנייה חברית וחמה לאח או לידיד.",
            "התחילית מלמדת שמדובר בפעולה בהווה בגוף ראשון.",
            "המילה הראשונה מסמנת כוונה או פעולה בעתיד.",
            "שילוב של מילת שאלה עם פועל עוזר להבין לאן אדם מתכוון ללכת."
        }[lessonIndex];
        return isArabic()?"לומדים את הצליל, את המשמעות ואת הדרך שבה הביטוי משתלב במשפט. חזרו עליו בקול ונסו לזהות אותו גם כששומעים אותו בשיחה.":"לומדים את הצליל, את המשמעות ואת הדרך שבה הביטוי משתלב במשפט. חזרו עליו בקול ונסו לזהות אותו גם כששומעים אותו בשיחה.";
    }

    @Override public void onCreate(Bundle b){
        super.onCreate(b);
        prefs=getSharedPreferences("language_academy",MODE_PRIVATE);
        course=prefs.getString("active_course","en");
        getWindow().setStatusBarColor(BG); getWindow().setNavigationBarColor(PAPER);
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
        tts=new TextToSpeech(this,status->{if(status==TextToSpeech.SUCCESS)ttsReady=true;});
        buildShell();
        if(prefs.getBoolean("course_"+course+"_started",false))showHome(); else showChoose();
    }

    private void buildShell(){
        root=new LinearLayout(this);root.setOrientation(LinearLayout.VERTICAL);root.setBackgroundColor(BG);
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.addView(content);root.addView(sc,new LinearLayout.LayoutParams(-1,0,1));
        nav=new LinearLayout(this);nav.setGravity(Gravity.CENTER);nav.setPadding(dp(8),dp(7),dp(8),dp(7));nav.setBackgroundColor(PAPER);root.addView(nav,new LinearLayout.LayoutParams(-1,dp(62)));
        setContentView(root);updateNav();nav.setVisibility(View.GONE);
    }
    private void updateNav(){
        nav.removeAllViews();
        String[][] items={{"בית","⌂","home"},{"שיעורים","▤","lessons"},{"שיחה","◉","conversation"},{"חזרה","↻","review"},{"שיטה","◎","method"},{"התקדמות","◷","progress"}};
        for(String[] it:items){LinearLayout tab=new LinearLayout(this);tab.setOrientation(1);tab.setGravity(Gravity.CENTER);
            TextView ic=txt(it[1],20,true,screen.equals(it[2])?GREEN:MUTED);ic.setGravity(Gravity.CENTER);
            TextView tx=txt(it[0],11,true,screen.equals(it[2])?GREEN:MUTED);tx.setGravity(Gravity.CENTER);tab.addView(ic);tab.addView(tx);
            tab.setOnClickListener(v->{screen=it[2];updateNav();if(screen.equals("home"))showHome();else if(screen.equals("lessons"))showLessons();else if(screen.equals("conversation"))showConversation();else if(screen.equals("review"))showReview();else if(screen.equals("method"))showMethodology();else showProgress();});
            nav.addView(tab,new LinearLayout.LayoutParams(0,-1,1));}
    }
    private boolean isArabic(){return !course.equals("en");}
    private boolean isMoroccan(){return course.equals("ma");}
    private String language(){return course.equals("ma")?"ערבית מרוקאית":(isArabic()?"ערבית":"אנגלית");}
    private String courseKey(){return course;}
    private String[][] lessons(){return course.equals("ma")?moroccanLessons:(isArabic()?arabicLessons:englishLessons);}
    private String[][] placement(){return course.equals("ma")?moroccanPlacement:(isArabic()?arPlacement:enPlacement);}
    private int completed(){return prefs.getInt(courseKey()+"_completed",0);}
    private void base(String title,String sub){
        content.removeAllViews();LinearLayout head=new LinearLayout(this);head.setOrientation(1);head.setPadding(dp(20),dp(20),dp(20),dp(17));head.setBackground(bg(PAPER,0,0,18,18));
        head.addView(txt("בית הספר לשפות  /  "+language(),11,true,GREEN));
        head.addView(txt(title,26,true,INK),margin(-1,-2,0,7,0,0));head.addView(txt(sub,14,false,MUTED),margin(-1,-2,0,4,0,0));
        content.addView(head,margin(-1,-2,0,0,0,14));
    }
    private void showChoose(){
        screen="choose";nav.setVisibility(View.GONE);content.removeAllViews();
        LinearLayout page=card();page.setPadding(dp(22),dp(25),dp(22),dp(25));
        page.addView(txt("לומדים שפה. בונים ביטחון.",27,true,INK));
        page.addView(txt("תוכנית לימוד אישית, מהצליל הראשון ועד שיחה עצמאית.",15,false,MUTED),margin(-1,-2,0,10,0,22));
        page.addView(txt("באיזו שפה תרצו להתחיל?",18,true,INK),margin(-1,-2,0,0,0,12));
        addCourseCard(page,"א","אנגלית","","מסלול מדורג מהצלילים והמילים הראשונות ועד שיחה שוטפת.","en");
        addCourseCard(page,"ע","ערבית ספרותית","","מסלול מדורג מהצלילים והאותיות ועד קריאה ושיחה.","ar");
        addCourseCard(page,"מ","ערבית מרוקאית","","מרוקאית מדוברת מהמפגש הראשון ועד שיחות בשוק, בבית ובדרך.","ma");
        page.addView(txt("אפשר ללמוד בכל שלושת המסלולים. ההתקדמות בכל מסלול נשמרת בנפרד.",12,false,MUTED),margin(-1,-2,0,18,0,0));
        content.addView(page,margin(-1,-2,16,30,16,20));
        teacherNote();
    }
    private void addCourseCard(LinearLayout parent,String symbol,String title,String nativeName,String desc,String code){
        LinearLayout c=card();c.setOrientation(1);TextView mark=txt(symbol,25,true,RUST);c.addView(mark);
        c.addView(txt(title,20,true,INK),margin(-1,-2,0,5,0,0));
        c.addView(txt(desc,13,false,MUTED),margin(-1,-2,0,3,0,10));
        c.addView(action("בחירת מסלול "+title,GREEN,()->{course=code;prefs.edit().putString("active_course",course).apply();if(prefs.getBoolean("course_"+course+"_started",false))showHome();else showPlacementIntro();}));
        parent.addView(c,margin(-1,-2,0,8,0,10));
    }
    private void teacherNote(){LinearLayout c=card();c.addView(txt("המורה הווירטואלי: "+teacher,16,true,GREEN));c.addView(txt("נועם מסביר בעברית, משמיע דוגמאות ומתרגל איתך. חומרי הלימוד פועלים ללא רשת; זיהוי דיבור תלוי בשירות המותקן במכשיר ועלול לדרוש חיבור.",13,false,MUTED));content.addView(c,margin(-1,-2,16,0,16,20));}

    private void showPlacementIntro(){
        screen="placementIntro";nav.setVisibility(View.GONE);content.removeAllViews();LinearLayout p=card();p.setPadding(dp(22),dp(25),dp(22),dp(25));
        p.addView(txt("מסלול "+language(),12,true,GREEN));
        p.addView(txt("נמצא את נקודת ההתחלה שלך",25,true,INK),margin(-1,-2,0,10,0,0));
        p.addView(txt("המבחן בעברית. אין צורך לדעת לקרוא "+language()+" כדי להתחיל. בכל שאלה אפשר לשמוע את המילה או המשפט, ואז לבחור את המשמעות בעברית.",15,false,MUTED),margin(-1,-2,0,0,0,16));
        p.addView(txt("המבחן בודק היכרות עם מילים, הבנת ביטויים ומשפטים, ולא רק שינון. השאלות מתקדמות בהדרגה. אם זו הפעם הראשונה שלך בשפה, זו נקודת פתיחה מצוינת.",14,false,INK),margin(-1,-2,0,0,0,20));
        p.addView(action("מתחילים – 8 שאלות קצרות",GREEN,()->{placementIndex=0;placementScore=0;showPlacementQuestion();}));
        content.addView(p,margin(-1,-2,16,28,16,18));teacherNote();
    }
    private void showPlacementQuestion(){
        screen="placement";content.removeAllViews();String[][] qs=placement();String[] q=qs[placementIndex];
        LinearLayout top=card();top.addView(txt("בדיקת רמה  ·  שאלה "+(placementIndex+1)+" מתוך 8",13,true,GREEN));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(8);bar.setProgress(placementIndex+1);top.addView(bar,new LinearLayout.LayoutParams(-1,dp(7)));
        content.addView(top,margin(-1,-2,16,18,16,12));
        LinearLayout panel=card();panel.addView(txt("הקשיבו ובחרו את הפירוש הנכון:",16,true,INK));
        TextView target=txt(placementPronunciations()[placementIndex],23,true,INK);target.setGravity(Gravity.CENTER);target.setTextDirection(View.TEXT_DIRECTION_RTL);target.setPadding(0,dp(18),0,dp(10));panel.addView(target);
        panel.addView(action("▶  השמעת המשפט",RUST,()->speak(q[0])),margin(-1,dp(48),0,0,0,16));
        String[] opts={q[1],q[2],q[3]};
        for(int i=0;i<3;i++){final int choice=i+1;Button b=button(opts[i],0xFFF0EDE4);b.setTextColor(INK);panel.addView(b,margin(-1,dp(55),0,7,0,0));b.setOnClickListener(v->{if(choice==Integer.parseInt(q[4]))placementScore++;placementIndex++;if(placementIndex<8)showPlacementQuestion();else showPlacementResult();});}
        content.addView(panel,margin(-1,-2,16,0,16,12));
        TextView hint=txt("אפשר להשמיע שוב. אין לחץ ואין ציון עובר או נכשל.",12,false,MUTED);hint.setGravity(Gravity.CENTER);content.addView(hint);
    }
    private void showPlacementResult(){
        String level,explain;int s=placementScore;
        if(s<=2){level="מתחילים מאפס";explain="נבנה יסודות בקצב רגוע: צלילים, מילים ראשונות, משמעות והגייה.";}
        else if(s<=4){level="יסודות";explain="נחזק מילים ומשפטים שימושיים, ונבנה ביטחון בהבנה ובהגייה.";}
        else if(s<=6){level="ביניים";explain="נתרגל משפטים מורכבים יותר, הבנת הנשמע ושיחה במצבים יומיומיים.";}
        else{level="מתקדמים";explain="נתמקד בדיוק, שטף, אוצר מילים רחב והבנת טקסטים ושיחה.";}
        prefs.edit().putBoolean("course_"+course+"_started",true).putInt(courseKey()+"_placement",s).putString(courseKey()+"_level",level).apply();
        screen="placementResult";content.removeAllViews();LinearLayout p=card();p.setPadding(dp(22),dp(25),dp(22),dp(25));
        p.addView(txt("תוכנית הלימוד מוכנה",13,true,GREEN));
        p.addView(txt(level,27,true,INK),margin(-1,-2,0,10,0,0));
        p.addView(txt("תוצאה: "+s+" מתוך 8",15,true,RUST));
        p.addView(txt(explain,15,false,MUTED),margin(-1,-2,0,12,0,16));
        p.addView(txt("השלב הראשון שלך: "+lessons()[0][0],17,true,INK),margin(-1,-2,0,0,0,16));
        p.addView(action("כניסה לשיעור הראשון",GREEN,()->{nav.setVisibility(View.VISIBLE);lessonIndex=0;showLesson();}));
        content.addView(p,margin(-1,-2,16,34,16,18));teacherNote();
    }

    private String moduleName(int module){
        String[] names={"יסודות וביטחון","תקשורת יומיומית","הרחבת השפה","שימוש עצמאי","בינוני גבוה","מתקדם","שליטה גבוהה מאוד"};
        return names[Math.max(0,Math.min(module,names.length-1))];
    }
    private String moduleGoal(int module){
        String[] goals={"צלילים ראשונים, מילים שימושיות ובניית משפט קצר.","שאלות, בקשות, זמן ושיחות קצרות במצבים מוכרים.","הרחבת משפטים, פעלים ומבנים שכיחים.","מצבים מורכבים יותר, הבנת קטע ושיחה רציפה.","ניהול דיון, ביסוס טיעון והבנת תוכן מורכב.","שימוש גמיש בשפה ללימודים, עבודה ומשמעויות מרומזות.","דיוק בניואנסים, סגנון, הומור ותקשורת מורכבת."};
        return goals[Math.max(0,Math.min(module,goals.length-1))];
    }
    private String[] advancedTopics(int m){
        if(course.equals("ma"))return m==4?new String[]{"שיחה טבעית ומהירה","הבדלי אזורים","משלב חברתי","הומור והבעה"}:m==5?new String[]{"שפה מקצועית מקומית","הבנת דוברים שונים","ניבים ורמזים","תיווך בין דריג'ה לספרותית"}:new String[]{"שליטה בניואנסים","סגנון והקשר","שיחה מורכבת","הבנת תרבות ושונות לשונית"};
        if(course.equals("ar"))return m==4?new String[]{"דיון בטקסטים","משלב תקני ומדיה","הבעת טיעון","כתיבה מובנית"}:m==5?new String[]{"טקסטים עיוניים","נאום והצגה","דקדוק וסגנון מתקדם","משמעות מרומזת"}:new String[]{"רטוריקה וניואנסים","ספרות וטקסט מורכב","תיווך ופרשנות","שימוש מדויק וגמיש"};
        return m==4?new String[]{"דיון וטיעון","חדשות ומידע","משלב רשמי ולא רשמי","שיחה ספונטנית"}:m==5?new String[]{"אנגלית מקצועית ואקדמית","הצגת רעיונות מורכבים","ניבים ומשמעות מרומזת","כתיבה מתקדמת"}:new String[]{"ניואנסים והומור","סגנונות ודיאלקטים","דיון מורכב","סיכום ותיווך מידע"};
    }
    private void addCurriculumModules(){
        int done=completed();String[][] all=lessons();
        for(int m=0;m<7;m++){
            int first=m*4,finished=m<4?Math.max(0,Math.min(4,done-first)):0;
            LinearLayout box=card(),heading=new LinearLayout(this);heading.setOrientation(0);heading.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout titleCol=new LinearLayout(this);titleCol.setOrientation(1);
            titleCol.addView(txt("תחנה "+(m+1)+" · "+moduleName(m),16,true,INK));
            titleCol.addView(txt(moduleGoal(m),12,false,MUTED),margin(-1,-2,0,4,0,0));
            heading.addView(titleCol,new LinearLayout.LayoutParams(0,-2,1));
            String state=m>=4?"מפת יעד · בפיתוח":finished==4?"הושלם":finished>0?"בתהליך":done==first?"השלב הבא":"ממתין";
            heading.addView(txt(state,11,true,m>=4?MUTED:finished==4?GREEN:done==first?RUST:MUTED));box.addView(heading);
            if(m<4){
                box.addView(txt(finished+" מתוך 4 שיעורים הושלמו",12,false,MUTED),margin(-1,-2,0,8,0,4));
                ProgressBar pb=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);pb.setMax(4);pb.setProgress(finished);box.addView(pb,new LinearLayout.LayoutParams(-1,dp(7)));
                for(int i=first;i<Math.min(first+4,all.length);i++){
                    final int n=i;String[] l=all[i];boolean unlocked=n<=done,complete=n<done;
                    LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);row.setPadding(0,dp(10),0,dp(8));
                    row.addView(txt(complete?"✓":(i+1)+".",16,true,complete?GREEN:unlocked?RUST:MUTED),margin(dp(34),-2,0,0,7,0));
                    LinearLayout detail=new LinearLayout(this);detail.setOrientation(1);detail.addView(txt(l[0],14,true,INK));detail.addView(txt(complete?"הושלם · פתוח לחזרה":unlocked?"השיעור הבא המומלץ":"ייפתח לאחר השלמת השיעור הקודם",11,false,MUTED));
                    row.addView(detail,new LinearLayout.LayoutParams(0,-2,1));if(unlocked)row.setOnClickListener(v->{lessonIndex=n;showLesson();});else row.setAlpha(0.48f);
                    box.addView(row);
                }
            }else{
                box.addView(txt("תוכנית תוכן מתקדמת — עדיין לא כל השיעורים וההערכות נכתבו ונבדקו.",12,false,MUTED),margin(-1,-2,0,8,0,3));
                for(String topic:advancedTopics(m))box.addView(txt("•  "+topic,13,false,INK),margin(-1,-2,0,4,0,2));
            }
            content.addView(box,margin(-1,-2,16,0,16,11));
        }
    }
    private void showHome(){
        screen="home";nav.setVisibility(View.VISIBLE);updateNav();base("שלום, ממשיכים להתקדם","המורה "+teacher+" מלווה אותך בכל שלב.");
        int done=completed(),total=lessons().length,currentModule=Math.min(6,done/4);
        LinearLayout courseBox=card();
        courseBox.addView(txt("המסלול הפעיל: "+language(),18,true,GREEN));
        courseBox.addView(txt("רמת פתיחה: "+prefs.getString(courseKey()+"_level","מתחילים מאפס"),13,false,MUTED),margin(-1,-2,0,4,0,0));
        courseBox.addView(txt(done>=total?"המסלול הושלם":("התחנה הנוכחית: "+moduleName(currentModule)),14,true,INK),margin(-1,-2,0,8,0,0));
        courseBox.addView(txt("הושלמו "+done+" מתוך "+total+" שיעורים",12,false,MUTED));
        ProgressBar totalBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);totalBar.setMax(total);totalBar.setProgress(done);
        courseBox.addView(totalBar,new LinearLayout.LayoutParams(-1,dp(8)));
        courseBox.addView(action("מעבר בין מסלולי השפה",RUST,()->showChoose()),margin(-1,dp(48),0,12,0,0));
        content.addView(courseBox,margin(-1,-2,16,0,16,12));
        LinearLayout hero=card();hero.setBackground(bg(GREEN,18));
        hero.addView(txt("לומדים צעד אחר צעד",22,true,PAPER));
        hero.addView(txt("בכל שיעור מקשיבים, מבינים, לומדים נקודה אחת ומתרגלים. השיעור הבא נפתח לאחר הצלחה.",14,false,0xFFE8EDE5),margin(-1,-2,0,7,0,13));
        hero.addView(action(done>=total?"מפת הדרך לרמות המתקדמות":(done==0?"מתחילים מהשיעור הראשון":"ממשיכים לשיעור הבא"),RUST,()->{
            if(done>=total)showLessons();else{lessonIndex=done;showLesson();}
        }));
        content.addView(hero,margin(-1,-2,16,0,16,14));
        section("מפת הדרך · שבע תחנות התקדמות");
        addCurriculumModules();
        teacherNote();
    }
    private void showLessons(){
        screen="lessons";updateNav();base("מפת הלימוד","ארבע תחנות, 16 שיעורים בסדר קבוע. כל שיעור נשען על מה שנלמד לפניו.");
        LinearLayout summary=card();summary.addView(txt(language(),18,true,GREEN));
        summary.addView(txt("הושלמו "+completed()+" מתוך "+lessons().length+" שיעורים",13,false,MUTED),margin(-1,-2,0,7,0,0));
        ProgressBar totalBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);totalBar.setMax(lessons().length);totalBar.setProgress(completed());
        summary.addView(totalBar,new LinearLayout.LayoutParams(-1,dp(8)));content.addView(summary,margin(-1,-2,16,0,16,12));
        addCurriculumModules();
    }
    private void showLesson(){
        screen="lesson";updateNav();String[] l=lessons()[lessonIndex];base("שיעור "+(lessonIndex+1)+" · "+l[0],"לומדים, מקשיבים ומתרגלים עם "+teacher+".");
        LinearLayout p=card();p.addView(txt("כך אומרים בעברית מנוקדת",12,true,GREEN));
        TextView target=txt(l[2],27,true,INK);target.setGravity(Gravity.CENTER);target.setTextDirection(View.TEXT_DIRECTION_RTL);target.setPadding(0,dp(12),0,dp(8));p.addView(target);
        TextView meaning=txt("פירוש: "+l[3],17,true,INK);meaning.setGravity(Gravity.CENTER);meaning.setPadding(0,dp(8),0,dp(10));p.addView(meaning);
        p.addView(action("▶  האזנה להגייה",GREEN,()->speak(l[1])),margin(-1,dp(48),0,4,0,12));
        p.addView(txt("ההסבר של "+teacher,16,true,GREEN));p.addView(txt(lessonExplanation(),15,false,INK),margin(-1,-2,0,6,0,12));
        p.addView(txt("דוגמה בשימוש",13,true,RUST));TextView ex=txt(l[6],22,true,INK);ex.setGravity(Gravity.CENTER);ex.setTextDirection(View.TEXT_DIRECTION_RTL);p.addView(ex,margin(-1,-2,0,8,0,0));
        TextView exMeaning=txt("המשמעות: "+l[7],15,true,INK);exMeaning.setGravity(Gravity.CENTER);p.addView(exMeaning);
        p.addView(action("▶  השמעת הדוגמה",RUST,()->speak(l[5])),margin(-1,dp(46),0,8,0,0));
        content.addView(p,margin(-1,-2,16,0,16,12));
        LinearLayout teacherBox=card();teacherBox.addView(txt(teacher+" מסביר",16,true,GREEN));teacherBox.addView(txt("קחו רגע להקשיב ולחזור בקול. אין צורך למהר. אחרי שתהיו מוכנים, עברו לתרגול קצר כדי לוודא שהרעיון ברור.",14,false,MUTED));content.addView(teacherBox,margin(-1,-2,16,0,16,12));
        content.addView(action("הבנתי – לתרגול",GREEN,()->{exerciseIndex=0;showLessonExercise();}),margin(-1,dp(54),16,0,16,20));
    }
    private String exerciseQuestionForRound(){
        String[] l=lessons()[lessonIndex];
        if(exerciseIndex==0)return lessonQuestion();
        if(exerciseIndex==1)return "איזה תעתיק עברי מתאים למשמעות: "+l[3]+"?";
        return "מה משמעות הדוגמה שנשמעה?";
    }
    private String[] exerciseChoicesForRound(){
        String[] l=lessons()[lessonIndex];String[][] all=lessons();
        if(exerciseIndex==0)return lessonChoices();
        if(exerciseIndex==1)return new String[]{l[2],all[(lessonIndex+1)%all.length][2],all[(lessonIndex+2)%all.length][2]};
        return new String[]{l[7],all[(lessonIndex+3)%all.length][3],all[(lessonIndex+5)%all.length][3]};
    }
    private int correctExerciseChoice(){return exerciseIndex==0?Integer.parseInt(lessons()[lessonIndex][12])-1:0;}
    private void showLessonExercise(){
        screen="exercise";updateNav();
        base("תרגול · בדיקה "+(exerciseIndex+1)+" מתוך 3","בודקים הבנה, התאמת משמעות והבנת דוגמה.");
        LinearLayout p=card();p.addView(txt(exerciseQuestionForRound(),18,true,INK),margin(-1,-2,0,0,0,16));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(3);bar.setProgress(exerciseIndex+1);p.addView(bar,new LinearLayout.LayoutParams(-1,dp(7)));
        String[] opts=exerciseChoicesForRound();
        for(int i=0;i<3;i++){
            final int n=i;Button button=button(opts[i],0xFFF0EDE4);button.setTextColor(INK);
            p.addView(button,margin(-1,dp(54),0,7,0,0));
            button.setOnClickListener(v->{
                if(n==correctExerciseChoice()){
                    if(exerciseIndex<2){exerciseIndex++;Toast.makeText(this,"נכון. ממשיכים לבדיקה הבאה.",Toast.LENGTH_SHORT).show();showLessonExercise();}
                    else{scheduleReview(lessonIndex,true);Toast.makeText(this,"כל שלוש הבדיקות הושלמו בהצלחה.",Toast.LENGTH_SHORT).show();int next=Math.max(completed(),lessonIndex+1);prefs.edit().putInt(courseKey()+"_completed",next).apply();showLessonDone(true);}
                }else{
                    scheduleReview(lessonIndex,false);
                    new android.app.AlertDialog.Builder(this).setTitle("כמעט!").setMessage("לא נורא. חזרו להסבר, הקשיבו שוב ונסו פעם נוספת.").setPositiveButton("לנסות שוב",(d,w)->showLessonExercise()).setNegativeButton("לחזור להסבר",(d,w)->showLesson()).show();
                }
            });
        }
        content.addView(p,margin(-1,-2,16,10,16,14));
        if(exerciseIndex>0)content.addView(action("חזרה להסבר",RUST,()->showLesson()),margin(-1,dp(48),16,0,16,12));
    }
    private void showLessonDone(boolean ok){
        screen="done";updateNav();base("התקדמות יפה!","כל שיעור הוא עוד צעד בדרך.");
        LinearLayout p=card();p.addView(txt("✓  השיעור הושלם",23,true,GREEN));p.addView(txt("השלמת את: "+lessons()[lessonIndex][0],16,true,INK),margin(-1,-2,0,10,0,0));
        if(lessonIndex<lessons().length-1)p.addView(action("לשיעור הבא",GREEN,()->{lessonIndex++;showLesson();}),margin(-1,dp(52),0,12,0,0));
        p.addView(action("חזרה למסלול",RUST,()->showLessons()),margin(-1,dp(50),0,8,0,0));content.addView(p,margin(-1,-2,16,12,16,14));
    }
    private long reviewDue(int lesson){return prefs.getLong(courseKey()+"_review_due_"+lesson,0L);}
    private void scheduleReview(int lesson,boolean correct){
        long now=System.currentTimeMillis();
        int interval=prefs.getInt(courseKey()+"_review_interval_"+lesson,0);
        if(!correct){interval=0; prefs.edit().putInt(courseKey()+"_review_interval_"+lesson,0).putLong(courseKey()+"_review_due_"+lesson,now+10L*60L*1000L).apply();return;}
        long[] days={1L,3L,7L,14L,30L};
        long delay=days[Math.min(interval,days.length-1)]*24L*60L*60L*1000L;
        prefs.edit().putInt(courseKey()+"_review_interval_"+lesson,Math.min(interval+1,days.length-1)).putLong(courseKey()+"_review_due_"+lesson,now+delay).apply();
    }
    private int dueReviews(){
        int count=0;long now=System.currentTimeMillis();
        for(int i=0;i<Math.min(completed(),lessons().length);i++)if(reviewDue(i)<=now)count++;
        return count;
    }
    private void showReview(){
        screen="review";updateNav();base("חזרה חכמה","נועם מחזיר לתרגול את מה שכדאי לחזק, במרווחים שהולכים וגדלים.");
        int due=dueReviews();
        LinearLayout summary=card();
        summary.addView(txt("מילים ומשפטים שממתינים לחזרה",17,true,GREEN));
        summary.addView(txt(due==0?"אין כרגע תרגילים שממתינים. החזרה הבאה תופיע כאן בזמן המתאים.":"יש "+due+" יחידות שמומלץ לתרגל עכשיו.",14,false,MUTED),margin(-1,-2,0,6,0,0));
        content.addView(summary,margin(-1,-2,16,0,16,12));
        boolean any=false;long now=System.currentTimeMillis();
        for(int i=0;i<Math.min(completed(),lessons().length);i++){
            if(reviewDue(i)>now)continue;
            any=true;final int n=i;String[] l=lessons()[i];LinearLayout c=card();
            c.addView(txt(l[0],17,true,INK));
            c.addView(txt(l[2]+"  ·  "+l[3],14,false,MUTED),margin(-1,-2,0,5,0,0));
            c.addView(action("תרגול חזרה עכשיו",GREEN,()->{lessonIndex=n;showLessonExercise();}));
            content.addView(c,margin(-1,-2,16,0,16,9));
        }
        if(!any){
            LinearLayout c=card();c.addView(txt("בינתיים אפשר לחזור על כל שיעור שכבר הושלם.",14,false,MUTED));
            for(int i=0;i<Math.min(completed(),lessons().length);i++){final int n=i;String[] l=lessons()[i];c.addView(action("חזרה: "+l[0],RUST,()->{lessonIndex=n;showLesson();}),margin(-1,dp(46),0,7,0,0));}
            content.addView(c,margin(-1,-2,16,0,16,12));
        }
    }
    private void showMethodology(){
        screen="method";updateNav();base("שיטת הלימוד","תוכנית שנבנית לפי מחקר בלמידת שפה, עם התאמות אמיתיות למבנה של כל שפה.");
        LinearLayout c=card();c.addView(txt("ארבעה חלקים בכל מסלול",19,true,GREEN));
        c.addView(txt("בכל מחזור למידה משלבים ארבעה סוגי עבודה: הבנת שפה, שימוש פעיל, לימוד ממוקד ושטף. היעד הוא איזון לאורך התוכנית, לא רק שינון מילים.",14,false,MUTED),margin(-1,-2,0,8,0,0));
        String[][] strands={{"1 · להבין","להקשיב ולקרוא חומר קצר שמובן כמעט כולו, עם הקשר ותמונה כשצריך."},{"2 · להשתמש","לשלוף מהזיכרון, לענות, לבנות משפט ולנהל חילופי דברים קצרים."},{"3 · להבין את המבנה","ללמוד מעט צליל, אוצר מילים ודקדוק בכל פעם, מתוך דוגמאות."},{"4 · להגיע לשטף","לחזור על חומר מוכר בקצב טבעי, עד שהתגובה נעשית מהירה ובטוחה."}};
        for(String[] x:strands){c.addView(txt(x[0],15,true,INK),margin(-1,-2,0,9,0,2));c.addView(txt(x[1],13,false,MUTED),margin(-1,-2,0,0,0,10));}
        content.addView(c,margin(-1,-2,16,0,16,12));
        LinearLayout lesson=card();lesson.addView(txt("מחזור שיעור מומלץ · 10 דקות",18,true,GREEN));
        String[] steps={"דקה 1–2: שומעים ביטוי בתוך מצב יומיומי ומזהים את המשמעות.","דקה 3–4: מפרקים צליל או תבנית אחת, בלי עומס של כללי דקדוק.","דקה 5–6: שולפים את המשמעות בלי להסתכל ובודקים תשובה.","דקה 7–8: אומרים או בונים משפט חדש בעזרת הביטוי.","דקה 9–10: משימה קצרה שמדמה שיחה אמיתית."};
        for(String x:steps)lesson.addView(txt(x,13,false,INK),margin(-1,-2,0,7,0,0));
        content.addView(lesson,margin(-1,-2,16,0,16,12));
        LinearLayout lang=card();lang.addView(txt("ההתאמה למסלול הנוכחי: "+language(),18,true,GREEN));
        String detail=course.equals("en")
          ?"אנגלית: מתחילים בהבחנה בין צליל לאות, צירופי אותיות וצלילים שכיחים. ממשיכים למילים וביטויים שימושיים, הטעמה וקצב משפט, ואז לתבניות דקדוק מתוך שיחה. קריאה וכתיבה מתקדמות לצד ההאזנה והדיבור."
          :(course.equals("ma")
          ?"דריג'ה: מתחילים בדיבור ובהבנת שיחה, עם הקלטות של דוברים מרקעים ואזורים שונים. לומדים צירופים שלמים, שאלות ותשובות ומצבי יום־יום. הכתב הערבי אינו תנאי להתחלת דיבור; התעתיק העברי הוא גשר זמני. מסמנים הבדלים מערבית ספרותית ומציגים שונות אזורית כשיש לה משמעות."
          :"ערבית ספרותית: מתחילים בצלילים ובאותיות, כולל צורות האות בתחילת מילה, באמצעה ובסופה. מוסיפים ניקוד קצר, קריאה מדורגת, שורשים ותבניות בהדרגה. במקביל מתרגלים האזנה ומשפטים שימושיים, ומבהירים מתי ניסוח ספרותי שונה מהדיבור המקומי.");
        lang.addView(txt(detail,14,false,MUTED));content.addView(lang,margin(-1,-2,16,0,16,12));
        LinearLayout review=card();review.addView(txt("איך יודעים שהחומר באמת נלמד?",17,true,GREEN));
        review.addView(txt("לא מסתפקים בזיהוי תשובה מוכרת. בודקים שליפה בלי רמז, הבנת שמע, שימוש במשפט חדש וחזרה לאחר זמן. טעות מחזירה את הפריט לתרגול קרוב; הצלחה חוזרת במרווחים גדלים. ההתקדמות נמדדת לפי מה שאפשר להבין ולעשות בפועל, ולא רק במספר השיעורים.",14,false,MUTED));
        content.addView(review,margin(-1,-2,16,0,16,20));
    }

    private String[] conversationScenarioNames(){
        if(course.equals("ma"))return new String[]{"היכרות ראשונה","תה מרוקאי","בשוק"};
        if(isArabic())return new String[]{"היכרות ראשונה","הזמנה בבית קפה","מבקשים הכוונה"};
        return new String[]{"היכרות ראשונה","בבית קפה","שואלים על הדרך"};
    }
    // Each row: spoken partner prompt, Hebrew context, learner task, Hebrew pronunciation hint, match keyword, then three Hebrew fallback choices.
    private String[][] conversationTurns(){
        if(course.equals("ma")){
            if(conversationScenario==1)return new String[][]{
                {"شنو بغيتي تشرب؟","המוכר שואל מה תרצו לשתות","בקשו תה בבקשה","בְּעְ'ית אַתַאי עַאפַאכּ","أتاي","אני רוצה תה בבקשה","אני מחפש את התחנה","אני מישראל"},
                {"بالسكر ولا بلا سكر؟","המוכר שואל אם תרצו סוכר או בלי סוכר","בקשו בלי סוכר","בְּלַא סֻכַּר עַאפַאכּ","بلا سكر","בלי סוכר בבקשה","עם הרבה סוכר","מה השעה?"},
                {"واخا، بالصحة","המוכר מסכים ומאחל לכם ליהנות","הודו לו","שׁוּכְּרַן","شكرا","תודה רבה","אני רוצה מים","איפה אתה גר?"}};
            if(conversationScenario==2)return new String[][]{
                {"مرحبا، شنو بغيتي؟","המוכר שואל מה תרצו","שאלו כמה זה עולה","בְּשְחַאל הַאדַא","بشحال","כמה זה עולה?","איפה תחנת הרכבת?","אני רוצה תה"},
                {"غالي شوية، نعطيك تخفيض","המוכר מציע הנחה","בקשו מחיר טוב יותר","עַטִינִי תַ'מֶן מְזְיַאן","ثمن","תן לי מחיר טוב בבקשה","תודה רבה","איפה אתה גר?"},
                {"واخا، مرحبا","המוכר מסכים","הודו לו","שׁוּכְּרַן בְּזַּאף","شكرا","תודה רבה","אני רוצה מים","להתראות מחר"}};
            return new String[][]{
                {"سلام، شنو سميتك؟","בן השיח מברך ושואל איך קוראים לכם","ענו: קוראים לי דניאל","סְמִיתִי דָנִיָאל","سميتي","אני מציג את שמי","אני מבקש מים","אני נפרד"},
                {"منين نتا؟","בן השיח שואל מאיפה הגעתם","ענו שאתם מישראל","אַנַא מִן אִסְרַאאִיל","اسرائيل","אני מישראל","אני רוצה קפה","אני גר ליד התחנה"},
                {"مرحبا بيك","בן השיח מקבל את פניכם","השיבו בתודה","שׁוּכְּרַן","شكرا","תודה רבה","איפה השירותים?","אני רוצה מים"}};
        }
        if(isArabic()){
            if(conversationScenario==1)return new String[][]{
                {"مَاذَا تُرِيدُ؟","המוכר שואל מה תרצו","בקשו קפה בבקשה","אוּרִידוּ קַהְוַה","قهوة","אני רוצה קפה בבקשה","אני מחפש את התחנה","אני מישראל"},
                {"هَلْ تُرِيدُ مَاءً أَيْضًا؟","המוכר שואל אם תרצו גם מים","ענו: לא, תודה","לַא שוּכְּרַן","شكرا","לא תודה","כן, אני רוצה מים","מה השעה?"},
                {"تَفَضَّلْ","המוכר מגיש את ההזמנה","הודו לו","שוּכְּרַן גַ'זִילַן","شكرا","תודה רבה","אני רוצה מים","איפה אתה גר?"}};
            if(conversationScenario==2)return new String[][]{
                {"أَيْنَ مَحَطَّةُ الْقِطَارِ؟","בן השיח שואל איפה תחנת הרכבת","שאלו איפה תחנת הרכבת","אַיְנַ מַחַטַּתֻ אֶלְקִטַאר","اين","איפה תחנת הרכבת?","כמה זה עולה?","אני רוצה תה"},
                {"اِذْهَبْ مُبَاشَرَةً ثُمَّ اِلْتَفِتْ يَمِينًا","בן השיח מסביר ללכת ישר ולפנות ימינה","הודו לו על ההסבר","שוּכְּרַן גַ'זִילַן","شكرا","תודה רבה","לא הבנתי את השם","אני מחפש קפה"},
                {"عَفْوًا، مَعَ السَّلَامَة","בן השיח נפרד בנימוס","השיבו בפרידה מנומסת","מַעַ אֶסַּלַאמַה","سلامة","להתראות בשלום","אני מישראל","איפה התחנה?"}};
            return new String[][]{
                {"مَرْحَبًا، مَا اسْمُكَ؟","בן השיח מברך ושואל לשמך","אמרו: שמי דניאל","אִסְמִי דַאוּד","اسمي","אני מציג את שמי","אני מבקש מים","אני נפרד"},
                {"مِنْ أَيْنَ أَنْتَ؟","בן השיח שואל מאיפה הגעתם","ענו שאתם מישראל","אַנַא מִן אִסְרַאאִיל","اسرائيل","אני מישראל","אני רוצה קפה","אני גר ליד התחנה"},
                {"أَهْلًا وَسَهْلًا","בן השיח מקבל את פניכם","השיבו בתודה","שוּכְּרַן גַ'זִילַן","شكرا","תודה רבה","איפה השירותים?","אני רוצה מים"}};
        }
        if(conversationScenario==1)return new String[][]{
            {"Good morning. What would you like?","המוכר שואל מה תרצו להזמין","בקשו קפה בבקשה","אַיי ווּד לַייק אֶ קוֹפִי פְּלִיז","coffee","אני רוצה קפה בבקשה","אני מחפש את התחנה","אני מישראל"},
            {"Would you like milk?","המוכר שואל אם תרצו חלב","ענו בשלילה מנומסת","נוֹאוּ תֶ'נְק יוּ","thank","לא תודה","כן, אני רוצה חלב","מה השעה?"},
            {"Anything else?","המוכר שואל אם תרצו עוד משהו","אמרו שזה הכול והודו","דֶ'אטְס אוֹל תֶ'נְק יוּ","thank","זה הכול, תודה","אני רוצה מים","איפה אתה גר?"}};
        if(conversationScenario==2)return new String[][]{
            {"Can I help you?","עובר אורח מציע לעזור","שאלו איפה תחנת הרכבת","וֶור אִיז דֶה טְרֵיין סְטֵיישֶן","where is","איפה תחנת הרכבת?","כמה זה עולה?","אני רוצה תה"},
            {"Go straight and turn left.","בן השיח מסביר ללכת ישר ולפנות שמאלה","הודו לו על ההסבר","תֶ'נְק יוּ וֶרִי מֶאץ'","thank","תודה רבה","לא הבנתי את השם","אני מחפש קפה"},
            {"You're welcome. Have a nice day!","בן השיח מאחל לכם יום נעים","השיבו באיחול דומה","יוּ טוּ הֶב אֶ נַייס דֵיי","you too","גם לך, יום נעים","אני מישראל","איפה התחנה?"}};
        return new String[][]{
            {"Hello! What's your name?","בן השיח מברך ושואל לשמך","הציגו את שמכם בנימוס","מַיי נֵיים אִיז דָנִיֶאל","my name","אני מציג את שמי","אני מבקש מים","אני נפרד"},
            {"Where are you from?","בן השיח שואל מאיזו מדינה הגעתם","ענו שאתם מישראל","אַיי אֶם פְרוֹם יִזְרִיאֵל","israel","אני מישראל","אני רוצה קפה","אני גר ליד התחנה"},
            {"Nice to meet you!","בן השיח אומר שנעים לו להכיר אתכם","השיבו שגם לכם נעים להכיר","נַייס טוּ מִיט יוּ טוּ","meet you","גם לי נעים להכיר","איפה השירותים?","תודה על המים"}};
    }
    private void showConversation(){
        screen="conversation";updateNav();base("חדר השיחה עם נועם","תרגול תפקידים: מקשיבים, מבינים ומשיבים בקול.");
        LinearLayout intro=card();intro.addView(txt("בחרו מצב מהחיים",19,true,GREEN));
        intro.addView(txt("נועם ישמיע את בן השיח בשפה הנלמדת. אתם תענו בקול, והמערכת תבדוק אם זוהה הביטוי המרכזי. אפשר גם לבחור את משמעות התגובה בעברית.",14,false,MUTED));
        String[] names=conversationScenarioNames();String[] descriptions={"מפגש ראשון והיכרות","שירות, הזמנה ובקשה מנומסת","שאלת דרך או פתרון מצב יומיומי"};
        for(int i=0;i<names.length;i++){final int n=i;intro.addView(action(names[i]+" · "+descriptions[i],GREEN,()->{conversationScenario=n;conversationTurn=0;showConversationTurn(null,false);}),margin(-1,dp(50),0,8,0,0));}
        content.addView(intro,margin(-1,-2,16,0,16,14));
        LinearLayout note=card();note.addView(txt("חשוב לדעת",14,true,RUST));note.addView(txt("זיהוי הדיבור תלוי בשירות הזיהוי שמותקן במכשיר, ולעיתים דורש חיבור לרשת. אם אינו זמין, ניתן לתרגל באמצעות בחירת תגובה.",13,false,MUTED));content.addView(note,margin(-1,-2,16,0,16,16));
    }
    private String[] conversationScenarioNames(){
        if(course.equals("ma"))return new String[]{"היכרות ראשונה","תה מרוקאי","בשוק"};
        if(isArabic())return new String[]{"היכרות ראשונה","הזמנה בבית קפה","מבקשים הכוונה"};
        return new String[]{"היכרות ראשונה","בבית קפה","שואלים על הדרך"};
    }
    private void showConversationTurn(String status,boolean revealHint){
        String[][] turns=conversationTurns();String[] t=turns[conversationTurn];
        screen="conversation";updateNav();base("שיחה · "+conversationScenarioNames()[conversationScenario],"חילוף "+(conversationTurn+1)+" מתוך "+turns.length+". כל ההנחיות בעברית.");
        LinearLayout p=card();p.addView(txt("הקשיבו לבן השיח",12,true,GREEN));
        p.addView(txt(t[1],17,true,INK),margin(-1,-2,0,7,0,8));
        p.addView(action("▶  השמעת בן השיח",RUST,()->speakConversation(t[0])),margin(-1,dp(48),0,4,0,15));
        p.addView(txt("התור שלכם",12,true,GREEN));p.addView(txt(t[2],19,true,INK),margin(-1,-2,0,5,0,10));
        p.addView(action("🎙  הקלטת התשובה בקול",GREEN,()->startConversationSpeech()),margin(-1,dp(52),0,4,0,7));
        p.addView(action(revealHint?"רמז ההגייה":"הצגת רמז בעברית",0xFF8A765A,()->showConversationTurn(null,true)),margin(-1,dp(48),0,5,0,8));
        if(revealHint)p.addView(txt("רמז: "+t[3],20,true,RUST),margin(-1,-2,0,5,0,8));
        if(status!=null)p.addView(txt(status,13,true,GREEN),margin(-1,-2,0,4,0,7));
        p.addView(txt("תרגול ללא מיקרופון",12,true,MUTED),margin(-1,-2,0,10,0,3));
        String[] choices={t[5],t[6],t[7]};
        for(int i=0;i<3;i++){final int n=i;Button b=button(choices[i],0xFFF0EDE4);b.setTextColor(INK);p.addView(b,margin(-1,dp(48),0,5,0,0));b.setOnClickListener(v->{if(n==0)conversationSuccess();else showConversationTurn("התגובה אינה מתאימה להקשר. חשבו מה בן השיח שאל ונסו שוב.",revealHint);});}
        content.addView(p,margin(-1,-2,16,0,16,16));
    }
    private void speakConversation(String text){
        if(tts==null||!ttsReady){Toast.makeText(this,"מנוע ההקראה עדיין נטען. נסו שוב בעוד רגע.",Toast.LENGTH_SHORT).show();return;}
        Locale loc=course.equals("ma")?new Locale("ar","MA"):(isArabic()?new Locale("ar"):Locale.US);
        int result=tts.setLanguage(loc);
        if(result==TextToSpeech.LANG_MISSING_DATA||result==TextToSpeech.LANG_NOT_SUPPORTED){
            Toast.makeText(this,"לא מותקן במכשיר קול מתאים לשפה. אפשר להמשיך לפי הרמז בעברית.",Toast.LENGTH_LONG).show();return;
        }
        tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"conversation");
    }
    private void startConversationSpeech(){
        if(android.os.Build.VERSION.SDK_INT>=23&&checkSelfPermission(android.Manifest.permission.RECORD_AUDIO)!=PackageManager.PERMISSION_GRANTED){
            requestPermissions(new String[]{android.Manifest.permission.RECORD_AUDIO},REQUEST_CONVERSATION_MIC);return;
        }
        try{
            Intent intent=new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE,course.equals("ma")?"ar-MA":(isArabic()?"ar":"en-US"));
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT,"אמור: "+conversationTurns()[conversationTurn][3]);
            intent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS,3);intent.putExtra(RecognizerIntent.EXTRA_PREFER_OFFLINE,true);
            startActivityForResult(intent,REQUEST_CONVERSATION_SPEECH);
        }catch(Exception e){Toast.makeText(this,"שירות זיהוי הדיבור אינו זמין כרגע. אפשר לבחור תשובה בעברית.",Toast.LENGTH_LONG).show();}
    }
    @Override public void onRequestPermissionsResult(int requestCode,String[] permissions,int[] grantResults){
        super.onRequestPermissionsResult(requestCode,permissions,grantResults);
        if(requestCode==REQUEST_CONVERSATION_MIC){
            if(grantResults.length>0&&grantResults[0]==PackageManager.PERMISSION_GRANTED)startConversationSpeech();
            else Toast.makeText(this,"לא ניתנה הרשאת מיקרופון. אפשר להמשיך בתרגול ללא מיקרופון.",Toast.LENGTH_LONG).show();
        }
    }
    @Override protected void onActivityResult(int requestCode,int resultCode,Intent data){
        super.onActivityResult(requestCode,resultCode,data);
        if(requestCode!=REQUEST_CONVERSATION_SPEECH)return;
        if(resultCode!=RESULT_OK||data==null){showConversationTurn("לא התקבלה הקלטה. נסו שוב או בחרו תגובה בעברית.",false);return;}
        ArrayList<String> results=data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
        String key=normalizeSpeech(conversationTurns()[conversationTurn][4]);boolean matched=false;
        if(results!=null)for(String candidate:results)if(normalizeSpeech(candidate).contains(key)){matched=true;break;}
        if(matched)conversationSuccess();else showConversationTurn("לא זוהו עדיין מילות המפתח הצפויות. הקשיבו שוב ונסו מחדש.",false);
    }
    private String normalizeSpeech(String value){
        String v=value==null?"":value.toLowerCase(Locale.ROOT);
        v=v.replaceAll("[\\u064B-\\u065F\\u0670]","");
        return v.replace('أ','ا').replace('إ','ا').replace('آ','ا').replace('ى','ي').replaceAll("[؟?!,،.]+"," ").trim();
    }
    private void conversationSuccess(){
        if(conversationTurn<conversationTurns().length-1){conversationTurn++;showConversationTurn("התשובה התאימה להקשר. מתקדמים לחילוף הבא.",false);}
        else{
            int count=prefs.getInt(courseKey()+"_conversation_completed",0)+1;prefs.edit().putInt(courseKey()+"_conversation_completed",count).apply();
            screen="conversation";updateNav();base("השיחה הושלמה","ניהלתם חילופי דברים מלאים.");
            LinearLayout p=card();p.addView(txt("כל הכבוד!",23,true,GREEN));
            p.addView(txt("תרגלתם הקשבה, הבנת כוונה, תגובה ונימוס. חזרו על אותו תרחיש כדי לשפר שטף, או בחרו תרחיש אחר.",14,false,MUTED),margin(-1,-2,0,8,0,0));
            p.addView(action("תרגול חוזר",GREEN,()->{conversationTurn=0;showConversationTurn(null,false);}),margin(-1,dp(50),0,9,0,0));
            p.addView(action("בחירת תרחיש אחר",RUST,()->showConversation()),margin(-1,dp(48),0,7,0,0));
            content.addView(p,margin(-1,-2,16,12,16,14));
        }
    }

    private void showProgress(){
        screen="progress";updateNav();base("ההתקדמות שלי","רואים מה כבר נלמד, מה השלב הנוכחי ומה נפתח בהמשך.");
        int done=completed(),total=lessons().length,currentModule=Math.min(3,done/4);
        LinearLayout p=card();p.addView(txt(language(),20,true,GREEN));
        p.addView(txt("רמת פתיחה: "+prefs.getString(courseKey()+"_level","מתחילים מאפס"),14,true,INK),margin(-1,-2,0,8,0,0));
        p.addView(txt("תרגולי שיחה שהושלמו: "+prefs.getInt(courseKey()+"_conversation_completed",0),13,true,GREEN),margin(-1,-2,0,6,0,0));
        p.addView(txt("תרגולי שיחה שהושלמו: "+prefs.getInt(courseKey()+"_conversation_completed",0),13,true,GREEN),margin(-1,-2,0,6,0,0));
        p.addView(txt(done>=total?"כל 16 השיעורים הושלמו":"התחנה הנוכחית: "+moduleName(currentModule),14,true,GREEN),margin(-1,-2,0,4,0,0));
        p.addView(txt("שיעורים שהושלמו: "+done+" מתוך "+total,13,false,MUTED),margin(-1,-2,0,5,0,0));
        ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(total);bar.setProgress(done);p.addView(bar,new LinearLayout.LayoutParams(-1,dp(8)));
        p.addView(txt("ציון מבחן ההתאמה: "+prefs.getInt(courseKey()+"_placement",0)+" מתוך 8",13,false,MUTED),margin(-1,-2,0,10,0,0));
        p.addView(action("לחזור על מבחן ההתאמה",RUST,()->{placementIndex=0;placementScore=0;showPlacementIntro();}),margin(-1,dp(48),0,10,0,0));
        p.addView(action("תרגול שיחה מול המערכת",GREEN,()->showConversation()),margin(-1,dp(48),0,7,0,0));
        p.addView(action("תרגול שיחה מול המערכת",GREEN,()->showConversation()),margin(-1,dp(48),0,7,0,0));
        content.addView(p,margin(-1,-2,16,0,16,12));
        for(int m=0;m<7;m++){
            int first=m*4,finished=Math.max(0,Math.min(4,done-first));
            LinearLayout stageCard=card();stageCard.addView(txt("תחנה "+(m+1)+" · "+moduleName(m),16,true,INK));
            stageCard.addView(txt(moduleGoal(m),12,false,MUTED),margin(-1,-2,0,5,0,0));
            stageCard.addView(txt(finished+" מתוך 4 שיעורים",12,true,GREEN),margin(-1,-2,0,7,0,0));
            ProgressBar stageBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);stageBar.setMax(4);stageBar.setProgress(finished);
            stageCard.addView(stageBar,new LinearLayout.LayoutParams(-1,dp(7)));
            content.addView(stageCard,margin(-1,-2,16,0,16,9));
        }
        content.addView(action("בחירת שפה אחרת",GREEN,()->showChoose()),margin(-1,dp(52),16,0,16,18));
    }
    private boolean playDarijaRecording(String text){
        if(!isMoroccan())return false;
        int index=Math.max(0,Math.min(lessonIndex,moroccanLessons.length-1));
        String[] lesson=moroccanLessons[index];
        String kind=text.equals(lesson[5])?"example":"phrase";
        String asset=String.format(Locale.US,"audio/ma/lesson_%02d_%s.mp3",index+1,kind);
        try{
            if(audioPlayer!=null){audioPlayer.release();audioPlayer=null;}
            audioPlayer=new MediaPlayer();
            android.content.res.AssetFileDescriptor afd=getAssets().openFd(asset);
            audioPlayer.setDataSource(afd.getFileDescriptor(),afd.getStartOffset(),afd.getLength());
            afd.close();audioPlayer.setOnCompletionListener(mp->{mp.release();if(audioPlayer==mp)audioPlayer=null;});
            audioPlayer.setOnErrorListener((mp,what,extra)->{mp.release();if(audioPlayer==mp)audioPlayer=null;return true;});
            audioPlayer.prepare();audioPlayer.start();return true;
        }catch(IOException|IllegalStateException e){if(audioPlayer!=null){audioPlayer.release();audioPlayer=null;}return false;}
    }
    private void speak(String text){
        if(isMoroccan()&&playDarijaRecording(text))return;
        if(tts==null||!ttsReady){Toast.makeText(this,"מנוע ההקראה עדיין נטען. נסו שוב בעוד רגע.",Toast.LENGTH_SHORT).show();return;}
        Locale loc=course.equals("ma")?new Locale("ar","MA"):(isArabic()?new Locale("ar"):Locale.US);int result=tts.setLanguage(loc);
        if(result==TextToSpeech.LANG_MISSING_DATA||result==TextToSpeech.LANG_NOT_SUPPORTED){String message=course.equals("ma")?"לא מותקן במכשיר קול מרוקאי מתאים. אפשר להמשיך ללמוד לפי התעתיק העברי המנוקד.":"לא מותקן במכשיר קול מתאים לשפה. אפשר להתקין קול דרך הגדרות המכשיר.";Toast.makeText(this,message,Toast.LENGTH_LONG).show();return;}
        tts.speak(text,TextToSpeech.QUEUE_FLUSH,null,"lesson");
    }
    private void section(String s){TextView t=txt(s,18,true,INK);t.setPadding(dp(20),dp(8),dp(20),dp(10));content.addView(t);}
    private LinearLayout card(){LinearLayout c=new LinearLayout(this);c.setOrientation(1);c.setPadding(dp(16),dp(15),dp(16),dp(15));c.setBackground(bg(PAPER,16));return c;}
    private Button action(String label,int color,Runnable r){Button b=button(label,color);b.setTextColor(PAPER);b.setOnClickListener(v->r.run());return b;}
    private Button button(String label,int color){Button b=new Button(this);b.setText(label);b.setAllCaps(false);b.setTextSize(15);b.setTypeface(Typeface.DEFAULT,Typeface.BOLD);b.setBackground(bg(color,12));b.setPadding(dp(12),dp(5),dp(12),dp(5));return b;}
    private TextView txt(String s,int size,boolean bold,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setGravity(Gravity.RIGHT);t.setTextDirection(View.TEXT_DIRECTION_FIRST_STRONG);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    private GradientDrawable bg(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),LINE);return d;}
    private GradientDrawable bg(int color,int tl,int tr,int bl,int br){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadii(new float[]{dp(tl),dp(tl),dp(tr),dp(tr),dp(br),dp(br),dp(bl),dp(bl)});return d;}
    private LinearLayout.LayoutParams margin(int w,int h,int l,int t,int r,int b){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h);p.setMargins(dp(l),dp(t),dp(r),dp(b));return p;}
    private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
    @Override protected void onDestroy(){if(audioPlayer!=null){audioPlayer.stop();audioPlayer.release();audioPlayer=null;}if(tts!=null){tts.stop();tts.shutdown();}super.onDestroy();}
}