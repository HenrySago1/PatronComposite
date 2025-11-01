package composite;

import java.util.ArrayList;
import java.util.List;

import component.IUnidadOrganizacional;

// El Compuesto: Contiene Hojas y otros Compuestos.
public class Departamento implements IUnidadOrganizacional {
    private String nombre;
    private List<IUnidadOrganizacional> miembros = new ArrayList<>();

    public Departamento(String nombre) {
        this.nombre = nombre;
    }

    // Método de gestión de hijos (propio del Compuesto)
    public void agregar(IUnidadOrganizacional unidad) {
        miembros.add(unidad);
    }
    public List<IUnidadOrganizacional> getMiembros() {
        return miembros;
    }
    @Override
    public String toString() {
        return "Departamento: " + nombre; // Esto ayuda a JTree a mostrar el nombre
    }

    @Override
    public void mostrarDetalles(int nivel) {
        // String indent = "  ".repeat(nivel);
        // System.out.println(indent + " Departamento: " + nombre);
        
        // **Operación Clave:** Llama recursivamente a sus hijos.
        for (IUnidadOrganizacional miembro : miembros) {
            miembro.mostrarDetalles(nivel + 1);
        }
    }

    @Override
    public double calcularCosto() {
        double costoTotal = 0;
        // **Operación Clave:** Suma los costos de todos sus hijos (recursivamente).
        for (IUnidadOrganizacional miembro : miembros) {
            costoTotal += miembro.calcularCosto();
        }
        return costoTotal;
    }
}