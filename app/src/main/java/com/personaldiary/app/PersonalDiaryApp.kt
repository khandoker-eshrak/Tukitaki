package com.personaldiary.app

import android.app.Application
import com.personaldiary.app.data.AppDatabase
import com.personaldiary.app.data.DiaryRepository

class PersonalDiaryApp : Application() {
    val database by lazy { AppDatabase.getInstance(this) }
    val repository by lazy { DiaryRepository(database) }
}
