package cl.duoc.pasteleria;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Prueba de integración: levanta la aplicación completa con una base H2 en memoria
// y recorre los flujos del contrato tal como lo hará el frontend.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegracionTest {

    @Autowired
    private MockMvc mvc;

    private String token(String correo, String password) throws Exception {
        String cuerpo = mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"" + correo + "\",\"password\":\"" + password + "\"}"))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        // El token es el primer valor del JSON: {"token":"...","usuario":{...}}
        return "Bearer " + cuerpo.split("\"token\":\"")[1].split("\"")[0];
    }

    private String admin() throws Exception {
        return token("ana.perez@duoc.cl", "admin123");
    }

    private String vendedor() throws Exception {
        return token("carlos.munoz@profesor.duoc.cl", "vende123");
    }

    private String cliente() throws Exception {
        return token("maria.gonzalez@gmail.com", "cliente1");
    }

    @Test
    void elCatalogoEsPublicoYTieneLosCamposDelFrontend() throws Exception {
        mvc.perform(get("/api/v1/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(16)));

        mvc.perform(get("/api/v1/productos/TC001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigo", is("TC001")))
                .andExpect(jsonPath("$.categoria", is("Tortas Cuadradas")))
                .andExpect(jsonPath("$.precio").isNumber())
                .andExpect(jsonPath("$.stockCritico", is(3)))
                .andExpect(jsonPath("$.imagen", is("/img/products/web-TC001.jpg")));

        mvc.perform(get("/api/v1/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(8)));

        mvc.perform(get("/api/v1/productos/NOEXISTE"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void loginEntregaTokenYDatosDeSesion() throws Exception {
        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ANA.PEREZ@duoc.cl\",\"password\":\"admin123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString())
                .andExpect(jsonPath("$.usuario.run", is("123456785")))
                .andExpect(jsonPath("$.usuario.tipoUsuario", is("Administrador")))
                .andExpect(jsonPath("$.usuario.password").doesNotExist());

        mvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"correo\":\"ana.perez@duoc.cl\",\"password\":\"mala\"}"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").isString());
    }

    @Test
    void meYRefreshRequierenToken() throws Exception {
        mvc.perform(get("/api/v1/auth/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.mensaje").isString());

        mvc.perform(get("/api/v1/auth/me").header("Authorization", "Bearer token-falso"))
                .andExpect(status().isUnauthorized());

        mvc.perform(get("/api/v1/auth/me").header("Authorization", vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoUsuario", is("Vendedor")));

        mvc.perform(post("/api/v1/auth/refresh").header("Authorization", cliente()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isString());
    }

    @Test
    void soloElAdministradorModificaProductos() throws Exception {
        String nuevo = """
                {"codigo":"zz001","imagen":"","categoria":"Tortas Especiales","nombre":"Torta de prueba",
                 "precio":4500.5,"stock":5,"stockCritico":0,"descripcion":"","campoExtra":"se ignora"}""";

        mvc.perform(post("/api/v1/productos").contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/productos").header("Authorization", vendedor())
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.mensaje").isString());

        mvc.perform(post("/api/v1/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.codigo", is("ZZ001")));

        // Código repetido
        mvc.perform(post("/api/v1/productos").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(nuevo))
                .andExpect(status().isConflict());

        // Validación: nombre vacío
        mvc.perform(put("/api/v1/productos/ZZ001").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevo.replace("Torta de prueba", "")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensaje", is("El nombre es obligatorio")));

        mvc.perform(put("/api/v1/productos/ZZ001").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(nuevo.replace("\"stock\":5", "\"stock\":9")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.stock", is(9)));

        mvc.perform(delete("/api/v1/productos/ZZ001").header("Authorization", admin()))
                .andExpect(status().isNoContent());

        mvc.perform(get("/api/v1/productos/ZZ001")).andExpect(status().isNotFound());
    }

    @Test
    void registroYAdministracionDeUsuarios() throws Exception {
        String registro = """
                {"run":"11111111-1","nombre":"Pedro","apellidos":"Soto","correo":"pedro@gmail.com",
                 "fechaNacimiento":"","region":"Región Metropolitana de Santiago","comuna":"Santiago",
                 "direccion":"Calle 1","password":"clave12"}""";

        // RUN con guion: lo rechaza la validación
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(registro))
                .andExpect(status().isBadRequest());

        String valido = registro.replace("11111111-1", "111111111");
        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(valido))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.tipoUsuario", is("Cliente")))
                .andExpect(jsonPath("$.fechaNacimiento", is("")))
                .andExpect(jsonPath("$.password").doesNotExist());

        mvc.perform(post("/api/v1/auth/registro").contentType(MediaType.APPLICATION_JSON).content(valido))
                .andExpect(status().isConflict());

        // El usuario recién registrado puede iniciar sesión
        token("pedro@gmail.com", "clave12");

        // Solo el administrador ve y edita usuarios
        mvc.perform(get("/api/v1/usuarios").header("Authorization", vendedor()))
                .andExpect(status().isForbidden());

        mvc.perform(get("/api/v1/usuarios").header("Authorization", admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].password").doesNotExist());

        // Editar sin contraseña la conserva y permite cambiar el rol
        String edicion = """
                {"run":"111111111","nombre":"Pedro","apellidos":"Soto Díaz","correo":"pedro@gmail.com",
                 "fechaNacimiento":"1999-05-20","tipoUsuario":"Vendedor",
                 "region":"Región Metropolitana de Santiago","comuna":"Santiago",
                 "direccion":"Calle 1","password":""}""";
        mvc.perform(put("/api/v1/usuarios/111111111").header("Authorization", admin())
                        .contentType(MediaType.APPLICATION_JSON).content(edicion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tipoUsuario", is("Vendedor")))
                .andExpect(jsonPath("$.fechaNacimiento", is("1999-05-20")));

        token("pedro@gmail.com", "clave12");

        mvc.perform(delete("/api/v1/usuarios/111111111").header("Authorization", admin()))
                .andExpect(status().isNoContent());
    }

    @Test
    void compraDescuentaStockYLasOrdenesLasVenAdminYVendedor() throws Exception {
        String carrito = "{\"items\":[{\"codigo\":\"TC002\",\"cantidad\":2},{\"codigo\":\"PI001\",\"cantidad\":1}]}";

        // Sin sesión no se puede comprar
        mvc.perform(post("/api/v1/boletas").contentType(MediaType.APPLICATION_JSON).content(carrito))
                .andExpect(status().isUnauthorized());

        mvc.perform(post("/api/v1/boletas").header("Authorization", cliente())
                        .contentType(MediaType.APPLICATION_JSON).content(carrito))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.fecha").isString())
                .andExpect(jsonPath("$.total").isNumber())
                .andExpect(jsonPath("$.usuario.run", is("204567891")))
                .andExpect(jsonPath("$.detalles", hasSize(2)))
                .andExpect(jsonPath("$.detalles[0].codigo", is("TC002")))
                .andExpect(jsonPath("$.detalles[0].cantidad", is(2)))
                .andExpect(jsonPath("$.detalles[0].subtotal").isNumber());

        // TC002 partía con 8 unidades
        mvc.perform(get("/api/v1/productos/TC002")).andExpect(jsonPath("$.stock", is(6)));

        // Pedir más de lo que queda: 409 y el stock no cambia (la transacción se revierte)
        mvc.perform(post("/api/v1/boletas").header("Authorization", cliente())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"items\":[{\"codigo\":\"PI001\",\"cantidad\":1},{\"codigo\":\"TC002\",\"cantidad\":50}]}"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.mensaje").isString());
        mvc.perform(get("/api/v1/productos/TC002")).andExpect(jsonPath("$.stock", is(6)));

        // Carrito vacío
        mvc.perform(post("/api/v1/boletas").header("Authorization", cliente())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"items\":[]}"))
                .andExpect(status().isBadRequest());

        // El cliente no ve las órdenes; vendedor y administrador sí
        mvc.perform(get("/api/v1/boletas").header("Authorization", cliente()))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/v1/boletas").header("Authorization", vendedor()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
        mvc.perform(get("/api/v1/boletas/1").header("Authorization", admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.detalles", hasSize(2)));

        // Un producto vendido no se puede eliminar
        mvc.perform(delete("/api/v1/productos/TC002").header("Authorization", admin()))
                .andExpect(status().isConflict());
    }

    @Test
    void swaggerYCorsEstanDisponibles() throws Exception {
        mvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/productos']").exists());

        mvc.perform(get("/swagger-ui.html")).andExpect(status().is3xxRedirection());

        // Preflight que envía el navegador desde el frontend
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders
                        .options("/api/v1/productos")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "POST")
                        .header("Access-Control-Request-Headers", "authorization,content-type"))
                .andExpect(status().isOk());
    }
}