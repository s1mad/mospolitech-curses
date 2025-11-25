# AGENTS.md - Контекст проекта

## Общая информация

Проект представляет собой Kotlin Multiplatform приложение для работы с курсами, поддерживающее Android и iOS платформы с использованием Compose Multiplatform.

**Пакет:** `com.mospolitech.curses`

## Архитектура

### Clean Architecture + MVI

Проект следует принципам Clean Architecture с использованием паттерна MVI (Model-View-Intent) для управления состоянием UI.

### Структура пакетов

```
com.mospolitech.curses/
├── domain/             # Бизнес-логика
│   ├── model/          # Доменные модели
│   └── repository/     # Интерфейсы репозиториев
├── data/               # Слой данных
│   ├── remote/         # API клиенты, DTO используются из domain
│   └── repository/     # Реализации репозиториев
└── presentation/       # UI слой
    ├── feature/        # Функциональные модули
    │   └── {featureName}/
    │       ├── {Feature}Component.kt      # Интерфейс компонента
    │       ├── {Feature}ComponentImpl.kt  # Реализация компонента Лежит в том же файле что и интерфейс
    │       └── {Feature}Content.kt        # Compose UI
    └── components/     # Переиспользуемые UI компоненты
```

### Платформенная структура

- **commonMain** - весь основной код приложения
- **androidMain** - Android-специфичные реализации (например, HTTP клиент)
- **iosMain** - iOS-специфичные реализации (например, HTTP клиент)

## Технологический стек

### Зависимости (версии из `gradle/libs.versions.toml`)

- **Kotlin:** 2.2.21
- **Compose Multiplatform:** 1.9.3
- **Decompose:** 3.4.0 (навигация и управление жизненным циклом компонентов)
- **Kodein:** 7.30.0 (Dependency Injection)
- **Ktor:** 3.3.2 (HTTP клиент)
- **kotlinx.serialization:** 1.7.3 (сериализация JSON)

### Основные библиотеки

- `compose.runtime`, `compose.foundation`, `compose.material3`, `compose.ui`
- `androidx.lifecycle.viewmodelCompose`, `androidx.lifecycle.runtimeCompose`
- `decompose`, `decompose-extensions-compose`
- `kodein-di`
- `ktor-client-core`, `ktor-client-content-negotiation`, `ktor-serialization-kotlinx-json`
- `kotlinx-serialization-json`
- Android: `ktor-client-okhttp`
- iOS: `ktor-client-darwin`

## Доменные модели

Все доменные модели и `AppResult` помечаются `@Serializable`, чтобы Ktor + kotlinx.serialization могли автоматически парсить ответы сервера без дополнительных DTO.

### Category

```kotlin
@Serializable
data class Category(
    val id: String,
    val title: String,
    val textPoints: List<String>
)
```

### Curse

```kotlin
@Serializable
data class Curse(
    val id: String,
    val title: String,
    val textPoints: List<Pair<String, String>>
)
```

### CurseDetails

```kotlin
@Serializable
data class CurseDetails(
    val id: String,
    val title: String,
    val textPoints: List<Pair<String, String>>,
    val purchaseUrl: String  // Ссылка для покупки курса
)
```

## Репозитории

### CursesRepository

Единый интерфейс репозитория для работы с курсами. Определен в `domain/repository/CursesRepository.kt`.

```kotlin
interface CursesRepository {
    suspend fun getCategories(): AppResult<List<Category>>
    suspend fun getCurses(categoryId: String): AppResult<List<Curse>>
    suspend fun getCurseDetails(id: String): AppResult<CurseDetails>
}
```

## Слой данных

### ApiContract

Объект `ApiContract` хранит `BASE_URL` и относительные пути к ручкам. Все final URL собираются через функции:

```kotlin
object ApiContract {
    const val BASE_URL = ""
    fun categories(): String
    fun curses(categoryId: String): String
    fun curseDetails(id: String): String
}
```

При изменении путей правим только этот объект.

### HttpClientFactory

В `commonMain` описан `configureDefaults()` и `expect fun createHttpClient()`. В `androidMain` и `iosMain` реализованы `actual` версии с `OkHttp` и `Darwin`, в которых подключен `ContentNegotiation` + `Json`.

### Репозиторий данных

`CursesRepositoryImpl` использует `HttpClient` и `ApiContract`, оборачивая результаты в `AppResult`. Ошибки мапятся в `AppError` с сообщением.

### Fake-репозиторий

`CursesRepositoryFake` хранит статические данные in-memory, принимает те же зависимости (в т.ч. `HttpClient`), что и реализация. Используется в DI по умолчанию.

## Presentation слой

### CategoriesComponent / CursesComponent / CurseDetailsComponent

- Расположены в `presentation/feature/{feature}/`.
- Интерфейс и реализация живут в одном файле.
- State: `isLoading`, доменные данные (`List<Category>`, `List<Curse>`, `CurseDetails?`), `error: AppError?`.
- Events: `Load`, `Retry`, domain-specific (`SelectCategory`, `SelectCurse`, `OpenPurchase`), `NavBack`.
- Реализации используют `CursesRepository`, `componentCoroutineScope()` и `MutableStateFlow` для сохранения состояния при конфигурационных изменениях.
- В конструктор передаются callback'и (например, `onCategorySelected`, `navBack`) которые вызываются из `onEvent`.

### RootComponent и навигация

- Определён в `presentation/RootComponent.kt`.
- Навигация построена на `ChildStack`/`StackNavigation` (Decompose).
- Конфигурации: `Categories`, `Curses(categoryId)`, `CurseDetails(curseId)`.
- childFactory создаёт необходимые компоненты через их Factory, пробрасывая все callback'и и `navBack`.
- Root сохраняет состояние навигации благодаря сериализации конфигураций.

## Обработка ошибок

### AppResult и AppError

Используется для унифицированной обработки результатов операций в приложении. Структура определена в `domain/result/`.

**AppResult** - sealed class для представления результата операции:

```kotlin
@Serializable
sealed class AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>()
    data class Error(val error: AppError) : AppResult<Nothing>()

    inline fun onSuccess(action: (value: T) -> Unit): AppResult<T> { ... }
    inline fun onError(action: (error: AppError) -> Unit): AppResult<T> { ... }
}
```

**AppError** - простой класс с информацией об ошибке:

```kotlin
@Serializable
data class AppError(
    val message: String
)
```

Использование в репозиториях и use cases:

```kotlin
suspend fun getData(): AppResult<Data> {
    return try {
        // операция
        AppResult.Success(data)
    } catch (e: Exception) {
        AppResult.Error(AppError(message = e.message ?: "Unknown error"))
    }
}
```

## Паттерны реализации

### Decompose Component Pattern

Каждый экран представлен как Component с интерфейсом и реализацией.

#### Структура Component

**1. Интерфейс Component (`{Feature}Component.kt`)**

```kotlin
package com.mospolitech.curses.presentation.feature.{featureName}

import com.arkivanov.decompose.ComponentContext
import kotlinx.coroutines.flow.StateFlow

interface {Feature}Component {
    val state: StateFlow<State>
    fun onEvent(event: Event)

    data class State(
        // Состояние экрана
        val isLoading: Boolean = false,
        val error: AppError? = null
        // ... другие поля состояния
    )

    sealed class Event {
        // События от UI
        // data class UpdateField(val value: String) : Event()
        // data object Save : Event()
        // data object Dismiss : Event()
    }

    fun interface Factory {
        operator fun invoke(
            componentContext: ComponentContext,
            // Параметры для инициализации
            // initialData: SomeData,
            // callbacks
            // onSuccess: (Data) -> Unit,
            // navBack: () -> Unit
        ): {Feature}Component
    }
}
```

**2. Реализация Component (`{Feature}Component.kt`)**

```kotlin
package com.mospolitech.curses.presentation.feature.{featureName}

import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.componentCoroutineScope
import com.mospolitech.curses.domain.result.AppError
import com.mospolitech.curses.domain.result.AppResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class {Feature}ComponentImpl(
    // Use cases через DI
    // private val someUseCase: SomeUseCase,
    componentContext: ComponentContext,
    // Параметры
    // private val initialData: SomeData,
    // private val onSuccess: (Data) -> Unit,
    // private val navBack: () -> Unit
) : {Feature}Component, ComponentContext by componentContext {

    private val scope = componentCoroutineScope()
    
    private val _state = MutableStateFlow({Feature}Component.State())
    override val state: StateFlow<{Feature}Component.State> = _state

    override fun onEvent(event: {Feature}Component.Event) {
        when (event) {
            // is {Feature}Component.Event.UpdateField -> 
            //     _state.update { it.copy(field = event.value) }
            // {Feature}Component.Event.Save -> save()
            // {Feature}Component.Event.Dismiss -> navBack()
        }
    }

    // Приватные методы для бизнес-логики
    // private fun save() {
    //     scope.launch {
    //         _state.update { it.copy(isLoading = true) }
    //         someUseCase(...)
    //             .onSuccess { result ->
    //                 _state.update { it.copy(isLoading = false) }
    //                 onSuccess(result)
    //             }
    //             .onError { error ->
    //                 _state.update { it.copy(isLoading = false, error = error) }
    //             }
    //     }
    // }

    class Factory(
        // Use cases через DI
        // private val someUseCase: SomeUseCase
    ) : {Feature}Component.Factory {
        override fun invoke(
            componentContext: ComponentContext,
            // Параметры
            // initialData: SomeData,
            // onSuccess: (Data) -> Unit,
            // navBack: () -> Unit
        ): {Feature}Component {
            return {Feature}ComponentImpl(
                // someUseCase = someUseCase,
                componentContext = componentContext,
                // initialData = initialData,
                // onSuccess = onSuccess,
                // navBack = navBack
            )
        }
    }
}
```

**3. Compose UI (`{Feature}Content.kt`)**

```kotlin
package com.mospolitech.curses.presentation.feature.{featureName}

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun {Feature}Content(component: {Feature}Component) {
    val state by component.state.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        // UI элементы
        // Text(
        //     text = state.someField,
        //     style = MaterialTheme.typography.bodyLarge
        // )
        
        // Обработка ошибок
        state.error?.let { error ->
            // Показать ошибку
        }
    }
}
```

### Важные моменты Decompose

1. **Сохранение состояния:** ComponentContext автоматически сохраняет состояние при конфигурационных изменениях. Используйте `by componentContext` для делегирования.

2. **Coroutine Scope:** Используйте `componentCoroutineScope()` для создания scope, который автоматически отменяется при уничтожении компонента.

3. **Навигация:** Используйте Router из Decompose для навигации между экранами.

## Dependency Injection (Kodein)

### Инициализация DI контейнера

DI контейнер должен быть инициализирован в корне приложения (например, в `App.kt`). Базовый модуль `dataModule` подключает `HttpClient` и репозитории (по умолчанию — `CursesRepositoryFake`, параллельно регистрируется `remote`-binding на `CursesRepositoryImpl`).

```kotlin
val dataModule = DI.Module("data") {
    bind<HttpClient>() with singleton { createHttpClient() }
    bind<CursesRepository>() with singleton { CursesRepositoryFake(instance()) }
    bind<CursesRepository>(tag = "remote") with singleton { CursesRepositoryImpl(instance()) }
}

val presentationModule = DI.Module("presentation") {
    bind<CategoriesComponent.Factory>() with singleton { CategoriesComponentImpl.Factory(instance()) }
    bind<CursesComponent.Factory>() with singleton { CursesComponentImpl.Factory(instance()) }
    bind<CurseDetailsComponent.Factory>() with singleton { CurseDetailsComponentImpl.Factory(instance()) }
    bind<RootComponent.Factory>() with singleton {
        RootComponentImpl.Factory(
            categoriesFactory = instance(),
            cursesFactory = instance(),
            curseDetailsFactory = instance()
        )
    }
}

val di = DI {
    import(dataModule)
    import(presentationModule)
}
```

### Использование в Component Factory

```kotlin
class SomeComponentImpl.Factory(
    private val someUseCase: SomeUseCase  // Инжектится через Kodein
) : SomeComponent.Factory {
    // ...
}
```

## Сетевой слой (Ktor)

### Настройка HTTP клиента

```kotlin
// data/remote/HttpClientFactory.kt
import io.ktor.client.*
import io.ktor.client.engine.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.serialization.json.Json

expect fun createHttpClient(): HttpClient

// commonMain
fun createHttpClient(): HttpClient {
    return HttpClient {
        install(ContentNegotiation) {
            json(Json {
                ignoreUnknownKeys = true
                isLenient = true
                encodeDefaults = false
            })
        }
    }
}

// androidMain
fun createHttpClient(): HttpClient {
    return HttpClient(OkHttp) {
        // Android-специфичная конфигурация
    }
}

// iosMain
fun createHttpClient(): HttpClient {
    return HttpClient(Darwin) {
        // iOS-специфичная конфигурация
    }
}
```

### Использование в репозиториях

```kotlin
// data/repository/SomeRepositoryImpl.kt
import com.mospolitech.curses.domain.result.AppResult
import com.mospolitech.curses.domain.result.AppError

class SomeRepositoryImpl(
    private val httpClient: HttpClient
) : SomeRepository {
    override suspend fun getData(): AppResult<Data> {
        return try {
            val response = httpClient.get("https://api.example.com/data")
            AppResult.Success(response)
        } catch (e: Exception) {
            AppResult.Error(AppError(message = e.message ?: "Unknown error"))
        }
    }
}
```

## Стиль кода и соглашения

### Именование

- **Component интерфейсы:** `{Feature}Component` (например, `CategoryListComponent`)
- **Component реализации:** `{Feature}ComponentImpl` (например, `CategoryListComponentImpl`)
- **Compose функции:** `{Feature}Content` (например, `CategoryListContent`)
- **Use cases:** `{Action}{Entity}UseCase` (например, `GetCategoriesUseCase`)
- **Repositories:** `{Entity}Repository` (например, `CategoryRepository`)

### Структура файлов

Каждый feature должен находиться в отдельной папке:
```
presentation/feature/categoryList/
├── CategoryListComponent.kt
├── CategoryListComponentImpl.kt
└── CategoryListContent.kt
```

### Состояние и события

- **State** - immutable data class с дефолтными значениями
- **Event** - sealed class для всех событий от UI
- Использовать `StateFlow` для состояния, `collectAsState()` в Compose

## Дополнительные требования

1. **Платформенная специфика:** Вся логика должна быть в `commonMain`, платформенные реализации только для HTTP клиентов и других платформенно-зависимых вещей.

2. **Сохранение состояния:** Decompose автоматически сохраняет состояние компонентов, но важно правильно использовать `ComponentContext`.

3. **Обработка ошибок:** Все ошибки должны проходить через `AppError` и отображаться в UI через состояние компонента.

4. **Версии зависимостей:** Все версии должны соответствовать `gradle/libs.versions.toml`. Не использовать другие версии без согласования.

