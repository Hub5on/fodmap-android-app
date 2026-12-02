package pl.hub5on.fodmap;

import android.os.Bundle;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;
import org.json.*;
import java.util.*;
import java.util.concurrent.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;

public class MainActivity extends AppCompatActivity {
    private int bg, card, ink, muted, accent, border;
    private LinearLayout root, body, results;
    private String tab="catalog", filter="ALL", category="Wszystkie", query="";
    private final List<Food> foods=new ArrayList<>();
    private String ingredientQuery="", ingredientGroup="Wszystkie", ingredientRisk="ALL";
    private final ExecutorService worker=Executors.newFixedThreadPool(2);
    private int request=0;
    private FoodFacts.Product lastProduct;
    private String lastMessage="", lastCode="";
    private boolean loading=false;
    private static final String SOURCE="https://www.monashfodmap.com/about-fodmap-and-ibs/high-and-low-fodmap-foods/";
    private static final String LABEL_SOURCE="https://www.monashfodmap.com/blog/update-label-reading/";
    private final ActivityResultLauncher<ScanOptions> scanner=registerForActivityResult(new ScanContract(), result -> {
        if(result.getContents()!=null) lookup(result.getContents());
    });
    private static class Food {
        String name, category, icon, description; FodmapRules.Level level;
        Food(JSONObject j) throws JSONException { name=j.getString("name");category=j.getString("category");icon=j.getString("icon");description=j.getString("description");level=FodmapRules.Level.valueOf(j.getString("level")); }
    }
    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        boolean dark=(getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
        bg=Color.parseColor(dark?"#10211C":"#F1F6F2"); card=Color.parseColor(dark?"#1D332A":"#FFFFFF");
        ink=Color.parseColor(dark?"#EFF8F1":"#172E25"); muted=Color.parseColor(dark?"#B6C9BD":"#52685D");
        border=Color.parseColor(dark?"#395448":"#DCE7DE"); accent=Color.parseColor(dark?"#A5DBB8":"#206B4A");
        try(InputStream in=getAssets().open("foods.json"); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
            byte[] buf=new byte[4096]; int n; while((n=in.read(buf))!=-1) out.write(buf,0,n);
            JSONArray a=new JSONArray(out.toString("UTF-8")); for(int i=0;i<a.length();i++) foods.add(new Food(a.getJSONObject(i)));
            foods.sort(Comparator.comparing(f->f.name,java.text.Collator.getInstance(new Locale("pl"))));
        } catch(Exception e){ Toast.makeText(this,"Nie udało się odczytać katalogu",Toast.LENGTH_LONG).show(); }
        if(b!=null) { tab=b.getString("tab","catalog"); query=b.getString("query",""); filter=b.getString("filter","ALL"); category=b.getString("category","Wszystkie"); lastCode=b.getString("code",""); }
        render();
    }
    @Override protected void onSaveInstanceState(Bundle b) { super.onSaveInstanceState(b); b.putString("tab",tab);b.putString("query",query);b.putString("filter",filter);b.putString("category",category);b.putString("code",lastCode); }
    @Override protected void onDestroy() { request++;worker.shutdownNow();super.onDestroy(); }
    int dp(float v){return Math.round(v*getResources().getDisplayMetrics().density);}
    LinearLayout vertical(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.VERTICAL);return l;}
    LinearLayout horizontal(){LinearLayout l=new LinearLayout(this);l.setOrientation(LinearLayout.HORIZONTAL);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
    GradientDrawable shape(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(stroke!=0)d.setStroke(dp(1),stroke);return d;}
    TextView text(String s,int size,int color,boolean bold){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);if(bold)t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);return t;}
    TextView button(String s,boolean active,Runnable action){TextView t=text(s,14,active?Color.WHITE:accent,true);t.setGravity(Gravity.CENTER);t.setPadding(dp(13),dp(13),dp(13),dp(13));t.setBackground(shape(active?Color.rgb(38,116,77):card,border,12));t.setClickable(true);t.setFocusable(true);t.setOnClickListener(v->action.run());return t;}
    void gap(LinearLayout l,int n){View v=new View(this);l.addView(v,new LinearLayout.LayoutParams(1,dp(n)));}
    void add(LinearLayout l,View v){l.addView(v,new LinearLayout.LayoutParams(-1,-2));}
    void link(LinearLayout l,String label,String url){TextView t=text(label,14,accent,true);t.setPadding(0,dp(9),0,dp(9));t.setOnClickListener(v->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));}catch(Exception e){Toast.makeText(this,"Brak przeglądarki",Toast.LENGTH_SHORT).show();}});add(l,t);}
    LinearLayout panel(){LinearLayout l=vertical();l.setPadding(dp(15),dp(14),dp(15),dp(14));l.setBackground(shape(card,border,18));return l;}
    void render(){
        root=vertical();root.setBackgroundColor(bg);setContentView(root);
        LinearLayout header=vertical();header.setBackgroundColor(Color.rgb(24,77,62));header.setPadding(dp(20),dp(18),dp(20),dp(18));
        add(header,text("FODMAP",29,Color.WHITE,true));add(header,text("Twój przewodnik po żywności",14,Color.rgb(205,230,215),false));add(root,header);
        body=vertical();body.setPadding(dp(15),dp(14),dp(15),0);root.addView(body,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=horizontal();nav.setPadding(dp(9),dp(8),dp(9),dp(8));nav.setBackgroundColor(bg);
        String[] tabs={"catalog","ingredients","scan","history"}, names={"Katalog","Składniki","Skaner","Historia"};
        for(int i=0;i<tabs.length;i++){String key=tabs[i];TextView b=button(names[i],tab.equals(key),()->{tab=key;render();});b.setTextSize(12);b.setPadding(dp(3),dp(13),dp(3),dp(13));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);nav.addView(b,lp);}
        add(root,nav);
        if(tab.equals("catalog")) showCatalog();else if(tab.equals("ingredients")) showIngredients();else if(tab.equals("scan")) showScan();else showHistory();
    }
    ScrollView scroll(LinearLayout parent){ScrollView s=new ScrollView(this);s.setFillViewport(false);parent.addView(s,new LinearLayout.LayoutParams(-1,0,1));return s;}
    EditText field(String hint,String value){EditText e=new EditText(this);e.setSingleLine(true);e.setTextSize(15);e.setTextColor(ink);e.setHintTextColor(muted);e.setPadding(dp(14),dp(12),dp(14),dp(12));e.setBackground(shape(card,border,12));e.setHint(hint);e.setText(value);return e;}
    void showCatalog(){
        add(body,text("Katalog żywności",23,ink,true));gap(body,6);add(body,text("Orientacyjna ocena dla fazy ograniczenia. Porcja i indywidualna tolerancja mają znaczenie.",13,muted,false));gap(body,12);
        EditText search=field("Szukaj, np. chleb, mleko…",query);add(body,search);gap(body,8);
        LinearLayout filters=horizontal();String[] keys={"ALL","LOW","CAUTION","HIGH"}, labels={"Wszystko","Można","Uważaj","Ogranicz"};
        TextView[] chips=new TextView[keys.length];
        for(int i=0;i<keys.length;i++){final String key=keys[i];chips[i]=button(labels[i],filter.equals(key),()->{filter=key;for(int j=0;j<keys.length;j++){boolean a=keys[j].equals(filter);chips[j].setBackground(shape(a?Color.rgb(38,116,77):card,border,12));chips[j].setTextColor(a?Color.WHITE:accent);}populate();});chips[i].setPadding(dp(5),dp(12),dp(5),dp(12));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-2,1);lp.setMargins(dp(2),0,dp(2),0);filters.addView(chips[i],lp);}
        add(body,filters);gap(body,7);
        ArrayList<String> categories=new ArrayList<>();categories.add("Wszystkie");for(Food f:foods)if(!categories.contains(f.category))categories.add(f.category);
        Spinner spinner=new Spinner(this);ArrayAdapter<String> adapter=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,categories);adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);spinner.setAdapter(adapter);spinner.setSelection(Math.max(0,categories.indexOf(category)));add(body,spinner);
        ScrollView s=scroll(body);results=vertical();s.addView(results);
        spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int pos,long id){category=categories.get(pos);populate();}public void onNothingSelected(AdapterView<?> a){}});
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){} public void onTextChanged(CharSequence s,int start,int before,int count){query=s.toString();populate();}public void afterTextChanged(Editable e){}});
        populate();
    }
    int levelColor(FodmapRules.Level l){switch(l){case LOW:return Color.rgb(32,147,87);case CAUTION:return Color.rgb(210,144,26);case HIGH:return Color.rgb(203,66,73);default:return Color.rgb(132,142,146);}}
    String levelLabel(FodmapRules.Level l){switch(l){case LOW:return "Można*";case CAUTION:return "Uważaj";case HIGH:return "Ogranicz";default:return "Brak pewności";}}
    LinearLayout status(FodmapRules.Level l){LinearLayout row=horizontal();View dot=new View(this);dot.setBackground(shape(levelColor(l),0,50));row.addView(dot,new LinearLayout.LayoutParams(dp(12),dp(12)));TextView t=text(levelLabel(l),13,ink,true);t.setPadding(dp(7),0,0,0);row.addView(t);return row;}
    void populate(){
        if(results==null)return;results.removeAllViews();int count=0;String q=FodmapRules.normalize(query);
        for(Food f:foods){if(!filter.equals("ALL")&&!f.level.name().equals(filter))continue;if(!category.equals("Wszystkie")&&!f.category.equals(category))continue;if(!FodmapRules.normalize(f.name+" "+f.description+" "+f.category).contains(q))continue;count++;
            LinearLayout row=horizontal();row.setPadding(dp(11),dp(12),dp(11),dp(12));row.setBackground(shape(card,border,16));
            TextView icon=text(f.icon,30,ink,false);icon.setGravity(Gravity.CENTER);icon.setBackground(shape(bg,0,12));row.addView(icon,new LinearLayout.LayoutParams(dp(56),dp(56)));
            LinearLayout details=vertical();details.setPadding(dp(12),0,dp(7),0);add(details,text(f.name,16,ink,true));gap(details,3);add(details,text(f.description,13,muted,false));gap(details,5);add(details,status(f.level));row.addView(details,new LinearLayout.LayoutParams(0,-2,1));row.setOnClickListener(v->new AlertDialog.Builder(this).setTitle(f.name+" — "+levelLabel(f.level)).setMessage(f.description+"\n\nOcena orientacyjna, nie jest gwarancją tolerancji. Katalog nie zawiera laboratoryjnych limitów gramowych.").setPositiveButton("OK",null).setNeutralButton("Źródło",(d,w)->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(SOURCE)))).show());
            add(results,row);gap(results,8);
        }
        if(count==0)add(results,text("Nie znaleziono pasujących produktów.",15,muted,false));
        add(results,text(count+" pozycji · *W odpowiedniej porcji",12,muted,false));link(results,"Źródło: publiczny przewodnik Monash University",SOURCE);link(results,"Źródło: American College of Gastroenterology","https://gi.org/guidelines/low-fodmap-diet/");link(results,"Źródło: MedlinePlus","https://medlineplus.gov/ency/patientinstructions/000984.htm");link(results,"Lista zakupów Monash University","https://www.monashfodmap.com/blog/low-fodmap-shopping-list/");link(results,"Trzy etapy diety FODMAP","https://www.monashfodmap.com/ibs-central/diets/");
    }
    void showIngredients(){
        add(body,text("Składniki i dodatki",23,ink,true));gap(body,6);
        add(body,text("Szukaj po nazwie, numerze E lub grupie. Ocena dotyczy ryzyka FODMAP, a nie potwierdzonej osobistej nietolerancji.",13,muted,false));gap(body,10);
        EditText search=field("Np. E420, ksylitol, inulina…",ingredientQuery);add(body,search);gap(body,6);
        ArrayList<String> groups=new ArrayList<>();groups.add("Wszystkie");for(IngredientCatalog.Entry e:IngredientCatalog.ALL)if(!groups.contains(e.group))groups.add(e.group);
        Spinner group=new Spinner(this);ArrayAdapter<String> ga=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,groups);ga.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);group.setAdapter(ga);group.setSelection(Math.max(0,groups.indexOf(ingredientGroup)));add(body,group);
        String[] riskKeys={"ALL","HIGH","CAUTION","LOW"};String[] riskNames={"Wszystkie poziomy","Wysokie ryzyko","Ostrożnie","Niskie ryzyko składnika"};
        Spinner risk=new Spinner(this);ArrayAdapter<String> ra=new ArrayAdapter<>(this,android.R.layout.simple_spinner_item,riskNames);ra.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);risk.setAdapter(ra);risk.setSelection(Math.max(0,Arrays.asList(riskKeys).indexOf(ingredientRisk)));add(body,risk);
        ScrollView s=scroll(body);LinearLayout rows=vertical();s.addView(rows);
        Runnable refresh=()->populateIngredients(rows);
        group.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int pos,long id){ingredientGroup=groups.get(pos);refresh.run();}public void onNothingSelected(AdapterView<?> a){}});
        risk.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){public void onItemSelected(AdapterView<?> a,View v,int pos,long id){ingredientRisk=riskKeys[pos];refresh.run();}public void onNothingSelected(AdapterView<?> a){}});
        search.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence s,int start,int count,int after){}public void onTextChanged(CharSequence s,int start,int before,int count){ingredientQuery=s.toString();refresh.run();}public void afterTextChanged(Editable e){}});
        refresh.run();
    }
    void populateIngredients(LinearLayout rows){
        rows.removeAllViews();int count=0;String q=FodmapRules.normalize(ingredientQuery).replaceAll("e +([0-9])","e$1");
        for(IngredientCatalog.Entry e:IngredientCatalog.ALL){
            if(!ingredientGroup.equals("Wszystkie")&&!ingredientGroup.equals(e.group))continue;
            if(!ingredientRisk.equals("ALL")&&!ingredientRisk.equals(e.level.name()))continue;
            if(!FodmapRules.normalize(e.name+" "+e.group+" "+e.aliases+" "+e.description).contains(q))continue;
            count++;LinearLayout c=panel();add(c,text(e.name,17,ink,true));add(c,text(e.group+" · "+e.aliases,12,muted,false));gap(c,7);add(c,status(e.level));gap(c,6);add(c,text(e.description,14,ink,false));add(rows,c);gap(rows,8);
        }
        if(count==0)add(rows,text("Nie znaleziono składnika.",15,muted,false));
        add(rows,text(count+" pozycji · ryzyko zależy od ilości i tolerancji",12,muted,false));
        link(rows,"Monash University — dodatki spożywcze","https://www.monashfodmap.com/blog/food-additives-and-fodmaps/");
        link(rows,"Monash University — czytanie etykiet",LABEL_SOURCE);
        link(rows,"Monash University — słodziki","https://www.monashfodmap.com/blog/sweeteners-and-low-fodmap-diet/");
    }
    void showScan(){
        ScrollView s=scroll(body);LinearLayout l=vertical();s.addView(l);
        add(l,text("Sprawdź produkt",23,ink,true));gap(l,8);add(l,text("Zeskanuj kod EAN/UPC albo wpisz go ręcznie. Sprawdzimy skład w Open Food Facts oraz zapasowo w USDA FoodData Central.",14,muted,false));gap(l,14);
        add(l,button("Otwórz aparat",true,()->{ScanOptions o=new ScanOptions();o.setDesiredBarcodeFormats(ScanOptions.PRODUCT_CODE_TYPES);o.setPrompt("Umieść kod kreskowy w ramce");o.setBeepEnabled(false);o.setCaptureActivity(PortraitCaptureActivity.class);o.setOrientationLocked(true);try{scanner.launch(o);}catch(Exception e){Toast.makeText(this,"Aparat niedostępny — wpisz kod ręcznie",Toast.LENGTH_LONG).show();}}));
        gap(l,10);EditText code=field("Kod kreskowy",lastCode);code.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);add(l,code);gap(l,8);add(l,button("Sprawdź kod",false,()->{((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(code.getWindowToken(),0);lookup(code.getText().toString().trim());}));
        gap(l,8);add(l,button("Przeanalizuj skład ręcznie",false,()->manualIngredients(code.getText().toString().trim())));
        gap(l,6);link(l,"Ustawienia dodatkowej bazy USDA", "https://fdc.nal.usda.gov/api-guide/");
        add(l,button("Klucz API USDA (opcjonalny)",false,()->configureUsda()));
        gap(l,16);
        if(loading){ProgressBar progress=new ProgressBar(this);l.addView(progress,new LinearLayout.LayoutParams(dp(38),dp(38)));add(l,text("Pobieranie produktu…",14,muted,false));}
        else if(lastProduct!=null) productCard(l,lastProduct);
        else if(!lastMessage.isEmpty()){LinearLayout p=panel();add(p,status(FodmapRules.Level.UNKNOWN));gap(p,8);add(p,text(lastMessage,15,ink,false));add(l,p);}
        gap(l,10);add(l,text("Wynik jest analizą ryzyka, nie pomiarem laboratoryjnym. Nie zastępuje indywidualnych zaleceń i nie ocenia alergii.",13,muted,false));
        link(l,"Jak czytać skład — Monash University",LABEL_SOURCE);link(l,"Dane i zdjęcia: Open Food Facts","https://world.openfoodfacts.org/");
        link(l,"Dane zapasowe: USDA FoodData Central","https://fdc.nal.usda.gov/");
    }
    void configureUsda(){
        EditText key=field("Klucz API USDA",getPreferences(MODE_PRIVATE).getString("usda_key","DEMO_KEY"));
        key.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        new AlertDialog.Builder(this).setTitle("FoodData Central").setMessage("Domyślny DEMO_KEY ma niski współdzielony limit. Własny bezpłatny klucz zwiększa limit. Pusty wpis wyłącza USDA. Klucz jest zapisany lokalnie.").setView(key)
          .setPositiveButton("Zapisz",(d,w)->getPreferences(MODE_PRIVATE).edit().putString("usda_key",key.getText().toString().trim()).apply())
          .setNeutralButton("Uzyskaj klucz",(d,w)->startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://fdc.nal.usda.gov/api-key-signup/"))))
          .setNegativeButton("Anuluj",null).show();
    }
    void manualIngredients(String code){
        LinearLayout form=vertical();form.setPadding(dp(18),dp(8),dp(18),0);
        EditText name=field("Nazwa produktu (opcjonalnie)",lastProduct==null?"":lastProduct.name);add(form,name);gap(form,8);
        EditText ingredients=field("Przepisz pełny skład z etykiety",lastProduct==null?"":lastProduct.ingredients);
        ingredients.setSingleLine(false);ingredients.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE);ingredients.setMinLines(4);ingredients.setGravity(Gravity.TOP);add(form,ingredients);
        new AlertDialog.Builder(this).setTitle("Analiza etykiety offline").setView(form).setPositiveButton("Analizuj",(d,w)->{
            request++;loading=false;lastMessage="";FoodFacts.Product product=new FoodFacts.Product();
            product.code=code;product.name=name.getText().toString().trim();if(product.name.isEmpty())product.name="Produkt z etykiety";
            product.ingredients=ingredients.getText().toString().trim();product.source="Etykieta wpisana ręcznie";lastProduct=product;tab="scan";render();
        }).setNegativeButton("Anuluj",null).show();
    }
    void lookup(String code){
        tab="scan";lastCode=code;lastProduct=null;lastMessage="";
        int token=++request;
        if(!code.matches("[0-9]{8}|[0-9]{12,14}")){loading=false;lastMessage="Wpisz prawidłowy kod: 8 lub 12–14 cyfr.";render();return;}
        loading=true;render();
        final String usdaKey=getPreferences(MODE_PRIVATE).getString("usda_key","DEMO_KEY");
        worker.submit(()->{FoodFacts.Product product=null;String error="";try{product=FoodFacts.lookup(code,usdaKey);if(product==null)error="Nie znaleziono produktu w dostępnych bazach. Wpisz skład z etykiety, aby ocenić ryzyko.";}catch(Exception e){error="Nie udało się pobrać danych z baz. Sprawdź połączenie, limit USDA lub wpisz skład ręcznie.";}
            final FoodFacts.Product result=product;final String message=error;runOnUiThread(()->{if(isDestroyed()||token!=request)return;loading=false;lastProduct=result;lastMessage=message;if(result!=null)saveHistory(result);if(tab.equals("scan")||tab.equals("history"))render();});});
    }
    void productCard(LinearLayout l,FoodFacts.Product p){
        LinearLayout c=panel();ImageView photo=new ImageView(this);photo.setScaleType(ImageView.ScaleType.FIT_CENTER);photo.setContentDescription("Zdjęcie produktu");photo.setBackground(shape(bg,0,12));if(!p.image.isEmpty()){c.addView(photo,new LinearLayout.LayoutParams(-1,dp(150)));loadPhoto(photo,p.image);gap(c,10);}
        add(c,text(p.name,21,ink,true));add(c,text(p.brand+" · "+p.code,13,muted,false));gap(c,12);
        FodmapRules.Result assessment=FodmapRules.assess(p.ingredients,p.tags);add(c,status(assessment.level));gap(c,8);
        for(String reason:assessment.reasons){add(c,text("• "+reason,14,ink,false));gap(c,6);}
        add(c,text("Skład — "+p.source,16,ink,true));gap(c,5);add(c,text(p.ingredients.isEmpty()?"Nie podano składu":p.ingredients,14,muted,false));gap(c,6);
        if(!p.sourceUrl.isEmpty()) link(c,"Sprawdź kartę źródłową",p.sourceUrl);
        add(c,text(p.source.equals("Open Food Facts")?"Dane: Open Food Facts (ODbL); zdjęcie: CC BY-SA. Porównaj skład z opakowaniem.":"Dane: "+p.source+". Porównaj skład z opakowaniem.",11,muted,false));add(l,c);
    }
    void loadPhoto(ImageView view,String address){
        worker.submit(()->{HttpURLConnection conn=null;try{URL u=new URL(address);if(!u.getProtocol().equals("https")||!u.getHost().equals("images.openfoodfacts.org"))return;
            conn=(HttpURLConnection)u.openConnection();conn.setInstanceFollowRedirects(false);conn.setConnectTimeout(8000);conn.setReadTimeout(8000);
            try(InputStream in=conn.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){byte[] buf=new byte[8192];int n;while((n=in.read(buf))!=-1){if(out.size()+n>2_000_000)return;out.write(buf,0,n);}byte[] bytes=out.toByteArray();BitmapFactory.Options opts=new BitmapFactory.Options();opts.inJustDecodeBounds=true;BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);if(opts.outWidth<=0||opts.outHeight<=0)return;opts.inJustDecodeBounds=false;opts.inSampleSize=Math.max(1,Math.max(opts.outWidth,opts.outHeight)/800);Bitmap bitmap=BitmapFactory.decodeByteArray(bytes,0,bytes.length,opts);if(bitmap!=null)runOnUiThread(()->{if(!isDestroyed())view.setImageBitmap(bitmap);});}
        }catch(Exception ignored){}finally{if(conn!=null)conn.disconnect();}});
    }
    JSONArray history(){try{return new JSONArray(getPreferences(MODE_PRIVATE).getString("history","[]"));}catch(Exception e){return new JSONArray();}}
    void saveHistory(FoodFacts.Product p){try{JSONArray old=history(),next=new JSONArray();JSONObject item=new JSONObject();item.put("code",p.code);item.put("name",p.name);item.put("level",FodmapRules.assess(p.ingredients,p.tags).level.name());next.put(item);for(int i=0;i<old.length()&&next.length()<50;i++){JSONObject prev=old.optJSONObject(i);if(prev!=null&&!p.code.equals(prev.optString("code")))next.put(prev);}getPreferences(MODE_PRIVATE).edit().putString("history",next.toString()).apply();}catch(JSONException ignored){}}
    void showHistory(){
        add(body,text("Historia skanów",23,ink,true));gap(body,6);add(body,text("Ostatnie 50 produktów. Historia pozostaje na telefonie.",13,muted,false));gap(body,12);
        JSONArray a=history();if(a.length()>0){add(body,button("Wyczyść historię",false,()->new AlertDialog.Builder(this).setMessage("Usunąć historię skanów?").setPositiveButton("Usuń",(d,w)->{getPreferences(MODE_PRIVATE).edit().remove("history").apply();render();}).setNegativeButton("Anuluj",null).show()));gap(body,10);}
        ScrollView scroll=scroll(body);LinearLayout l=vertical();scroll.addView(l);
        if(a.length()==0)add(l,text("Nie masz jeszcze zapisanych skanów.",15,muted,false));
        for(int i=0;i<a.length();i++){JSONObject item=a.optJSONObject(i);if(item==null)continue;String code=item.optString("code");LinearLayout c=panel();add(c,text(item.optString("name",code),16,ink,true));add(c,text(code,13,muted,false));gap(c,7);try{add(c,status(FodmapRules.Level.valueOf(item.optString("level"))));}catch(Exception ignored){}c.setOnClickListener(v->lookup(code));add(l,c);gap(l,8);}
    }
}
