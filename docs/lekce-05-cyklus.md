# Protokol životního cyklu — Lekce 05

| Scénář | Předpoklad | Skutečnost (Logcat) |
|---|---|---|
| **1. Studený start (Cold start)** | onCreate, onStart, onResume | onCreate (savedInstanceState = null), onStart, onResume |
| **2. Rotace obrazovky (Rotate)** | onPause, onStop, onDestroy, onCreate, onStart, onResume | onPause, onStop, onDestroy (isFinishing = false), onCreate (savedInstanceState = Bundle), onStart, onResume |
| **3. Domovské tlačítko (Home)** | onPause, onStop | onPause, onStop |
| **4. Návrat z domova (Resume)** | onRestart, onStart, onResume | onRestart, onStart, onResume |
| **5. Tlačítko Zpět (Back)** | onPause, onStop, onDestroy | onPause, onStop, onDestroy (isFinishing = true) |
