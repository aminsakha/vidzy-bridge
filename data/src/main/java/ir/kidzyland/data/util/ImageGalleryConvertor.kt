package ir.kidzyland.data.util

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class ImageGalleryConvertor {
    @TypeConverter
    fun fromImageList(skills: List<String>?): String? {
        return skills?.let {
            val gson = Gson()
            val type = object : TypeToken<List<String>>() {}.type
            gson.toJson(it, type)
        }
    }

    @TypeConverter
    fun toImageList(skillsString: String?): List<String>? {
        return skillsString?.let {
            val gson = Gson()
            val type = object : TypeToken<List<String>>() {}.type
            gson.fromJson(it, type)
        }
    }

    @TypeConverter
    fun fromImageTimeList(times: List<Int>?): String? {
        return times?.let {
            val gson = Gson()
            val type = object : TypeToken<List<Int>>() {}.type
            gson.toJson(it, type)
        }
    }

    @TypeConverter
    fun toImageTimeList(timesString: String?): List<Int>? {
        return timesString?.let {
            val gson = Gson()
            val type = object : TypeToken<List<Int>>() {}.type
            gson.fromJson(it, type)
        }
    }
}
