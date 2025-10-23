package net.arturxdroid.frametestapp.data

import android.content.Context
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlin.random.Random

class MediaRepository(private val favoritesDataSource: FavoritesDataSource) {
    
    private var nextId = 1
    private val generatedContent = mutableMapOf<Int, MediaContent>()
    
    // Real movies with their corresponding poster URLs and descriptions
    private val movies = listOf(
        MovieData("Звездные войны: Новая надежда", "https://image.tmdb.org/t/p/w500/6FfCtAuVAW8XJjZ7eWeLibRLWTw.jpg", 1977, 4.3f, "Эпическая космическая сага о борьбе Повстанцев против злой Галактической Империи"),
        MovieData("Матрица", "https://image.tmdb.org/t/p/w500/f89U3ADr1oiB1s9GkdPOEpXUk5H.jpg", 1999, 4.4f, "Хакер Нео узнает, что реальность - это компьютерная симуляция, и присоединяется к борьбе за освобождение человечества"),
        MovieData("Терминатор 2", "https://image.tmdb.org/t/p/w500/qvktm0BHcnmDpul4Hz01GIazWPr.jpg", 1991, 4.3f, "Киборг из будущего возвращается, чтобы защитить мальчика от более совершенного терминатора"),
        MovieData("Чужой", "https://image.tmdb.org/t/p/w500/vfrQk5IPloGg1v9Rzbh2Eg3VGyM.jpg", 1979, 4.2f, "Экипаж космического корабля сталкивается с смертельно опасной внеземной формой жизни"),
        MovieData("Бегущий по лезвию", "https://image.tmdb.org/t/p/w500/63N9uy8nd9j7Eog2axPQ8lbr3Wj.jpg", 1982, 4.1f, "В антиутопическом будущем охотник на репликантов начинает сомневаться в природе человечности"),
        MovieData("Гладиатор", "https://image.tmdb.org/t/p/w500/ty8TGRuvJLPUmAR1H1nRIsgwvim.jpg", 2000, 4.4f, "Римский генерал становится гладиатором и мстит императору за убийство своей семьи"),
        MovieData("Титаник", "https://image.tmdb.org/t/p/w500/9xjZS2rlVxm8SFx8kPC3aIGCOYQ.jpg", 1997, 4.0f, "Трагическая история любви на борту обреченного лайнера Титаник"),
        MovieData("Аватар", "https://image.tmdb.org/t/p/w500/RYMX2wcKCBAr24UyPD7xwmjaTn.jpg", 2009, 3.9f, "Парализованный морпех отправляется на планету Пандора и влюбляется в инопланетную принцессу"),
        MovieData("Мстители", "https://image.tmdb.org/t/p/w500/7WsyChQLEftFiDOVTGkv3hFpyyt.jpg", 2012, 4.2f, "Команда супергероев объединяется, чтобы спасти Землю от вторжения инопланетян"),
        MovieData("Темный рыцарь", "https://image.tmdb.org/t/p/w500/qJ2tW6WMUDux911r6m7haRef0WH.jpg", 2008, 4.5f, "Бэтмен сражается с хаотичным злом в лице Джокера, который терроризирует Готэм"),
        MovieData("Форрест Гамп", "https://image.tmdb.org/t/p/w500/arw2vcBveWOVZr6pxd9XTd1TdQa.jpg", 1994, 4.4f, "История простодушного человека, который случайно становится свидетелем важных событий XX века"),
        MovieData("Крестный отец", "https://image.tmdb.org/t/p/w500/3bhkrj58Vtu7enYsRolD1fZdja1.jpg", 1972, 4.6f, "Сага о могущественной мафиозной семье Корлеоне и передаче власти от отца к сыну"),
        MovieData("Побег из Шоушенка", "https://image.tmdb.org/t/p/w500/q6y0Go1tsGEsmtFryDOJo3dEmqu.jpg", 1994, 4.7f, "Банкир, осужденный за убийство жены, заводит дружбу с сокамерником и планирует побег"),
        MovieData("Криминальное чтиво", "https://image.tmdb.org/t/p/w500/d5iIlFn5s0ImszYzBPb8JPIfbXD.jpg", 1994, 4.3f, "Переплетающиеся истории гангстеров, боксера и пары грабителей в Лос-Анджелесе"),
        MovieData("Властелин колец", "https://image.tmdb.org/t/p/w500/6oom5QYQ2yQTMJIbnvbkBL9cHo6.jpg", 2001, 4.5f, "Хоббит Фродо отправляется в опасное путешествие, чтобы уничтожить Кольцо Всевластия"),
        MovieData("Гарри Поттер", "https://image.tmdb.org/t/p/w500/wuMc08IPKEatf9rnMNXvIDxqP4W.jpg", 2001, 4.1f, "Мальчик-сирота узнает, что он волшебник, и поступает в школу магии Хогвартс"),
        MovieData("Джуманджи", "https://image.tmdb.org/t/p/w500/vzmL6fP7aPKNKPRTFnZmiUfciyV.jpg", 1995, 3.8f, "Настольная игра превращается в реальность, выпуская диких животных в современный мир"),
        MovieData("Назад в будущее", "https://image.tmdb.org/t/p/w500/fNOH9f1aA7XRTzl1sAOx9iF553Q.jpg", 1985, 4.3f, "Подросток случайно переносится в прошлое и должен помочь своим родителям влюбиться"),
        MovieData("Индиана Джонс", "https://image.tmdb.org/t/p/w500/5N20rQURev5CNDcMjHVUZhpoCNC.jpg", 1981, 4.2f, "Археолог-авантюрист ищет потерянный Ковчег Завета, опережая нацистов"),
        MovieData("Джеймс Бонд: Казино Рояль", "https://image.tmdb.org/t/p/w500/e1mjopzAS2KNsvpbpahQ1a6SkSn.jpg", 2006, 4.0f, "Агент 007 получает статус двойного нуля и сражается с террористом в покерной игре"),
        MovieData("Миссия невыполнима", "https://image.tmdb.org/t/p/w500/7zoqpXz49FWX8Xt6bOGX4qE8JTv.jpg", 1996, 3.9f, "Агент спецслужб попадает в ловушку и должен очистить свое имя, выполнив невозможную миссию"),
        MovieData("Трансформеры", "https://image.tmdb.org/t/p/w500/dkokENeY5Ka30BFgWAqk14mbnGs.jpg", 2007, 3.7f, "Подросток становится союзником автоботов в их войне против десептиконов на Земле"),
        MovieData("Интерстеллар", "https://image.tmdb.org/t/p/w500/gEU2QniE6E77NI6lCU6MxlNBvIx.jpg", 2014, 4.4f, "Фермер и бывший пилот отправляется через червоточину в космосе, чтобы спасти человечество"),
        MovieData("Начало", "https://image.tmdb.org/t/p/w500/9gk7adHYeDvHkCSEqAvQNLV5Uge.jpg", 2010, 4.3f, "Вор, способный проникать в сны, получает задание внедрить идею в подсознание наследника корпорации"),
        MovieData("Джокер", "https://image.tmdb.org/t/p/w500/udDclJoHjfjb8Ekgsd4FDteOkCU.jpg", 2019, 4.2f, "История превращения неудачливого комика Артура Флека в культового злодея Джокера")
    )
    
    private val cartoons = listOf(
        MovieData("Холодное сердце", "https://image.tmdb.org/t/p/w500/kgwjIb2JDHRhNk13lmSxiClFjVk.jpg", 2013, 4.1f, "Принцесса Эльза скрывает магические способности, но случайно погружает королевство в вечную зиму"),
        MovieData("Моана", "https://image.tmdb.org/t/p/w500/4JeejGugONWpJkbnvL12hVoYEDa.jpg", 2016, 4.0f, "Отважная дочь вождя отправляется через океан, чтобы спасти свой остров от проклятия"),
        MovieData("Тачки", "https://image.tmdb.org/t/p/w500/abW5AzHDaIK1n9C36VdykZOzjVD.jpg", 2006, 3.8f, "Высокомерный гоночный автомобиль учится дружбе и смирению в маленьком городке"),
        MovieData("История игрушек", "https://image.tmdb.org/t/p/w500/uMuJaCQSyoEVLqVWtm5t87yAxeA.jpg", 1995, 4.2f, "Игрушки оживают, когда их хозяин отсутствует, и переживают приключения в своем мире"),
        MovieData("В поисках Немо", "https://image.tmdb.org/t/p/w500/eHuGQ10FUzK1mdOY69wF5pGgEf5.jpg", 2003, 4.1f, "Рыба-клоун пересекает океан в поисках своего сына, похищенного дайверами"),
        MovieData("Корпорация монстров", "https://image.tmdb.org/t/p/w500/sM33SANp9z6rXW8Itn7NnG1GOEs.jpg", 2001, 4.0f, "Монстры работают на фабрике страхов, но все меняется, когда в их мир попадает человеческий ребенок"),
        MovieData("Рататуй", "https://image.tmdb.org/t/p/w500/npvNOD2tpi30QkgwGkUhORW7oIh.jpg", 2007, 4.1f, "Крыса с кулинарными талантами мечтает стать шеф-поваром в парижском ресторане"),
        MovieData("ВАЛЛ-И", "https://image.tmdb.org/t/p/w500/hbhFnRzzg6ZDmm8YAmxBnQpQIPh.jpg", 2008, 4.2f, "Робот-уборщик на заброшенной Земле находит любовь и спасает человечество"),
        MovieData("Головоломка", "https://image.tmdb.org/t/p/w500/2qcQfab85XEL6RDjJgaa2B8Oxbb.jpg", 2015, 4.2f, "Эмоции в голове девочки-подростка помогают ей справиться с переездом в новый город"),
        MovieData("Тайная жизнь домашних животных", "https://image.tmdb.org/t/p/w500/eLT8Cu357VOwBVTitkmlDEg32Fs.jpg", 2016, 3.7f, "Домашние питомцы переживают приключения, пока их хозяева на работе"),
        MovieData("Зверополис", "https://image.tmdb.org/t/p/w500/hlK0e0wAQ3VLuJcsfIYPvb4JVud.jpg", 2016, 4.0f, "Кролик-полицейский и лис-мошенник раскрывают заговор в городе антропоморфных животных"),
        MovieData("Коко", "https://image.tmdb.org/t/p/w500/gGEsBPAijhVUFoiNpgZXqRVWJt2.jpg", 2017, 4.1f, "Мальчик попадает в Страну Мертвых и узнает историю своей семьи в День мертвых"),
        MovieData("Душа", "https://image.tmdb.org/t/p/w500/hm58Jw4Lw8OIeECIq5qyPYhAeRJ.jpg", 2020, 4.0f, "Учитель музыки попадает в загробный мир и переосмысливает смысл жизни"),
        MovieData("Лука", "https://image.tmdb.org/t/p/w500/8UlWHLMpgZm9bx6QYh0NFoq67TZ.jpg", 2021, 3.9f, "Мальчик-морское чудовище проводит незабываемое лето на итальянской Ривьере"),
        MovieData("Энканто", "https://image.tmdb.org/t/p/w500/4j0PNHkMr5ax3IA8tjtxcmPU3QT.jpg", 2021, 4.0f, "Девочка из магической семьи пытается спасти исчезающие способности своих родных"),
        MovieData("Шрек", "https://image.tmdb.org/t/p/w500/4q2hz2m8hubgGF0akl5Wt3Ppd58.jpg", 2001, 3.9f, "Огр отправляется спасать принцессу, чтобы вернуть свое болото от сказочных существ"),
        MovieData("Мадагаскар", "https://image.tmdb.org/t/p/w500/zMpJY5CJKUufG9OTw0In4eAFqPX.jpg", 2005, 3.8f, "Животные из зоопарка Нью-Йорка попадают в дикую природу Мадагаскара"),
        MovieData("Как приручить дракона", "https://image.tmdb.org/t/p/w500/xvzjZzpPQUqE2ZBqpbubZq0ZkIu.jpg", 2010, 4.1f, "Юный викинг дружит с драконом и меняет отношения между людьми и драконами"),
        MovieData("Кунг-фу Панда", "https://image.tmdb.org/t/p/w500/w3LxiVYdWWRvEVdn5RYq6jIqkb1.jpg", 2008, 3.9f, "Неуклюжая панда становится воином кунг-фу и защищает Долину Мира от злодея"),
        MovieData("Миньоны", "https://image.tmdb.org/t/p/w500/4j8dM1tQOjWJxYfSAEJhk7UjjS6.jpg", 2015, 3.6f, "Маленькие желтые существа ищут самого злого хозяина в истории человечества")
    )
    
    private val documentaries = listOf(
        MovieData("Планета Земля", "https://image.tmdb.org/t/p/w500/6R7VwP0kxOKBcq4YM8iddasKQQs.jpg", 2006, 4.6f, "Потрясающий взгляд на удивительные пейзажи и дикую природу нашей планеты"),
        MovieData("Космос", "https://image.tmdb.org/t/p/w500/1To2bJBLHTwLjWOpxGI4tHoNVap.jpg", 2014, 4.5f, "Путешествие по вселенной с Нилом деГрассом Тайсоном, исследующее тайны космоса"),
        MovieData("Наша планета", "https://image.tmdb.org/t/p/w500/6TC2WKPfylbhLcrqKR2JJGHuBqn.jpg", 2019, 4.4f, "Документальный сериал о красоте природы и влиянии изменения климата на животный мир"),
        MovieData("Синяя планета", "https://image.tmdb.org/t/p/w500/u6sI0yLJXkmrbSJzVRCmmfa4nhx.jpg", 2001, 4.3f, "Исследование океанов и морской жизни с потрясающими подводными съемками"),
        MovieData("Дикая природа", "https://image.tmdb.org/t/p/w500/5dq1eZ0WXWAzJydnsVoeb1JRPyZ.jpg", 2018, 4.2f, "Захватывающие истории выживания животных в их естественной среде обитания"),
        MovieData("Марш пингвинов", "https://image.tmdb.org/t/p/w500/hlj316cBiCkIaejUZUcfg6RtZJ.jpg", 2005, 4.0f, "Эпическое путешествие императорских пингвинов через Антарктиду ради продолжения рода"),
        MovieData("Неудобная правда", "https://image.tmdb.org/t/p/w500/7s7Akf7yeIVL7amgEEeUdV3mMWV.jpg", 2006, 3.8f, "Альберт Гор рассказывает о глобальном потеплении и его последствиях для планеты"),
        MovieData("Океаны", "https://image.tmdb.org/t/p/w500/an0nD6uq6P4fLGKZBQvV8RFn6P6.jpg", 2009, 4.1f, "Величественное путешествие по мировому океану и его обитателям"),
        MovieData("Африка", "https://image.tmdb.org/t/p/w500/2Z3QOSIlRKb84huD4pFkIfUgdGR.jpg", 2013, 4.4f, "Документальный сериал о разнообразии африканской дикой природы и ландшафтов"),
        MovieData("Жизнь", "https://image.tmdb.org/t/p/w500/8Qsr8pvDL3s1jNZQ4HK1d1Xlvnh.jpg", 2009, 4.5f, "Исследование удивительных стратегий выживания в животном и растительном мире"),
        MovieData("Человеческая планета", "https://image.tmdb.org/t/p/w500/4q2hz2m8hubgGF0akl5Wt3Ppd58.jpg", 2011, 4.3f, "Документальный сериал о том, как люди адаптируются к жизни в разных уголках Земли"),
        MovieData("Замерзшая планета", "https://image.tmdb.org/t/p/w500/6R7VwP0kxOKBcq4YM8iddasKQQs.jpg", 2011, 4.4f, "Жизнь в полярных регионах Земли - от Арктики до Антарктиды"),
        MovieData("Джунгли", "https://image.tmdb.org/t/p/w500/1To2bJBLHTwLjWOpxGI4tHoNVap.jpg", 2017, 4.2f, "Исследование тропических лесов и их невероятного биоразнообразия"),
        MovieData("Пустыни", "https://image.tmdb.org/t/p/w500/6TC2WKPfylbhLcrqKR2JJGHuBqn.jpg", 2016, 4.1f, "Выживание в самых засушливых местах планеты и адаптация к экстремальным условиям"),
        MovieData("Социальная дилемма", "https://image.tmdb.org/t/p/w500/uQTVGla4OdWrKNBEuPb4Cr3yVoF.jpg", 2020, 3.9f, "Документальный фильм о влиянии социальных сетей на общество и психику человека")
    )
    
    data class MovieData(
        val title: String,
        val imageUrl: String,
        val year: Int,
        val rating: Float,
        val description: String
    )
    
    fun generateRandomContent(count: Int): List<MediaContent> {
        val allMovies = movies + cartoons + documentaries
        return (1..count).map { index ->
            val id = nextId++
            // Use deterministic selection based on ID to ensure consistency
            val movieData = allMovies[(id - 1) % allMovies.size]
            val type = when {
                movieData in movies -> MediaType.Movie
                movieData in cartoons -> MediaType.Cartoon
                else -> MediaType.Documentary
            }
            
            val content = MediaContent(
                id = id,
                title = movieData.title,
                description = movieData.description,
                imageUrl = movieData.imageUrl,
                type = type,
                year = movieData.year,
                rating = movieData.rating,
                isFavorite = false // Will be set by favorites flow
            )
            
            // Store the generated content for later retrieval
            generatedContent[id] = content
            content
        }
    }
    
    fun getListTitles(): List<String> {
        return listOf(
            "Популярные фильмы",
            "Новинки",
            "Топ недели",
            "Рекомендуемое",
            "Боевики",
            "Комедии",
            "Драмы",
            "Фантастика",
            "Мультфильмы",
            "Документальные",
            "Классика",
            "Семейные фильмы"
        )
    }
    
    fun getMediaById(id: Int): MediaContent? {
        // First try to get from generated content
        generatedContent[id]?.let { return it }
        
        // Fallback to generating content if not found (for backwards compatibility)
        val allMovies = movies + cartoons + documentaries
        val movieData = allMovies.getOrNull((id - 1) % allMovies.size) ?: return null
        
        val type = when {
            movieData in movies -> MediaType.Movie
            movieData in cartoons -> MediaType.Cartoon
            else -> MediaType.Documentary
        }
        
        val content = MediaContent(
            id = id,
            title = movieData.title,
            description = movieData.description,
            imageUrl = movieData.imageUrl,
            type = type,
            year = movieData.year,
            rating = movieData.rating,
            isFavorite = false // Will be set by favorites flow
        )
        
        // Store for future retrieval
        generatedContent[id] = content
        return content
    }
    
    // Favorites management
    suspend fun toggleFavorite(mediaId: Int) {
        favoritesDataSource.toggleFavorite(mediaId)
    }
    
    suspend fun addFavorite(mediaId: Int) {
        favoritesDataSource.addFavorite(mediaId)
    }
    
    suspend fun removeFavorite(mediaId: Int) {
        favoritesDataSource.removeFavorite(mediaId)
    }
    
    // Get content with favorites status
    fun getContentWithFavorites(count: Int): Flow<List<MediaContent>> {
        return combine(
            flow { emit(generateRandomContent(count)) },
            favoritesDataSource.favoritesFlow
        ) { content, favorites ->
            content.map { mediaContent ->
                mediaContent.copy(isFavorite = favorites.contains(mediaContent.id.toString()))
            }
        }
    }
    
    fun getMediaByIdWithFavorites(id: Int): Flow<MediaContent?> {
        return combine(
            flow { emit(getMediaById(id)) },
            favoritesDataSource.favoritesFlow
        ) { mediaContent, favorites ->
            mediaContent?.copy(isFavorite = favorites.contains(id.toString()))
        }
    }
}
