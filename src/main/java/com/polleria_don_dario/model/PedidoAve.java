package com.polleria_don_dario.model;

import java.util.List;

public abstract class PedidoAve {

    public static final List<String> ESTADO = List.of("Recibido", "En preparacion", "Listo", "Entregado");
    public static final double PESO_MINIMO = 0.01;
    public static final double PESO_MAXIMO = 100.0;
    public static final int PRECIO_MINIMO = 1;
    public static final int PRECIO_MAXIMO = 50000;

    private int id;
    private String codigo;
    private double pesoKg;
    private double precioKg;

    protected PedidoAve(String codigo, double pesoKg, double precioKg) {
        setCodigo(codigo);
        setPesoKg(pesoKg);
        setPrecioKg(precioKg);
    }
    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        this.id = id;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El código no puede estar vacío.");
        }
        this.codigo = codigo.trim();
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg < PESO_MINIMO || pesoKg > PESO_MAXIMO) {
            throw new IllegalArgumentException("El peso en kg debe ser mayor a 0.");
        }
        this.pesoKg = pesoKg;
    }

    public double getPrecioKg() {
        return precioKg;
    }
    public void setPrecioKg(double precioKg) {
        if (precioKg < PRECIO_MINIMO || precioKg > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio por kg debe ser mayor a 0.");
        }
        this.precioKg = precioKg;
    }

    public double calcularMontoBase() {
        return pesoKg * precioKg;
    }

    public abstract String getTipo();

    public abstract double calcularTotalVenta();
}
