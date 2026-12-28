package com.avat.eko.ui.history

import com.avat.eko.data.local.LocationSampleEntity
import com.avat.eko.data.repository.EkoRepository
import kotlinx.coroutines.flow.Flow

class HistoryViewModel(repository: EkoRepository) {
    val locations: Flow<List<LocationSampleEntity>> =
        repository.observeAll()
}