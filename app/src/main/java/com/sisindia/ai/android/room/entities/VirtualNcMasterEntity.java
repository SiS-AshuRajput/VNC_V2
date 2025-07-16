package com.sisindia.ai.android.room.entities;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

import org.parceler.Parcel;

/**
 * Created by Ashu Rajput on 19/06/2025.
 */
@Parcel
@Entity
public class VirtualNcMasterEntity {

    @PrimaryKey
    @SerializedName("id")
    public int id;

    @SerializedName("questionName")
    public String questionEnglish;

    @SerializedName("questionHindi")
    public String questionHindi;

    @SerializedName("questionDescription")
    public String questionDescription;

    @SerializedName("questionConfig")
    public String questionConfig;

    @SerializedName("isMandatory")
    public boolean isMandatory;

    @SerializedName("isActive")
    public boolean isActive;

    @SerializedName("createdDateTime")
    public String createdDateTime;

    @SerializedName("updatedDateTime")
    public String updatedDateTime;

    public VirtualNcMasterEntity() {
    }
}
