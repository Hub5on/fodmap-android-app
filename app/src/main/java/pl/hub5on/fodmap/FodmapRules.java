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
    private static boolean has(String text, String regex) {
        return Pattern.compile("(?:^| )(?:"+regex+")(?: |$)").matcher(text).find();
    }
    public static Result assess(String ingredients, String tags) {
        List<String> high=new ArrayList<>(), caution=new ArrayList<>();
        if (ingredients == null || ingredients.trim().isEmpty())
            return new Result(Level.UNKNOWN,java.util.Collections.singletonList("Brak listy składników. Sprawdź etykietę."));
        String s=normalize(ingredients+" "+(tags == null ? "" : tags));
        if (has(s,"cebul[a-z]*|onion[s]?|czos[nk][a-z]*|garlic|ail|oignon[s]?|knoblauch|zwiebel[n]?"))
            high.add("Cebula lub czosnek — fruktany (sprawdź formę, np. olej aromatyzowany).");
        if (has(s,"inulin[a-z]*|oligofruktoz[a-z]*|oligofructose|fruktooligosacharyd[a-z]*|fructooligosaccharides|galaktooligosacharyd[a-z]*|galactooligosaccharides|fos|gos|cykori[a-z]*|chicory"))
            high.add("Inulina, FOS, GOS lub cykoria — fermentujące oligosacharydy.");
        if (has(s,"sorbitol[a-z]*|mannitol[a-z]*|ksylitol[a-z]*|xylitol|maltitol[a-z]*|laktitol[a-z]*|lactitol|izomalt[a-z]*|isomalt|e ?(?:420|421|953|965|966|967)(?:i|ii)?"))
            high.add("Poliole — słodziki mogą nasilać objawy.");
        if (has(s,"miod[a-z]*|honey|fruktoz[a-z]*|fructose|syrop glukozowo fruktozowy|syrop fruktozowo glukozowy|high fructose corn syrup|agaw[a-z]*|agave"))
            high.add("Miód lub syrop potencjalnie bogaty we fruktozę.");
        if (has(s,"jablk[a-z]*|apple[s]?|gruszk[a-z]*|pear[s]?|mango|arbuz[a-z]*|watermelon|sliwk[a-z]*|plum[s]?|morel[a-z]*|apricot[s]?|brzoskwin[a-z]*|peach(?:es)?|nektaryn[a-z]*|nectarine[s]?|jezyn[a-z]*|blackberr(?:y|ies)|wisni[a-z]*|czeresni[a-z]*|cherr(?:y|ies)"))
            high.add("Owoc lub koncentrat o potencjalnie wysokiej zawartości FODMAP.");
        if (has(s,"nerkow[a-z]*|cashew[s]?|pistacj[a-z]*|pistachio[s]?"))
            high.add("Nerkowce lub pistacje — fruktany i GOS.");
        if (has(s,"pszen[a-z]*|wheat|zyt[a-z]*|rye|jeczm[a-z]*|barley|spelt|orkisz[a-z]*"))
            caution.add("Zboża zawierające fruktany — znaczenie ma porcja i przetworzenie.");
        if (has(s,"mlek[a-z]*|milk|laktoz[a-z]*|lactose|serwatk[a-z]*|whey|smiet[a-z]*|cream|jogurt[a-z]*|yogurt|yoghurt|mleczn[a-z]*|milk powder|kefir|maslank[a-z]*|buttermilk|twarog[a-z]*|curd|ricotta"))
            caution.add("Składniki mleczne — sprawdź zawartość laktozy (w tym deklarację bez laktozy).");
        if (has(s,"soj[a-z]*|soy[a-z]*|fasol[a-z]*|bean[s]?|ciecierzyc[a-z]*|chickpea[s]?|soczewic[a-z]*|lentil[s]?|groch[a-z]*|pea[s]?|lupin[a-z]*|lubin[a-z]*"))
            caution.add("Rośliny strączkowe — GOS; forma i porcja mogą zmieniać ocenę.");
        if (has(s,"aromat[a-z]*|flavou?r[a-z]*|przypraw[a-z]*|spice[s]?|warzyw[a-z]* w proszku|vegetable powder|ekstrakt[a-z]*|extract[s]?|erytrytol[a-z]*|erythritol"))
            caution.add("Niejednoznaczne dodatki — zweryfikuj pełny skład i porcję.");
        if(has(s,"kalafior[a-z]*|cauliflower|pieczar[a-z]*|button mushroom[s]?|karczoch[a-z]*|artichoke[s]?"))
            high.add("Warzywa lub grzyby potencjalnie bogate w FODMAP.");
        if(has(s,"awokado|avocado[s]?|suszon[a-z]* owoce|dried fruit[s]?|daktyl[a-z]*|date[s]?|rodzyn[a-z]*|raisin[s]?|pistachio[s]?|almond[s]?|migdal[a-z]*"))
            caution.add("Owoce suszone, awokado lub orzechy — ilość i forma mają znaczenie.");
        if (!high.isEmpty()) { high.addAll(caution); return new Result(Level.HIGH,high); }
        if (!caution.isEmpty()) return new Result(Level.CAUTION,caution);
        // Only a narrow whitelist of exact, single ingredient declarations.
        String exact=normalize(ingredients);
        if (exact.matches("(?:100 ?)?(?:ryz|rice|sol|salt|woda|water|cukier|sugar|jaja|eggs)(?: 100)?"))
            return new Result(Level.LOW,java.util.Collections.singletonList("Prosty, deklarowany skład o niskim ryzyku FODMAP. Sprawdź zgodność z etykietą."));
        return new Result(Level.UNKNOWN,java.util.Collections.singletonList("Nie wykryto znanych składników ryzyka, ale to nie potwierdza niskiej zawartości FODMAP."));
    }
}
