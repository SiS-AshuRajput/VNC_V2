package com.sisindia.ai.android.room.dao

import androidx.room.Dao
import androidx.room.Query
import com.sisindia.ai.android.room.BaseDao
import com.sisindia.ai.android.room.entities.VirtualNcMasterEntity
import io.reactivex.Single

/**
 * Created by Ashu Rajput on 19/06/2025.
 */
@Dao
abstract class VirtualNcDao : BaseDao<VirtualNcMasterEntity> {

    @Query("SELECT * from VirtualNcMasterEntity where id=:id")
    abstract fun fetchVNcQuestion(id: Int): Single<VirtualNcMasterEntity>

    @Query("DELETE FROM VirtualNcMasterEntity")
    abstract fun deleteVNCEntity(): Single<Int>

}