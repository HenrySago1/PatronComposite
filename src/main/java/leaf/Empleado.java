package leaf;

import component.IUnidadOrganizacional;

// La Hoja: La unidad más pequeña sin hijos.
public class Empleado implements IUnidadOrganizacional {
    private String nombre;
    private String cargo;
    private double salario;

    public Empleado(String nombre, String cargo, double salario) {
        this.nombre = nombre;
        this.cargo = cargo;
        this.salario = salario;
    }

    @Override
    public void mostrarDetalles(int nivel) {
        // String indent = "  ".repeat(nivel);
        // System.out.println(indent + " Empleado: " + nombre + " (" + cargo + ")");
    }

    @Override
    public double calcularCosto() {
        return salario;
    }
}