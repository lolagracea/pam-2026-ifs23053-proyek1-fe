package org.delcom.pam_2026_ifs23053_proyek1_fe.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service.IJobAppContainer
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service.IJobRepository
import org.delcom.pam_2026_ifs23053_proyek1_fe.network.jobs.service.JobAppContainer
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideJobAppContainer(): IJobAppContainer = JobAppContainer()

    @Provides
    @Singleton
    fun provideJobRepository(container: IJobAppContainer): IJobRepository = container.repository
}