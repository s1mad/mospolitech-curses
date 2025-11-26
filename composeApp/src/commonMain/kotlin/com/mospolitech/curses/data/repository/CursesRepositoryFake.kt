package com.mospolitech.curses.data.repository

import com.mospolitech.curses.domain.model.Category
import com.mospolitech.curses.domain.model.Curse
import com.mospolitech.curses.domain.model.CurseDetails
import com.mospolitech.curses.domain.model.FabItem
import com.mospolitech.curses.domain.repository.CursesRepository
import com.mospolitech.curses.domain.result.AppError
import com.mospolitech.curses.domain.result.AppResult
import io.ktor.client.HttpClient

class CursesRepositoryFake(
    @Suppress("unused")
    private val httpClient: HttpClient
) : CursesRepository {

    private val categories = listOf(
        Category(
            id = "moskovskiy-politeh-delitsya-opytom",
            title = "Проект «Московский Политех делится своим опытом»",
            textPoints = listOf("Количество курсов - 9")
        ),
        Category(
            id = "transport-inzheneriya-logistika",
            title = "Транспорт, инженерия и логистика",
            textPoints = listOf("Количество курсов - 1")
        ),
        Category(
            id = "it",
            title = "IT",
            textPoints = listOf("Количество курсов - 15")
        ),
        Category(
            id = "spetsialnye-predlozheniya",
            title = "Специальные предложения",
            textPoints = listOf("Количество курсов - 13")
        ),
        Category(
            id = "ekologiya-tehnologii-zhizni",
            title = "Экология и технологии жизни",
            textPoints = listOf("Количество курсов - 16")
        ),
        Category(
            id = "ohrana-truda",
            title = "Охрана труда",
            textPoints = emptyList()
        ),
        Category(
            id = "inostrannye-yazyki",
            title = "Иностранные языки",
            textPoints = listOf("Количество курсов - 5")
        ),
        Category(
            id = "biznes",
            title = "Бизнес",
            textPoints = listOf("Количество курсов - 10")
        ),
        Category(
            id = "tehnologii-materialy-proizvodstvo",
            title = "Технологии, материалы и производство",
            textPoints = listOf("Количество курсов - 43")
        ),
        Category(
            id = "art-dizayn-media",
            title = "Арт, дизайн и медиа",
            textPoints = listOf("Количество курсов - 14")
        ),
        Category(
            id = "urbanistika",
            title = "Урбанистика",
            textPoints = listOf("Количество курсов - 1")
        ),
        Category(
            id = "pedagogika-psihologiya",
            title = "Педагогика и психология",
            textPoints = listOf("Количество курсов - 1")
        ),
        Category(
            id = "fizicheskaya-kultura",
            title = "Физическая культура",
            textPoints = listOf("Количество курсов - 4")
        )
    )

    private val cursesByCategory = mapOf(
        "moskovskiy-politeh-delitsya-opytom" to listOf(
            Curse(
                id = "organizatsiya-proektnoy-deyatelnosti-v-universitete",
                title = "Организация проектной деятельности в университете",
                textPoints = listOf(
                    "Стоимость" to "от 43800 руб.",
                    "Срок обучения" to "36 часов"
                )
            ),
            Curse(
                id = "vnedrenie-sistemy-klyuchevyh-pokazateley-effektivnosti",
                title = "Внедрение системы ключевых показателей эффективности в образовательной организации",
                textPoints = listOf(
                    "Стоимость" to "25 000 рублей",
                    "Срок обучения" to "18 часов"
                )
            ),
            Curse(
                id = "organizatsiya-vnedrenie-inklyuzivnoy-sredy",
                title = "Основные вопросы и практические рекомендации по организации и внедрению инклюзивной среды для образовательных организаций",
                textPoints = listOf(
                    "Стоимость" to "20 000 рублей",
                    "Срок обучения" to "72 часа"
                )
            ),
            Curse(
                id = "sovremennye-podhody-k-organizatsii-vospitatelnoy-raboty",
                title = "Современные подходы к организации воспитательной работы в образовательной организации высшего образования",
                textPoints = listOf(
                    "Стоимость" to "25 000 рублей",
                    "Срок обучения" to "72 часа"
                )
            ),
            Curse(
                id = "postroenie-sistemy-vzaimodeystviya-s-korporativnymi-partnerami",
                title = "Построение системы взаимодействия с корпоративными партнерами",
                textPoints = listOf(
                    "Стоимость" to "25 000 рублей",
                    "Срок обучения" to "18 часов"
                )
            ),
            Curse(
                id = "akademicheskiy-tyutor",
                title = "Академический тьютор",
                textPoints = listOf(
                    "Стоимость" to "15 000 руб.",
                    "Срок обучения" to "36 часов"
                )
            )
        )
    )

    private val curseDetails = mapOf(
        "organizatsiya-proektnoy-deyatelnosti-v-universitete" to CurseDetails(
            id = "organizatsiya-proektnoy-deyatelnosti-v-universitete",
            title = "Организация проектной деятельности в университете",
            textPoints = listOf(
                "Формат обучения" to "Вид образования",
                "Вид образования" to "Повышение квалификации",
                "Срок обучения" to "36 часов",
                "О курсе" to "Программа повышения квалификации «Организация проектной деятельности в университете» от Московского Политеха является уникальным продуктом, поскольку на российском рынке дополнительного образования отсутствуют программы, основанные на успешном опыте внедрения проектной деятельности в образовательный процесс.",
                "Слушатели" to "67 университетов, принявших участие",
                "Характеристики" to "Программа направлена на формирование компетенций в области организации проектной деятельности в образовательных организациях высшего образования.",
                "Знания и навыки" to "Слушатели получат знания о современных подходах к организации проектной деятельности, научатся выстраивать эффективную систему управления проектами в университете.",
                "Галерея" to "В программе представлены успешные кейсы внедрения проектной деятельности в различных университетах."
            ),
            purchaseUrl = "https://mospolytech.ru/povyshenie-kvalifikacii-i-professionalnaya-perepodgotovka/zayvka/organizatsiya-proektnoy-deyatelnosti-v-universitete/"
        )
    )

    override suspend fun getCategories(): AppResult<List<Category>> {
        return AppResult.Success(categories)
    }

    override suspend fun getCurses(categoryId: String): AppResult<List<Curse>> {
        val curses = cursesByCategory[categoryId]
        return if (curses != null) {
            AppResult.Success(curses)
        } else {
            AppResult.Error(AppError("Category not found"))
        }
    }

    override suspend fun getCurseDetails(id: String): AppResult<CurseDetails> {
        val details = curseDetails[id]
        return if (details != null) {
            AppResult.Success(details)
        } else {
            AppResult.Error(AppError("Curse not found"))
        }
    }

    override suspend fun getFabItems(): AppResult<List<FabItem>> {
        return AppResult.Success(
            listOf(
                FabItem(
                    img = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/Telegram_2019_Logo.svg/1024px-Telegram_2019_Logo.svg.png",
                    url = "https://example.com/item1"
                ),
                FabItem(
                    img = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/Telegram_2019_Logo.svg/1024px-Telegram_2019_Logo.svg.png",
                    url = "https://example.com/item2"
                ),
                FabItem(
                    img = "https://upload.wikimedia.org/wikipedia/commons/thumb/8/83/Telegram_2019_Logo.svg/1024px-Telegram_2019_Logo.svg.png",
                    url = "https://example.com/item3"
                )
            )
        )
    }
}
