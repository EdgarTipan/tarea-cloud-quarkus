package ec.edu.uce.libros;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiResponse<T>(
        String mensaje,
        InstanceInfoService.InstanceInfo instancia,
        T datos
) {
    public static <T> ApiResponse<T> ok(String mensaje, InstanceInfoService.InstanceInfo instancia, T datos) {
        return new ApiResponse<>(mensaje, instancia, datos);
    }

    public static <T> ApiResponse<T> error(String mensaje, InstanceInfoService.InstanceInfo instancia) {
        return new ApiResponse<>(mensaje, instancia, null);
    }
}