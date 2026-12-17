# Dekompilační protokol (Cvičení 4.1)

## Tabulka dekompilovaných konstrukcí

| Konstrukce v Kotlinu | Co jsem napsal | Přesný podpis generovaného člena (dekompilovaná Java) | Odhad ručních řádků v Javě |
| :--- | :--- | :--- | :--- |
| **1. `data class Zapis`** | `data class Zapis(val mesto: String, val teplota: Double, val poznamka: String = "")` | `public final String getMesto()`, `public final double getTeplota()`, `public final String getPoznamka()`, `public final Zapis copy(String mesto, double teplota, String poznamka)`, `public boolean equals(Object other)`, `public int hashCode()`, `public String toString()` | ~60–80 řádků (gettery, equals, hashCode, toString, copy, konstruktory) |
| **2. `object Prevody`** | `object Prevody { const val ABSOLUTNI_NULA = -273.15; fun naFahrenheita(...) }` | `public final class Prevody { public static final Prevody INSTANCE; public static final double ABSOLUTNI_NULA = -273.15; public final double naFahrenheita(double celsia) { ... } }` | ~25–35 řádků (singleton instanciování přes `INSTANCE`, statická konstanta) |
| **3. Extension funkce** | `fun Double.zaokrouhlenoNaDesetiny(): Double` | `public final class PitvaKt { public static final double zaokrouhlenoNaDesetiny(double $this$zaokrouhlenoNaDesetiny) { ... } }` | ~15–20 řádků (statická pomocná třída s receiverem jako prvním parametrem) |
| **4. Vyšší řádková funkce** | `fun prumer(zapisy: List<Zapis>, vyber: (Zapis) -> Double): Double` | `public static final double prumer(@NotNull List zapisy, @NotNull Function1 vyber)` | ~20–30 řádků (rozhraní `Function1` s metodou `invoke`) |
| **5. Suspend funkce** | `suspend fun nactiPoZdrzeni(zapisy: List<Zapis>): List<Zapis>` | `public static final Object nactiPoZdrzeni(@NotNull List zapisy, @NotNull Continuation $completion)` (stavový automat s `label` a `switch`) | ~40–60 řádků (callback / pokračování a správa stavů asynchronní běhové prostředí) |

---

## Odpovědi na otázky

1. **Kolik metod má dekompilovaná třída `Zapis` a které z nich nemají ve zdrojovém kódu Kotlinu ani náznak?**
   Dekompilovaná třída `Zapis` má celkem 7 metod (včetně `getMesto`, `getTeplota`, `getPoznamka`, `copy`, `equals`, `hashCode` a `toString`). Ve zdrojovém kódu Kotlinu přitom není ani náznak po implementaci `equals`, `hashCode`, `toString`, `copy` ani getterech pro vlastnosti — všechny tyto metody vygeneroval kompilační proces automaticky díky klíčovému slovu `data class`.

2. **Proč má `Zapis` v dekompilované podobě konstruktor navíc — ten s parametry `int` a `DefaultConstructorMarker`? S čím to souvisí v kotlinovém zdrojáku?**
   Konstruktor navíc (synthetic constructor s bitovým maskováním a `DefaultConstructorMarker`) souvisí s výchozí hodnotou parametrů v Kotlinu (`poznamka: String = ""`). Jelikož Java nezná koncept výchozích hodnot v metodách ani konstruktorech, Kotlin kompilátor vygeneruje přetížený konstruktor s bitovou maskou, která určuje, které volitelné parametry byly při volání vynechány a je třeba jim doplnit výchozí hodnotu.

3. **Jaký je první parametr metody `zaokrouhlenoNaDesetiny` a co z toho plyne pro to, jestli je funkce polymorfní?**
   Prvním parametrem dekompilované statické metody v Javě je samotná hodnota typu `Double` (původní `this`), nad kterou byla funkce volána. Z toho plyne, že extension funkce **není** polymorfní (virtuální) v objektovém smyslu — jelikož jde v bajtkódu o statickou metodu v pomocné třídě, o volání rozhoduje statický typ proměnné v místě překladu, nikoliv skutečný běhový typ objektu.

4. **Jaký typ má druhý parametr funkce `prumer` a co to prozrazuje o tom, jak JVM reprezentuje funkci jako hodnotu?**
   Druhý parametr má typ `Function1` (rozhraní ze standardní knihovny Kotlinu s jedinou abstraktní metodou `invoke`). To prozrazuje, že JVM nativně nezná typ „funkce jako Primitivní Hodnota“, a proto Kotlin lambdy a funkce vyššího řádu v bajtkódu reprezentuje jako instance anonymních tříd implementujících příslušná funkční rozhraní (`Function1`, `Function2` atd.).

5. **Co se stalo s návratovým typem funkce `nactiPoZdrzeni` a proč se v ní objevil `switch`?**
   Návratový typ se v bajtkódu zmstil na `Object` (resp. `Continuation`), protože suspend funkce se interně překládají na stavový automat (State Machine). Příkaz `switch` (nebo `tableswitch`) a pole `label` slouží k obnovení provádění po tom, co se korutina vrátí z pozastaveného stavu (např. po dokončení `delay`), přičemž `switch` skáče na odpovídající „blok kódu“ (state) před a po přerušení.
