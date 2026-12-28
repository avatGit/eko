package com.avat.eko.ui.home

import com.avat.eko.data.local.LocationSampleEntity
import com.avat.eko.data.repository.EkoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class HomeViewModel(repository: EkoRepository) {
    val latestLocation: Flow<LocationSampleEntity?> =
        repository.observeAll().map { locations ->
            locations.firstOrNull()
        }
}