package bot;

// ============================================================
//  LogicaBot.java  ->  ESTE ES EL ARCHIVO DEL ALUMNO
//  Aquí va la lógica de tu bot. Por ahora hace lo más simple:
//  recibe un mensaje y responde con ese mismo mensaje.
//  En clase vamos a crecerlo desde aquí.
// ============================================================


public class LogicaBot {

    String[] nombres = new String[30];
    double[] precios = new double[30];
    int[] existencias = new int[30];
    int contador = 0;
    String estado = "INICIO";
    String nombreTemp = "";
    double precioTemp = 0;
    int posVenta = -1;

    public String responder(String mensaje) {
        mensaje = mensaje.trim();

        if (estado.equals("INICIO")) {
            estado = "MENU";
            return presentacion() + "\n\n" + menu();
        }

        if (estado.equals("SALIDA")) {
            if (mensaje.equalsIgnoreCase("hola") || mensaje.equalsIgnoreCase("menu") || mensaje.equalsIgnoreCase("menú") || mensaje.equals("/start")) {
                estado = "MENU";
                return menu();
            }
            return "HASTA LUEGO, ESCRIBA hola PARA VOLVER.";
        }

        if (mensaje.equalsIgnoreCase("cancelar")) {
            estado = "MENU";
            nombreTemp = "";
            precioTemp = 0;
            posVenta = -1;
            return "OPERACION CANCELADA.\n\n" + menu();
        }

        if (estado.equals("MENU") && (mensaje.equalsIgnoreCase("hola") || mensaje.equalsIgnoreCase("menu") || mensaje.equalsIgnoreCase("menú") || mensaje.equals("/start"))) {
            return menu();
        }

        if (estado.equals("AGREGAR_NOMBRE")) {
            if (mensaje.isEmpty()) {
                return "NOMBRE INVALIDO. ESCRIBA UN NOMBRE (#cancelar#, para volver)";
            }
            try {
                Double.parseDouble(mensaje);
                return "NOMBRE INVALIDO, NO PUEDE SER UN NUMERO. (#cancelar#, para volver)";
            } catch (NumberFormatException e) {
            }
            for (int i = 0; i < contador; i++) {
                if (nombres[i].equalsIgnoreCase(mensaje)) {
                    return "ESE PRODUCTO YA ESTA REGISTRADO. ESCRIBA OTRO NOMBRE (#cancelar#, para volver)";
                }
            }
            nombreTemp = mensaje;
            estado = "AGREGAR_PRECIO";
            return "INGRESE PRECIO DEL PRODUCTO: (#cancelar#, para volver)";
        }

        if (estado.equals("AGREGAR_PRECIO")) {
            try {
                double valor = Double.parseDouble(mensaje);
                if (valor > 0) {
                    precioTemp = valor;
                    estado = "AGREGAR_EXISTENCIA";
                    return "EXISTENCIA: (#cancelar#, para volver)";
                }
                return "PRECIO INVALIDO";

            } catch (NumberFormatException e) {
                return "NO ES UN NUMERO";
            }
        }

        if (estado.equals("AGREGAR_EXISTENCIA")) {
            try {
                int cantidad = Integer.parseInt(mensaje);
                if (cantidad >= 0) {
                    nombres[contador] = nombreTemp;
                    precios[contador] = precioTemp;
                    existencias[contador] = cantidad;
                    contador++;
                    estado = "MENU";
                    return "PRODUCTO AGREGADO.\n\n" + menu();
                }
                return "LA EXISTENCIA NO PUEDE SER NEGATIVA";
            } catch (NumberFormatException e) {
                return "ESCRIBA NUMERO ENTERO";
            }
        }

        if (estado.equals("BUSCAR")) {
            for (int i = 0; i < contador; i++) {
                if (nombres[i].equalsIgnoreCase(mensaje)) {
                    estado = "MENU";
                    return "PRECIO: $" + precios[i] + " - EXISTENCIA: " + existencias[i] + "\n\n" + menu();
                }
            }
            estado = "MENU";
            return "NO ESTA REGISTRADO\n\n" + menu();
        }

        if (estado.equals("VENDER_NOMBRE")) {
            for (int i = 0; i < contador; i++) {
                if (nombres[i].equalsIgnoreCase(mensaje)) {
                    posVenta = i;
                    estado = "VENDER_CANTIDAD";
                    return "CUANTAS PIEZAS: (#cancelar#, para volver)";
                }
            }
            estado = "MENU";
            return "PRODUCTO NO REGISTRADO\n\n" + menu();
        }

        if (estado.equals("VENDER_CANTIDAD")) {
            try {
                int cant = Integer.parseInt(mensaje);
                if (cant <= 0) {
                    return "CANTIDAD INVALIDA";
                }
                if (cant > existencias[posVenta]) {
                    return "SOLO QUEDAN " + existencias[posVenta] + ". ESCRIBA OTRA CANTIDAD (#cancelar#, para volver)";
                }
                existencias[posVenta] = existencias[posVenta] - cant;
                estado = "MENU";
                return "VENTA REALIZADA! QUEDAN: " + existencias[posVenta] + "\n\n" + menu();

            } catch (NumberFormatException e) {
                return "INGRESE SOLO NUMEROS ENTEROS";
            }
        }

        if (estado.equals("MENU") && mensaje.equals("1")) {
            if (contador >= 30) {
                return "NO CABEN MAS.\n\n" + menu();
            }
            estado = "AGREGAR_NOMBRE";
            return "¿CUÁL ES EL NOMBRE DEL PRODUCTO? (#cancelar#, para volver)";
        }

        if (estado.equals("MENU") && mensaje.equals("2")) {
            return mostrar() + "\n\n" + menu();
        }

        if (estado.equals("MENU") && mensaje.equals("3")) {
            estado = "BUSCAR";
            return "¿QUÉ PRODUCTO BUSCAS? (#cancelar#, para volver)";
        }

        if (estado.equals("MENU") && mensaje.equals("4")) {
            estado = "VENDER_NOMBRE";
            return "¿QUÉ PRODUCTO VENDES? (#cancelar#, para volver)";
        }

        if (estado.equals("MENU") && mensaje.equals("5")) {
            return reporte() + "\n\n" + menu();
        }

        if (estado.equals("MENU") && mensaje.equals("6")) {
            estado = "SALIDA";
            return "HASTA LUEGO, ESCRIBE hola PARA VOLVER.";
        }

        return "NUMERO INVALIDO. INGRESE UN NUMERO DEL 1 AL 6, O ESCRIBA hola.";
    }

    private String presentacion() {
        return "¡HOLA! SOY INVENTABOT\n\n"
                + "Sirvo para controlar el inventario de tu tienda: llevar el registro de tus productos, "
                + "sus precios, cuántas piezas te quedan y registrar tus ventas.\n\n"
                + "Cómo se usa:\n"
                + "- Escribe el NÚMERO de la opción que quieras.\n"
                + "- Escribe cancelar en cualquier momento para volver al menú.\n"
                + "- Escribe hola para ver el menú otra vez.";
    }

    private String menu() {
        return "Menú:\n1. Agregar producto.\n" + "2. Mostrar inventario.\n3. Buscar producto.\n" + "4. Vender.\n5. Reporte.\n" + "6. Salir.";
    }

    private String mostrar() {
        if (contador == 0) {
            return "Inventario vacio";
        }

        String lista = "";
        for (int i = 0; i < contador; i++) {
            lista = lista + (i + 1) + ". " + nombres[i] + "- $" + precios[i] + "- Existencia: " + existencias[i] + "\n";
        }
        return lista;
    }

    private String reporte() {
        if (contador == 0) {
            return "INVENTARIO VACIO";
        }
        double total = 0;
        int masCaro = 0;
        for (int i = 0; i < contador; i++) {
            total = total + precios[i] * existencias[i];

            if (precios[i] > precios[masCaro]) {
                masCaro = i;
            }
        }
        return "VALOR TOTAL: $" + total +
                "\nPRODUCTO MÁS CARO: " + nombres[masCaro] +
                "\nPRECIO: $" + precios[masCaro];
    }
}