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
}
