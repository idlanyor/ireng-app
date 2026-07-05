package com.example.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.model.Backup
import com.example.data.model.ClientUserEntity
import com.example.data.model.Coupon
import com.example.data.model.KvmServer
import com.example.data.model.LxcServer
import com.example.data.model.SessionConfig
import com.example.data.model.Ticket
import com.example.data.model.Product
import com.example.data.model.BlogPost
import com.example.data.model.SiteSetting
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionConfigDao {
    @Query("SELECT * FROM session_config WHERE id = 1 LIMIT 1")
    fun getSessionFlow(): Flow<SessionConfig?>

    @Query("SELECT * FROM session_config WHERE id = 1 LIMIT 1")
    suspend fun getSession(): SessionConfig?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSession(session: SessionConfig)

    @Query("UPDATE session_config SET token = :token, isDemoMode = :isDemoMode WHERE id = 1")
    suspend fun updateTokenAndMode(token: String?, isDemoMode: Boolean)

    @Query("DELETE FROM session_config")
    suspend fun clearSession()
}

@Dao
interface LxcServerDao {
    @Query("SELECT * FROM lxc_servers ORDER BY hostname ASC")
    fun getAllServersFlow(): Flow<List<LxcServer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServers(servers: List<LxcServer>)

    @Query("DELETE FROM lxc_servers")
    suspend fun clearAll()

    @Query("DELETE FROM lxc_servers WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("SELECT * FROM lxc_servers WHERE id = :id")
    suspend fun getById(id: Int): LxcServer?
}

@Dao
interface KvmServerDao {
    @Query("SELECT * FROM kvm_servers ORDER BY hostname ASC")
    fun getAllServersFlow(): Flow<List<KvmServer>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertServers(servers: List<KvmServer>)

    @Query("DELETE FROM kvm_servers")
    suspend fun clearAll()

    @Query("DELETE FROM kvm_servers WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface ClientUserDao {
    @Query("SELECT * FROM client_users ORDER BY name ASC")
    fun getAllUsersFlow(): Flow<List<ClientUserEntity>>

    @Query("SELECT * FROM client_users WHERE name LIKE :query OR email LIKE :query OR whatsapp LIKE :query ORDER BY name ASC")
    fun searchUsersFlow(query: String): Flow<List<ClientUserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsers(users: List<ClientUserEntity>)

    @Query("DELETE FROM client_users")
    suspend fun clearAll()

    @Query("DELETE FROM client_users WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface CouponDao {
    @Query("SELECT * FROM coupons ORDER BY code ASC")
    fun getAllCouponsFlow(): Flow<List<Coupon>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupons(coupons: List<Coupon>)

    @Query("DELETE FROM coupons")
    suspend fun clearAll()

    @Query("DELETE FROM coupons WHERE id = :id")
    suspend fun deleteById(id: Int)
}

@Dao
interface TicketDao {
    @Query("SELECT * FROM tickets ORDER BY lastActivityAt DESC, id DESC")
    fun getAllTicketsFlow(): Flow<List<Ticket>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTickets(tickets: List<Ticket>)

    @Query("DELETE FROM tickets")
    suspend fun clearAll()
}

@Dao
interface BackupDao {
    @Query("SELECT * FROM backups ORDER BY createdAt DESC")
    fun getAllBackupsFlow(): Flow<List<Backup>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackups(backups: List<Backup>)

    @Query("DELETE FROM backups WHERE filename = :filename")
    suspend fun deleteByFilename(filename: String)

    @Query("DELETE FROM backups")
    suspend fun clearAll()
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY id ASC")
    fun getAllProductsFlow(): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM products")
    suspend fun clearAll()
}

@Dao
interface BlogPostDao {
    @Query("SELECT * FROM blog_posts ORDER BY id DESC")
    fun getAllPostsFlow(): Flow<List<BlogPost>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<BlogPost>)

    @Query("DELETE FROM blog_posts WHERE id = :id")
    suspend fun deleteById(id: Int)

    @Query("DELETE FROM blog_posts")
    suspend fun clearAll()
}

@Dao
interface SiteSettingDao {
    @Query("SELECT * FROM site_settings ORDER BY `key` ASC")
    fun getAllSettingsFlow(): Flow<List<SiteSetting>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSettings(settings: List<SiteSetting>)

    @Query("DELETE FROM site_settings")
    suspend fun clearAll()
}

@Database(
    entities = [
        SessionConfig::class,
        LxcServer::class,
        KvmServer::class,
        ClientUserEntity::class,
        Coupon::class,
        Ticket::class,
        Backup::class,
        Product::class,
        BlogPost::class,
        SiteSetting::class
    ],
    version = 8,
    exportSchema = false
)
@TypeConverters(com.example.data.local.TypeConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionConfigDao(): SessionConfigDao
    abstract fun lxcServerDao(): LxcServerDao
    abstract fun kvmServerDao(): KvmServerDao
    abstract fun clientUserDao(): ClientUserDao
    abstract fun couponDao(): CouponDao
    abstract fun ticketDao(): TicketDao
    abstract fun backupDao(): BackupDao
    abstract fun productDao(): ProductDao
    abstract fun blogPostDao(): BlogPostDao
    abstract fun siteSettingDao(): SiteSettingDao
}
