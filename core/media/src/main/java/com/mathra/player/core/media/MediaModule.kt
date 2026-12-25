package com.mathra.player.core.media

import com.mathra.player.core.common.di.DispatchersModule
import com.mathra.player.core.database.DatabaseModule
import org.koin.core.annotation.ComponentScan
import org.koin.core.annotation.Module

@Module(includes = [DatabaseModule::class, DispatchersModule::class])
@ComponentScan
class MediaModule
