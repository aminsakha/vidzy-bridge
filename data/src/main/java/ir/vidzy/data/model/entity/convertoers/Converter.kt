package ir.vidzy.data.model.entity.convertoers

import androidx.room.TypeConverter
import ir.vidzy.domain.model.DownloadState

class Converter {

    @TypeConverter
    fun fromDownloadState(downloadState: DownloadState): Int {
        return downloadState.value
    }

    @TypeConverter
    fun toDownloadState(value: Int): DownloadState {
        return enumValues<DownloadState>()[value]
    }

}