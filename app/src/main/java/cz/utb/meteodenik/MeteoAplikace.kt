package cz.utb.meteodenik

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/** Kořen grafu závislostí Hiltu. Stačí anotace; třída je zapsaná v AndroidManifest.xml. */
@HiltAndroidApp
class MeteoAplikace : Application()
