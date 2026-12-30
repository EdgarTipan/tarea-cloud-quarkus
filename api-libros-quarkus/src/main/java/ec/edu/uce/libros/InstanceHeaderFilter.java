package ec.edu.uce.libros;

import io.quarkus.vertx.http.runtime.filters.Filters;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;

@ApplicationScoped
public class InstanceHeaderFilter {

    // Resuelve los metadatos al iniciar, fuera del procesamiento de las peticiones.
    void registrar(@Observes Filters filtros, InstanceInfoService servicio) {
        InstanceInfoService.InstanceInfo info = servicio.get();
        filtros.register(ctx -> {
            ctx.response().putHeader("X-Instance-Hostname", info.hostname());
            ctx.response().putHeader("X-Instance-IP", info.ipPrivada());
            ctx.next();
        }, 100);
    }
}
