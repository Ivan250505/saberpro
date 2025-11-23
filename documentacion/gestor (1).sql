-- phpMyAdmin SQL Dump
-- version 5.2.1
-- https://www.phpmyadmin.net/
--
-- Servidor: 127.0.0.1
-- Tiempo de generación: 06-10-2025 a las 08:23:17
-- Versión del servidor: 10.4.32-MariaDB
-- Versión de PHP: 8.2.12

SET SQL_MODE = "NO_AUTO_VALUE_ON_ZERO";
START TRANSACTION;
SET time_zone = "+00:00";


/*!40101 SET @OLD_CHARACTER_SET_CLIENT=@@CHARACTER_SET_CLIENT */;
/*!40101 SET @OLD_CHARACTER_SET_RESULTS=@@CHARACTER_SET_RESULTS */;
/*!40101 SET @OLD_COLLATION_CONNECTION=@@COLLATION_CONNECTION */;
/*!40101 SET NAMES utf8mb4 */;

--
-- Base de datos: `gestor`
--

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `asignaciones`
--

CREATE TABLE `asignaciones` (
  `id` int(11) NOT NULL,
  `proyecto_id` int(11) DEFAULT NULL,
  `estudiante_principal_id` int(11) DEFAULT NULL,
  `url_pago` varchar(500) DEFAULT NULL,
  `estado_pago` varchar(50) DEFAULT 'Pendiente',
  `director_id` int(11) DEFAULT NULL,
  `evaluador_id` int(11) DEFAULT NULL,
  `url_anteproyecto` varchar(500) DEFAULT NULL,
  `estado_general` varchar(50) DEFAULT 'Pendiente de Verificación',
  `fecha_asignacion` datetime DEFAULT NULL,
  `fecha_entrega` datetime DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

--
-- Volcado de datos para la tabla `asignaciones`
--

INSERT INTO `asignaciones` (`id`, `proyecto_id`, `estudiante_principal_id`, `url_pago`, `estado_pago`, `director_id`, `evaluador_id`, `url_anteproyecto`, `estado_general`, `fecha_asignacion`, `fecha_entrega`, `created_at`, `updated_at`) VALUES
(1, 1, 4, 'https://drive.google.com/file/d/1oEX0FrWUGuD-f0Er4fFOM1jjNFuOhaXi/edit', 'Verificado', 5, 3, 'https://drive.google.com/file/d/1oEX0FrWUGuD-f0Er4fFOM1jjNFuOhaXi/edit', 'Aprobado', '2025-10-05 00:30:04', '2025-10-05 10:04:12', '2025-10-05 05:30:04', '2025-10-05 15:16:04');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `calificaciones`
--

CREATE TABLE `calificaciones` (
  `id` int(11) NOT NULL,
  `asignacion_id` int(11) DEFAULT NULL,
  `docente_id` int(11) DEFAULT NULL,
  `rol_calificador` varchar(20) DEFAULT NULL,
  `calificacion` varchar(50) DEFAULT NULL,
  `comentarios` text DEFAULT NULL,
  `fecha_calificacion` datetime DEFAULT current_timestamp(),
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

--
-- Volcado de datos para la tabla `calificaciones`
--

INSERT INTO `calificaciones` (`id`, `asignacion_id`, `docente_id`, `rol_calificador`, `calificacion`, `comentarios`, `fecha_calificacion`, `created_at`, `updated_at`) VALUES
(1, 1, 5, 'Director', 'Aprobado para evaluacion', 'le quedo bonto', '2025-10-05 10:13:30', '2025-10-05 15:13:30', '2025-10-05 15:13:30'),
(2, 1, 3, 'Evaluador', 'Aprobado', 'aproveichon', '2025-10-05 10:16:04', '2025-10-05 15:16:04', '2025-10-05 15:16:04');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `companeros_proyecto`
--

CREATE TABLE `companeros_proyecto` (
  `id` int(11) NOT NULL,
  `asignacion_id` int(11) DEFAULT NULL,
  `estudiante_id` int(11) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `proyectos`
--

CREATE TABLE `proyectos` (
  `id` int(11) NOT NULL,
  `titulo` varchar(255) DEFAULT NULL,
  `descripcion` text DEFAULT NULL,
  `creado_por_coordinador_id` int(11) DEFAULT NULL,
  `estado_idea` varchar(20) DEFAULT 'Disponible',
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp()
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

--
-- Volcado de datos para la tabla `proyectos`
--

INSERT INTO `proyectos` (`id`, `titulo`, `descripcion`, `creado_por_coordinador_id`, `estado_idea`, `created_at`, `updated_at`) VALUES
(1, 'proyecto prueba', 'dajsdasdpas', 2, 'Asignado', '2025-10-05 05:28:29', '2025-10-05 05:30:04');

-- --------------------------------------------------------

--
-- Estructura de tabla para la tabla `usuarios`
--

CREATE TABLE `usuarios` (
  `id` int(11) NOT NULL,
  `nombre_completo` varchar(255) DEFAULT NULL,
  `numero_documento` varchar(20) DEFAULT NULL,
  `password` varchar(255) DEFAULT NULL COMMENT 'Almacenar contraseñas hasheadas',
  `rol` varchar(20) DEFAULT NULL,
  `created_at` timestamp NOT NULL DEFAULT current_timestamp(),
  `updated_at` timestamp NOT NULL DEFAULT current_timestamp() ON UPDATE current_timestamp(),
  `correo` varchar(200) DEFAULT NULL
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_spanish_ci;

--
-- Volcado de datos para la tabla `usuarios`
--

INSERT INTO `usuarios` (`id`, `nombre_completo`, `numero_documento`, `password`, `rol`, `created_at`, `updated_at`, `correo`) VALUES
(1, 'Administrador Total', '1095910470', '12345', 'Administrador', '2025-10-04 23:39:13', '2025-10-05 04:27:10', NULL),
(2, 'Many Lenn VIlla', '1', '12345', 'Coordinador', '2025-10-05 04:28:46', '2025-10-05 05:26:33', NULL),
(3, 'Roberto Carvajal', '2', '12345', 'Docente', '2025-10-05 05:27:07', '2025-10-05 05:27:07', NULL),
(4, 'Ivan Vargas', '3', '12345', 'Estudiante', '2025-10-05 05:29:43', '2025-10-05 05:29:43', NULL),
(5, 'lady Polo', '4', '12345', 'Docente', '2025-10-05 15:01:14', '2025-10-05 15:01:14', NULL);

--
-- Índices para tablas volcadas
--

--
-- Indices de la tabla `asignaciones`
--
ALTER TABLE `asignaciones`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_asignacion_proyecto` (`proyecto_id`),
  ADD KEY `fk_asignacion_estudiante` (`estudiante_principal_id`),
  ADD KEY `fk_asignacion_director` (`director_id`),
  ADD KEY `fk_asignacion_evaluador` (`evaluador_id`);

--
-- Indices de la tabla `calificaciones`
--
ALTER TABLE `calificaciones`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_calificacion_asignacion` (`asignacion_id`),
  ADD KEY `fk_calificacion_docente` (`docente_id`);

--
-- Indices de la tabla `companeros_proyecto`
--
ALTER TABLE `companeros_proyecto`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_companero_asignacion` (`asignacion_id`),
  ADD KEY `fk_companero_estudiante` (`estudiante_id`);

--
-- Indices de la tabla `proyectos`
--
ALTER TABLE `proyectos`
  ADD PRIMARY KEY (`id`),
  ADD KEY `fk_proyecto_coordinador` (`creado_por_coordinador_id`);

--
-- Indices de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  ADD PRIMARY KEY (`id`);

--
-- AUTO_INCREMENT de las tablas volcadas
--

--
-- AUTO_INCREMENT de la tabla `asignaciones`
--
ALTER TABLE `asignaciones`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `calificaciones`
--
ALTER TABLE `calificaciones`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=3;

--
-- AUTO_INCREMENT de la tabla `companeros_proyecto`
--
ALTER TABLE `companeros_proyecto`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `proyectos`
--
ALTER TABLE `proyectos`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=2;

--
-- AUTO_INCREMENT de la tabla `usuarios`
--
ALTER TABLE `usuarios`
  MODIFY `id` int(11) NOT NULL AUTO_INCREMENT, AUTO_INCREMENT=6;

--
-- Restricciones para tablas volcadas
--

--
-- Filtros para la tabla `asignaciones`
--
ALTER TABLE `asignaciones`
  ADD CONSTRAINT `fk_asignacion_director` FOREIGN KEY (`director_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_asignacion_estudiante` FOREIGN KEY (`estudiante_principal_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_asignacion_evaluador` FOREIGN KEY (`evaluador_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_asignacion_proyecto` FOREIGN KEY (`proyecto_id`) REFERENCES `proyectos` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `calificaciones`
--
ALTER TABLE `calificaciones`
  ADD CONSTRAINT `fk_calificacion_asignacion` FOREIGN KEY (`asignacion_id`) REFERENCES `asignaciones` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_calificacion_docente` FOREIGN KEY (`docente_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;

--
-- Filtros para la tabla `companeros_proyecto`
--
ALTER TABLE `companeros_proyecto`
  ADD CONSTRAINT `fk_companero_asignacion` FOREIGN KEY (`asignacion_id`) REFERENCES `asignaciones` (`id`) ON DELETE CASCADE ON UPDATE CASCADE,
  ADD CONSTRAINT `fk_companero_estudiante` FOREIGN KEY (`estudiante_id`) REFERENCES `usuarios` (`id`) ON DELETE CASCADE ON UPDATE CASCADE;

--
-- Filtros para la tabla `proyectos`
--
ALTER TABLE `proyectos`
  ADD CONSTRAINT `fk_proyecto_coordinador` FOREIGN KEY (`creado_por_coordinador_id`) REFERENCES `usuarios` (`id`) ON DELETE SET NULL ON UPDATE CASCADE;
COMMIT;

/*!40101 SET CHARACTER_SET_CLIENT=@OLD_CHARACTER_SET_CLIENT */;
/*!40101 SET CHARACTER_SET_RESULTS=@OLD_CHARACTER_SET_RESULTS */;
/*!40101 SET COLLATION_CONNECTION=@OLD_COLLATION_CONNECTION */;
