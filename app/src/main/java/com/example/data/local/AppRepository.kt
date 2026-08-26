package com.example.data.local

import com.example.data.model.AudioTake
import com.example.data.model.ContentPlanItem
import com.example.data.model.Project
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {
    val allProjects: Flow<List<Project>> = db.projectDao().getAllProjects()
    val allContentPlans: Flow<List<ContentPlanItem>> = db.contentPlanDao().getAllPlans()
    val allAudioTakes: Flow<List<AudioTake>> = db.audioTakeDao().getAllTakes()

    fun observeProject(id: Long): Flow<Project?> = db.projectDao().observeProjectById(id)
    suspend fun getProject(id: Long): Project? = db.projectDao().getProjectById(id)

    suspend fun saveProject(project: Project): Long {
        return if (project.id == 0L) {
            db.projectDao().insertProject(project.copy(createdAt = System.currentTimeMillis(), updatedAt = System.currentTimeMillis()))
        } else {
            db.projectDao().updateProject(project.copy(updatedAt = System.currentTimeMillis()))
            project.id
        }
    }

    suspend fun deleteProject(project: Project) = db.projectDao().deleteProject(project)
    suspend fun deleteProjectById(id: Long) = db.projectDao().deleteProjectById(id)

    suspend fun saveContentPlan(plan: ContentPlanItem): Long {
        return if (plan.id == 0L) {
            db.contentPlanDao().insertPlan(plan)
        } else {
            db.contentPlanDao().updatePlan(plan)
            plan.id
        }
    }

    suspend fun deleteContentPlan(plan: ContentPlanItem) = db.contentPlanDao().deletePlan(plan)

    fun getAudioTakesForProject(projectId: Long): Flow<List<AudioTake>> = db.audioTakeDao().getTakesForProject(projectId)
    suspend fun saveAudioTake(take: AudioTake): Long = db.audioTakeDao().insertTake(take)
    suspend fun deleteAudioTake(take: AudioTake) = db.audioTakeDao().deleteTake(take)
}
