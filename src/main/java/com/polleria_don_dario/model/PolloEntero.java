package com.polleria_don_dario.model;

import java.util.List;

public class PolloEntero extends PedidoAve implements Rotulable{

    public static final String TIPO = "Pollo entero";
    public static final List<String> CATEGORIA = List.of("Corriente", "Campo", "Organico");

    private static final double RECARGO_ORGANICO = 1200;

    private String categoria;
    private boolean incluyeMenudencia;


    public PolloEntero(String codigo, int idCliente, int idEstado, double pesoKg, double precioKg, String categoria, boolean incluyeMenudencia) {
        super(codigo, idCliente, idEstado, pesoKg, precioKg);
        setCategoria(categoria);
        this.incluyeMenudencia = incluyeMenudencia;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        if(categoria == null || !CATEGORIA.contains(categoria.trim())){
            throw new IllegalArgumentException("Categoria no valida, la categoria debe ser o 'Corriente', 'Campo' u 'Organico'.");
        }
        this.categoria = categoria.trim();
    }

    public boolean isIncluyeMenudencia() {
        return incluyeMenudencia;
    }

    public void setIncluyeMenudencia(boolean incluyeMenudencia) {
        this.incluyeMenudencia = incluyeMenudencia;
    }

    @Override
    public String obtenerRotulo() {
        return getCodigo() + " | Pollo entero: " + categoria
                + " | " + getPesoKg() + " kg"
                + (incluyeMenudencia ? " | Con menudencia" : " | Sin menudencia");
    }

    @Override
    public String getTipo(){
        return TIPO;
    }

    @Override
    public double calcularTotalVenta(){
        double costo = calcularMontoBase();
        if("Organico".equals(categoria)){
            costo += RECARGO_ORGANICO;
        }
        return costo;
    }
}
