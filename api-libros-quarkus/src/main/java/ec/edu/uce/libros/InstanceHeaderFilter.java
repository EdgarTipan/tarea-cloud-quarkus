package ec.edu.uce.libros;

import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

@Provider
public class InstanceHeaderFilter implements ContainerResponseFilter {

    @Inject
    InstanceInfoService instanceInfoService;

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        InstanceInfoService.InstanceInfo info = instanceInfoService.get();
        responseContext.getHeaders().putSingle("X-Instance-Hostname", info.hostname());
        responseContext.getHeaders().putSingle("X-Instance-IP", info.ipPrivada());
    }
}
