package ir.vidzy.data.source.cache

import ir.vidzy.data.util.Cacher
import javax.inject.Inject

class CachedSerialDataSource @Inject constructor(private val cacher: Cacher){
}