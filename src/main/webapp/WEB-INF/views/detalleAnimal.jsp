<%@ page contentType="text/html;charset=UTF-8" session="false" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Detalle del animal | Poliperros</title>
  <link rel="stylesheet" href="<c:url value='/css/estilos.css'/>">
</head>
<body>
<main class="publico">
  <article class="tarjeta">
    <h1><c:out value="${animal.nombre}"/></h1>
    <dl>
      <dt>Especie</dt>
      <dd><c:out value="${animal.especie}"/></dd>
      <dt>Raza</dt>
      <dd><c:out value="${animal.raza}" default="No registrado"/></dd>
      <dt>Edad (años)</dt>
      <dd><c:out value="${animal.edad}" default="No registrado"/></dd>
      <dt>Sexo</dt>
      <dd><c:out value="${animal.sexo}"/></dd>
      <dt>Tamaño</dt>
      <dd><c:out value="${animal.tamanio}"/></dd>
      <dt>Fecha de ingreso</dt>
      <dd><c:out value="${animal.fechaIngreso}"/></dd>
      <dt>Origen de ingreso</dt>
      <dd><c:out value="${animal.origenIngreso}"/></dd>
    </dl>
  </article>

  <p><a href="<c:url value='/catalogo'/>">Volver</a></p>
</main>
</body>
</html>
