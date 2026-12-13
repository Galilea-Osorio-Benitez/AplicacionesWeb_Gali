package bot;

// ============================================================
//  LogicaBot.java  ->  LA LOGICA DE TU BOT (ESTE SI ES TUYO)
//
//  Por ahora es un ECO: responde exactamente lo mismo que le
//  escribas. Sirve para comprobar que tu bot ya quedo conectado
//  y respondiendo en Telegram.
//
//  Mas adelante, este metodo responder() es donde va la logica
//  de tu integradora: pedirle los datos a tu API con ClienteApi
//  y armar la respuesta.
// ============================================================

public class LogicaBot {

    // ClienteApi ya viene listo para cuando tu API exista:
    // con el vas a pedir datos (get) y a crear (post).
    private final ClienteApi api = new ClienteApi();

    public String responder(String mensaje) {
        String texto = mensaje.trim();

        if (texto.equalsIgnoreCase("/start") || texto.equalsIgnoreCase("/help")) {
            return "Comandos disponibles:\n"
                    + "/productos - Consultar lista de productos\n"
                    + "/porcategoria <id> - Listar productos de una categoria (ej. /porcategoria 1)\n"
                    + "/crear nombre,precio,stock,categoryId - Crear producto\n"
                    + "Ejemplo: /crear Galletas,18.5,12,1";
        }

        if (texto.equalsIgnoreCase("/productos") || texto.equalsIgnoreCase("/products")) {
            try {
                String json = api.get("/api/products");
                return (json == null || json.isBlank()) ? "No hay productos." : json;
            } catch (Exception e) {
                return "Error al consultar productos: " + e.getMessage();
            }
        }

        if (texto.toLowerCase().startsWith("/crear ")) {
            try {
                String datos = texto.substring(7).trim();
                String[] partes = datos.split(",");
                if (partes.length != 4) {
                    return "Formato incorrecto. Usa: /crear nombre,precio,stock,categoryId";
                }

                String nombre = partes[0].trim();
                double precio = Double.parseDouble(partes[1].trim());
                int stock = Integer.parseInt(partes[2].trim());
                long categoryId = Long.parseLong(partes[3].trim());

                String json = String.format(
                        java.util.Locale.US,
                        "{\"name\":\"%s\",\"price\":%.2f,\"stock\":%d,\"categoryId\":%d}",
                        nombre, precio, stock, categoryId
                );

                int codigo = api.post("/api/products", json);
                if (codigo == 201 || codigo == 200) {
                    return "Producto creado correctamente (HTTP " + codigo + ").";
                }
                return "No se pudo crear el producto. Codigo HTTP: " + codigo;
            } catch (Exception e) {
                return "Error al crear producto: " + e.getMessage();
            }
        }

        if (texto.toLowerCase().startsWith("/porcategoria")) {
            String[] partes = texto.split("\\s+");
            if (partes.length < 2) {
                return "Uso correcto: /porcategoria <id> (ejemplo: /porcategoria 1)";
            }
            try {
                int id = Integer.parseInt(partes[1]);
                String json = api.get("/api/categories/" + id + "/products");
                if (json == null || json.isBlank() || json.equals("[]")) {
                    return "No hay productos registrados en la categoria " + id;
                }
                return json;
            } catch (NumberFormatException e) {
                return "El ID de la categoria debe ser un numero entero (ejemplo: /porcategoria 1)";
            } catch (Exception e) {
                return "Error al buscar productos de la categoria: " + e.getMessage();
            }
        }

        return "Comando no reconocido. Escribe /start para ver las opciones.";
    }
}