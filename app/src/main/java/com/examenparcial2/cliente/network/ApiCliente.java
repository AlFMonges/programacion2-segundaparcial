package com.examenparcial2.cliente.network;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Url;

public interface ApiCliente {

    @Multipart
    @POST
    Call<ResponseBody> enviarFormulario(
            @Url String url,
            @Part("datos") RequestBody datosJson,
            @Part MultipartBody.Part fotoCasa1,
            @Part MultipartBody.Part fotoCasa2,
            @Part MultipartBody.Part fotoCasa3
    );

    @POST
    Call<ResponseBody> enviarLogs(@Url String url, @Body RequestBody logs);

    @Multipart
    @POST
    Call<ResponseBody> enviarArchivos(
            @Url String url,
            @Part("ci") RequestBody ci,
            @Part MultipartBody.Part archivo
    );
}
