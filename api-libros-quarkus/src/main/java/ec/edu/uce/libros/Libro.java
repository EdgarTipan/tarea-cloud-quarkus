package ec.edu.uce.libros;

import io.quarkus.hibernate.orm.panache.PanacheEntityBase;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;

@Entity
@Table(name = "libros")
public class Libro extends PanacheEntityBase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    public Long id;

    @Column(nullable = false, length = 150)
    public String titulo;

    @Column(nullable = false, length = 120)
    public String autor;

    @Column(nullable = false, unique = true, length = 30)
    public String isbn;

    @Column(name = "anio_publicacion", nullable = false)
    public Integer anioPublicacion;

    @Column(nullable = false, length = 60)
    public String genero;

    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal precio;
}