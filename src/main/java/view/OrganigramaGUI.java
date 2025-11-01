package view;

import java.awt.BorderLayout;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTree;
import javax.swing.SwingUtilities;
import javax.swing.tree.DefaultMutableTreeNode;
import javax.swing.tree.DefaultTreeModel;
import javax.swing.tree.TreePath;

import component.IUnidadOrganizacional;
import composite.Departamento;
import leaf.Empleado;

public class OrganigramaGUI extends JFrame {
    private JTree tree;
    private DefaultTreeModel treeModel;
    
    // --- Constructor de la GUI ---
    public OrganigramaGUI() {
        setTitle("Patrón Composite: Organigrama Empresarial");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1500, 1400);

        // 1. Inicializar el Modelo de Datos (El Patrón Composite)
        Departamento empresa = crearEstructuraInicial();
        
        // 2. Crear la Estructura Visual del JTree
        DefaultMutableTreeNode rootNode = crearNodosJTree(empresa);
        treeModel = new DefaultTreeModel(rootNode);
        tree = new JTree(treeModel);
        
        // 3. Configurar la Interfaz
        setLayout(new BorderLayout());
        add(new JScrollPane(tree), BorderLayout.CENTER);
        add(crearPanelControl(), BorderLayout.SOUTH);
        
        setVisible(true);
    }
    
    // --- Lógica del Modelo Composite ---
    private Departamento crearEstructuraInicial() {
        // La misma lógica del ejemplo anterior, ¡solo modelo!
        Empleado juan = new Empleado("Juan Pérez", "Desarrollador Senior", 6000);
        Empleado ana = new Empleado("Ana Gómez", "Diseñadora UX", 5500);
        Empleado josue = new Empleado("Josue Ramirez", "Analista de Software", 6500);
        Departamento desarrollo = new Departamento("Desarrollo de Software");
        desarrollo.agregar(ana);
        desarrollo.agregar(josue);
        
        Departamento recurso = new Departamento("Recurso Humano");
        recurso.agregar(juan);
        Departamento empresa = new Departamento("SAGOSOFT S.A.");
        empresa.agregar(new Empleado("Henry Saavedra", "Gerente General", 12000));
        empresa.agregar(desarrollo);
        empresa.agregar(recurso);
        return empresa;
    }

    // --- Adaptación del Modelo Composite al JTree ---
    // Este método toma la estructura COMPOSITE y construye el JTree
    private DefaultMutableTreeNode crearNodosJTree(IUnidadOrganizacional unidad) {
        // El DefaultMutableTreeNode se crea con el objeto del patrón como su "User Object"
        DefaultMutableTreeNode node = new DefaultMutableTreeNode(unidad.toString());

        // Almacenamos el objeto del patrón dentro del nodo visual para poder acceder a sus métodos
        node.setUserObject(unidad); 

        // Si es un Compuesto (Departamento), se llama recursivamente
        if (unidad instanceof Departamento) {
            Departamento dept = (Departamento) unidad;
            // Aquí es donde el Composite revela su estructura interna para la vista
            // Nota: En un Composite purista, no deberíamos tener un método 'getHijos', 
            // pero es necesario para que el JTree pueda construir la vista.
            for (IUnidadOrganizacional hijo : dept.getMiembros()) { // Asumiendo que 'getMiembros' existe en Departamento
                node.add(crearNodosJTree(hijo));
            }
        }
        return node;
    }

    // --- Panel para los Botones de Interacción (Añadir) ---
    private JPanel crearPanelControl() {
        JPanel panel = new JPanel();
        JButton btnAddDept = new JButton("Añadir Departamento");
        JButton btnAddEmp = new JButton("Añadir Empleado");
        JButton btnCalcularCosto = new JButton("Calcular Costo Salarial");
        // Acción para Añadir Departamento
        btnAddDept.addActionListener(e -> agregarUnidad(true));

        // Acción para Añadir Empleado
        btnAddEmp.addActionListener(e -> agregarUnidad(false));

        btnCalcularCosto.addActionListener(e -> calcularCostoSalarial());

        panel.add(btnAddDept);
        panel.add(btnAddEmp);
        panel.add(btnCalcularCosto); 
        return panel;

        // --- Botón de Cálculo ---
    }

    // --- Lógica para Agregar un nuevo componente ---
    private void agregarUnidad(boolean esDepartamento) {
        // 1. Obtener el nodo seleccionado por el usuario en el JTree
        TreePath path = tree.getSelectionPath();
        if (path == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un Departamento para añadir.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        DefaultMutableTreeNode selectedNode = (DefaultMutableTreeNode) path.getLastPathComponent();
        
        // 2. ACCESO AL PATRÓN COMPOSITE: Obtener el objeto del patrón (Departamento o Empleado)
        IUnidadOrganizacional unidadSeleccionada = (IUnidadOrganizacional) selectedNode.getUserObject();

        // 3. COMPROBACIÓN DEL PATRÓN: Solo se puede añadir a un Compuesto (Departamento)
        if (!(unidadSeleccionada instanceof Departamento)) {
            JOptionPane.showMessageDialog(this, "Solo puede añadir a un Departamento (Compuesto).", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        Departamento departamentoPadre = (Departamento) unidadSeleccionada;

        // 4. CREAR EL NUEVO OBJETO (Hoja o Compuesto)
        String nombre = JOptionPane.showInputDialog(this, "Ingrese el nombre:");
        if (nombre == null || nombre.trim().isEmpty()) return;

        IUnidadOrganizacional nuevaUnidad;
        if (esDepartamento) {
            nuevaUnidad = new Departamento(nombre);
        } else {
            String cargo = JOptionPane.showInputDialog(this, "Ingrese el cargo:");
            double salario = Double.parseDouble(JOptionPane.showInputDialog(this, "Ingrese el salario:"));
            nuevaUnidad = new Empleado(nombre, cargo, salario);
        }

        // 5. APLICAR EL PATRÓN: Usar el método 'agregar' del Compuesto (Departamento)
        departamentoPadre.agregar(nuevaUnidad);

        // 6. ACTUALIZAR LA VISTA (JTree): Crear el nuevo nodo visual y notificar al modelo visual
        DefaultMutableTreeNode newNode = new DefaultMutableTreeNode(nuevaUnidad.toString());
        newNode.setUserObject(nuevaUnidad);
        treeModel.insertNodeInto(newNode, selectedNode, selectedNode.getChildCount());
        
        // Expandir el nodo para que se vea el nuevo hijo
        tree.expandPath(path);
    }
    
    // Método principal para iniciar la aplicación
    public static void main(String[] args) {
        SwingUtilities.invokeLater(OrganigramaGUI::new);
    }

    private void calcularCostoSalarial() {
    // Determinar qué unidad está seleccionada (Departamento, Empleado o la Raíz).
    TreePath path = tree.getSelectionPath();
    DefaultMutableTreeNode selectedNode;
    
    // Si no hay nada seleccionado, tomamos la raíz (toda la empresa)
    if (path == null) {
        selectedNode = (DefaultMutableTreeNode) treeModel.getRoot();
        JOptionPane.showMessageDialog(this, 
            "No hay unidad seleccionada. Calculando costo de TODA la empresa.", 
            "Cálculo Total", JOptionPane.INFORMATION_MESSAGE);
    } else {
        selectedNode = (DefaultMutableTreeNode) path.getLastPathComponent();
    }

    // ACCESO AL PATRÓN COMPOSITE: Recuperar el objeto del patrón
    IUnidadOrganizacional unidadSeleccionada = (IUnidadOrganizacional) selectedNode.getUserObject();

    // LLAMADA UNIFORME: El cliente llama al método común (calcularCosto)
    double costo = unidadSeleccionada.calcularCosto();

    // Mostrar el resultado
    String nombreUnidad = unidadSeleccionada.toString();

    JOptionPane.showMessageDialog(this,
        String.format("El costo salarial de '%s' es: $%.2f", nombreUnidad, costo),
        "Cálculo de Nómina",
        JOptionPane.INFORMATION_MESSAGE);
}
}