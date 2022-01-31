package ir.kidzyland.data.source.cache

import ir.kidzyland.data.util.Cacher
import javax.inject.Inject

class CachedStoryDataSource @Inject constructor(
    private val cacher: Cacher
) {

}