package pl.hub5on.fodmap;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/** Ingredient screening, not a laboratory measurement. Never guarantees a packaged food. */
public final class FodmapRules {
    public enum Level { LOW, CAUTION, HIGH, UNKNOWN }
    public static final class Result {
        public final Level level;
        public final List<String> reasons;
        Result(Level level, List<String> reasons) { this.level=level; this.reasons=reasons; }
    }
    static String normalize(String s) {
        return Normalizer.normalize(s == null ? "" : s.toLowerCase(Locale.ROOT).replace('ł','l'), Normalizer.Form.NFD)
                .replaceAll("\\p{M}+", "").replaceAll("[^a-z0-9]+", " ").trim();
    }
    public static Result assess(String ingredients,String tags){
        if(ingredients==null||ingredients.trim().isEmpty())
            return new Result(Level.UNKNOWN,java.util.Collections.singletonList("Brak listy składników. Sprawdź etykietę."));
        String s=normalize(ingredients+" "+(tags==null?"":tags));
        // Avoid treating arbitrary numbers (weights, nutrition values) as additive codes.
        // Bare numbers are retained only when explicitly attached to an additive context.
        s=s.replaceAll("(?<![a-z0-9])(?:substancj[a-z]* slodz[a-z]*|slodzik|sweetener[s]?|dodatek|additive) +(?=(?:420|421|422|950|951|952|953|954|955|960|965|966|967|968)(?:[a-z]*)(?: |$))","e ");
        s=s.replaceAll("(?<![a-z0-9])(?<!e )(?:420|421|422|950|951|952|953|954|955|960|965|966|967|968)(?:i|ii|[a-z])?(?![a-z0-9])"," ");
        // A lactose-free declaration is not the same as added lactose.
        s=s.replaceAll("bez laktoz[a-z]*|lactose free|free from lactose"," ");
        List<String> high=new ArrayList<>(), caution=new ArrayList<>();
        for(IngredientCatalog.Entry e:IngredientCatalog.ALL){
            if(e.level==Level.LOW||!e.matches(s))continue;
            String detail=e.name+" ["+e.group+"] — "+e.description;
            if(e.level==Level.HIGH)high.add(detail);else caution.add(detail);
        }
        if(!high.isEmpty()){high.addAll(caution);return new Result(Level.HIGH,high);}
        if(!caution.isEmpty())return new Result(Level.CAUTION,caution);
        String exact=normalize(ingredients);
        if(exact.matches("(?:100 ?)?(?:ryz|rice|sol|salt|woda|water|cukier|sugar|jaja|eggs)(?: 100)?"))
            return new Result(Level.LOW,java.util.Collections.singletonList("Prosty, deklarowany skład o niskim ryzyku FODMAP. Sprawdź zgodność z etykietą."));
        return new Result(Level.UNKNOWN,java.util.Collections.singletonList("Nie wykryto znanych składników ryzyka, ale to nie potwierdza niskiej zawartości FODMAP."));
    }
}
