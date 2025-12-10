import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

public class SistemaSubastas {

    // --- ESTRUCTURAS DE DATOS GLOBALES (Requerimiento 1 y 3) ---
    
    // 1. Tablas Hash (Diccionarios) para almacenamiento principal
    private static Map<String, Usuario> usuarios = new HashMap<>();
    private static Map<String, Producto> productos = new HashMap<>();
    private static Map<String, Subasta> subastas = new HashMap<>();
    
    // Scanner para entrada de datos
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        // Datos de prueba precargados (Opcional, para no empezar de cero)
        precargarDatos();

        boolean salir = false;
        while (!salir) {
            mostrarMenuPrincipal();
            int opcion = leerEntero();
            
            switch (opcion) {
                case 1: menuGestionUsuariosProductos(); break;
                case 2: menuGestionSubastas(); break;
                case 3: menuGestionOfertas(); break;
                case 4: menuRecomendaciones(); break;
                case 5: menuReportes(); break; // Requerimiento 5
                case 6: salir = true; break;
                default: System.out.println("Opción no válida.");
            }
        }
        System.out.println("Saliendo del sistema...");
    }

    // --- CLASES DE ENTIDAD (Modelos) ---

    // Clase Usuario
    static class Usuario {
        String idUsuario;
        String nombre;
        // Requerimiento 4: Conjuntos (Intereses)
        Set<String> intereses = new HashSet<>(); 
        List<String> historialCompras = new ArrayList<>(); // Para reportes

        public Usuario(String id, String nombre) {
            this.idUsuario = id;
            this.nombre = nombre;
        }
    }

    // Clase Producto
    static class Producto {
        String idProducto;
        String nombre;
        String descripcion;
        double precioBase;
        // Requerimiento 4: Conjuntos (Categorías/Etiquetas)
        Set<String> categorias = new HashSet<>();

        public Producto(String id, String nombre, String descripcion, double precioBase) {
            this.idProducto = id;
            this.nombre = nombre;
            this.descripcion = descripcion;
            this.precioBase = precioBase;
        }
    }

    // Clase Oferta (Para el Montículo)
    static class Oferta implements Comparable<Oferta> {
        String idUsuario;
        double monto;
        LocalDateTime fechaHora;

        public Oferta(String idUsuario, double monto) {
            this.idUsuario = idUsuario;
            this.monto = monto;
            this.fechaHora = LocalDateTime.now();
        }

        // Requerimiento 2: Criterio de ordenamiento para el Heap
        // 1. Mayor monto primero.
        // 2. Si montos iguales, fecha más antigua primero (quien ofertó primero gana).
        @Override
        public int compareTo(Oferta otra) {
            // Invertimos para Max-Heap (Java PriorityQueue es Min-Heap por defecto)
            int comparacionMonto = Double.compare(otra.monto, this.monto);
            if (comparacionMonto != 0) {
                return comparacionMonto;
            }
            return this.fechaHora.compareTo(otra.fechaHora);
        }

        @Override
        public String toString() {
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm:ss");
            return "Usuario: " + idUsuario + " | Monto: $" + monto + " | Hora: " + fechaHora.format(formatter);
        }
    }

    // Clase Subasta
    static class Subasta {
        String idSubasta;
        String idProducto; // Relación con producto
        boolean activa;
        
        // Requerimiento 2: Montículo (Heap) de ofertas
        PriorityQueue<Oferta> ofertas; 

        public Subasta(String idSubasta, String idProducto) {
            this.idSubasta = idSubasta;
            this.idProducto = idProducto;
            this.activa = true;
            this.ofertas = new PriorityQueue<>(); // Usa el compareTo definido en Oferta
        }
    }

    // --- LÓGICA DEL MENÚ ---

    private static void mostrarMenuPrincipal() {
        System.out.println("\n--- SISTEMA DE SUBASTAS ---");
        System.out.println("1. Gestión de Usuarios y Productos");
        System.out.println("2. Gestión de Subastas");
        System.out.println("3. Gestión de Ofertas");
        System.out.println("4. Recomendaciones");
        System.out.println("5. Reportes");
        System.out.println("6. Salir");
        System.out.print("Seleccione una opción: ");
    }

    // 1. Gestión de Usuarios y Productos
    private static void menuGestionUsuariosProductos() {
        System.out.println("\n--- Usuarios y Productos ---");
        System.out.println("1. Registrar Usuario");
        System.out.println("2. Registrar Producto y Crear Subasta");
        System.out.println("3. Consultar Producto por ID");
        System.out.print("Opción: ");
        int op = leerEntero();

        switch (op) {
            case 1:
                System.out.print("ID Usuario: "); String idU = scanner.nextLine();
                System.out.print("Nombre: "); String nom = scanner.nextLine();
                Usuario u = new Usuario(idU, nom);
                System.out.print("Ingrese intereses separados por coma (ej: consolas,pc): ");
                String[] ints = scanner.nextLine().split(",");
                for(String i : ints) u.intereses.add(i.trim().toLowerCase());
                usuarios.put(idU, u);
                System.out.println("Usuario registrado.");
                break;
            case 2:
                System.out.print("ID Producto: "); String idP = scanner.nextLine();
                System.out.print("Nombre Producto: "); String nomP = scanner.nextLine();
                System.out.print("Descripción: "); String desc = scanner.nextLine();
                System.out.print("Precio Base: "); double precio = leerDouble();
                Producto p = new Producto(idP, nomP, desc, precio);
                
                System.out.print("Ingrese categorías separadas por coma (ej: gaming,retro): ");
                String[] cats = scanner.nextLine().split(",");
                for(String c : cats) p.categorias.add(c.trim().toLowerCase());
                
                productos.put(idP, p);

                // Crear subasta automáticamente
                String idS = "SUB-" + idP; // ID subasta derivado del producto
                Subasta s = new Subasta(idS, idP);
                subastas.put(idS, s);
                System.out.println("Producto registrado y Subasta " + idS + " creada.");
                break;
            case 3:
                System.out.print("Ingrese ID Producto: ");
                Producto prod = productos.get(scanner.nextLine());
                if (prod != null) {
                    System.out.println("Producto: " + prod.nombre + " | " + prod.descripcion + " | Base: $" + prod.precioBase);
                } else {
                    System.out.println("Producto no encontrado.");
                }
                break;
        }
    }

    // 2. Gestión de Subastas
    private static void menuGestionSubastas() {
        System.out.println("\n--- Gestión de Subastas ---");
        System.out.println("1. Listar subastas activas");
        System.out.println("2. Consultar detalles de subasta");
        System.out.println("3. Cerrar subasta (Determinar ganador)");
        System.out.print("Opción: ");
        int op = leerEntero();

        switch (op) {
            case 1:
                System.out.println("Subastas Activas:");
                for (Subasta s : subastas.values()) {
                    if (s.activa) {
                        Producto p = productos.get(s.idProducto);
                        System.out.println("- ID: " + s.idSubasta + " | Producto: " + p.nombre + " | Ofertas: " + s.ofertas.size());
                    }
                }
                break;
            case 2:
                System.out.print("Ingrese ID Subasta: ");
                Subasta s = subastas.get(scanner.nextLine());
                if (s != null) {
                    Producto p = productos.get(s.idProducto);
                    System.out.println("Producto: " + p.nombre);
                    System.out.println("Estado: " + (s.activa ? "Activa" : "Cerrada"));
                    Oferta mejor = s.ofertas.peek(); // CONSULTA HEAP (Peek)
                    if (mejor != null) {
                        System.out.println("Mejor oferta actual: " + mejor);
                    } else {
                        System.out.println("No hay ofertas aún.");
                    }
                }
                break;
            case 3:
                System.out.print("Ingrese ID Subasta a cerrar: ");
                Subasta sCerrar = subastas.get(scanner.nextLine());
                if (sCerrar != null && sCerrar.activa) {
                    sCerrar.activa = false;
                    System.out.println("Subasta cerrada.");
                    
                    // EXTRAER GANADOR DEL HEAP
                    Oferta ganadora = sCerrar.ofertas.peek(); 
                    if (ganadora != null) {
                        System.out.println("GANADOR: " + ganadora.idUsuario + " con $" + ganadora.monto);
                        // Registrar en historial del usuario
                        Usuario uGanador = usuarios.get(ganadora.idUsuario);
                        if(uGanador != null) uGanador.historialCompras.add(sCerrar.idProducto);
                    } else {
                        System.out.println("La subasta cerró sin ofertas.");
                    }
                } else {
                    System.out.println("Subasta no encontrada o ya cerrada.");
                }
                break;
        }
    }

    // 3. Gestión de Ofertas
    private static void menuGestionOfertas() {
        System.out.println("\n--- Realizar Oferta ---");
        System.out.print("ID Usuario: "); String idU = scanner.nextLine();
        if (!usuarios.containsKey(idU)) { System.out.println("Usuario no existe."); return; }

        System.out.print("ID Subasta: "); String idS = scanner.nextLine();
        Subasta s = subastas.get(idS);
        
        if (s != null && s.activa) {
            Producto p = productos.get(s.idProducto);
            System.out.print("Monto a ofertar (Base $" + p.precioBase + "): ");
            double monto = leerDouble();

            // Validaciones básicas
            if (monto < p.precioBase) {
                System.out.println("Error: La oferta es menor al precio base.");
                return;
            }
            if (!s.ofertas.isEmpty() && monto <= s.ofertas.peek().monto) {
                System.out.println("Error: Debe superar la oferta más alta actual ($" + s.ofertas.peek().monto + ")");
                return;
            }

            // INSERTAR EN HEAP
            s.ofertas.add(new Oferta(idU, monto));
            System.out.println("Oferta registrada exitosamente.");
            
            // Requerimiento 3.2: Mostrar mejor oferta inmediatamente
            System.out.println("La oferta líder ahora es: " + s.ofertas.peek().monto);

        } else {
            System.out.println("Subasta no válida o cerrada.");
        }
    }

    // 4. Recomendaciones (Uso de Conjuntos)
    private static void menuRecomendaciones() {
        System.out.println("\n--- Recomendaciones ---");
        System.out.print("Ingrese ID Usuario: ");
        Usuario u = usuarios.get(scanner.nextLine());
        
        if (u == null) { System.out.println("Usuario no encontrado."); return; }
        
        System.out.println("Subastas recomendadas para tus intereses (" + u.intereses + "):");
        
        boolean hayRecomendacion = false;
        for (Subasta s : subastas.values()) {
            if (!s.activa) continue;
            
            Producto p = productos.get(s.idProducto);
            // Intersección de conjuntos: verificamos si comparten alguna etiqueta
            Set<String> interseccion = new HashSet<>(p.categorias);
            interseccion.retainAll(u.intereses); // Mantiene solo los elementos comunes
            
            if (!interseccion.isEmpty()) {
                System.out.println("- Subasta " + s.idSubasta + ": " + p.nombre + " (Matches: " + interseccion + ")");
                hayRecomendacion = true;
            }
        }
        
        if (!hayRecomendacion) System.out.println("No hay subastas activas que coincidan con tus intereses.");
    }

    // 5. Reportes
    private static void menuReportes() {
        System.out.println("\n--- Reportes ---");
        System.out.println("1. Historial de compras de un usuario");
        System.out.println("2. Productos con más ofertas (Popularidad)");
        int op = leerEntero();
        
        if (op == 1) {
            System.out.print("ID Usuario: ");
            Usuario u = usuarios.get(scanner.nextLine());
            if (u != null) {
                System.out.println("Compras ganadas por " + u.nombre + ":");
                for (String prodId : u.historialCompras) {
                    Producto p = productos.get(prodId);
                    System.out.println("- " + p.nombre);
                }
            }
        } else if (op == 2) {
            System.out.println("Productos populares (por cantidad de ofertas):");
            // Iteramos subastas para ver el tamaño de su heap
            for (Subasta s : subastas.values()) {
                Producto p = productos.get(s.idProducto);
                System.out.println("- " + p.nombre + ": " + s.ofertas.size() + " ofertas.");
            }
        }
    }

    // Métodos auxiliares
    private static int leerEntero() {
        try {
            return Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            return -1;
        }
    }
    
    private static double leerDouble() {
        try {
            return Double.parseDouble(scanner.nextLine());
        } catch (NumberFormatException e) {
            return 0.0;
        }
    }

    private static void precargarDatos() {
        // Usuario demo
        Usuario u1 = new Usuario("u1", "Juan Perez");
        u1.intereses.add("electronica"); u1.intereses.add("consolas");
        usuarios.put("u1", u1);
        
        Usuario u2 = new Usuario("u2", "Maria Lopez");
        u2.intereses.add("hogar");
        usuarios.put("u2", u2);

        // Producto demo
        Producto p1 = new Producto("p1", "Nintendo Switch", "Consola hibrida", 5000);
        p1.categorias.add("electronica"); p1.categorias.add("consolas");
        productos.put("p1", p1);
        
        // Subasta demo
        Subasta s1 = new Subasta("sub1", "p1");
        subastas.put("sub1", s1);
    }
}