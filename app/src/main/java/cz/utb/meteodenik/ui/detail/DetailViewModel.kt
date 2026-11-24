package cz.utb.meteodenik.ui.detail

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.navigation.toRoute
import cz.utb.meteodenik.data.MestaZdroj
import cz.utb.meteodenik.model.Mesto
import cz.utb.meteodenik.navigace.Detail
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class DetailUiState(
    val mesto: Mesto? = null            // null = město s daným id neexistuje
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Argument destinace je součástí SavedStateHandle, takže přežije i smrt procesu.
    private val argumenty: Detail = savedStateHandle.toRoute()

    private val _uiState = MutableStateFlow(
        DetailUiState(mesto = MestaZdroj.podleId(argumenty.mestoId))
    )
    val uiState: StateFlow<DetailUiState> = _uiState.asStateFlow()
}
