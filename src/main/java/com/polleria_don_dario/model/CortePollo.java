package com.polleria_don_dario.model;

import java.util.List;

public class CortePollo extends PedidoAve implements Rotulable{

    public static final String TIPO = "Corte de pollo";
    public static final List<String> CORTE = List.of("Pechuga", "Trutro", "Alitas");

    private static final double RECARGO_DESHUESO = 700;

    private String corte;
    private boolean deshuesado;

    public CortePollo(String codigo, int idCliente, int idEstado, double pesoKg, double precioKg, String corte, boolean deshuesado) {
        super(codigo, idCliente, idEstado, pesoKg, precioKg);
        setCorte(corte);
        this.deshuesado = deshuesado;
    }

    public String getCorte() {
        return corte;
    }

    public void setCorte(String corte) {
        if(corte == null || !CORTE.contains(corte.trim())){
            throw new IllegalArgumentException("Tipo de corte no valido, la categoria debe ser o 'Pechuga', 'Trutro' o 'Alitas'.");
        }
        this.corte = corte.trim();
    }

    public boolean isDeshuesado() {
        return deshuesado;
    }

    public void setDeshuesado(boolean deshuesado) {
        this.deshuesado = deshuesado;
    }

    @Override
    public String obtenerRotulo() {
        return getCodigo() + " | Corte de pollo: " + corte
                + " | " + getPesoKg() + " kg"
                + (deshuesado ? " | Deshuesado" : " | Con hueso");
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularTotalVenta(){
        double costo = calcularMontoBase();
        if(deshuesado){
            costo += RECARGO_DESHUESO;
        }
        return costo;
    }
}
