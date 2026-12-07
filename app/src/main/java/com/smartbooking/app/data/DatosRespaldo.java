package com.smartbooking.app.data;

import com.smartbooking.app.model.Servicio;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos de respaldo local. Si el backend no responde (por ejemplo, el servidor
 * no esta encendido en el momento), la app igual muestra contenido para que el
 * demo se vea completo.
 */
public class DatosRespaldo {

    public static List<Servicio> servicios() {
        List<Servicio> lista = new ArrayList<>();
        lista.add(new Servicio(1, "Corte de pelo", "Corte clasico y moderno", 30, 5000));
        lista.add(new Servicio(2, "Consulta general", "Consulta medica general", 20, 8000));
        lista.add(new Servicio(3, "Manicura", "Esmaltado y cuidado de unas", 45, 4000));
        lista.add(new Servicio(4, "Masaje relajante", "Masaje descontracturante", 60, 10000));
        lista.add(new Servicio(5, "Clase de ingles", "Clase particular de ingles", 60, 7000));
        return lista;
    }
}

