CREATE TABLE animal (
                        id BIGINT AUTO_INCREMENT PRIMARY KEY,
                        nombre VARCHAR(100) NOT NULL,
                        especie VARCHAR(50) NOT NULL,
                        raza VARCHAR(100),
                        edad INT,
                        sexo VARCHAR(20) NOT NULL,
                        tamanio VARCHAR(20) NOT NULL,
                        fecha_ingreso DATE NOT NULL,
                        origen_ingreso VARCHAR(150),
                        estado VARCHAR(30) NOT NULL DEFAULT 'Disponible'
);
