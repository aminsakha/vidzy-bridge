package ir.kidzyland.data.models.response

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import ir.kidzyland.data.models.response.adapter.Response
import ir.kidzyland.data.models.response.story.CategoryStoryDto
import ir.kidzyland.data.models.response.story.toDomain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryStoriesResponseDtoTest {
    private val gson = Gson()

    @Test
    fun categoryResponseMapsSingleResultObjectAndIgnoresOtherFields() {
        val response =
            gson.fromJson(
                CATEGORY_RESPONSE,
                CategoryByIdResponseDto::class.java,
            )

        assertFalse(response.hasError)
        assertEquals("کلاغ عاقل", response.toDomain()?.name)
        assertEquals(emptyList<CategoryByIdResponseDto.ChildDto>(), response.singleResult?.children)
    }

    @Test
    fun productsResponseMapsResultArrayWithMinimalStoryFields() {
        val responseType = object : TypeToken<Response<CategoryStoryDto>>() {}.type
        val response = gson.fromJson<Response<CategoryStoryDto>>(PRODUCTS_RESPONSE, responseType)
        val story = response.result?.single()?.toDomain(IMAGE_BASE_URL)

        assertEquals(47588377L, story?.entityId)
        assertEquals("کلاغ و رنگین‌کمان", story?.name)
        assertEquals("${IMAGE_BASE_URL}B3KUZOUFAG2K3TYR", story?.previewImageUrl)
        assertEquals(3.8333333f, story?.rate)
        assertNull(response.singleResult)
    }

    private companion object {
        const val IMAGE_BASE_URL = "https://images.example/"

        val CATEGORY_RESPONSE =
            """
            {
              "hasError": false,
              "message": "",
              "count": 1,
              "result": null,
              "singleResult": {
                "id": 107355,
                "name": "کلاغ عاقل",
                "children": []
              }
            }
            """.trimIndent()

        val PRODUCTS_RESPONSE =
            """
            {
              "hasError": false,
              "count": 1,
              "result": [
                {
                  "id": 112073017,
                  "entityId": 47588377,
                  "name": "fallback",
                  "rate": {
                    "rate": 3.8333333333333335,
                    "rateCount": 6
                  },
                  "customFields": {
                    "previewImage": {
                      "fieldName": "تصویر شاخص",
                      "fieldValue": "B3KUZOUFAG2K3TYR"
                    },
                    "persianName": {
                      "fieldName": "نام فارسی",
                      "fieldValue": "کلاغ و رنگین‌کمان"
                    },
                    "unneededField": {
                      "fieldValue": "ignored"
                    }
                  },
                  "unneededTopLevelField": true
                }
              ],
              "singleResult": null
            }
            """.trimIndent()
    }
}
