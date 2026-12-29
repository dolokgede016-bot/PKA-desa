package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ConfigDao {
    @Query("SELECT * FROM config")
    fun observeAll(): Flow<List<ConfigEntity>>

    @Query("SELECT * FROM config")
    suspend fun getAll(): List<ConfigEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<ConfigEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: ConfigEntity)
}

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY role, namaLengkap")
    fun observeAll(): Flow<List<UserEntity>>

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:username) AND pin = :pin AND status = 'Aktif' LIMIT 1")
    suspend fun authenticate(username: String, pin: String): UserEntity?

    @Query("SELECT COUNT(*) FROM users")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(users: List<UserEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("DELETE FROM users WHERE id = :id")
    suspend fun deleteById(id: String)
}

@Dao
interface MasterRabDao {
    @Query("SELECT * FROM master_rab ORDER BY pka, kodeKeg, kodeRek, idRab")
    fun observeAll(): Flow<List<MasterRabEntity>>

    @Query("SELECT * FROM master_rab WHERE tahunAnggaran = :tahun ORDER BY pka, kodeKeg, kodeRek")
    fun observeByTahun(tahun: Int): Flow<List<MasterRabEntity>>

    @Query("SELECT COUNT(*) FROM master_rab")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<MasterRabEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: MasterRabEntity)

    @Query("DELETE FROM master_rab WHERE tahunAnggaran = :tahun")
    suspend fun deleteByTahun(tahun: Int)

    @Query("DELETE FROM master_rab WHERE idRab = :idRab")
    suspend fun deleteById(idRab: String)

    @Transaction
    suspend fun replaceTahun(tahun: Int, items: List<MasterRabEntity>) {
        deleteByTahun(tahun)
        upsertAll(items)
    }
}

@Dao
interface TerminDao {
    @Query("SELECT * FROM sumber_dana_termin ORDER BY sumberDana, namaTermin")
    fun observeAll(): Flow<List<SumberDanaTerminEntity>>

    @Query("SELECT COUNT(*) FROM sumber_dana_termin")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<SumberDanaTerminEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: SumberDanaTerminEntity)

    @Query("DELETE FROM sumber_dana_termin WHERE idTermin = :idTermin")
    suspend fun deleteById(idTermin: String)
}

@Dao
interface PencairanDao {
    @Query("SELECT * FROM pencairan_rpd ORDER BY tanggal DESC, idPencairan DESC")
    fun observeAll(): Flow<List<PencairanRpdEntity>>

    @Query("SELECT COUNT(*) FROM pencairan_rpd")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PencairanRpdEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: PencairanRpdEntity)

    @Query("DELETE FROM pencairan_rpd WHERE idPencairan = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE pencairan_rpd SET statusVerifikasi = :status, catatan = :catatan WHERE idPencairan = :id")
    suspend fun updateStatus(id: String, status: String, catatan: String)

    @Query("UPDATE pencairan_rpd SET synced = :synced WHERE idPencairan = :id")
    suspend fun markSynced(id: String, synced: Boolean)
}

@Dao
interface SpjDao {
    @Query("SELECT * FROM spj_header ORDER BY tglSurat DESC, idSpj DESC")
    fun observeHeaders(): Flow<List<SpjHeaderEntity>>

    @Query("SELECT * FROM spj_item ORDER BY idItem")
    fun observeAllItems(): Flow<List<SpjItemEntity>>

    @Query("SELECT * FROM spj_survei_harga ORDER BY peringkat ASC, totalHarga ASC")
    fun observeAllSurvei(): Flow<List<SpjSurveiHargaEntity>>

    @Query("SELECT * FROM spj_evaluasi_tpk ORDER BY idEval")
    fun observeAllEvaluasi(): Flow<List<SpjEvaluasiTpkEntity>>

    @Query("SELECT * FROM spj_foto_progres ORDER BY timestamp DESC")
    fun observeAllFoto(): Flow<List<SpjFotoProgresEntity>>

    @Query("SELECT COUNT(*) FROM spj_header")
    suspend fun countHeaders(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHeader(header: SpjHeaderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHeaders(headers: List<SpjHeaderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<SpjItemEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItem(item: SpjItemEntity)

    @Query("DELETE FROM spj_item WHERE idItem = :id")
    suspend fun deleteItem(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSurvei(item: SpjSurveiHargaEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllSurvei(items: List<SpjSurveiHargaEntity>)

    @Query("DELETE FROM spj_survei_harga WHERE idSurvei = :id")
    suspend fun deleteSurvei(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEvaluasi(items: List<SpjEvaluasiTpkEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOneEvaluasi(item: SpjEvaluasiTpkEntity)

    @Query("DELETE FROM spj_evaluasi_tpk WHERE idEval = :id")
    suspend fun deleteEvaluasi(id: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFoto(item: SpjFotoProgresEntity)

    @Query("DELETE FROM spj_foto_progres WHERE idFoto = :id")
    suspend fun deleteFoto(id: String)

    @Query("DELETE FROM spj_header WHERE idSpj = :idSpj")
    suspend fun deleteHeader(idSpj: String)
}

@Dao
interface LogDao {
    @Query("SELECT * FROM log_aktivitas ORDER BY id DESC LIMIT 100")
    fun observeRecent(): Flow<List<LogAktivitasEntity>>

    @Insert
    suspend fun insert(log: LogAktivitasEntity)
}
