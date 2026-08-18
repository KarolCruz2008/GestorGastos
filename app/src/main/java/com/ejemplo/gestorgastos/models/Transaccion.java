package com.ejemplo.gestorgastos.models;

public class Transaccion {
    private String id;
    private String concepto;
    private double monto;
    private String tipo;

    // 1. CONSTRUCTOR VACÍO (Requisito indispensable para Firebase)
    public Transaccion() {
    }

    // 2. CONSTRUCTOR CON PARÁMETROS
    public Transaccion(String id, String concepto, double monto, String tipo) {
        this.id = id;
        this.concepto = concepto;
        this.monto = monto;
        this.tipo = tipo;
    }

    // 3. GETTERS Y SETTERS (Especialmente getId() y setId())
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getConcepto() {
        return concepto;
    }

    public void setConcepto(String concepto) {
        this.concepto = concepto;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}