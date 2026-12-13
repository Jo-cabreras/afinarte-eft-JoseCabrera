CREATE DATABASE IF NOT EXISTS afinarte;
USE afinarte;
CREATE TABLE propietario (
                             id INT AUTO_INCREMENT PRIMARY KEY,
                             codigo VARCHAR(20) NOT NULL UNIQUE,
                             nombre VARCHAR(100) NOT NULL
);
CREATE TABLE tipo_reparacion (
                                 id INT PRIMARY KEY,
                                 nombre VARCHAR(30) NOT NULL UNIQUE
);
INSERT INTO tipo_reparacion (id, nombre) VALUES
                                             (1, 'Cuerda'),
                                             (2, 'Viento');
CREATE TABLE reparacion_instrumento (
                                        id INT AUTO_INCREMENT PRIMARY KEY,
                                        codigo VARCHAR(20) NOT NULL UNIQUE,
                                        descripcion VARCHAR(255) NOT NULL,
                                        fecha_registro VARCHAR(20) NOT NULL,
                                        estado VARCHAR(20) NOT NULL DEFAULT 'Registrado',
                                        propietario_id INT NOT NULL,
                                        tipo_id INT NOT NULL,
                                        CONSTRAINT chk_estado CHECK (estado IN ('Registrado', 'En proceso', 'Listo', 'Cerrado')),
                                        CONSTRAINT fk_reparacion_propietario FOREIGN KEY (propietario_id)
                                            REFERENCES propietario(id) ON UPDATE CASCADE ON DELETE RESTRICT,
                                        CONSTRAINT fk_reparacion_tipo FOREIGN KEY (tipo_id)
                                            REFERENCES tipo_reparacion(id) ON UPDATE CASCADE ON DELETE RESTRICT
);
CREATE TABLE reparacion_cuerda (
                                   reparacion_id INT PRIMARY KEY,
                                   familia VARCHAR(30) NOT NULL,
                                   piezas_reemplazadas INT NOT NULL DEFAULT 0,
                                   CONSTRAINT chk_familia CHECK (familia IN ('Guitarra', 'Violin', 'Cello')),
                                   CONSTRAINT chk_piezas CHECK (piezas_reemplazadas BETWEEN 0 AND 5),
                                   CONSTRAINT fk_cuerda_reparacion FOREIGN KEY (reparacion_id)
                                       REFERENCES reparacion_instrumento(id) ON DELETE CASCADE
);
CREATE TABLE reparacion_viento (
                                   reparacion_id INT PRIMARY KEY,
                                   material VARCHAR(30) NOT NULL,
                                   llaves_revisadas INT NOT NULL DEFAULT 1,
                                   CONSTRAINT chk_material CHECK (material IN ('Madera', 'Metal')),
                                   CONSTRAINT chk_llaves CHECK (llaves_revisadas BETWEEN 1 AND 24),
                                   CONSTRAINT fk_viento_reparacion FOREIGN KEY (reparacion_id)
                                       REFERENCES reparacion_instrumento(id) ON DELETE CASCADE
);