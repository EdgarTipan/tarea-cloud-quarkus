CREATE TABLE libros (
                        id               BIGSERIAL PRIMARY KEY,
                        titulo           VARCHAR(150)   NOT NULL,
                        autor            VARCHAR(120)   NOT NULL,
                        isbn             VARCHAR(30)    NOT NULL UNIQUE,
                        anio_publicacion INTEGER        NOT NULL CHECK (anio_publicacion BETWEEN 1000 AND 2100),
                        genero           VARCHAR(60)    NOT NULL,
                        precio           NUMERIC(10, 2) NOT NULL CHECK (precio > 0)
);

CREATE INDEX idx_libros_autor ON libros (autor);
