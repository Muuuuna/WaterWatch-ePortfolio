package com.example.a206714_yurunhe_rimaniza_project2.data

import com.example.a206714_yurunhe_rimaniza_project2.model.CommunityReading
import com.example.a206714_yurunhe_rimaniza_project2.model.WeatherUi
import com.example.a206714_yurunhe_rimaniza_project2.net.WeatherApiClient
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Single entry point for the three data sources:
 * Room (local), Open-Meteo (internet) and Firestore (cloud).
 */
class WaterRepository(
    private val userDao: UserDao,
    private val readingDao: ReadingDao
) {

    private val weather = WeatherApiClient.api
    private val community = CommunityRepository()

    // ------------------------------------------------------------ accounts
    suspend fun register(name: String, email: String, password: String): Result<UserEntity> {
        val cleanName = name.trim()
        val cleanEmail = email.trim().lowercase()
        if (cleanName.isEmpty()) return Result.failure(Exception("Please enter your name."))
        if (!cleanEmail.contains("@") || cleanEmail.length < 5)
            return Result.failure(Exception("Please enter a valid email address."))
        if (password.length < 6)
            return Result.failure(Exception("Password must be at least 6 characters."))
        if (userDao.findByEmail(cleanEmail) != null)
            return Result.failure(Exception("This email is already registered."))

        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }.toHex()
        val user = UserEntity(
            email = cleanEmail,
            name = cleanName,
            passwordHash = hash(salt, password),
            createdAt = System.currentTimeMillis()
        )
        return try {
            userDao.insert(user)
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(Exception("Could not create the account."))
        }
    }

    suspend fun login(email: String, password: String): Result<UserEntity> {
        val cleanEmail = email.trim().lowercase()
        val user = userDao.findByEmail(cleanEmail)
            ?: return Result.failure(Exception("No account found for this email."))
        val parts = user.passwordHash.split(":")
        if (parts.size != 2)
            return Result.failure(Exception("Account data is damaged."))
        if (hash(parts[0], password) != user.passwordHash)
            return Result.failure(Exception("Wrong password."))
        return Result.success(user)
    }

    suspend fun findUser(email: String): UserEntity? = userDao.findByEmail(email)

    /** Stored format is "salt:sha256(salt + password)". */
    private fun hash(salt: String, password: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest((salt + password).toByteArray(Charsets.UTF_8))
        return "$salt:${digest.toHex()}"
    }

    private fun ByteArray.toHex(): String = joinToString("") { "%02x".format(it) }

    // ------------------------------------------------------------ readings
    fun readings(ownerEmail: String): Flow<List<ReadingEntity>> =
        readingDao.observeByOwner(ownerEmail)

    suspend fun addReading(
        ownerEmail: String,
        station: String,
        score: Int,
        note: String,
        latitude: Double?,
        longitude: Double?,
        temperatureC: Double?,
        rainMm: Double?,
        photoPath: String?
    ): Long = readingDao.insert(
        ReadingEntity(
            station = station.trim(),
            score = score,
            note = note.trim(),
            latitude = latitude,
            longitude = longitude,
            temperatureC = temperatureC,
            rainMm = rainMm,
            photoPath = photoPath,
            createdAt = System.currentTimeMillis(),
            ownerEmail = ownerEmail
        )
    )

    suspend fun deleteReading(reading: ReadingEntity) {
        // Also remove the photo file, so deleting a reading leaves no orphan files behind.
        reading.photoPath?.let { path ->
            try {
                java.io.File(path).delete()
            } catch (e: Exception) {
                // ignore: the file may already be gone
            }
        }
        readingDao.delete(reading)
    }

    suspend fun findReading(id: Long): ReadingEntity? = readingDao.findById(id)

    suspend fun markShared(id: Long, shared: Boolean) = readingDao.setShared(id, shared)

    // ------------------------------------------------------------ internet
    suspend fun fetchWeather(latitude: Double, longitude: Double): Result<WeatherUi> = try {
        val response = weather.current(latitude, longitude)
        val current = response.current
        Result.success(
            WeatherUi(
                temperature = current?.temperature,
                rain = current?.rain ?: current?.precipitation,
                latitude = latitude,
                longitude = longitude,
                place = "%.3f, %.3f".format(latitude, longitude)
            )
        )
    } catch (e: Exception) {
        Result.failure(Exception("Could not reach the internet weather API: ${e.message}"))
    }

    // ------------------------------------------------------------ cloud
    fun listenCommunity(
        onChange: (List<CommunityReading>) -> Unit,
        onError: (String) -> Unit
    ): ListenerRegistration? = community.listen(onChange, onError)

    fun shareReading(
        reading: ReadingEntity,
        userName: String,
        onDone: (Boolean, String?) -> Unit
    ) {
        community.share(
            CommunityReading(
                station = reading.station,
                score = reading.score,
                note = reading.note,
                userName = userName,
                lat = reading.latitude,
                lon = reading.longitude,
                createdAt = reading.createdAt
            ),
            onDone
        )
    }
}
