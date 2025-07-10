package com.sisindia.ai.android.rest

import com.sisindia.ai.android.uimodels.vnc.VirtualNcFileResponseMO
import io.reactivex.Completable
import io.reactivex.Single
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.HeaderMap
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Url

/**
 * Created by Ashu Rajput on 4/14/2020.
 */
interface AttachmentUploadAPI {

    //    @Deprecated("Use uploadFileWithHeader")
//    @Headers("x-ms-blob-type: BlockBlob", "Content-Length: 0")


    /*@Multipart
    @PUT
    fun uploadFileWithHeader(@HeaderMap headers: Map<String, @JvmSuppressWildcards Any>,
        @Url completeURl: String?, @Part filePart: MultipartBody.Part?): Completable?*/

    @PUT
    fun uploadFileWithHeader(@HeaderMap headers: Map<String, @JvmSuppressWildcards Any>,
                             @Url completeURl: String?, @Body filePart: RequestBody?): Completable?
}