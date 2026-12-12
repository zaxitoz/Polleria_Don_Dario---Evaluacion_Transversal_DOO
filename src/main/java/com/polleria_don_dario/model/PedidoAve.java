package com.polleria_don_dario.model;

import java.util.List;

public abstract class PedidoAve {

    public static final List<String> ESTADO = List.of("Recibido", "En preparacion", "Listo", "Entregado");
    public static final double PESO_MINIMO = 0.01;
    public static final double PESO_MAXIMO = 100.0;
    public static final int PRECIO_MINIMO = 1;
    public static final int PRECIO_MAXIMO = 999999;

    private int id;
    private String codigo;
    private int idCliente;
    private int idEstado;
    private double pesoKg;
    private double precioKg;

    protected PedidoAve(String codigo, int idCliente, int idEstado, double pesoKg, double precioKg) {
        setCodigo(codigo);
        setIdCliente(idCliente);
        setIdEstado(idEstado);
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

    public int getIdCliente() {
        return idCliente;
    }

    public void setIdCliente(int idCliente) {
        if (idCliente <= 0) {
            throw new IllegalArgumentException("Debe seleccionar un cliente.");
        }
        this.idCliente = idCliente;
    }


    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        if (idEstado < 1 || idEstado > ESTADO.size()) {
            throw new IllegalArgumentException("Estado no válido.");
        }
        this.idEstado = idEstado;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(double pesoKg) {
        if (pesoKg <= 0) {
            throw new IllegalArgumentException("El peso en kg debe ser mayor a 0.");
        }
        if (pesoKg < PESO_MINIMO || pesoKg > PESO_MAXIMO) {
            throw new IllegalArgumentException("El peso en kg debe estar entre " + PESO_MINIMO + " y " + PESO_MAXIMO + ".");
        }
        this.pesoKg = pesoKg;
    }

    public double getPrecioKg() {
        return precioKg;
    }
    public void setPrecioKg(double precioKg) {
        if (precioKg <= 0) {
            throw new IllegalArgumentException("El precio por kg debe ser mayor a 0.");
        }
        if (precioKg < PRECIO_MINIMO || precioKg > PRECIO_MAXIMO) {
            throw new IllegalArgumentException("El precio por kg debe estar entre " + PRECIO_MINIMO + " y " + PRECIO_MAXIMO + ".");
        }
        this.precioKg = precioKg;
    }

    public double calcularMontoBase() {
        return pesoKg * precioKg;
    }

    public abstract String getTipo();

    public abstract double calcularTotalVenta();
}