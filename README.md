# Retrofit CRUD in Android (Kotlin + Jetpack Compose)

This project demonstrates how to use **Retrofit** in an Android app with **Kotlin**, **MVVM**, **Coroutines**, and **Jetpack Compose**.

API used in this demo:

```text
https://69844bf2885008c00db0a234.mockapi.io/api/v1/
```

---

## 1. Add dependencies

In `app/build.gradle.kts`, include Retrofit + Gson + OkHttp logging:

```kotlin
dependencies {
    implementation(libs.retrofit)
    implementation(libs.converter.gson)
    implementation(libs.logging.interceptor)
    implementation(libs.androidx.lifecycle.viewmodel.ktx)
}
```

Also enable `BuildConfig`:

```kotlin
android {
    buildFeatures {
        buildConfig = true
    }
}
```

---

## 2. Configure Base URL

Set your API base URL in `gradle.properties`:

```properties
BASE_URL=https://69844bf2885008c00db0a234.mockapi.io/api/v1/
```

Expose it to app code in `app/build.gradle.kts`:

```kotlin
val baseUrl = (project.findProperty("BASE_URL") as? String)
    ?: "https://69844bf2885008c00db0a234.mockapi.io/api/v1/"

android {
    defaultConfig {
        buildConfigField("String", "BASE_URL", "\"$baseUrl\"")
    }
}
```

---

## 3. Create data model

Create `Employee.kt`:

```kotlin
data class Employee(
    val id: String? = null,
    @SerializedName("emp_name") val name: String,
    @SerializedName("emp_age") val age: Int,
    @SerializedName("emp_phone") val phone: String
)
```

Use `@SerializedName` when JSON field names differ from Kotlin property names.

---

## 4. Create Retrofit API interface

Create `EmployeeApi.kt`:

```kotlin
interface EmployeeApi {
    @GET("employee")
    suspend fun getEmployees(): List<Employee>

    @GET("employee/{id}")
    suspend fun getEmployee(@Path("id") id: String): Employee

    @POST("employee")
    suspend fun createEmployee(@Body employee: Employee): Employee

    @PUT("employee/{id}")
    suspend fun updateEmployee(@Path("id") id: String, @Body employee: Employee): Employee

    @DELETE("employee/{id}")
    suspend fun deleteEmployee(@Path("id") id: String): Response<Unit>
}
```

---

## 5. Create Retrofit instance

Create `RetrofitInstance.kt`:

```kotlin
object RetrofitInstance {
    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC
        else HttpLoggingInterceptor.Level.NONE
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .build()

    val api: EmployeeApi by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(EmployeeApi::class.java)
    }
}
```

---

## 6. Create ViewModel (MVVM)

Create `EmployeeViewModel.kt` with:

1. `StateFlow` for UI state (`employees`, `employee`, `isLoading`, `message`, `error`)
2. CRUD functions:
   - `fetchEmployees()`
   - `fetchEmployee(id)`
   - `createEmployee(name, age, phone)`
   - `updateEmployee(id, name, age, phone)`
   - `deleteEmployee(id)`
3. Coroutines using `viewModelScope.launch`
4. Input validation using `require(...)`

This keeps network logic outside UI and makes state updates predictable.

---

## 7. Build Compose UI

In `MainActivity.kt`:

1. Observe ViewModel state with `collectAsState()`
2. Add input field for **Get by ID**
3. Add input field for **Delete by ID**
4. Use dialogs for **Create** and **Update** forms
5. Show loading / success / error states
6. Render selected item and employee list

---

## 8. Add internet permission

In `AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.INTERNET" />
```

---

## 9. Run the app

From project root:

```bash
./gradlew assembleDebug
```

On Windows:

```bat
.\gradlew.bat assembleDebug
```

Then run on emulator/device from Android Studio.

---

## 10. Suggested presentation flow (slides)

1. Problem: call REST API from Android
2. Add dependencies + internet permission
3. Base URL config with `BuildConfig`
4. Data model + `@SerializedName`
5. Retrofit interface (CRUD)
6. Retrofit singleton + logging interceptor
7. ViewModel + `StateFlow` + coroutines
8. Compose UI integration
9. Demo CRUD actions
10. Best practices (validation, loading/error state, separation of concerns)

---

## Key Takeaways

- Retrofit + coroutines makes async API calls simple and readable.
- MVVM + StateFlow gives clean architecture and reactive UI updates.
- Use `BuildConfig.BASE_URL` so environment URLs are easy to change.
- Validate user input before making API requests.
