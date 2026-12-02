package pl.hub5on.fodmap;
import java.util.*;
import java.util.regex.Pattern;

/** Curated label-screening knowledge, shared by offline catalog and scanner. */
public final class IngredientCatalog {
    private IngredientCatalog(){}
    public static final class Entry {
        public final String name, group, aliases, description;
        public final FodmapRules.Level level;
        private final Pattern pattern;
        Entry(String name,String group,FodmapRules.Level level,String aliases,String regex,String description){
            this.name=name;this.group=group;this.level=level;this.aliases=aliases;this.description=description;
            this.pattern=Pattern.compile("(?:^| )(?:"+regex+")(?: |$)");
        }
        public boolean matches(String normalized){
            return pattern.matcher(normalized).find();
        }
    }
    public static final List<Entry> ALL=Collections.unmodifiableList(Arrays.asList(
        new Entry("Sorbitol","Poliole",FodmapRules.Level.HIGH,"E420, sorbitol, syrop sorbitolowy, glucitol","sorbitol[a-z]*|glucitol|glucytol|e ?420(?:i|ii)?|420(?:i|ii)?","Słabo wchłaniany poliol; może wywoływać gazy i luźne stolce."),
        new Entry("Mannitol","Poliole",FodmapRules.Level.HIGH,"E421, mannitol","mannitol[a-z]*|manitol[a-z]*|e ?421|421","Poliol spotykany m.in. w grzybach, kalafiorze i słodyczach."),
        new Entry("Izomalt","Poliole",FodmapRules.Level.HIGH,"E953, isomalt, izomalt","izomalt[a-z]*|isomalt[a-z]*|e ?953|953","Słodzik w cukierkach i produktach bez cukru."),
        new Entry("Maltitol","Poliole",FodmapRules.Level.HIGH,"E965, maltitol, syrop maltitolowy","maltitol[a-z]*|e ?965(?:i|ii)?|965(?:i|ii)?","Poliol w batonach, czekoladach i słodyczach bez cukru."),
        new Entry("Laktitol","Poliole",FodmapRules.Level.HIGH,"E966, lactitol, laktitol","laktitol[a-z]*|lactitol[a-z]*|e ?966|966","Fermentujący alkohol cukrowy."),
        new Entry("Ksylitol","Poliole",FodmapRules.Level.HIGH,"E967, xylitol, cukier brzozowy","ksylitol[a-z]*|xylitol[a-z]*|cukier brzozowy|e ?967|967","Słodzik spotykany w gumach, słodyczach i produktach bez cukru."),
        new Entry("Erytrytol","Poliole",FodmapRules.Level.CAUTION,"E968, erythritol, erytrol","erytrytol[a-z]*|erythritol[a-z]*|erytrol[a-z]*|e ?968|968","Wchłania się inaczej niż sorbitol; większe ilości lub połączenie z fruktozą mogą nasilać objawy."),
        new Entry("Glicerol","Poliole",FodmapRules.Level.LOW,"E422, glycerol, gliceryna, glycerin","glicerol[a-z]*|glycerol[a-z]*|gliceryn[a-z]*|glycerin[a-z]*|e ?422|422","Nie jest typowym składnikiem wymagającym ograniczenia w diecie low FODMAP."),
        new Entry("Poliole (bez szczegółów)","Poliole",FodmapRules.Level.CAUTION,"polyols, sugar alcohols, alkohole cukrowe","poliol[a-z]*|polyol[a-z]*|sugar alcohols?|alkohol[a-z]* cukrow[a-z]*","Sprawdź, który konkretny poliol występuje w składzie."),
        new Entry("Inulina","Fruktany",FodmapRules.Level.HIGH,"inulin, inulina, błonnik inulinowy","inulin[a-z]*","Fermentujący błonnik dodawany m.in. do jogurtów i batonów."),
        new Entry("Oligofruktoza","Fruktany",FodmapRules.Level.HIGH,"oligofructose, oligofruktoza","oligofruktoz[a-z]*|oligofructose","Prebiotyczne fruktany."),
        new Entry("FOS","Fruktany",FodmapRules.Level.HIGH,"fruktooligosacharydy, fructooligosaccharides, fructo-oligosaccharides","fos|frukto ?oligosacharyd[a-z]*|fructo ?oligosaccharide[s]?","Krótkołańcuchowe fruktany."),
        new Entry("Cykoria","Fruktany",FodmapRules.Level.HIGH,"chicory, korzeń cykorii, chicory root fibre","cykori[a-z]*|chicory","Korzeń cykorii często jest źródłem inuliny."),
        new Entry("Topinambur","Fruktany",FodmapRules.Level.HIGH,"Jerusalem artichoke, sunchoke","topinambur[a-z]*|jerusalem artichoke|sunchoke[s]?","Bogate źródło inuliny."),
        new Entry("Cebula","Fruktany",FodmapRules.Level.HIGH,"onion, cebula suszona, onion powder","cebul[a-z]*|onion[s]?|oignon[s]?|zwiebel[n]?","Fruktany; również w proszku. Czysty olej aromatyzowany oceniaj oddzielnie."),
        new Entry("Czosnek","Fruktany",FodmapRules.Level.HIGH,"garlic, garlic powder, czosnek granulowany","czos[nk][a-z]*|garlic|ail|knoblauch","Fruktany; również w proszku. Czysty olej aromatyzowany oceniaj oddzielnie."),
        new Entry("Por (biała część)","Fruktany",FodmapRules.Level.CAUTION,"leek, por","por|pora|pory|leek[s]?","Biała część jest bogatsza w fruktany; zielone liście i porcje oceniaj osobno."),
        new Entry("Pszenica","Fruktany",FodmapRules.Level.CAUTION,"wheat, mąka pszenna, wheat flour","pszen[a-z]*|wheat","Fruktany zależą od porcji i przetworzenia; gluten nie jest FODMAP."),
        new Entry("Żyto","Fruktany",FodmapRules.Level.CAUTION,"rye, mąka żytnia","zyt[a-z]*|rye","Zawartość zależy od porcji i fermentacji."),
        new Entry("Jęczmień","Fruktany",FodmapRules.Level.CAUTION,"barley, słód jęczmienny","jeczm[a-z]*|barley","Porcja i forma przetworzenia mają znaczenie."),
        new Entry("Orkisz","Fruktany",FodmapRules.Level.CAUTION,"spelt, mąka orkiszowa","orkisz[a-z]*|spelt","Długi zakwas może obniżyć fruktany; nie każdy produkt orkiszowy jest low FODMAP."),
        new Entry("Karczoch","Fruktany",FodmapRules.Level.HIGH,"artichoke","karczoch[a-z]*|artichoke[s]?","Ryzyko fruktanów; forma i porcja mają znaczenie."),
        new Entry("GOS","GOS",FodmapRules.Level.HIGH,"galaktooligosacharydy, galactooligosaccharides, galacto-oligosaccharides","gos|galakto ?oligosacharyd[a-z]*|galacto ?oligosaccharide[s]?","Fermentujące oligosacharydy; mogą być dodatkiem prebiotycznym."),
        new Entry("Soja","GOS",FodmapRules.Level.CAUTION,"soy, soya, soybean, mąka sojowa","soj[a-z]*|soy[a-z]*","Całe ziarna i mąka różnią się od izolatu białka czy twardego tofu."),
        new Entry("Fasola","GOS",FodmapRules.Level.CAUTION,"bean, beans, fasola","fasol[a-z]*|bean[s]?","Porcja i odsączenie konserwy wpływają na zawartość GOS."),
        new Entry("Ciecierzyca","GOS",FodmapRules.Level.CAUTION,"chickpea, garbanzo","ciecierzyc[a-z]*|chickpea[s]?|garbanzo[s]?","GOS; forma i porcja mają znaczenie."),
        new Entry("Soczewica","GOS",FodmapRules.Level.CAUTION,"lentil, lentils","soczewic[a-z]*|lentil[s]?","GOS; odsączone konserwy mogą zawierać mniej."),
        new Entry("Groch","GOS",FodmapRules.Level.CAUTION,"pea, peas, pea flour","groch[a-z]*|pea[s]?","Forma ma znaczenie; izolat białka nie jest równoważny całym ziarnom."),
        new Entry("Łubin","GOS",FodmapRules.Level.CAUTION,"lupin, lupine","lubin[a-z]*|lupin[a-z]*","Zależnie od formy i porcji może dostarczać GOS."),
        new Entry("Nerkowce","GOS / fruktany",FodmapRules.Level.HIGH,"cashew, cashews","nerkow[a-z]*|cashew[s]?","Źródło GOS i fruktanów."),
        new Entry("Pistacje","GOS / fruktany",FodmapRules.Level.HIGH,"pistachio, pistachios","pistacj[a-z]*|pistachio[s]?","Źródło GOS i fruktanów."),
        new Entry("Migdały","GOS",FodmapRules.Level.CAUTION,"almond, almonds","migdal[a-z]*|almond[s]?","Porcja i forma mają znaczenie."),
        new Entry("Laktoza","Laktoza",FodmapRules.Level.HIGH,"lactose, cukier mleczny, milk sugar","laktoz[a-z]*|lactose|cukier mleczny|milk sugar","Cukier mleczny; deklarację bez laktozy trzeba interpretować odrębnie."),
        new Entry("Mleko i mleko w proszku","Laktoza",FodmapRules.Level.CAUTION,"milk, milk powder, milk solids, mleko, składniki mleczne","mlek[a-z]*|milk|mleczn[a-z]*","Zawartość laktozy zależy od produktu; mleko bez laktozy różni się od zwykłego."),
        new Entry("Serwatka","Laktoza",FodmapRules.Level.CAUTION,"whey, whey powder","serwatk[a-z]*|whey","Koncentrat i izolat białka mogą mieć różną zawartość laktozy."),
        new Entry("Śmietana","Laktoza",FodmapRules.Level.CAUTION,"cream, śmietanka","smiet[a-z]*|cream","Zawartość laktozy zależy od porcji i produktu."),
        new Entry("Jogurt i kefir","Laktoza",FodmapRules.Level.CAUTION,"yogurt, yoghurt, kefir","jogurt[a-z]*|yogurt|yoghurt|kefir","Fermentacja nie gwarantuje braku laktozy."),
        new Entry("Maślanka","Laktoza",FodmapRules.Level.CAUTION,"buttermilk","maslank[a-z]*|buttermilk","Może zawierać laktozę."),
        new Entry("Twaróg i ricotta","Laktoza",FodmapRules.Level.CAUTION,"curd, ricotta, twaróg","twarog[a-z]*|curd|ricotta","Zawartość laktozy zależy od produktu."),
        new Entry("Fruktoza","Fruktoza",FodmapRules.Level.HIGH,"fructose, cukier owocowy","fruktoza|fruktoze|fruktozy|fructose|cukier owocowy","Ryzyko rośnie, gdy fruktozy jest więcej niż glukozy."),
        new Entry("Miód","Fruktoza",FodmapRules.Level.HIGH,"honey","miod[a-z]*|honey","Może dostarczać nadmiaru fruktozy."),
        new Entry("Syrop z agawy","Fruktoza",FodmapRules.Level.HIGH,"agave, agave syrup","agaw[a-z]*|agave","Może zawierać dużo fruktozy."),
        new Entry("Syrop glukozowo-fruktozowy","Fruktoza",FodmapRules.Level.CAUTION,"glucose-fructose syrup, fructose-glucose syrup, HFCS, high fructose corn syrup","(?:syrop )?(?:glukozowo fruktozowy|fruktozowo glukozowy)|glucose fructose syrup|fructose glucose syrup|high fructose corn syrup|hfcs","Proporcja cukrów i ilość decydują o ryzyku; nie każdy syrop ma ten sam skład."),
        new Entry("Koncentraty soków owocowych","Fruktoza / poliole",FodmapRules.Level.CAUTION,"fruit juice concentrate, koncentrat soku","fruit juice concentrate[s]?|koncentrat[a-z]* sok[a-z]*|zageszczon[a-z]* sok[a-z]*","Odmiana owocu i ilość koncentratu mają znaczenie."),
        new Entry("Jabłko i gruszka","Fruktoza / poliole",FodmapRules.Level.HIGH,"apple, pear, sok jabłkowy, sok gruszkowy","jablk[a-z]*|gruszk[a-z]*|apple[s]?|pear[s]?","Fruktoza i sorbitol; również w sokach."),
        new Entry("Mango i arbuz","Fruktoza / poliole",FodmapRules.Level.HIGH,"mango, watermelon","mango|arbuz[a-z]*|watermelon","Ryzyko zależy od porcji."),
        new Entry("Śliwki, morele i brzoskwinie","Poliole",FodmapRules.Level.HIGH,"plum, apricot, peach, nectarine, nektarynka","sliwk[a-z]*|plum[s]?|morel[a-z]*|apricot[s]?|brzoskwin[a-z]*|peach(?:es)?|nektaryn[a-z]*|nectarine[s]?","Źródła polioli."),
        new Entry("Wiśnie, czereśnie i jeżyny","Poliole",FodmapRules.Level.HIGH,"cherry, blackberry","wisni[a-z]*|czeresni[a-z]*|cherr(?:y|ies)|jezyn[a-z]*|blackberr(?:y|ies)","Mogą dostarczać polioli; porcja ma znaczenie."),
        new Entry("Kalafior i pieczarki","Poliole",FodmapRules.Level.HIGH,"cauliflower, button mushroom","kalafior[a-z]*|cauliflower|pieczar[a-z]*|button mushroom[s]?","Źródła mannitolu."),
        new Entry("Awokado","Poliole",FodmapRules.Level.CAUTION,"avocado","awokado|avocado[s]?","Porcja ma znaczenie."),
        new Entry("Suszone owoce","Fruktoza / poliole",FodmapRules.Level.CAUTION,"dried fruit, daktyle, dates, raisins, rodzynki","suszon[a-z]* owoce|dried fruit[s]?|daktyl[a-z]*|date[s]?|rodzyn[a-z]*|raisin[s]?","Suszenie koncentruje cukry; rodzaj i porcja są istotne."),
        new Entry("Aromaty i przyprawy","Niejasny skład",FodmapRules.Level.CAUTION,"flavour, flavor, spices, extracts, ekstrakty","aromat[a-z]*|flavou?r[a-z]*|przypraw[a-z]*|spice[s]?|warzyw[a-z]* w proszku|vegetable powder|ekstrakt[a-z]*|extract[s]?","Nie oznaczają automatycznie FODMAP, ale mogą ukrywać składniki ryzyka."),
        new Entry("Sacharoza","Inne słodziki",FodmapRules.Level.LOW,"sucrose, table sugar, cukier stołowy","sacharoz[a-z]*|sucrose|table sugar|cukier stolowy","Zwykły cukier nie jest typowym FODMAP; ocena nie dotyczy ogólnej wartości odżywczej."),
        new Entry("Glukoza","Inne słodziki",FodmapRules.Level.LOW,"glucose, dextrose, dekstroza","glukoz[a-z]*|glucose|dextrose|dekstroz[a-z]*","Sama glukoza nie jest FODMAP."),
        new Entry("Aspartam","Inne słodziki",FodmapRules.Level.LOW,"E951, aspartame","aspartam[a-z]*|aspartame|e ?951|951","Nie jest poliolem ani typowym FODMAP; sprawdź pozostałe składniki."),
        new Entry("Sukraloza","Inne słodziki",FodmapRules.Level.LOW,"E955, sucralose","sukraloz[a-z]*|sucralose|e ?955|955","Nie jest poliolem; mieszaniny mogą zawierać inne słodziki."),
        new Entry("Acesulfam K","Inne słodziki",FodmapRules.Level.LOW,"E950, acesulfame potassium","acesulfam[a-z]*|acesulfame potassium|e ?950|950","Nie jest poliolem; ocena nie dotyczy innych mechanizmów objawów."),
        new Entry("Glikozydy stewiolowe","Inne słodziki",FodmapRules.Level.LOW,"E960, stevia, stewia, steviol glycosides","stewi[a-z]*|stevia|steviol glycosides|e ?960[a-z]*|960[a-z]*","Nie są poliolami; gotowy słodzik może być zmieszany z erytrytolem."),
        new Entry("Sacharyna","Inne słodziki",FodmapRules.Level.LOW,"E954, saccharin","sacharyn[a-z]*|saccharin|e ?954|954","Nie jest poliolem."),
        new Entry("Cyklaminiany","Inne słodziki",FodmapRules.Level.LOW,"E952, cyclamate","cyklamin[a-z]*|cyclamate[s]?|e ?952|952","Nie są poliolami."),
        new Entry("Laktaza","Inne składniki",FodmapRules.Level.LOW,"lactase, enzym laktaza","laktaz[a-z]*|lactase","Enzym rozkładający laktozę; nie należy mylić z laktitolem ani laktozą.")
    ));
}
