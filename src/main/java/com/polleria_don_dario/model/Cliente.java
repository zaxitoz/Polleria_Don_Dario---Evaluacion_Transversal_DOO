package com.polleria_don_dario.model;

import java.util.regex.Pattern;

public class Cliente {

    private static final Pattern FORMATO_TELEFONO = Pattern.compile("^\\d{9}$");

    private int id;
    private String rut;
    private String nombre;
    private String telefono;

    public Cliente(int id, String rut, String nombre, String telefono) {
        this.id = id;
        this.rut = rut;
        this.nombre = nombre;
        this.telefono = telefono;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador del cliente no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT no puede estar vacío.");
        }

        // Quitar puntos, espacios y guiones; normalizar 'k' a 'K'
        String limpio = rut.replace(".", "")
                .replace("-", "")
                .replace(" ", "")
                .trim()
                .toUpperCase();

        // Validar 7 u 8 dígitos de cuerpo más un dígito verificador (de 0 a 9 o K)
        if (!limpio.matches("\\d{7,8}[0-9K]")) {
            throw new IllegalArgumentException("Formato de RUT inválido. Ejemplo: 12345679-9");
        }

        String cuerpo = limpio.substring(0, limpio.length() - 1);
        String dv = limpio.substring(limpio.length() - 1);

        this.rut = cuerpo + "-" + dv;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre completo del cliente no puede estar vacío.");
        }
        this.nombre = nombre;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono no puede estar vacío.");
        }
        if (!FORMATO_TELEFONO.matcher(telefono.trim()).matches()) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono;
    }
}
