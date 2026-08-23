package dev.samandar.network.educationnetwork

import dev.samandar.network.educationnetwork.dto.JsonBinResponseDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface EducationApiService{

    /**
     * @Path("binId") — URL ichidagi {binId} o'rniga qo'yiladi.
     * Bin ID'ni hardcode qilmaymiz, chunki test/prod muhitlarida
     * boshqa-boshqa bin ishlatish kerak bo'lishi mumkin.
     *
     * Response<T> qaytaramiz (T emas) — sababi oldingi darsda aytilgan:
     * xato holatlarini (404, 500) exception'siz, aniq boshqarish uchun.
     */


    @GET("v3/b/{binId}")
    suspend fun getArticles(
        @Path("binId") binId: String,
    ): Response<JsonBinResponseDto>
}