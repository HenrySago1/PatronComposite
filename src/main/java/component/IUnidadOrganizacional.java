package component;

// La interfaz común para Hojas (Empleado) y Compuestos (Departamento).
public interface IUnidadOrganizacional {
    // Muestra la jerarquía. El cliente siempre llama a este método, sin importar si es Hoja o Compuesto.
    void mostrarDetalles(int nivel); 

    // Calcula el costo salarial (uniforme para Hoja y Compuesto).
    double calcularCosto();
}