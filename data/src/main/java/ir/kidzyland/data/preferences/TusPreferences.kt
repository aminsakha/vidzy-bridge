package ir.kidzyland.data.preferences

import android.content.SharedPreferences

class TusPreferences(val sharedPreferences: SharedPreferences) :
    SharedPreferences by sharedPreferences
