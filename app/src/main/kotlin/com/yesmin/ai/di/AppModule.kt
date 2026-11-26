package com.yesmin.ai.di

import android.content.Context
import androidx.room.Room
import com.yesmin.ai.data.local.YesminDatabase
import com.yesmin.ai.data.secure.SecureStore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton
    fun database(@ApplicationContext c: Context): YesminDatabase =
        Room.databaseBuilder(c, YesminDatabase::class.java, "yesmin.db").build()

    @Provides fun conversationDao(db: YesminDatabase) = db.conversationDao()
    @Provides fun messageDao(db: YesminDatabase) = db.messageDao()
    @Provides fun memoryDao(db: YesminDatabase) = db.memoryDao()

    @Provides @Singleton
    fun secureStore(@ApplicationContext c: Context) = SecureStore(c)
}
