package pl.hub5on.fodmap;
import org.junit.Test;
import static org.junit.Assert.*;
public class FodmapRulesTest {
    @Test public void highRisk(){assertEquals(FodmapRules.Level.HIGH,FodmapRules.assess("mąka ryżowa, czosnek, inulina","").level);}
    @Test public void polyols(){assertEquals(FodmapRules.Level.HIGH,FodmapRules.assess("substancja słodząca E 420","").level);}
    @Test public void wheat(){assertEquals(FodmapRules.Level.CAUTION,FodmapRules.assess("mąka pszenna, woda","").level);}
    @Test public void noIngredients(){assertEquals(FodmapRules.Level.UNKNOWN,FodmapRules.assess("","en:onion").level);}
    @Test public void unknownDoesNotMeanSafe(){assertEquals(FodmapRules.Level.UNKNOWN,FodmapRules.assess("mąka kukurydziana, olej","").level);}
    @Test public void plainRice(){assertEquals(FodmapRules.Level.LOW,FodmapRules.assess("ryż 100%","en:rice").level);}
    @Test public void lactoseFreeStillCheck(){assertEquals(FodmapRules.Level.CAUTION,FodmapRules.assess("mleko bez laktozy","en:milk").level);}
    @Test public void tags(){assertEquals(FodmapRules.Level.HIGH,FodmapRules.assess("Zutaten: Gemüse","en:onion").level);}
    @Test public void exactBarcode(){assertTrue(FoodFacts.sameGtin("0123456789012","123456789012"));assertFalse(FoodFacts.sameGtin("5901234567890","5901234567891"));assertFalse(FoodFacts.sameGtin("",""));}
    @Test public void moreIngredients(){assertEquals(FodmapRules.Level.HIGH,FodmapRules.assess("kalafior, marchew","").level);assertEquals(FodmapRules.Level.CAUTION,FodmapRules.assess("migdały","").level);}
    @Test public void namedPolyols(){FodmapRules.Result r=FodmapRules.assess("woda, E420, E 967, E965(ii)","");assertEquals(FodmapRules.Level.HIGH,r.level);assertTrue(r.reasons.toString().contains("Sorbitol"));assertTrue(r.reasons.toString().contains("Ksylitol"));assertTrue(r.reasons.toString().contains("Maltitol"));}
    @Test public void erythritol(){assertEquals(FodmapRules.Level.CAUTION,FodmapRules.assess("E968","").level);}
    @Test public void glycerolAndSucralose(){assertEquals(FodmapRules.Level.UNKNOWN,FodmapRules.assess("glicerol E422, sukraloza E955","").level);}
    @Test public void weightNotAdditive(){assertEquals(FodmapRules.Level.UNKNOWN,FodmapRules.assess("mąka ryżowa 420 g","").level);}
    @Test public void notLactoseFreeHigh(){assertEquals(FodmapRules.Level.CAUTION,FodmapRules.assess("mleko bez laktozy","en:milk").level);}
    @Test public void bareAdditiveContext(){assertEquals(FodmapRules.Level.HIGH,FodmapRules.assess("substancja słodząca 965","").level);}
    @Test public void catalogContainsAllGroups(){assertTrue(IngredientCatalog.ALL.size()>=60);}
}
