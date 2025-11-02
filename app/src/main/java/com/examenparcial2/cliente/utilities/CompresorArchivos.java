package com.examenparcial2.cliente.utilities;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.util.List;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

public class CompresorArchivos {

    private static final int BUFFER = 2048;

    public static File comprimir(String rutaZip, List<String> rutasArchivos) throws Exception {
        ZipOutputStream zos = new ZipOutputStream(new FileOutputStream(rutaZip));
        byte[] data = new byte[BUFFER];

        for (String ruta : rutasArchivos) {
            File archivo = new File(ruta);
            if (archivo.exists()) {
                FileInputStream fis = new FileInputStream(archivo);
                BufferedInputStream bis = new BufferedInputStream(fis, BUFFER);
                ZipEntry entry = new ZipEntry(archivo.getName());
                zos.putNextEntry(entry);

                int count;
                while ((count = bis.read(data, 0, BUFFER)) != -1) {
                    zos.write(data, 0, count);
                }
                bis.close();
                fis.close();
            }
        }
        zos.close();
        return new File(rutaZip);
    }
}
