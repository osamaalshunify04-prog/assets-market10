package com.assetsmarket.app.data

import com.assetsmarket.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

class ProductRepository {

    val seedProducts: List<Product> = listOf(
        Product(
            "seed-1", "حزمة واجهات متجر", "قوالب",
            "مجموعة واجهات متجر رقمية عصرية قابلة للتخصيص مع مكونات جاهزة للاستخدام التجاري.",
            24.0, 4.9, 1840, "🛍", 0xFF6B2028
        ),
        Product(
            "seed-2", "مجموعة أيقونات ذهبية", "تصميم",
            "أكثر من 120 أيقونة متجهة بتصميم فاخر ومتناسق مع هوية العلامات الحديثة.",
            12.0, 4.8, 3260, "✦", 0xFF45351C
        ),
        Product(
            "seed-3", "مؤثرات سينمائية", "صوت",
            "مؤثرات صوتية عالية الجودة للمونتاج والألعاب والإعلانات والتجارب الإبداعية.",
            18.0, 4.7, 940, "♫", 0xFF39243E
        ),
        Product(
            "seed-4", "قالب لوحة تحكم", "قوالب",
            "لوحة تحكم احترافية للبيانات والتحليلات بتخطيط متجاوب ورسوم واضحة.",
            32.0, 5.0, 2210, "▦", 0xFF1F3E3A
        ),
        Product(
            "seed-5", "حزمة صور طبيعة", "صور",
            "مجموعة صور طبيعية عالية الدقة للاستخدام التجاري في المحتوى والمواقع والحملات.",
            9.0, 4.6, 4100, "▧", 0xFF284034
        ),
        Product(
            "seed-6", "خط عربي هندسي", "خطوط",
            "خط عربي معاصر بأوزان متعددة وترخيص مناسب للاستخدامات التجارية والإعلانية.",
            15.0, 4.9, 2870, "Aa", 0xFF493125
        ),
        Product(
            "seed-7", "قالب عرض تقديمي", "قوالب",
            "قالب عرض تقديمي فاخر وقابل للتعديل للعروض والشركات والمسوقين.",
            20.0, 4.8, 1320, "▤", 0xFF26334A
        ),
        Product(
            "seed-8", "خلفيات تجريدية", "تصميم",
            "مجموعة خلفيات رقمية تجريدية بتدرجات فنية مناسبة للمواقع والعروض والحملات.",
            7.0, 4.5, 5200, "◈", 0xFF442C37
        ),
        Product(
            "seed-9", "موسيقى هادئة", "صوت",
            "مقاطع موسيقية مرخصة للفيديو والبودكاست والمشاريع الهادئة.",
            11.0, 4.7, 1720, "♪", 0xFF35402C
        ),
        Product(
            "seed-10", "حزمة شعارات أولية", "تصميم",
            "قوالب شعارات قابلة للتعديل لتبني هوية بصرية احترافية بسرعة.",
            27.0, 4.9, 980, "◉", 0xFF40311D
        ),
        Product(
            "seed-11", "قالب سيرة ذاتية", "قوالب",
            "تصميم سيرة ذاتية واضح وأنيق للنشر الرقمي والطباعة.",
            8.0, 4.6, 6500, "▤", 0xFF302B48
        ),
        Product(
            "seed-12", "خامات ثلاثية الأبعاد", "تصميم",
            "مجموعة خامات ثلاثية الأبعاد عالية الجودة للتصاميم والعروض والمشاريع الإبداعية.",
            22.0, 4.8, 760, "◌", 0xFF23403F
        )
    )

    suspend fun fetchPage(page: Int, pageSize: Int): List<Product> =
        withContext(Dispatchers.IO) {
            val baseUrl = BuildConfig.SUPABASE_URL.trimEnd('/')
            val anonKey = BuildConfig.SUPABASE_ANON_KEY

            if (baseUrl.isBlank() || anonKey.isBlank()) {
                return@withContext emptyList()
            }

            var connection: HttpURLConnection? = null

            try {
                val from = page * pageSize
                val to = from + pageSize - 1
                val url = URL(
                    "$baseUrl/rest/v1/products?select=*&order=id.asc"
                )

                connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 8_000
                    readTimeout = 8_000
                    setRequestProperty("apikey", anonKey)
                    setRequestProperty("Authorization", "Bearer $anonKey")
                    setRequestProperty("Range", "$from-$to")
                    setRequestProperty("Range-Unit", "items")
                }

                if (connection.responseCode !in 200..299) {
                    return@withContext emptyList()
                }

                val response = connection.inputStream
                    .bufferedReader()
                    .use { it.readText() }

                val array = JSONArray(response)

                buildList {
                    for (index in 0 until array.length()) {
                        val item = array.getJSONObject(index)
                        val remoteId = item.optString("id", "remote-$page-$index")

                        add(
                            Product(
                                id = "remote-$remoteId",
                                title = item.optString("title", "أصل رقمي"),
                                category = item.optString("category", "أخرى"),
                                description = item.optString("description", ""),
                                price = item.optDouble("price", 0.0),
                                rating = item.optDouble("rating", 5.0),
                                downloads = item.optInt("downloads", 0),
                                icon = item.optString("icon", "✦"),
                                accent = 0xFF45351C
                            )
                        )
                    }
                }
            } catch (_: Exception) {
                emptyList()
            } finally {
                connection?.disconnect()
            }
        }
}
