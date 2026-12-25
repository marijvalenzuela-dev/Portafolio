package servicio;

import java.util.function.Consumer;

public class PrestamoTask implements Runnable{

    private final PrestamoService servicio;
    private final int idEstudiante;
    private final int idLibro;
    private final int dias;
    private final Consumer<String> alExito;
    private final Consumer<String> alError;

    public PrestamoTask (PrestamoService servicio, int idEstudiante ,int idLibro, int dias,
                         Consumer<String> alExito,Consumer<String> alError ){
        this.servicio = servicio;
        this.idEstudiante = idEstudiante;
        this.idLibro = idLibro;
        this.dias = dias;
        this.alExito = alExito;
        this.alError = alError;
    }

    @Override
    public void run (){
        String hilo = Thread.currentThread().getName();
        try{
            servicio.registrarPrestamo (idEstudiante,idLibro,dias);
            alExito.accept("["+hilo+"] Préstamo registrado_ estudiante"+ idEstudiante + "libro"+ idLibro);
        } catch (Exception e){
            alError.accept("["+ hilo+ "] No se puedo registrar:"+ e.getMessage());
        }
    }
}
