package pl.hub5on.fodmap;

import org.json.JSONObject;
import org.json.JSONArray;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

final class FoodFacts {
    static final class Product {
        String code="", name="", brand="", ingredients="", tags="", image="", source="", sourceUrl="";
    }
    static Product lookup(String code, String usdaKey) throws Exception {
        if (!code.matches("[0-9]{8}|[0-9]{12,14}")) throw new IllegalArgumentException("Wpisz kod EAN/UPC.");
        Product off=null;
        Exception error=null;
        try { off=lookupOff(code); } catch(Exception e) { error=e; }
        if(off!=null && !off.ingredients.isEmpty()) return off;
        if(usdaKey!=null && !usdaKey.trim().isEmpty()){
            try {
                Product usda=lookupUsda(code,usdaKey.trim());
                if(usda!=null && (off==null || !usda.ingredients.isEmpty())) return usda;
            } catch(Exception e) { error=e; }
        }
        if(off!=null) return off;
        if(error!=null) throw error;
        return null;
    }
    private static Product lookupOff(String code) throws Exception {
        JSONObject root=getJson("https://world.openfoodfacts.org/api/v2/product/"+code+".json?fields=code,product_name,product_name_pl,brands,ingredients_text_pl,ingredients_text,ingredients_text_en,ingredients_tags,image_front_small_url,image_front_url");
        if(root==null || root.optInt("status",0)!=1) return null;
        JSONObject j=root.getJSONObject("product");
        Product p=new Product(); p.code=code;
        p.name=first(j,"product_name_pl","product_name"); if(p.name.isEmpty()) p.name="Produkt "+code;
        p.brand=first(j,"brands"); p.ingredients=first(j,"ingredients_text_pl","ingredients_text_en","ingredients_text");
        p.tags=first(j,"ingredients_tags");p.image=first(j,"image_front_small_url","image_front_url");
        p.source="Open Food Facts";p.sourceUrl="https://world.openfoodfacts.org/product/"+code;
        return p;
    }
    static boolean sameGtin(String a,String b) {
        if(a==null||b==null||!a.matches("[0-9]{8}|[0-9]{12,14}")||!b.matches("[0-9]{8}|[0-9]{12,14}"))return false;
        return a.replaceFirst("^0+(?!$)","").equals(b.replaceFirst("^0+(?!$)",""));
    }
    private static Product lookupUsda(String code,String key) throws Exception {
        JSONObject root=getJson("https://api.nal.usda.gov/fdc/v1/foods/search?query="+code+"&dataType=Branded&pageSize=50&api_key="+URLEncoder.encode(key,"UTF-8"));
        if(root==null) return null;
        JSONArray list=root.optJSONArray("foods"); if(list==null)return null;
        JSONObject best=null;
        for(int i=0;i<list.length();i++){
            JSONObject row=list.optJSONObject(i);
            if(row==null||!sameGtin(code,row.optString("gtinUpc","")))continue;
            if(best==null||row.optString("publicationDate","").compareTo(best.optString("publicationDate",""))>0)best=row;
        }
        if(best==null)return null;
        Product p=new Product();p.code=code;p.name=first(best,"description");if(p.name.isEmpty())p.name="Produkt "+code;
        p.brand=first(best,"brandName","brandOwner");p.ingredients=first(best,"ingredients");p.source="USDA FoodData Central";
        int id=best.optInt("fdcId",0);
        if(id>0)p.sourceUrl="https://fdc.nal.usda.gov/food-details/"+id+"/nutrients";
        return p;
    }
    private static JSONObject getJson(String address) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(address).openConnection();
        c.setConnectTimeout(8000);c.setReadTimeout(10000);c.setInstanceFollowRedirects(false);
        c.setRequestProperty("User-Agent","Hub5on-FODMAP/0.2.0 (https://github.com/Hub5on/fodmap-android-app)");
        try {
            int status=c.getResponseCode();
            if(status==404)return null;
            if(status!=200)throw new IOException("HTTP "+status);
            try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
                byte[] buf=new byte[4096];int n;while((n=in.read(buf))!=-1){if(out.size()+n>4000000)throw new IOException("Za duża odpowiedź");out.write(buf,0,n);}
                return new JSONObject(out.toString(StandardCharsets.UTF_8.name()));
            }
        }finally{c.disconnect();}
    }
    private static String first(JSONObject j,String... keys){
        for(String key:keys){String v=j.optString(key,"").trim();if(!v.isEmpty()&&!v.equals("null"))return v;}return "";
    }
}
