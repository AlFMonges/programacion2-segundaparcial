package com.examenparcial2.cliente.utilities;

import android.content.Context;
import android.net.Uri;
import android.provider.MediaStore;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class ConvertidorImagen {

    // Convierte File en MultipartBody.Part
    public static MultipartBody.Part archivoAUpload(String nombreCampo, File file) {
        RequestBody requestFile = RequestBody.create(file, MediaType.parse("image/*"));
        return MultipartBody.Part.createFormData(nombreCampo, file.getName(), requestFile);
    }

    // Copia contenido de Uri a File (opcional si quieres trabajar con Uri)
    public static File copiarUriAFile(Context context, Uri uri, String nombreArchivo) throws Exception {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        File fichero = new File(context.getCacheDir(), nombreArchivo);
        OutputStream outputStream = new FileOutputStream(fichero);

        byte[] buf = new byte[8192];
        int len;
        while ((len = inputStream.read(buf)) > 0) {
            outputStream.write(buf, 0, len);
        }
        outputStream.close();
        inputStream.close();
        return fichero;
    }
}
