package pl.hub5on.fodmap;

import org.json.JSONObject;
import java.io.InputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

final class FoodFacts {
    static final class Product {
        String code, name, brand, ingredients, tags, image;
    }
    static Product lookup(String code) throws Exception {
        if (!code.matches("[0-9]{8}|[0-9]{12,14}")) throw new IllegalArgumentException("Wpisz kod EAN/UPC (8, 12–14 cyfr).");
        URL url=new URL("https://world.openfoodfacts.org/api/v2/product/"+code+".json?fields=code,product_name,product_name_pl,brands,ingredients_text_pl,ingredients_text,ingredients_text_en,ingredients_tags,image_front_small_url,image_front_url");
        HttpURLConnection c=(HttpURLConnection)url.openConnection();
        c.setConnectTimeout(12000); c.setReadTimeout(15000);
        c.setRequestProperty("User-Agent","Hub5on-FODMAP/0.1.0 (https://github.com/Hub5on/fodmap-android-app)");
        try {
            int status=c.getResponseCode();
            if(status==404) return null;
            if(status!=200) throw new IOException("Serwer zwrócił HTTP "+status);
            JSONObject root;
            try(InputStream in=c.getInputStream(); ByteArrayOutputStream out=new ByteArrayOutputStream()) {
                byte[] buf=new byte[4096]; int n;
                while((n=in.read(buf))!=-1) { if(out.size()+n>1000000) throw new IOException("Za duża odpowiedź"); out.write(buf,0,n); }
                root=new JSONObject(out.toString(StandardCharsets.UTF_8.name()));
            }
            if(root.optInt("status",0)!=1) return null;
            JSONObject j=root.getJSONObject("product");
            Product p=new Product(); p.code=code;
            p.name=first(j,"product_name_pl","product_name"); if(p.name.isEmpty()) p.name="Produkt "+code;
            p.brand=first(j,"brands");
            p.ingredients=first(j,"ingredients_text_pl","ingredients_text","ingredients_text_en");
            p.tags=first(j,"ingredients_tags");
            p.image=first(j,"image_front_small_url","image_front_url");
            return p;
        } finally { c.disconnect(); }
    }
    private static String first(JSONObject j,String... keys) {
        for(String key:keys) { String v=j.optString(key,"").trim(); if(!v.isEmpty()&&!v.equals("null")) return v; }
        return "";
    }
}
