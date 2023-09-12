package ir.kidzyland.data.util

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ImageGalleryConvertor {
    @TypeConverter
    fun fromImageList(skills: List<String>?): String? {
        if (skills == null) {
            return null
        }
        val gson = Gson()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.toJson(skills, type)
    }

    @TypeConverter
    fun toImageList(skillsString: String?): List<String>? {
        if (skillsString == null) {
            return null
        }
        val gson = Gson()
        val type = object : TypeToken<List<String>>() {}.type
        return gson.fromJson(skillsString, type)
    }
}