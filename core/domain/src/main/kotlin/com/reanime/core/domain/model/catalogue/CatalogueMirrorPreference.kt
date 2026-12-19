package com.reanime.core.domain.model.catalogue

import kotlinx.coroutines.flow.Flow

interface CatalogueMirrorPreference {
    /** The active mirror, or null while the stored preference is unreadable. */
    val mirror: Flow<CatalogueMirror?>
}
