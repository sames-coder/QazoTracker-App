package dev.samandar.education.data.repository

import dev.samandar.education.data.mapper.toDomain
import dev.samandar.education.domain.model.Article
import dev.samandar.education.domain.repository.EducationRepository
import dev.samandar.network.educationnetwork.EducationApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

class EducationRepositoryImpl @Inject constructor(
    private val apiService: EducationApiService
) : EducationRepository {

    override suspend fun getArticles(): Result<List<Article>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getArticles(BIN_ID)

                if (response.isSuccessful) {
                    val articles = response.body()
                        ?.record       // 1-chi record (JsonBinResponseDto)
                        ?.record       // 2-chi record (InnerRecordDto)
                        ?.articles     // List<ArticleDto>
                        ?.map { it.toDomain() } // Endi it to'g'ri taniydi
                        ?: emptyList()

                    Result.success(articles)
                } else {
                    // Server javob berdi, lekin xato kodi bilan (404, 401, 500...)
                    Result.failure(
                        Exception("Server xatosi: ${response.code()} - ${response.message()}")
                    )
                }
            } catch (e: IOException) {
                // Internet yo'q yoki tarmoq uzildi
                Result.failure(Exception("Internet aloqasi yo'q. Iltimos, tarmoqni tekshiring."))
            } catch (e: Exception) {
                // Kutilmagan boshqa xatolar (masalan, JSON parse xatosi)
                Result.failure(Exception("Kutilmagan xatolik: ${e.localizedMessage}"))
            }
        }
    }

    private companion object {
        const val BIN_ID = "6a8af6dada38895dfe06e605"
    }
}