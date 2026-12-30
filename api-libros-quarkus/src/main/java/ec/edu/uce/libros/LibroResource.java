package ec.edu.uce.libros;

import io.quarkus.panache.common.Sort;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import java.net.URI;
import java.util.List;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.jboss.resteasy.reactive.server.ServerExceptionMapper;

@Path("/libros")
@Produces(MediaType.APPLICATION_JSON)
public class LibroResource {

    @Inject
    InstanceInfoService instanceInfo;

    private final String mensajeErrorIsbn = "Ya existe un libro con ese ISBN";
    private final String mensajeLibroNoEncontrado = "Libro no encontrado";

    @ServerExceptionMapper
    Response conflictoDeIsbn(ConstraintViolationException error) {
        if (!"23505".equals(error.getSQLState()) || !"libros_isbn_key".equals(error.getConstraintName())) {
            throw error;
        }
        return Response.status(Response.Status.CONFLICT)
                .entity(ApiResponse.error(mensajeErrorIsbn, instanceInfo.get()))
                .build();
    }

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response crear(@NotNull @Valid LibroRequest request, @Context UriInfo uriInfo) {
        String isbnLimpio = request.isbn().trim();
        if (Libro.find("isbn", isbnLimpio).firstResult() != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiResponse.error(mensajeErrorIsbn, instanceInfo.get()))
                    .build();
        }

        Libro libro = new Libro();
        libro.titulo = request.titulo().trim();
        libro.autor = request.autor().trim();
        libro.isbn = isbnLimpio;
        libro.anioPublicacion = request.anioPublicacion();
        libro.genero = request.genero().trim();
        libro.precio = request.precio();
        libro.persistAndFlush();

        URI location = uriInfo.getAbsolutePathBuilder().path(libro.id.toString()).build();
        return Response.created(location)
                .entity(ApiResponse.ok("Libro creado correctamente", instanceInfo.get(), libro))
                .build();
    }

    @GET
    public Response listar() {
        List<Libro> libros = Libro.listAll(Sort.ascending("id"));
        return Response.ok(ApiResponse.ok("Listado de libros", instanceInfo.get(), libros)).build();
    }

    @GET
    @Path("/{id}")
    public Response obtenerPorId(@PathParam("id") Long id) {
        Libro libro = Libro.findById(id);
        if (libro == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(mensajeLibroNoEncontrado, instanceInfo.get()))
                    .build();
        }
        return Response.ok(ApiResponse.ok("Libro encontrado", instanceInfo.get(), libro)).build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response actualizar(@PathParam("id") Long id, @NotNull @Valid LibroRequest request) {
        Libro libro = Libro.findById(id);
        if (libro == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(mensajeLibroNoEncontrado, instanceInfo.get()))
                    .build();
        }

        String nuevoIsbn = request.isbn().trim();
        if (Libro.find("isbn = ?1 and id <> ?2", nuevoIsbn, id).firstResult() != null) {
            return Response.status(Response.Status.CONFLICT)
                    .entity(ApiResponse.error(mensajeErrorIsbn, instanceInfo.get()))
                    .build();
        }

        libro.titulo = request.titulo().trim();
        libro.autor = request.autor().trim();
        libro.isbn = nuevoIsbn;
        libro.anioPublicacion = request.anioPublicacion();
        libro.genero = request.genero().trim();
        libro.precio = request.precio();
        Libro.flush();

        return Response.ok(ApiResponse.ok("Libro actualizado correctamente", instanceInfo.get(), libro)).build();
    }

    @DELETE
    @Path("/{id}")
    @Transactional
    public Response eliminar(@PathParam("id") Long id) {
        Libro libro = Libro.findById(id);
        if (libro == null) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(ApiResponse.error(mensajeLibroNoEncontrado, instanceInfo.get()))
                    .build();
        }

        libro.delete();
        return Response.ok(
                ApiResponse.ok("Libro eliminado correctamente", instanceInfo.get(), Map.of("idEliminado", id))
        ).build();
    }
}
